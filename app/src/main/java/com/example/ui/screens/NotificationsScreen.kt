package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.NotificationType
import com.example.data.local.VerifiedType
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.XTheme

@Composable
fun NotificationsScreen(
    currentUser: AccountEntity?,
    notifications: List<NotificationEntity>,
    accountsMap: Map<String, AccountEntity>,
    onOpenDrawer: () -> Unit,
    onNotificationClick: (NotificationEntity) -> Unit,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val filtered = when (selectedTab) {
        1 -> notifications.filter {
            val v = accountsMap[it.actorHandle]?.verifiedType
            v == VerifiedType.BLUE.name || v == VerifiedType.GOLD.name
        }
        2 -> notifications.filter {
            it.type == NotificationType.MENTION.name || it.type == NotificationType.REPLY.name
        }
        else -> notifications
    }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenDrawer) {
                UserAvatar(account = currentUser, size = 32.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.nav_notifications),
                color = colors.textPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            listOf(
                stringResource(R.string.tab_all),
                stringResource(R.string.tab_verified),
                stringResource(R.string.tab_mentions)
            ).forEachIndexed { idx, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { selectedTab = idx }
                        .testTag("notif_tab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selectedTab == idx) colors.textPrimary else colors.textSecondary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                    )
                    if (selectedTab == idx) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .width(52.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(colors.accent)
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        if (filtered.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Outlined.NotificationsNone,
                title = stringResource(R.string.empty_notifications),
                subtitle = stringResource(R.string.empty_notifications_sub)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = filtered, key = { it.id }) { notif ->
                    val actor = accountsMap[notif.actorHandle]
                    val (icon, tint) = when (notif.type) {
                        NotificationType.LIKE.name -> Icons.Rounded.Favorite to colors.likePink
                        NotificationType.REPOST.name -> Icons.Rounded.Repeat to colors.repostGreen
                        NotificationType.REPLY.name -> Icons.Rounded.ChatBubble to colors.accent
                        NotificationType.FOLLOW.name -> Icons.Rounded.PersonAdd to colors.accent
                        NotificationType.MENTION.name -> Icons.Rounded.AlternateEmail to colors.accent
                        NotificationType.MONEY.name -> Icons.Rounded.AccountBalanceWallet to colors.repostGreen
                        else -> Icons.Rounded.Memory to colors.accent
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (!notif.isRead) colors.accentContainer.copy(alpha = 0.25f) else colors.background)
                            .clickable { onNotificationClick(notif) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.width(34.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                UserAvatar(
                                    account = actor,
                                    size = 32.dp,
                                    modifier = Modifier.clickable { onAuthorClick(notif.actorHandle) }
                                )
                                VerifiedBadge(actor?.verifiedType, size = 14.dp)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = formatRelativeTime(notif.timestamp),
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.textPrimary)) {
                                        append(actor?.displayName ?: notif.actorHandle)
                                    }
                                    withStyle(SpanStyle(color = colors.textSecondary)) {
                                        append(" ")
                                        append(notif.message)
                                    }
                                },
                                style = MaterialTheme.typography.bodyMedium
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
