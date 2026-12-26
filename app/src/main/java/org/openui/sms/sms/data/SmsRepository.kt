package org.openui.sms.sms.data

import android.app.Activity
import android.app.PendingIntent
import android.Manifest
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.Log
import androidx.collection.LruCache
import androidx.core.content.ContextCompat
import org.openui.sms.R
import org.openui.sms.contacts.data.ContactManager
import org.openui.sms.contacts.model.CallLogItem
import org.openui.sms.contacts.model.CallType
import org.openui.sms.contacts.model.ContactItem
import org.openui.sms.sms.model.MessageBoxType
import org.openui.sms.sms.model.SmsConversation
import org.openui.sms.sms.model.SmsMessage
import org.openui.sms.sms.receiver.SmsSendStatusBus
import org.openui.sms.sms.receiver.SmsStatusReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger

import android.provider.CallLog

interface SmsRepository {
    fun getConversations(): Flow<List<SmsConversation>>
    fun getMessagesForThread(threadId: Long): Flow<List<SmsMessage>>
    suspend fun sendSms(recipient: String, body: String): Result<Unit>
    suspend fun findThreadIdForAddress(address: String): Long?
    suspend fun markThreadAsRead(threadId: Long): Boolean
    suspend fun markAllAsRead(): Boolean
    suspend fun deleteMessage(messageId: Long): Boolean
    suspend fun deleteConversation(threadId: Long): Boolean
    suspend fun resolveContactName(phoneNumber: String): String?
    suspend fun getAllContacts(): List<ContactItem>
    suspend fun getCallLogsForNumber(phoneNumber: String): List<CallLogItem>
    suspend fun searchMessages(query: String): List<SmsMessage>
}

class DefaultSmsRepository(private val context: Context) : SmsRepository {

    private val contentResolver: ContentResolver = context.contentResolver
    private val sendToken = AtomicInteger(1)

    override fun getConversations(): Flow<List<SmsConversation>> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                this@callbackFlow.launch(Dispatchers.IO) {
                    trySend(loadConversationsInternal())
                }
            }
        }

        try {
            contentResolver.registerContentObserver(
                Telephony.Sms.CONTENT_URI,
                true,
                observer
            )
            trySend(loadConversationsInternal())
        } catch (e: SecurityException) {
            Log.e(TAG, "READ_SMS permission not granted yet", e)
            trySend(emptyList())
        }

        awaitClose {
            try {
                contentResolver.unregisterContentObserver(observer)
            } catch (ignored: Exception) {}
        }
    }
        .conflate()
        .flowOn(Dispatchers.IO)

    override fun getMessagesForThread(threadId: Long): Flow<List<SmsMessage>> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                this@callbackFlow.launch(Dispatchers.IO) {
                    trySend(loadMessagesForThreadInternal(threadId))
                }
            }
        }

        try {
            contentResolver.registerContentObserver(
                Telephony.Sms.CONTENT_URI,
                true,
                observer
            )
            contentResolver.registerContentObserver(
                Telephony.Sms.Inbox.CONTENT_URI,
                true,
                observer
            )
            contentResolver.registerContentObserver(
                Telephony.Sms.Sent.CONTENT_URI,
                true,
                observer
            )
            trySend(loadMessagesForThreadInternal(threadId))
        } catch (e: SecurityException) {
            Log.e(TAG, "READ_SMS permission not granted yet", e)
            trySend(emptyList())
        }

        // A freshly delivered message can be written to the SMS provider a moment after the
        // chat screen is opened (and its content-observer notification may be dispatched
        // before we registered). Re-read a few times shortly after opening the thread so
        // that the newest message is never missing until the screen is reopened.
        val refreshJob = launch(Dispatchers.IO) {
            for (delayMs in listOf(150L, 400L, 900L)) {
                delay(delayMs)
                trySend(loadMessagesForThreadInternal(threadId))
            }
        }

        awaitClose {
            refreshJob.cancel()
            try {
                contentResolver.unregisterContentObserver(observer)
            } catch (ignored: Exception) {}
        }
    }
        .conflate()
        .flowOn(Dispatchers.IO)

    private fun loadConversationsInternal(): List<SmsConversation> {
        var list = queryConversationsFromUri(Telephony.Sms.CONTENT_URI)
        if (list.isEmpty()) {
            Log.w(TAG, "Telephony.Sms.CONTENT_URI returned 0 items, trying inbox/sent fallback")
            val inboxList = queryConversationsFromUri(Uri.parse("content://sms/inbox"))
            val sentList = queryConversationsFromUri(Uri.parse("content://sms/sent"))
            list = mergeConversations(inboxList + sentList)
        }
        if (list.isEmpty()) {
            Log.w(TAG, "Trying content://sms fallback")
            list = queryConversationsFromUri(Uri.parse("content://sms"))
        }
        return list
    }

    private fun queryConversationsFromUri(uri: Uri): List<SmsConversation> {
        val conversationsMap = LinkedHashMap<Long, SmsConversationBuilder>()

        try {
            contentResolver.query(
                uri,
                null,
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val threadIdIdx = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addressIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)
                val readIdx = cursor.getColumnIndex(Telephony.Sms.READ)

                while (cursor.moveToNext()) {
                    val rawThreadId = if (threadIdIdx != -1) cursor.getLong(threadIdIdx) else 0L
                    val address = if (addressIdx != -1) cursor.getString(addressIdx) ?: "" else ""
                    val body = if (bodyIdx != -1) cursor.getString(bodyIdx) ?: "" else ""
                    val timestamp = if (dateIdx != -1) cursor.getLong(dateIdx) else 0L
                    val isRead = if (readIdx != -1) cursor.getInt(readIdx) == 1 else true

                    val safeAddress = if (address.isNotBlank()) address else "Unknown"
                    val threadId = if (rawThreadId > 0) {
                        rawThreadId
                    } else if (safeAddress != "Unknown") {
                        val cleanNum = safeAddress.replace(Regex("[^0-9+]"), "")
                        val key = if (cleanNum.length >= 7) cleanNum.takeLast(7) else cleanNum
                        if (key.isNotBlank()) (key.hashCode().toLong() and 0x7FFFFFFF) else 0L
                    } else {
                        0L
                    }

                    val builder = conversationsMap.getOrPut(threadId) {
                        SmsConversationBuilder(
                            threadId = threadId,
                            address = safeAddress,
                            snippet = body,
                            lastTimestamp = timestamp
                        )
                    }

                    if (timestamp > builder.lastTimestamp) {
                        builder.lastTimestamp = timestamp
                        builder.snippet = body
                    }

                    if ((builder.address == "Unknown" || builder.address.isBlank()) && safeAddress != "Unknown") {
                        builder.address = safeAddress
                    }

                    builder.messageCount++
                    if (!isRead) {
                        builder.unreadCount++
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying conversations from $uri", e)
            return emptyList()
        }

        fillMissingAddresses(conversationsMap)

        return conversationsMap.values.map { builder ->
            val contactInfo = resolveContactInfoSync(builder.address)
            SmsConversation(
                threadId = builder.threadId,
                address = builder.address,
                contactName = contactInfo.name,
                snippet = builder.snippet,
                unreadCount = builder.unreadCount,
                messageCount = builder.messageCount,
                lastTimestamp = builder.lastTimestamp,
                photoUri = contactInfo.photoUri
            )
        }.sortedByDescending { it.lastTimestamp }
    }

    private fun mergeConversations(items: List<SmsConversation>): List<SmsConversation> {
        val map = LinkedHashMap<Long, SmsConversation>()
        for (item in items) {
            val existing = map[item.threadId]
            if (existing == null) {
                map[item.threadId] = item
            } else {
                val newestTimestamp = maxOf(existing.lastTimestamp, item.lastTimestamp)
                val newestSnippet = if (item.lastTimestamp >= existing.lastTimestamp) item.snippet else existing.snippet
                map[item.threadId] = existing.copy(
                    lastTimestamp = newestTimestamp,
                    snippet = newestSnippet,
                    unreadCount = existing.unreadCount + item.unreadCount,
                    messageCount = existing.messageCount + item.messageCount
                )
            }
        }
        return map.values.sortedByDescending { it.lastTimestamp }
    }

    override suspend fun getCallLogsForNumber(phoneNumber: String): List<CallLogItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<CallLogItem>()
        if (phoneNumber.isBlank()) return@withContext result

        val cleanNum = phoneNumber.replace("[^0-9+]".toRegex(), "")
        val lastDigits = if (cleanNum.length >= 7) cleanNum.takeLast(7) else cleanNum

        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION
        )

        try {
            val selection = "${CallLog.Calls.NUMBER} LIKE ?"
            val selectionArgs = arrayOf("%$lastDigits")

            contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${CallLog.Calls.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CallLog.Calls._ID)
                val numIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE)
                val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndex(CallLog.Calls.DURATION)

                while (cursor.moveToNext()) {
                    val id = if (idIdx != -1) cursor.getLong(idIdx) else 0L
                    val number = if (numIdx != -1) cursor.getString(numIdx) ?: phoneNumber else phoneNumber
                    val typeInt = if (typeIdx != -1) cursor.getInt(typeIdx) else CallLog.Calls.INCOMING_TYPE
                    val date = if (dateIdx != -1) cursor.getLong(dateIdx) else 0L
                    val duration = if (durIdx != -1) cursor.getLong(durIdx) else 0L

                    val callType = when (typeInt) {
                        CallLog.Calls.INCOMING_TYPE -> CallType.INCOMING
                        CallLog.Calls.OUTGOING_TYPE -> CallType.OUTGOING
                        CallLog.Calls.MISSED_TYPE -> CallType.MISSED
                        CallLog.Calls.REJECTED_TYPE -> CallType.REJECTED
                        else -> CallType.UNKNOWN
                    }

                    result.add(
                        CallLogItem(
                            id = id,
                            number = number,
                            type = callType,
                            timestamp = date,
                            durationSeconds = duration
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading call logs for number $phoneNumber", e)
        }
        result
    }

    private fun fillMissingAddresses(conversationsMap: MutableMap<Long, SmsConversationBuilder>) {
        val missingThreads = conversationsMap.filter { it.value.address.isBlank() }.keys
        if (missingThreads.isEmpty()) return

        for (threadId in missingThreads) {
            try {
                contentResolver.query(
                    Telephony.Sms.CONTENT_URI,
                    arrayOf(Telephony.Sms.ADDRESS),
                    "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.ADDRESS} IS NOT NULL",
                    arrayOf(threadId.toString()),
                    "${Telephony.Sms.DATE} DESC LIMIT 1"
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val addr = cursor.getString(0)
                        if (!addr.isNullOrBlank()) {
                            conversationsMap[threadId]?.address = addr
                        }
                    }
                }
            } catch (ignored: Exception) {}
        }
    }

    private fun loadMessagesForThreadInternal(threadId: Long): List<SmsMessage> {
        val messages = ArrayList<SmsMessage>()
        val urisToTry = listOf(
            Telephony.Sms.CONTENT_URI,
            Uri.parse("content://sms/inbox"),
            Uri.parse("content://sms/sent"),
            Uri.parse("content://sms")
        )

        for (uri in urisToTry) {
            try {
                contentResolver.query(
                    uri,
                    null,
                    "${Telephony.Sms.THREAD_ID} = ?",
                    arrayOf(threadId.toString()),
                    "${Telephony.Sms.DATE} ASC"
                )?.use { cursor ->
                    parseMessagesFromCursor(cursor, threadId, messages)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading messages for thread $threadId from $uri", e)
            }

            if (messages.isNotEmpty()) break
        }

        return messages
    }

    private fun parseMessagesFromCursor(
        cursor: android.database.Cursor,
        threadId: Long,
        messages: MutableList<SmsMessage>
    ) {
        val idIdx = cursor.getColumnIndex(Telephony.Sms._ID)
        val addressIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
        val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
        val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)
        val readIdx = cursor.getColumnIndex(Telephony.Sms.READ)
        val typeIdx = cursor.getColumnIndex(Telephony.Sms.TYPE)

        var contactInfoCached: ResolvedContactInfo? = null
        var firstAddress = ""
        val seenIds = mutableSetOf<Long>()

        while (cursor.moveToNext()) {
            val id = if (idIdx != -1) cursor.getLong(idIdx) else 0L
            if (id > 0 && !seenIds.add(id)) continue

            val address = if (addressIdx != -1) cursor.getString(addressIdx) ?: "" else ""
            if (contactInfoCached == null && address.isNotBlank()) {
                firstAddress = address
                contactInfoCached = resolveContactInfoSync(address)
            }
            val body = if (bodyIdx != -1) cursor.getString(bodyIdx) ?: "" else ""
            val timestamp = if (dateIdx != -1) cursor.getLong(dateIdx) else 0L
            val isRead = if (readIdx != -1) cursor.getInt(readIdx) == 1 else true
            val typeInt = if (typeIdx != -1) cursor.getInt(typeIdx) else Telephony.Sms.MESSAGE_TYPE_INBOX

            val type = when (typeInt) {
                Telephony.Sms.MESSAGE_TYPE_INBOX -> MessageBoxType.INBOX
                Telephony.Sms.MESSAGE_TYPE_SENT -> MessageBoxType.SENT
                Telephony.Sms.MESSAGE_TYPE_OUTBOX -> MessageBoxType.OUTBOX
                Telephony.Sms.MESSAGE_TYPE_FAILED -> MessageBoxType.FAILED
                else -> MessageBoxType.UNKNOWN
            }

            messages.add(
                SmsMessage(
                    id = id,
                    threadId = threadId,
                    address = if (address.isBlank()) firstAddress else address,
                    contactName = contactInfoCached?.name,
                    body = body,
                    timestamp = timestamp,
                    isRead = isRead,
                    boxType = type,
                    photoUri = contactInfoCached?.photoUri
                )
            )
        }
    }

    override suspend fun findThreadIdForAddress(address: String): Long? = withContext(Dispatchers.IO) {
        if (address.isBlank()) return@withContext null
        try {
            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms.THREAD_ID),
                "${Telephony.Sms.ADDRESS} = ?",
                arrayOf(address),
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(0)
                    if (id > 0) return@withContext id
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error resolving thread by address", e)
        }

        // Fallback for differently formatted numbers: compare the last 7 digits.
        val digits = address.filter { it.isDigit() }
        val suffix = if (digits.length >= 7) digits.takeLast(7) else digits
        if (suffix.length < 7) return@withContext null
        try {
            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms.THREAD_ID, Telephony.Sms.ADDRESS),
                null,
                null,
                "${Telephony.Sms.DATE} DESC LIMIT 200"
            )?.use { cursor ->
                val threadIdx = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addressIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                if (threadIdx == -1 || addressIdx == -1) return@withContext null
                while (cursor.moveToNext()) {
                    val candidate = cursor.getString(addressIdx)?.filter { it.isDigit() } ?: continue
                    if (candidate.length >= 7 && candidate.takeLast(7) == suffix) {
                        val id = cursor.getLong(threadIdx)
                        if (id > 0) return@withContext id
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error resolving thread by normalized address", e)
        }
        null
    }


    override suspend fun sendSms(recipient: String, body: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                return@withContext Result.failure(Exception(context.getString(R.string.sms_error_permission)))
            }
            val smsManager = createSmsManager()
                ?: return@withContext Result.failure(Exception(context.getString(R.string.sms_error_no_sim)))
            val destination = normalizeRecipient(recipient)
            if (destination.isBlank()) {
                return@withContext Result.failure(Exception(context.getString(R.string.sms_error_generic)))
            }
            val parts = smsManager.divideMessage(body)
            if (parts.isNullOrEmpty()) {
                return@withContext Result.failure(Exception(context.getString(R.string.sms_error_generic)))
            }

            val token = sendToken.incrementAndGet()
            val results = sendParts(smsManager, destination, parts, token)
            val failedCode = results.firstOrNull { it != Activity.RESULT_OK }
            if (failedCode != null) {
                return@withContext Result.failure(Exception(sendErrorMessage(failedCode)))
            }

            try {
                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, recipient)
                    put(Telephony.Sms.BODY, body)
                    put(Telephony.Sms.DATE, System.currentTimeMillis())
                    put(Telephony.Sms.READ, 1)
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                }
                contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
                contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
            } catch (e: Exception) {
                Log.e(TAG, "Error inserting sent SMS to provider", e)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS", e)
            Result.failure(e)
        }
    }
    private fun normalizeRecipient(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val hasPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return if (hasPlus) "+$digits" else digits
    }

    private fun createSmsManager(): SmsManager? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }

    private suspend fun sendParts(
        smsManager: SmsManager,
        recipient: String,
        parts: ArrayList<String>,
        token: Int
    ): IntArray {
        val sentIntents = ArrayList<PendingIntent>(parts.size)
        parts.indices.forEach { index ->
            val intent = Intent(context, SmsStatusReceiver::class.java)
                .setAction(SmsStatusReceiver.ACTION_SMS_SENT)
                .putExtra(SmsStatusReceiver.EXTRA_TOKEN, token)
                .putExtra(SmsStatusReceiver.EXTRA_PART_INDEX, index)
                .putExtra(SmsStatusReceiver.EXTRA_PART_COUNT, parts.size)
            sentIntents.add(
                PendingIntent.getBroadcast(
                    context,
                    token * 100 + index,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        }

        val results = IntArray(parts.size) { Int.MIN_VALUE }
        coroutineScope {
            val collector = launch {
                SmsSendStatusBus.events
                    .filter { it.token == token }
                    .collect { status ->
                        if (status.partIndex in results.indices) {
                            results[status.partIndex] = status.resultCode
                        }
                    }
            }
            try {
                smsManager.sendMultipartTextMessage(recipient, null, parts, sentIntents, null)
                withTimeoutOrNull(SEND_TIMEOUT_MS) {
                    while (results.any { it == Int.MIN_VALUE }) {
                        delay(100L)
                    }
                }
            } finally {
                collector.cancel()
            }
        }
        return results
    }

    private fun sendErrorMessage(resultCode: Int): String = when (resultCode) {
        SmsManager.RESULT_ERROR_NO_SERVICE -> context.getString(R.string.sms_error_no_service)
        SmsManager.RESULT_ERROR_RADIO_OFF -> context.getString(R.string.sms_error_radio_off)
        SmsManager.RESULT_ERROR_NULL_PDU -> context.getString(R.string.sms_error_generic)
        Int.MIN_VALUE -> context.getString(R.string.sms_error_timeout)
        else -> context.getString(R.string.sms_error_generic)
    }



    override suspend fun markThreadAsRead(threadId: Long): Boolean = withContext(Dispatchers.IO) {
        if (org.openui.sms.data.AppSettings.getInstance(context).isGhostMode()) {
            return@withContext false
        }
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
            }
            val selection = "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0"
            val selectionArgs = arrayOf(threadId.toString())

            val count = contentResolver.update(
                Telephony.Sms.CONTENT_URI,
                values,
                selection,
                selectionArgs
            )
            count > 0
        } catch (e: Exception) {
            Log.e(TAG, "Error marking thread as read", e)
            false
        }
    }

    override suspend fun markAllAsRead(): Boolean = withContext(Dispatchers.IO) {
        if (org.openui.sms.data.AppSettings.getInstance(context).isGhostMode()) {
            return@withContext false
        }
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
            }
            val selection = "${Telephony.Sms.READ} = 0"

            val count = contentResolver.update(
                Telephony.Sms.CONTENT_URI,
                values,
                selection,
                null
            )
            count >= 0
        } catch (e: Exception) {
            Log.e(TAG, "Error marking all messages as read", e)
            false
        }
    }

    override suspend fun deleteMessage(messageId: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.withAppendedPath(Telephony.Sms.CONTENT_URI, messageId.toString())
            val count = contentResolver.delete(uri, null, null)
            count > 0
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting message", e)
            false
        }
    }

    override suspend fun deleteConversation(threadId: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            val selection = "${Telephony.Sms.THREAD_ID} = ?"
            val selectionArgs = arrayOf(threadId.toString())

            val count = contentResolver.delete(
                Telephony.Sms.CONTENT_URI,
                selection,
                selectionArgs
            )
            count > 0
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting conversation", e)
            false
        }
    }

    override suspend fun resolveContactName(phoneNumber: String): String? = withContext(Dispatchers.IO) {
        resolveContactNameSync(phoneNumber)
    }

    private fun resolveContactNameSync(phoneNumber: String): String? {
        return resolveContactInfoSync(phoneNumber).name
    }

    private fun resolveContactInfoSync(phoneNumber: String): ResolvedContactInfo {
        if (phoneNumber.isBlank()) return ResolvedContactInfo(null, null)

        val cleanNumber = phoneNumber.replace(Regex("[^0-9+]"), "")
        val cacheKey = if (cleanNumber.length >= 7) cleanNumber.takeLast(7) else phoneNumber
        val cached = contactInfoCache.get(cacheKey)
        if (cached != null) return cached

        var name: String? = null
        var photoUri: String? = null

        try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            val projection = arrayOf(
                ContactsContract.PhoneLookup.DISPLAY_NAME,
                ContactsContract.PhoneLookup.PHOTO_URI
            )

            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    val photoIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.PHOTO_URI)
                    if (nameIdx != -1) name = cursor.getString(nameIdx)
                    if (photoIdx != -1) photoUri = cursor.getString(photoIdx)
                }
            }
        } catch (_: Exception) {}

        if (name.isNullOrBlank()) {
            try {
                val allContacts = ContactManager.getAllContacts(context)
                val match = allContacts.find { c ->
                    val itClean = c.number.replace(Regex("[^0-9+]"), "")
                    itClean == cleanNumber || (cleanNumber.length >= 7 && itClean.endsWith(cleanNumber.takeLast(7)))
                }
                if (match != null) {
                    name = match.name
                    if (photoUri == null) photoUri = match.photoUri
                }
            } catch (_: Exception) {}
        }

        val result = ResolvedContactInfo(name, photoUri)
        contactInfoCache.put(cacheKey, result)
        return result
    }

    override suspend fun getAllContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        ContactManager.getAllContacts(context)
    }

    override suspend fun searchMessages(query: String): List<SmsMessage> = withContext(Dispatchers.IO) {
        val results = ArrayList<SmsMessage>()
        val q = query.trim()
        if (q.isEmpty()) return@withContext results
        try {
            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                null,
                "${Telephony.Sms.BODY} LIKE ?",
                arrayOf("%$q%"),
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(Telephony.Sms._ID)
                val threadIdx = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addressIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)
                val readIdx = cursor.getColumnIndex(Telephony.Sms.READ)
                val typeIdx = cursor.getColumnIndex(Telephony.Sms.TYPE)

                while (cursor.moveToNext() && results.size < SEARCH_LIMIT) {
                    val address = if (addressIdx != -1) cursor.getString(addressIdx) ?: "" else ""
                    val contactInfo = resolveContactInfoSync(address)
                    val typeInt = if (typeIdx != -1) cursor.getInt(typeIdx) else Telephony.Sms.MESSAGE_TYPE_INBOX
                    val type = when (typeInt) {
                        Telephony.Sms.MESSAGE_TYPE_INBOX -> MessageBoxType.INBOX
                        Telephony.Sms.MESSAGE_TYPE_SENT -> MessageBoxType.SENT
                        Telephony.Sms.MESSAGE_TYPE_OUTBOX -> MessageBoxType.OUTBOX
                        Telephony.Sms.MESSAGE_TYPE_FAILED -> MessageBoxType.FAILED
                        else -> MessageBoxType.UNKNOWN
                    }
                    results.add(
                        SmsMessage(
                            id = if (idIdx != -1) cursor.getLong(idIdx) else 0L,
                            threadId = if (threadIdx != -1) cursor.getLong(threadIdx) else 0L,
                            address = address,
                            contactName = contactInfo.name,
                            body = if (bodyIdx != -1) cursor.getString(bodyIdx) ?: "" else "",
                            timestamp = if (dateIdx != -1) cursor.getLong(dateIdx) else 0L,
                            isRead = if (readIdx != -1) cursor.getInt(readIdx) == 1 else true,
                            boxType = type,
                            photoUri = contactInfo.photoUri
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error searching messages", e)
        }
        results
    }

    private class SmsConversationBuilder(
        val threadId: Long,
        var address: String,
        var snippet: String,
        var lastTimestamp: Long,
        var unreadCount: Int = 0,
        var messageCount: Int = 0
    )

    data class ResolvedContactInfo(
        val name: String?,
        val photoUri: String?
    )

    companion object {
        private const val TAG = "DefaultSmsRepository"
        private const val SEND_TIMEOUT_MS = 30_000L
        private const val SEARCH_LIMIT = 60
        private val contactInfoCache = LruCache<String, ResolvedContactInfo>(300)
    }
}

