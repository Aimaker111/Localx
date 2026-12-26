package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.DirectMessageEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SourceMicroBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.XTheme

@Composable
fun MessagesInboxScreen(
    currentUser: AccountEntity?,
    activeUserHandle: String,
    accounts: List<AccountEntity>,
    allMessages: List<DirectMessageEntity>,
    isModelReady: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenModelHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    val aiAccounts = accounts.filter { !it.isUserAccount }
    val latestByHandle = allMessages.groupBy { it.conversationHandle }
        .mapValues { (_, list) -> list.maxByOrNull { it.timestamp } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDrawer) {
                    UserAvatar(account = currentUser, size = 32.dp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.nav_messages),
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            Surface(
                color = if (isModelReady) colors.accentContainer else colors.elevated,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenModelHub)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.Memory,
                        contentDescription = null,
                        tint = if (isModelReady) colors.repostGreen else colors.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isModelReady) "SmolLM2 Live" else "Templates",
                        color = if (isModelReady) colors.textPrimary else colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        if (aiAccounts.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Outlined.MailOutline,
                title = stringResource(R.string.empty_messages),
                subtitle = stringResource(R.string.empty_messages_sub)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(
                    items = aiAccounts.sortedByDescending { latestByHandle[it.handle]?.timestamp ?: 0L },
                    key = { it.handle }
                ) { account ->
                    val latest = latestByHandle[account.handle]
                    val unread = latest != null && !latest.isRead && latest.senderHandle != activeUserHandle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(account.handle) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("dm_row_${account.handle}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            UserAvatar(account = account, size = 48.dp)
                            if (unread) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = account.displayName,
                                    color = colors.textPrimary,
                                    fontWeight = if (unread) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1
                                )
                                VerifiedBadge(account.verifiedType, size = 14.dp)
                                Text(
                                    text = "@${account.handle}",
                                    color = colors.textSecondary,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (latest != null) {
                                    Text(
                                        text = " · ${formatRelativeTime(latest.timestamp)}",
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = latest?.content ?: "Tap to start a chat with ${account.displayName}",
                                color = if (unread) colors.textPrimary else colors.textSecondary,
                                fontWeight = if (unread) FontWeight.Medium else FontWeight.Normal,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
                }
                item { Spacer(modifier = Modifier.height(84.dp)) }
            }
        }
    }
}

@Composable
fun ChatScreen(
    account: AccountEntity?,
    activeUserHandle: String,
    messages: List<DirectMessageEntity>,
    streamingText: String?,
    isSending: Boolean,
    isModelReady: Boolean,
    showSourceBadges: Boolean,
    onBack: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = XTheme.colors
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText) {
        val totalItems = messages.size + if (streamingText != null) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Chat top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("chat_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), tint = colors.textPrimary)
            }
            if (account != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onAuthorClick(account.handle) }
                ) {
                    UserAvatar(account = account, size = 34.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = account.displayName,
                                color = colors.textPrimary,
                                style = MaterialTheme.typography.titleSmall
                            )
                            VerifiedBadge(account.verifiedType, size = 14.dp)
                        }
                        Text(
                            text = if (isModelReady) "SmolLM2-360M · On-device" else "Warm-up template mode",
                            color = if (isModelReady) colors.repostGreen else colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                if (account != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        UserAvatar(account = account, size = 60.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = account.displayName,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "@${account.handle}",
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = account.bio,
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }

            items(items = messages, key = { it.id }) { msg ->
                val isUser = msg.senderHandle == activeUserHandle
                MessageBubble(
                    text = msg.content,
                    isUser = isUser,
                    timeLabel = formatRelativeTime(msg.timestamp),
                    source = if (showSourceBadges && !isUser) msg.source else null
                )
            }

            if (streamingText != null) {
                item(key = "streaming_bubble") {
                    MessageBubble(
                        text = streamingText.ifEmpty { "Thinking locally…" },
                        isUser = false,
                        timeLabel = if (isModelReady) "SmolLM2 streaming" else "Typing…",
                        source = null,
                        isStreaming = true
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Composer bar
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = {
                    Text(stringResource(R.string.dm_placeholder), color = colors.textSecondary, fontSize = 14.sp)
                },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.divider,
                    focusedContainerColor = colors.surfaceVariant,
                    unfocusedContainerColor = colors.surfaceVariant,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                maxLines = 4,
                modifier = Modifier
                    .weight(1f)
                    .testTag("dm_input")
            )
            Surface(
                color = if (draft.isNotBlank() && !isSending) colors.accent else colors.elevated,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = draft.isNotBlank() && !isSending) {
                        val toSend = draft
                        draft = ""
                        onSendMessage(toSend)
                    }
                    .testTag("dm_send_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.accent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = if (draft.isNotBlank()) Color.White else colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    text: String,
    isUser: Boolean,
    timeLabel: String,
    source: String?,
    isStreaming: Boolean = false
) {
    val colors = XTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isUser) colors.accent else colors.elevated,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isStreaming && text == "Thinking locally…") {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = colors.accent
                    )
                }
                Text(
                    text = text,
                    color = if (isUser) Color.White else colors.textPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Text(text = timeLabel, color = colors.textSecondary, fontSize = 11.sp)
            if (source != null) {
                SourceMicroBadge(source = source)
            }
        }
    }
}
