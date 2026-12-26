package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.PostEntity
import com.example.data.local.PostSource
import com.example.data.local.VerifiedType
import com.example.ui.theme.XTheme
import kotlin.math.roundToInt

fun resolveDrawableRes(name: String?): Int? = when (name) {
    // Post & banner WebPs
    "img_banner_localx" -> R.drawable.img_banner_localx
    "img_post_device" -> R.drawable.img_post_device
    "img_post_space" -> R.drawable.img_post_space
    "img_post_desk" -> R.drawable.img_post_desk
    "img_post_city" -> R.drawable.img_post_city
    "img_post_coffee" -> R.drawable.img_post_coffee
    "img_post_neon" -> R.drawable.img_post_neon
    "img_post_nature" -> R.drawable.img_post_nature
    "img_post_setup" -> R.drawable.img_post_setup
    // Compressed open-source avatars (alohe/avatars)
    "av_vibrent_1" -> R.drawable.av_vibrent_1
    "av_vibrent_2" -> R.drawable.av_vibrent_2
    "av_vibrent_3" -> R.drawable.av_vibrent_3
    "av_vibrent_4" -> R.drawable.av_vibrent_4
    "av_vibrent_5" -> R.drawable.av_vibrent_5
    "av_vibrent_6" -> R.drawable.av_vibrent_6
    "av_vibrent_7" -> R.drawable.av_vibrent_7
    "av_vibrent_8" -> R.drawable.av_vibrent_8
    "av_vibrent_9" -> R.drawable.av_vibrent_9
    "av_vibrent_10" -> R.drawable.av_vibrent_10
    "av_memo_1" -> R.drawable.av_memo_1
    "av_memo_2" -> R.drawable.av_memo_2
    "av_memo_3" -> R.drawable.av_memo_3
    "av_memo_4" -> R.drawable.av_memo_4
    else -> null
}

fun formatUsd(cents: Long, includePlus: Boolean = false): String {
    val abs = kotlin.math.abs(cents)
    val dollars = abs / 100L
    val rem = (abs % 100L).toString().padStart(2, '0')
    val sign = when {
        cents < 0L -> "-"
        includePlus && cents > 0L -> "+"
        else -> ""
    }
    return "$sign$$dollars.$rem"
}

fun formatRelativeTime(timestampMs: Long): String {
    val diffSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(1L)
    return when {
        diffSec < 60L -> "${diffSec}s"
        diffSec < 3600L -> "${diffSec / 60L}m"
        diffSec < 86_400L -> "${diffSec / 3600L}h"
        diffSec < 604_800L -> "${diffSec / 86_400L}d"
        else -> "${diffSec / 604_800L}w"
    }
}

fun formatCompactCount(count: Int): String = when {
    count <= 0 -> ""
    count < 1000 -> count.toString()
    count < 10_000 -> "${"%.1f".format(count / 1000f).removeSuffix(".0")}K"
    count < 1_000_000 -> "${count / 1000}K"
    else -> "${"%.1f".format(count / 1_000_000f).removeSuffix(".0")}M"
}

@Composable
fun XBrandLogo(
    modifier: Modifier = Modifier,
    color: Color = XTheme.colors.textPrimary,
    accentColor: Color = XTheme.colors.accent
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.145f
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.14f)
            lineTo(w * 0.82f, h * 0.86f)
        }
        drawPath(path, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round))
        drawLine(
            color = color,
            start = Offset(w * 0.80f, h * 0.14f),
            end = Offset(w * 0.20f, h * 0.86f),
            strokeWidth = stroke * 0.72f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = accentColor,
            radius = w * 0.085f,
            center = Offset(w * 0.74f, h * 0.24f)
        )
    }
}

@Composable
fun UserAvatar(
    account: AccountEntity?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
    showBorder: Boolean = false
) {
    val colors = XTheme.colors
    val uriStr = account?.avatarUri
    val drawableRes = resolveDrawableRes(account?.avatarDrawable)
    val baseModifier = modifier
        .size(size)
        .clip(CircleShape)
        .then(
            if (showBorder) Modifier.border(3.dp, colors.background, CircleShape) else Modifier
        )

    when {
        !uriStr.isNullOrBlank() -> {
            AsyncImage(
                model = Uri.parse(uriStr),
                contentDescription = stringResource(R.string.cd_avatar),
                contentScale = ContentScale.Crop,
                modifier = baseModifier.background(colors.elevated)
            )
        }
        drawableRes != null -> {
            val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
            AsyncImage(
                model = drawableRes,
                contentDescription = stringResource(R.string.cd_avatar),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = baseModifier.background(colors.elevated)
            )
        }
        else -> {
            val primary = Color(account?.avatarColorHex ?: 0xFF1D9BF0)
            val secondary = Color(account?.avatarAccentHex ?: 0xFF0A4E7A)
            val initials = account?.avatarInitials ?: "LX"
            Box(
                modifier = baseModifier.background(
                    Brush.linearGradient(colors = listOf(primary, secondary))
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.36f).sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun VerifiedBadge(
    verifiedTypeName: String?,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp
) {
    val type = VerifiedType.entries.firstOrNull { it.name == verifiedTypeName } ?: VerifiedType.NONE
    if (type == VerifiedType.NONE) return
    val tint = if (type == VerifiedType.GOLD) XTheme.colors.verifiedGold else XTheme.colors.accent
    Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = stringResource(R.string.cd_verified_badge),
        tint = tint,
        modifier = modifier.size(size)
    )
}

@Composable
fun SourceMicroBadge(
    source: String,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    val (label, tint, bg) = when (source) {
        PostSource.OFFICIAL.name -> Triple("Official", colors.verifiedGold, colors.verifiedGold.copy(alpha = 0.16f))
        PostSource.SMOLLM2.name -> Triple("SmolLM2", colors.accent, colors.accentContainer)
        PostSource.TEMPLATE.name -> Triple("Template", colors.textSecondary, colors.elevated)
        else -> return
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        when (source) {
            PostSource.OFFICIAL.name -> Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(10.dp)
            )
            PostSource.SMOLLM2.name -> Icon(
                imageVector = Icons.Outlined.Memory,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(10.dp)
            )
        }
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Suppress("DEPRECATION")
@Composable
fun RichPostText(
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    onTagClick: (String) -> Unit = {},
    onMentionClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    val annotated = remember(text, colors.accent, colors.textPrimary) {
        val pattern = Regex("([#@][A-Za-z0-9_\\-]+)")
        buildAnnotatedString {
            append(text)
            for (match in pattern.findAll(text)) {
                val value = match.value
                val tag = if (value.startsWith("#")) "HASHTAG" else "MENTION"
                addStyle(
                    style = SpanStyle(color = colors.accent, fontWeight = FontWeight.Normal),
                    start = match.range.first,
                    end = match.range.last + 1
                )
                addStringAnnotation(
                    tag = tag,
                    annotation = value,
                    start = match.range.first,
                    end = match.range.last + 1
                )
            }
        }
    }

    ClickableText(
        text = annotated,
        style = style.copy(color = colors.textPrimary),
        modifier = modifier,
        onClick = { offset ->
            annotated.getStringAnnotations(offset, offset).firstOrNull()?.let { ann ->
                when (ann.tag) {
                    "HASHTAG" -> onTagClick(ann.item)
                    "MENTION" -> onMentionClick(ann.item.removePrefix("@"))
                }
            }
        }
    )
}

@Composable
fun LocalXPostMedia(
    mediaDrawable: String?,
    mediaUri: String?,
    modifier: Modifier = Modifier
) {
    val drawableRes = resolveDrawableRes(mediaDrawable)
    if (drawableRes == null && mediaUri.isNullOrBlank()) return

    val colors = XTheme.colors
    val previewPainter = if (LocalInspectionMode.current && drawableRes != null) {
        painterResource(drawableRes)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(14.dp))
            .border(0.75.dp, colors.divider, RoundedCornerShape(14.dp))
            .background(colors.surfaceVariant)
    ) {
        AsyncImage(
            model = mediaUri?.let { Uri.parse(it) } ?: drawableRes,
            contentDescription = stringResource(R.string.cd_media_image),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun PollBlock(
    post: PostEntity,
    onVote: (Int) -> Unit
) {
    val options = listOfNotNull(post.pollOption1, post.pollOption2, post.pollOption3)
    if (options.isEmpty()) return
    val votes = listOf(post.pollVotes1, post.pollVotes2, post.pollVotes3).take(options.size)
    val totalVotes = votes.sum().coerceAtLeast(0)
    val hasVoted = post.selectedPollOption != -1
    val colors = XTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val v = votes[idx]
            val ratio = if (totalVotes > 0) v.toFloat() / totalVotes.toFloat() else 0f
            val pct = (ratio * 100f).roundToInt()
            val isWinner = hasVoted && v == votes.maxOrNull() && v > 0
            val isSelected = post.selectedPollOption == idx

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) colors.accent else colors.divider,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = !hasVoted) { onVote(idx) }
            ) {
                if (hasVoted) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio.coerceAtLeast(0.03f))
                            .background(
                                if (isWinner || isSelected) colors.accent.copy(alpha = 0.25f)
                                else colors.elevated
                            )
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = if (isWinner || isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (hasVoted) {
                        Text(
                            text = "$pct%",
                            color = if (isWinner || isSelected) colors.textPrimary else colors.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
        Text(
            text = "${formatCompactCount(totalVotes).ifEmpty { "0" }} votes · ${if (hasVoted) "Final result" else "Tap to vote"}",
            color = colors.textSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
fun PostCard(
    post: PostEntity,
    author: AccountEntity?,
    showSourceBadge: Boolean,
    onPostClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onReplyClick: () -> Unit,
    onRepostClick: () -> Unit,
    onLikeClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onVotePoll: (Int) -> Unit,
    onDeleteClick: (() -> Unit)? = null,
    onTagClick: (String) -> Unit = {},
    onMentionClick: (String) -> Unit = {},
    showThreadLineBelow: Boolean = false,
    showThreadLineAbove: Boolean = false,
    showDivider: Boolean = true,
    quotedPost: PostEntity? = null,
    quotedAuthor: AccountEntity? = null
) {
    val colors = XTheme.colors
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    val likeScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "likeScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .clickable(onClick = onPostClick)
            .testTag("post_card_${post.id}")
    ) {
        if (post.isPinned) {
            Row(
                modifier = Modifier.padding(start = 42.dp, top = 8.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PushPin,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Pinned",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Left avatar + thread connector column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(44.dp)
            ) {
                if (showThreadLineAbove) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(10.dp)
                            .background(colors.divider)
                    )
                }
                UserAvatar(
                    account = author,
                    size = 40.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onAuthorClick)
                )
                if (showThreadLineBelow) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .weight(1f)
                            .padding(top = 4.dp)
                            .background(colors.divider)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right post content column
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onAuthorClick)
                    ) {
                        Text(
                            text = author?.displayName ?: post.authorHandle,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        VerifiedBadge(author?.verifiedType)
                        Text(
                            text = "@${post.authorHandle} · ${formatRelativeTime(post.timestamp)}",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("post_more_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = colors.surfaceVariant
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (post.isBookmarked) "Remove bookmark" else "Bookmark post",
                                        color = colors.textPrimary
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onBookmarkClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share text", color = colors.textPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "@${post.authorHandle}: ${post.content}")
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share post"))
                                }
                            )
                            if (onDeleteClick != null && author?.isUserAccount == true) {
                                DropdownMenuItem(
                                    text = { Text("Delete post", color = Color(0xFFF4212E)) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = null,
                                            tint = Color(0xFFF4212E)
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteClick()
                                    }
                                )
                            }
                        }
                    }
                }

                if (showSourceBadge && post.source != PostSource.USER.name) {
                    SourceMicroBadge(
                        source = post.source,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                RichPostText(
                    text = post.content,
                    style = MaterialTheme.typography.bodyLarge,
                    onTagClick = onTagClick,
                    onMentionClick = onMentionClick
                )

                if (post.pollOption1 != null) {
                    PollBlock(post = post, onVote = onVotePoll)
                }

                if (post.mediaDrawable != null || post.mediaUri != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LocalXPostMedia(
                        mediaDrawable = post.mediaDrawable,
                        mediaUri = post.mediaUri
                    )
                }

                if (quotedPost != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.75.dp, colors.divider, RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                UserAvatar(account = quotedAuthor, size = 18.dp)
                                Text(
                                    text = quotedAuthor?.displayName ?: quotedPost.authorHandle,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                VerifiedBadge(quotedAuthor?.verifiedType, size = 13.dp)
                                Text(
                                    text = "@${quotedPost.authorHandle}",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = quotedPost.content,
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Authentic X 5-column action bar (each button maintains >= 48dp touch target)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionCounterButton(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        count = post.replyCount,
                        contentDescription = stringResource(R.string.cd_reply),
                        tint = colors.textSecondary,
                        onClick = onReplyClick,
                        testTag = "reply_btn_${post.id}"
                    )
                    ActionCounterButton(
                        icon = if (post.isReposted) Icons.Rounded.Repeat else Icons.Outlined.Repeat,
                        count = post.repostCount,
                        contentDescription = stringResource(R.string.cd_repost),
                        tint = if (post.isReposted) colors.repostGreen else colors.textSecondary,
                        onClick = onRepostClick,
                        testTag = "repost_btn_${post.id}"
                    )
                    ActionCounterButton(
                        icon = if (post.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        count = post.likeCount,
                        contentDescription = stringResource(R.string.cd_like),
                        tint = if (post.isLiked) colors.likePink else colors.textSecondary,
                        iconScale = likeScale,
                        onClick = onLikeClick,
                        testTag = "like_btn_${post.id}"
                    )
                    ActionCounterButton(
                        icon = Icons.Outlined.BarChart,
                        count = post.viewCount,
                        contentDescription = stringResource(R.string.cd_views),
                        tint = colors.textSecondary,
                        onClick = onPostClick,
                        testTag = "views_btn_${post.id}"
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBookmarkClick,
                            modifier = Modifier.testTag("bookmark_btn_${post.id}")
                        ) {
                            Icon(
                                imageVector = if (post.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark),
                                tint = if (post.isBookmarked) colors.accent else colors.textSecondary,
                                modifier = Modifier.size(18.dp)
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
                            modifier = Modifier.testTag("share_btn_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.cd_share),
                                tint = colors.textSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
        }
    }
}

@Composable
private fun ActionCounterButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    iconScale: Float = 1f
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(18.dp)
                .scale(iconScale)
        )
        val formatted = formatCompactCount(count)
        if (formatted.isNotEmpty()) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatted,
                color = tint,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.elevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = title,
            color = colors.textPrimary,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = subtitle,
            color = colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
