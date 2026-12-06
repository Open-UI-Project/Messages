package org.openui.sms.sms.receiver

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class SmsSendStatus(
    val token: Int,
    val partIndex: Int,
    val resultCode: Int,
    val partCount: Int
)

/**
 * In-process bridge between [SmsStatusReceiver] and the SMS repository.
 * It lets the repository wait for real SmsManager result codes instead of
 * assuming that a queued SMS was actually handed over to the radio.
 */
object SmsSendStatusBus {
    private val _events = MutableSharedFlow<SmsSendStatus>(replay = 16, extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    fun publish(status: SmsSendStatus) {
        _events.tryEmit(status)
    }
}
