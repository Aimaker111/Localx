package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.PostEntity
import com.example.data.local.PostSource
import com.example.ui.components.LocalXPostMedia
import com.example.ui.components.PollBlock
import com.example.ui.components.PostCard
import com.example.ui.components.RichPostText
import com.example.ui.components.SourceMicroBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.XTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PostDetailScreen(
    post: PostEntity?,
    replies: List<PostEntity>,
    currentUser: AccountEntity?,
    accountsMap: Map<String, AccountEntity>,
    showSourceBadges: Boolean,
    isSummoningReply: Boolean,
    isModelReady: Boolean,
    onBack: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onToggleFollow: (AccountEntity) -> Unit,
    onTipPost: (PostEntity, Long) -> Unit,
    onOpenXMoney: () -> Unit,
    onLikeClick: (PostEntity) -> Unit,
    onRepostClick: (PostEntity) -> Unit,
    onBookmarkClick: (PostEntity) -> Unit,
    onVotePoll: (PostEntity, Int) -> Unit,
    onDeletePost: (String) -> Unit,
    onSendReply: (String) -> Unit,
    onSummonAiReply: () -> Unit,
    onOpenReplyCompose: (PostEntity) -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = XTheme.colors
    val context = LocalContext.current
    var inlineReply by remember { mutableStateOf("") }
    var sortNewest by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showLightbox by remember { mutableStateOf(false) }

    val sortedReplies = remember(replies, sortNewest) {
        if (sortNewest) replies.sortedByDescending { it.timestamp }
        else replies.sortedByDescending { it.likeCount }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Authentic X Post header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("post_detail_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Post",
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (post != null) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Post options",
                            tint = colors.textPrimary
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = colors.surfaceVariant
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (post.isBookmarked) "Remove bookmark" else "Bookmark post", color = colors.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onBookmarkClick(post)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Share post", color = colors.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "@${post.authorHandle}: ${post.content}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share post"))
                            }
                        )
                        if (post.authorHandle == currentUser?.handle) {
                            DropdownMenuItem(
                                text = { Text("Delete post", color = Color(0xFFF4212E)) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.DeleteOutline, null, tint = Color(0xFFF4212E))
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeletePost(post.id)
                                    onBack()
                                }
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.65.dp, color = colors.divider)

        if (post == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Post not found", color = colors.textSecondary)
            }
            return@Column
        }

        val author = accountsMap[post.authorHandle]
        val isOwnPost = author?.handle == currentUser?.handle
        val formattedDate = remember(post.timestamp) {
            SimpleDateFormat("h:mm a · MMM d, yyyy", Locale.getDefault()).format(Date(post.timestamp))
        }
        val likeScale by animateFloatAsState(
            targetValue = if (post.isLiked) 1.24f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "detailLikeScale"
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            item(key = "main_post") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Author header with Follow / Following pill on right (matches X)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onAuthorClick(post.authorHandle) }
                        ) {
                            UserAvatar(account = author, size = 44.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = author?.displayName ?: post.authorHandle,
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    VerifiedBadge(author?.verifiedType, size = 16.dp)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "@${post.authorHandle}",
                                        color = colors.textSecondary,
                                        fontSize = 14.sp
                                    )
                                    if (showSourceBadges && post.source != PostSource.USER.name) {
                                        SourceMicroBadge(source = post.source)
                                    }
                                }
                            }
                        }

                        if (author != null && !isOwnPost && !author.isUserAccount) {
                            if (author.isFollowedByUser) {
                                OutlinedButton(
                                    onClick = { onToggleFollow(author) },
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, colors.divider),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("post_detail_follow_btn")
                                ) {
                                    Text(
                                        "Following",
                                        color = colors.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onToggleFollow(author) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.textPrimary,
                                        contentColor = colors.background
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("post_detail_follow_btn")
                                ) {
                                    Text("Follow", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    // Crisp large X post body
                    RichPostText(
                        text = post.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 17.5.sp,
                            lineHeight = 24.5.sp
                        ),
                        onTagClick = onTagClick,
                        onMentionClick = onAuthorClick
                    )

                    if (post.pollOption1 != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        PollBlock(post = post, onVote = { onVotePoll(post, it) })
                    }

                    if (post.mediaDrawable != null || post.mediaUri != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LocalXPostMedia(
                            mediaDrawable = post.mediaDrawable,
                            mediaUri = post.mediaUri,
                            modifier = Modifier
                                .clickable { showLightbox = true }
                                .testTag("post_detail_media")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    // X timestamp + Views line
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = colors.textSecondary)) {
                                append("$formattedDate · ")
                            }
                            withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) {
                                append(formatCompactCount(post.viewCount).ifEmpty { "1" })
                            }
                            withStyle(SpanStyle(color = colors.textSecondary)) {
                                append(" Views")
                            }
                        },
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 0.65.dp, color = colors.divider)

                    // X horizontal engagement counters row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatPair(post.repostCount, "Reposts")
                        StatPair(post.replyCount, "Replies")
                        StatPair(post.likeCount, "Likes")
                        StatPair(if (post.isBookmarked) 1 else 0, "Bookmark")
                    }
                    HorizontalDivider(thickness = 0.65.dp, color = colors.divider)

                    // Authentic X 5-icon action bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onOpenReplyCompose(post) },
                            modifier = Modifier.testTag("detail_reply_btn")
                        ) {
                            Icon(
                                Icons.Outlined.ChatBubbleOutline,
                                stringResource(R.string.cd_reply),
                                tint = colors.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { onRepostClick(post) },
                            modifier = Modifier.testTag("detail_repost_btn")
                        ) {
                            Icon(
                                if (post.isReposted) Icons.Rounded.Repeat else Icons.Outlined.Repeat,
                                stringResource(R.string.cd_repost),
                                tint = if (post.isReposted) colors.repostGreen else colors.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { onLikeClick(post) },
                            modifier = Modifier.testTag("detail_like_btn")
                        ) {
                            Icon(
                                if (post.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                stringResource(R.string.cd_like),
                                tint = if (post.isLiked) colors.likePink else colors.textSecondary,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(likeScale)
                            )
                        }
                        IconButton(
                            onClick = { onBookmarkClick(post) },
                            modifier = Modifier.testTag("detail_bookmark_btn")
                        ) {
                            Icon(
                                if (post.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                stringResource(R.string.cd_bookmark),
                                tint = if (post.isBookmarked) colors.accent else colors.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "@${post.authorHandle}: ${post.content}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share post"))
                            },
                            modifier = Modifier.testTag("detail_share_btn")
                        ) {
                            Icon(
                                Icons.Outlined.Share,
                                stringResource(R.string.cd_share),
                                tint = colors.textSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.65.dp, color = colors.divider)

                    // Compact Tip + Sort + Summon AI Reply row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sort dropdown pill (matches X's "Relevant v")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { sortNewest = !sortNewest }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("reply_sort_toggle")
                        ) {
                            Text(
                                text = if (sortNewest) "Newest" else "Relevant",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Sort replies",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isOwnPost) {
                                Surface(
                                    color = colors.repostGreen.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onTipPost(post, 100L) }
                                        .testTag("detail_tip_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Payments,
                                            contentDescription = "Tip creator simulated credits",
                                            tint = colors.repostGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Tip \$1",
                                            color = colors.repostGreen,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    color = colors.elevated,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onOpenXMoney)
                                ) {
                                    Text(
                                        text = "X Money",
                                        color = colors.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Surface(
                                color = colors.accentContainer,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(enabled = !isSummoningReply, onClick = onSummonAiReply)
                                    .testTag("summon_ai_reply_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (isSummoningReply) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(13.dp),
                                            strokeWidth = 2.dp,
                                            color = colors.accent
                                        )
                                    } else {
                                        Icon(
                                            Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isSummoningReply) "Replying…"
                                        else if (isModelReady) "AI Reply"
                                        else "Add Reply",
                                        color = colors.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
            }

            itemsIndexed(items = sortedReplies, key = { _, item -> item.id }) { idx, reply ->
                PostCard(
                    post = reply,
                    author = accountsMap[reply.authorHandle],
                    showSourceBadge = showSourceBadges,
                    onPostClick = {},
                    onAuthorClick = { onAuthorClick(reply.authorHandle) },
                    onReplyClick = { onOpenReplyCompose(post) },
                    onRepostClick = { onRepostClick(reply) },
                    onLikeClick = { onLikeClick(reply) },
                    onBookmarkClick = { onBookmarkClick(reply) },
                    onVotePoll = { opt -> onVotePoll(reply, opt) },
                    onDeleteClick = { onDeletePost(reply.id) },
                    onTagClick = onTagClick,
                    onMentionClick = onAuthorClick,
                    showThreadLineAbove = idx > 0,
                    showThreadLineBelow = idx < sortedReplies.lastIndex
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        // Sticky bottom "Post your reply" bar
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UserAvatar(account = currentUser, size = 34.dp)
            OutlinedTextField(
                value = inlineReply,
                onValueChange = { inlineReply = it.take(280) },
                placeholder = {
                    Text(
                        stringResource(R.string.compose_reply_placeholder),
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedContainerColor = colors.surfaceVariant,
                    unfocusedContainerColor = colors.surfaceVariant
                ),
                shape = RoundedCornerShape(24.dp),
                maxLines = 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("thread_reply_input")
            )
            Button(
                onClick = {
                    if (inlineReply.isNotBlank()) {
                        onSendReply(inlineReply)
                        inlineReply = ""
                    }
                },
                enabled = inlineReply.isNotBlank(),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = Color.White,
                    disabledContainerColor = colors.accent.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("thread_reply_send_btn")
            ) {
                Text(stringResource(R.string.compose_reply), fontWeight = FontWeight.Bold)
            }
        }
    }

    // Full-screen media lightbox
    if (showLightbox && post != null && (post.mediaDrawable != null || post.mediaUri != null)) {
        val drawableRes = resolveDrawableRes(post.mediaDrawable)
        val previewPainter = if (LocalInspectionMode.current && drawableRes != null) {
            painterResource(drawableRes)
        } else null
        Dialog(
            onDismissRequest = { showLightbox = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .clickable { showLightbox = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = post.mediaUri?.let { Uri.parse(it) } ?: drawableRes,
                    contentDescription = stringResource(R.string.cd_media_image),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
                IconButton(
                    onClick = { showLightbox = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(18.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close image", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun StatPair(count: Int, label: String) {
    val colors = XTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = formatCompactCount(count).ifEmpty { "0" },
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 14.sp
        )
    }
}
