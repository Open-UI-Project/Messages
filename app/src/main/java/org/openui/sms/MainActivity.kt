package org.openui.sms

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import android.view.Display
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.stringResource
import org.openui.sms.sms.data.DefaultSmsRepository
import org.openui.sms.sms.model.SmsSendResult
import org.openui.sms.sms.ui.SmsViewModel
import org.openui.sms.sms.ui.components.AboutDialog
import org.openui.sms.sms.ui.components.SettingsDialog
import org.openui.sms.sms.ui.components.CreateGroupDialog
import org.openui.sms.sms.ui.components.NewSmsDialog
import org.openui.sms.sms.ui.components.SmsConversationItem
import org.openui.sms.sms.ui.components.SmsFab
import org.openui.sms.sms.ui.components.SmsIslandNavigationBar
import org.openui.sms.sms.ui.components.SmsTopBar
import org.openui.sms.sms.ui.model.SmsTab
import org.openui.sms.contacts.ui.SmsContactsScreen
import org.openui.sms.sms.ui.screen.ContactPickerScreen
import org.openui.sms.sms.ui.screen.SmsSearchScreen
import org.openui.sms.sms.ui.screen.SmsThreadScreen
import org.openui.sms.data.AppSettings
import org.openui.sms.ui.theme.GlassSurface
import org.openui.sms.ui.theme.MyApplicationTheme
import org.openui.sms.ui.theme.OpenUIBlack
import org.openui.sms.ui.theme.OpenUICardBackground
import org.openui.sms.ui.theme.OpenUISurface
import org.openui.sms.ui.theme.OpenUITextSecondary
import org.openui.sms.ui.theme.OpenUIUnreadBlue
import android.net.Uri
import android.widget.VideoView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage

import androidx.activity.viewModels

class MainActivity : ComponentActivity() {

    private val viewModel: SmsViewModel by viewModels {
        SmsViewModel.provideFactory(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enableHighRefreshRate()
        handleIncomingIntent(intent)

        setContent {
            MyApplicationTheme {
                SmsAppScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        if (action == Intent.ACTION_SENDTO || action == Intent.ACTION_VIEW || action == Intent.ACTION_SEND) {
            val uri = intent.data
            var address = intent.getStringExtra("address")
            if (address.isNullOrBlank() && uri != null) {
                val scheme = uri.scheme?.lowercase()
                if (scheme == "sms" || scheme == "smsto") {
                    address = uri.schemeSpecificPart?.substringBefore("?")
                }
            }
            if (!address.isNullOrBlank()) {
                val clean = Uri.decode(address).trim()
                val threadId = intent.getLongExtra("thread_id", -1L)
                if (threadId > 0) {
                    viewModel.openThreadForId(threadId, clean)
                } else {
                    viewModel.openThreadForNumber(clean)
                }
            }
        }
    }

    private fun enableHighRefreshRate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val currentDisplay = display ?: (getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager)?.getDisplay(Display.DEFAULT_DISPLAY)
                val modes = currentDisplay?.supportedModes
                val highestRefreshRateMode = modes?.maxByOrNull { it.refreshRate }
                if (highestRefreshRateMode != null) {
                    val params = window.attributes
                    params.preferredDisplayModeId = highestRefreshRateMode.modeId
                    params.preferredRefreshRate = highestRefreshRateMode.refreshRate
                    window.attributes = params
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                @Suppress("DEPRECATION")
                val modes = windowManager.defaultDisplay?.supportedModes
                val highestRefreshRateMode = modes?.maxByOrNull { it.refreshRate }
                if (highestRefreshRateMode != null) {
                    val params = window.attributes
                    params.preferredDisplayModeId = highestRefreshRateMode.modeId
                    params.preferredRefreshRate = highestRefreshRateMode.refreshRate
                    window.attributes = params
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        checkPermissionsAndUpdateState()
        viewModel.checkDefaultSmsApp(this)
    }

    private fun checkPermissionsAndUpdateState() {
        val readSmsGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.updatePermissionStatus(readSmsGranted)
    }
}

@Composable
fun SmsAppScreen(viewModel: SmsViewModel) {
    val context = LocalContext.current
    val allConversations by viewModel.conversations.collectAsState()
    val filteredConversations by viewModel.filteredConversations.collectAsState()
    val groups by viewModel.groups.collectAsState()
    val selectedGroupName by viewModel.selectedGroupName.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val activeMessages by viewModel.activeThreadMessages.collectAsState()
    val sendResult by viewModel.sendResult.collectAsState()
    val searchConversationResults by viewModel.searchConversations.collectAsState()
    val searchMessageResults by viewModel.searchMessageResults.collectAsState()

    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedThreadId by viewModel.selectedThreadId.collectAsState()
    val activeRecipient by viewModel.activeRecipient.collectAsState()
    val activeThreadTitle by viewModel.activeThreadTitle.collectAsState()

    var isContactDetailOpen by remember { mutableStateOf(false) }

    var showNewSmsDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showMarkAllAsReadDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showSearchScreen by remember { mutableStateOf(false) }
    var showContactPicker by remember { mutableStateOf(false) }

    val conversationsListState = rememberLazyListState()
    val isConversationsListScrolled by remember {
        derivedStateOf {
            conversationsListState.firstVisibleItemIndex > 0 ||
                conversationsListState.firstVisibleItemScrollOffset > 0
        }
    }

    val contacts by viewModel.contacts.collectAsState()

    val closeSearch: () -> Unit = {
        showSearchScreen = false
        viewModel.updateSearchQuery("")
    }

    val openChatByNumber: (String, String?) -> Unit = { number, name ->
        val existing = allConversations.find {
            it.address == number ||
                (number.length >= 7 && it.address.endsWith(number.takeLast(7)))
        }
        if (existing != null) {
            viewModel.selectThread(existing.threadId, existing.address, name ?: existing.title)
            if (existing.unreadCount > 0) {
                viewModel.markThreadAsRead(existing.threadId)
            }
        } else {
            viewModel.selectThread(-1L, number, name ?: number)
        }
    }

    val appSettings = remember(context) { AppSettings.getInstance(context) }
    val wallpaperUri by appSettings.wallpaperUri.collectAsState()
    val wallpaperType by appSettings.wallpaperType.collectAsState()
    val floatingNavEnabled by appSettings.floatingNavEnabled.collectAsState()
    val blurEnabled by appSettings.blurEnabled.collectAsState()
    val colors = org.openui.sms.ui.theme.AppTheme.colors

    val notificationManager = remember(context) {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
    }

    LaunchedEffect(selectedThreadId) {
        if (selectedThreadId != null) {
            notificationManager?.cancelAll()
        }
    }

    val permissions = arrayOf(
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.CALL_PHONE
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val smsGranted = results[Manifest.permission.READ_SMS] == true
        viewModel.updatePermissionStatus(smsGranted)
    }

    LaunchedEffect(sendResult) {
        sendResult?.let { result ->
            when (result) {
                is SmsSendResult.Success -> {
                    Toast.makeText(context, context.getString(R.string.msg_sent), Toast.LENGTH_SHORT).show()
                    viewModel.clearSendResult()
                }
                is SmsSendResult.Error -> {
                    Toast.makeText(context, context.getString(R.string.msg_error, result.message), Toast.LENGTH_LONG).show()
                    viewModel.clearSendResult()
                }
            }
        }
    }

    if (showNewSmsDialog) {
        NewSmsDialog(
            onDismiss = { showNewSmsDialog = false },
            onSend = { address, text ->
                viewModel.sendSms(address, text)
                showNewSmsDialog = false
            }
        )
    }

    if (showCreateGroupDialog) {
        CreateGroupDialog(
            conversations = allConversations,
            onDismiss = { showCreateGroupDialog = false },
            onCreateGroup = { groupName, selectedIds ->
                viewModel.createGroup(groupName, selectedIds)
                showCreateGroupDialog = false
            }
        )
    }

    if (showMarkAllAsReadDialog) {
        AlertDialog(
            onDismissRequest = { showMarkAllAsReadDialog = false },
            containerColor = OpenUISurface,
            title = {
                Text(
                    text = stringResource(R.string.msg_read_all_title),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.msg_read_all_desc),
                    color = OpenUITextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.markAllAsRead()
                        showMarkAllAsReadDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OpenUIUnreadBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.group_create_btn), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkAllAsReadDialog = false }) {
                    Text(stringResource(R.string.group_cancel), color = OpenUITextSecondary)
                }
            }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            onDismissRequest = { showAboutDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            onDismissRequest = { showSettingsDialog = false }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (wallpaperUri != null) {
            if (wallpaperType == AppSettings.TYPE_VIDEO) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.parse(wallpaperUri))
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                mp.setVolume(0f, 0f)
                                start()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = wallpaperUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (colors.isExpressive) {
                            colors.surface.copy(alpha = 0.82f)
                        } else {
                            OpenUIBlack.copy(alpha = 0.65f)
                        }
                    )
            )
        }

        AnimatedContent(
            targetState = selectedThreadId,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(300))).togetherWith(
                        slideOutHorizontally(
                            targetOffsetX = { fullWidth -> -fullWidth / 3 },
                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                        ) + fadeOut(animationSpec = tween(180))
                    )
                } else {
                    (slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth / 3 },
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(300))).togetherWith(
                        slideOutHorizontally(
                            targetOffsetX = { fullWidth -> fullWidth },
                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                        ) + fadeOut(animationSpec = tween(180))
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
            label = "MainScreenToThreadTransition"
        ) { threadId ->
            if (threadId != null) {
                BackHandler {
                    viewModel.selectThread(null)
                    if (searchQuery.isNotBlank()) {
                        viewModel.updateSearchQuery("")
                    }
                }
            SmsThreadScreen(
                title = activeThreadTitle,
                messages = activeMessages,
                onBackClick = {
                    viewModel.selectThread(null)
                    if (searchQuery.isNotBlank()) {
                        viewModel.updateSearchQuery("")
                    }
                },
                onSendClick = { body ->
                    viewModel.sendSms(activeRecipient, body)
                },
                onDeleteThreadClick = {
                    viewModel.deleteConversation(threadId)
                    viewModel.selectThread(null)
                    if (searchQuery.isNotBlank()) {
                        viewModel.updateSearchQuery("")
                    }
                },
                onDeleteMessageClick = { messageId ->
                    viewModel.deleteMessage(messageId)
                }
            )
        } else {
            val isDefaultSmsApp by viewModel.isDefaultSmsApp.collectAsState()

            val defaultSmsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.checkDefaultSmsApp(context)
            }

            val requestDefaultSms: () -> Unit = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val roleManager = context.getSystemService(RoleManager::class.java)
                    if (roleManager?.isRoleAvailable(RoleManager.ROLE_SMS) == true) {
                        val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
                        defaultSmsLauncher.launch(intent)
                    } else {
                        val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                            putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
                        }
                        defaultSmsLauncher.launch(intent)
                    }
                } else {
                    val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                        putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
                    }
                    defaultSmsLauncher.launch(intent)
                }
            }

            val permissionStatus by viewModel.permissionStatus.collectAsState()

            LaunchedEffect(permissionStatus, isDefaultSmsApp) {
                if (permissionStatus == org.openui.sms.sms.ui.PermissionStatus.GRANTED && !isDefaultSmsApp) {
                    requestDefaultSms()
                }
            }

            BackHandler(enabled = showSearchScreen) {
                closeSearch()
            }

            BackHandler(enabled = showContactPicker) {
                showContactPicker = false
            }

            BackHandler(enabled = searchQuery.isNotBlank() && !showSearchScreen) {
                viewModel.updateSearchQuery("")
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (wallpaperUri != null) Color.Transparent else colors.background)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        if (targetState == SmsTab.CONTACTS) {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(280, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(280))).togetherWith(
                                slideOutHorizontally(
                                    targetOffsetX = { fullWidth -> -fullWidth / 3 },
                                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                                ) + fadeOut(animationSpec = tween(180))
                            )
                        } else {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> -fullWidth / 3 },
                                animationSpec = tween(280, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(280))).togetherWith(
                                slideOutHorizontally(
                                    targetOffsetX = { fullWidth -> fullWidth },
                                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                                ) + fadeOut(animationSpec = tween(180))
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "TabContentTransition"
                ) { currentTab ->
                    when (currentTab) {
                        SmsTab.CONVERSATIONS -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                SmsTopBar(
                                    groups = groups,
                                    selectedGroup = selectedGroupName,
                                    isListScrolled = isConversationsListScrolled,
                                    onGroupSelect = { viewModel.selectGroup(it) },
                                    onCreateGroupClick = { showCreateGroupDialog = true },
                                    onSearchClick = { showSearchScreen = true },
                                    onMarkAllAsReadClick = { showMarkAllAsReadDialog = true },
                                    onMakeDefaultAppClick = { requestDefaultSms() },
                                    onSettingsClick = { showSettingsDialog = true },
                                    onAboutClick = { showAboutDialog = true }
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                        .background(if (wallpaperUri != null) colors.card.copy(alpha = 0.85f) else colors.card)
                                ) {
                                if (permissionStatus == org.openui.sms.sms.ui.PermissionStatus.DENIED) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.perm_required_title),
                                            color = colors.textPrimary,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = stringResource(R.string.perm_required_desc),
                                            color = colors.textSecondary,
                                            fontSize = 14.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(24.dp))
                                        Button(
                                            onClick = { permissionLauncher.launch(permissions) },
                                            colors = ButtonDefaults.buttonColors(containerColor = if (colors.isExpressive) colors.primaryBrand else OpenUIUnreadBlue),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(stringResource(R.string.perm_grant_btn), color = Color.White, fontWeight = FontWeight.SemiBold)
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        TextButton(
                                            onClick = {
                                                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data = android.net.Uri.fromParts("package", context.packageName, null)
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                context.startActivity(intent)
                                            }
                                        ) {
                                            Text(stringResource(R.string.perm_settings_btn), color = colors.textSecondary)
                                        }
                                    }
                                } else if (isLoading) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = if (colors.isExpressive) colors.primaryBrand else OpenUIUnreadBlue)
                                    }
                                } else if (filteredConversations.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (searchQuery.isNotBlank()) stringResource(R.string.nothing_found) else stringResource(R.string.no_messages),
                                            color = colors.textPrimary,
                                            fontSize = 18.sp
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        state = conversationsListState,
                                        contentPadding = PaddingValues(top = 10.dp, bottom = 100.dp)
                                    ) {
                                        items(
                                            items = filteredConversations,
                                            key = { it.threadId },
                                            contentType = { "conversation_item" }
                                        ) { conversation ->
                                            SmsConversationItem(
                                                conversation = conversation,
                                                onClick = {
                                                    viewModel.selectThread(
                                                        conversation.threadId,
                                                        conversation.address,
                                                        conversation.title
                                                    )
                                                    if (conversation.unreadCount > 0) {
                                                        viewModel.markThreadAsRead(conversation.threadId)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SmsTab.CONTACTS -> {
                            SmsContactsScreen(
                                contacts = contacts,
                                onContactClick = { number, name, _ ->
                                    openChatByNumber(number, name)
                                },
                                onRequestPermissions = {
                                    permissionLauncher.launch(permissions)
                                },
                                onRefresh = {
                                    viewModel.loadContacts()
                                },
                                onFetchCallLogs = { number ->
                                    viewModel.getCallLogsForNumber(number)
                                },
                                onDetailStateChanged = { isOpen ->
                                    isContactDetailOpen = isOpen
                                }
                            )
                        }
                    }
                }

                if (!isContactDetailOpen) {
                    if (colors.isExpressive) {
                        val navShape = RoundedCornerShape(30.dp)
                        if (floatingNavEnabled) {
                            // The very same Material bottom bar, just floating as a wide pill.
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                GlassSurface(
                                    modifier = Modifier.matchParentSize(),
                                    shape = navShape,
                                    blurEnabled = blurEnabled
                                ) {}
                                NavigationBar(
                                    containerColor = Color.Transparent,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets(0, 0, 0, 0),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(navShape)
                                ) {
                                    ExpressiveNavigationItems(
                                        selectedTab = selectedTab,
                                        onTabSelected = { viewModel.setSelectedTab(it) },
                                        unreadCount = allConversations.sumOf { it.unreadCount },
                                        colors = colors
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                            ) {
                                GlassSurface(
                                    modifier = Modifier.matchParentSize(),
                                    shape = RectangleShape,
                                    blurEnabled = blurEnabled
                                ) {}
                                NavigationBar(
                                    containerColor = Color.Transparent,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ExpressiveNavigationItems(
                                        selectedTab = selectedTab,
                                        onTabSelected = { viewModel.setSelectedTab(it) },
                                        unreadCount = allConversations.sumOf { it.unreadCount },
                                        colors = colors
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(
                                    end = 20.dp,
                                    bottom = if (floatingNavEnabled) 102.dp else 86.dp
                                )
                        ) {
                            SmsFab(onClick = { showContactPicker = true })
                        }
                    } else {
                        SmsIslandNavigationBar(
                            selectedTab = selectedTab,
                            onTabSelected = { viewModel.setSelectedTab(it) },
                            totalUnreadCount = allConversations.sumOf { it.unreadCount },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(end = 20.dp, bottom = 23.dp)
                        ) {
                            SmsFab(onClick = { showContactPicker = true })
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showSearchScreen,
                    enter = fadeIn(animationSpec = tween(200)) +
                        slideInVertically(
                            animationSpec = tween(320, easing = FastOutSlowInEasing)
                        ) { height -> height / 8 },
                    exit = fadeOut(animationSpec = tween(160)) +
                        slideOutVertically(
                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                        ) { height -> height / 10 }
                ) {
                    val trimmedQuery = searchQuery.trim()
                    val contactResults = remember(trimmedQuery, contacts) {
                        if (trimmedQuery.isEmpty()) {
                            emptyList()
                        } else {
                            contacts.filter {
                                it.name.contains(trimmedQuery, ignoreCase = true) ||
                                    it.number.contains(trimmedQuery)
                            }.take(20)
                        }
                    }
                    SmsSearchScreen(
                        query = searchQuery,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onBackClick = { closeSearch() },
                        recentConversations = remember(allConversations) {
                            allConversations.sortedByDescending { it.lastTimestamp }.take(14)
                        },
                        conversationResults = searchConversationResults,
                        messageResults = searchMessageResults,
                        contactResults = contactResults,
                        onConversationClick = { conversation ->
                            closeSearch()
                            viewModel.selectThread(
                                conversation.threadId,
                                conversation.address,
                                conversation.title
                            )
                            if (conversation.unreadCount > 0) {
                                viewModel.markThreadAsRead(conversation.threadId)
                            }
                        },
                        onMessageClick = { message ->
                            closeSearch()
                            if (message.threadId > 0) {
                                viewModel.openThreadForId(message.threadId, message.address)
                            } else {
                                viewModel.openThreadForNumber(message.address)
                            }
                        },
                        onContactClick = { contact ->
                            closeSearch()
                            openChatByNumber(contact.number, contact.name)
                        }
                    )
                }

                AnimatedVisibility(
                    visible = showContactPicker,
                    enter = fadeIn(animationSpec = tween(200)) +
                        slideInVertically(
                            animationSpec = tween(340, easing = FastOutSlowInEasing)
                        ) { height -> height },
                    exit = fadeOut(animationSpec = tween(160)) +
                        slideOutVertically(
                            animationSpec = tween(260, easing = FastOutSlowInEasing)
                        ) { height -> height }
                ) {
                    ContactPickerScreen(
                        contacts = contacts,
                        onBackClick = { showContactPicker = false },
                        onContactClick = { contact ->
                            showContactPicker = false
                            openChatByNumber(contact.number, contact.name)
                        }
                    )
                }
            }
        }
    }
}
}

@Composable
private fun RowScope.ExpressiveNavigationItems(
    selectedTab: SmsTab,
    onTabSelected: (SmsTab) -> Unit,
    unreadCount: Int,
    colors: org.openui.sms.ui.theme.AppCustomColors
) {
    val conversationsLabel = stringResource(SmsTab.CONVERSATIONS.titleRes)
    val contactsLabel = stringResource(SmsTab.CONTACTS.titleRes)
    NavigationBarItem(
        selected = selectedTab == SmsTab.CONVERSATIONS,
        onClick = { onTabSelected(SmsTab.CONVERSATIONS) },
        icon = {
            BadgedBox(
                badge = {
                    if (unreadCount > 0) {
                        Badge(containerColor = OpenUIUnreadBlue) {
                            Text(unreadCount.toString(), color = Color.White)
                        }
                    }
                }
            ) {
                Icon(Icons.Rounded.ChatBubble, contentDescription = null)
            }
        },
        label = { Text(conversationsLabel) },
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = colors.cardElevated,
            selectedIconColor = colors.primaryBrand,
            selectedTextColor = colors.primaryBrand,
            unselectedIconColor = colors.textSecondary,
            unselectedTextColor = colors.textSecondary
        )
    )
    NavigationBarItem(
        selected = selectedTab == SmsTab.CONTACTS,
        onClick = { onTabSelected(SmsTab.CONTACTS) },
        icon = {
            Icon(Icons.Rounded.Person, contentDescription = null)
        },
        label = { Text(contactsLabel) },
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = colors.cardElevated,
            selectedIconColor = colors.primaryBrand,
            selectedTextColor = colors.primaryBrand,
            unselectedIconColor = colors.textSecondary,
            unselectedTextColor = colors.textSecondary
        )
    )
}

