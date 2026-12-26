package org.openui.sms.sms.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import org.openui.sms.R
import org.openui.sms.contacts.model.ContactItem
import org.openui.sms.sms.model.SmsConversation
import org.openui.sms.sms.model.SmsMessage
import org.openui.sms.sms.ui.components.SmsConversationItem
import org.openui.sms.ui.theme.AppTheme
import org.openui.sms.ui.theme.OpenUIAvatarGrey


@Composable
fun SmsSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    recentConversations: List<SmsConversation>,
    conversationResults: List<SmsConversation>,
    messageResults: List<SmsMessage>,
    contactResults: List<ContactItem>,
    onConversationClick: (SmsConversation) -> Unit,
    onMessageClick: (SmsMessage) -> Unit,
    onContactClick: (ContactItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(150)
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.about_close),
                    tint = colors.textPrimary
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(colors.cardElevated)
                    .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_screen_placeholder),
                            color = colors.textMuted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = colors.textPrimary,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.contacts_clear),
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }


        AnimatedContent(
            targetState = query.isBlank(),
            transitionSpec = {
                (fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                    slideInVertically(
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    ) { height -> height / 10 }).togetherWith(
                    fadeOut(animationSpec = tween(150)) +
                        slideOutVertically(
                            animationSpec = tween(150)
                        ) { height -> -height / 12 }
                )
            },
            modifier = Modifier.weight(1f),
            label = "search_content"
        ) { blank ->
            if (blank) {
                RecentContactsContent(
                    conversations = recentConversations,
                    onConversationClick = onConversationClick
                )
            } else {
                SearchResultsContent(
                    conversationResults = conversationResults,
                    messageResults = messageResults,
                    contactResults = contactResults,
                    onConversationClick = onConversationClick,
                    onMessageClick = onMessageClick,
                    onContactClick = onContactClick
                )
            }
        }
    }
}

@Composable
private fun RecentContactsContent(
    conversations: List<SmsConversation>,
    onConversationClick: (SmsConversation) -> Unit
) {
    val colors = AppTheme.colors
    if (conversations.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.search_nothing_found),
                color = colors.textMuted,
                fontSize = 15.sp
            )
        }
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.search_recent_contacts),
            modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp),
            color = colors.primaryBrand,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = conversations,
                key = { it.threadId }
            ) { conversation ->
                RecentContactTile(
                    conversation = conversation,
                    onClick = { onConversationClick(conversation) }
                )
            }
        }
    }
}

@Composable
private fun RecentContactTile(
    conversation: SmsConversation,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SearchAvatar(
            photoUri = conversation.photoUri,
            title = conversation.title,
            size = 56.dp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = conversation.title,
            color = colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


@Composable
private fun SearchResultsContent(
    conversationResults: List<SmsConversation>,
    messageResults: List<SmsMessage>,
    contactResults: List<ContactItem>,
    onConversationClick: (SmsConversation) -> Unit,
    onMessageClick: (SmsMessage) -> Unit,
    onContactClick: (ContactItem) -> Unit
) {
    val colors = AppTheme.colors
    if (conversationResults.isEmpty() && messageResults.isEmpty() && contactResults.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.search_nothing_found),
                color = colors.textMuted,
                fontSize = 15.sp
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        if (contactResults.isNotEmpty()) {
            item(key = "header_contacts") {
                SearchSectionHeader(stringResource(R.string.search_section_contacts))
            }
            items(
                items = contactResults,
                key = { "contact_${it.id}_${it.number}" }
            ) { contact ->
                ContactResultRow(contact = contact, onClick = { onContactClick(contact) })
            }
        }

        if (conversationResults.isNotEmpty()) {
            item(key = "header_chats") {
                SearchSectionHeader(stringResource(R.string.search_section_chats))
            }
            items(
                items = conversationResults,
                key = { "chat_${it.threadId}" }
            ) { conversation ->
                SmsConversationItem(
                    conversation = conversation,
                    onClick = { onConversationClick(conversation) }
                )
            }
        }

        if (messageResults.isNotEmpty()) {
            item(key = "header_messages") {
                SearchSectionHeader(stringResource(R.string.search_section_messages))
            }
            items(
                items = messageResults,
                key = { "msg_${it.id}_${it.timestamp}" }
            ) { message ->
                MessageResultRow(message = message, onClick = { onMessageClick(message) })
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(text: String) {
    val colors = AppTheme.colors
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp),
        color = colors.primaryBrand,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp
    )
}

@Composable
private fun ContactResultRow(
    contact: ContactItem,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchAvatar(photoUri = contact.photoUri, title = contact.name, size = 44.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contact.name,
                color = colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = contact.number,
                color = colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
private fun MessageResultRow(
    message: SmsMessage,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchAvatar(
            photoUri = message.photoUri,
            title = message.displayName,
            size = 44.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = message.displayName,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message.formattedDate,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message.body,
                color = colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun SearchAvatar(
    photoUri: String?,
    title: String,
    size: Dp
) {
    val colors = AppTheme.colors
    val initial = remember(title) {
        val first = title.trim().firstOrNull()
        if (first != null && first.isLetter()) first.uppercaseChar().toString() else ""
    }
    val hasPhoto = !photoUri.isNullOrBlank()
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                when {
                    hasPhoto -> Color.Transparent
                    colors.isExpressive -> MaterialTheme.colorScheme.primaryContainer
                    else -> OpenUIAvatarGrey
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (hasPhoto) {
            AsyncImage(
                model = photoUri,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (colors.isExpressive && initial.isNotBlank()) {
            Text(
                text = initial,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = if (colors.isExpressive) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    Color.White.copy(alpha = 0.9f)
                },
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

