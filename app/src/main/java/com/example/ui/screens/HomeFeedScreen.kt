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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.ai.DownloadState
import com.example.ai.ModelRuntimeState
import com.example.data.local.AccountEntity
import com.example.data.local.PostEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.XBrandLogo
import com.example.ui.theme.XTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    currentUser: AccountEntity?,
    forYouPosts: List<PostEntity>,
    followingPosts: List<PostEntity>,
    accountsMap: Map<String, AccountEntity>,
    allPostsMap: Map<String, PostEntity>,
    showSourceBadges: Boolean,
    isRefreshing: Boolean,
    downloadState: DownloadState,
    runtimeState: ModelRuntimeState,
    isModelReady: Boolean,
    onOpenDrawer: () -> Unit,
    onRefreshWithAi: () -> Unit,
    onOpenModelHub: () -> Unit,
    onPostClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReplyClick: (PostEntity) -> Unit,
    onRepostClick: (PostEntity) -> Unit,
    onLikeClick: (PostEntity) -> Unit,
    onBookmarkClick: (PostEntity) -> Unit,
    onVotePoll: (PostEntity, Int) -> Unit,
    onDeletePost: (String) -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val posts = if (selectedTab == 0) forYouPosts else followingPosts

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Authentic X top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("home_drawer_button")
            ) {
                UserAvatar(account = currentUser, size = 32.dp)
            }

            XBrandLogo(
                modifier = Modifier
                    .size(28.dp)
                    .clickable(onClick = onOpenModelHub)
            )

            IconButton(
                onClick = onRefreshWithAi,
                enabled = !isRefreshing,
                modifier = Modifier.testTag("home_generate_posts_button")
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colors.accent
                    )
                } else {
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_refresh_feed),
                            tint = if (isModelReady) colors.accent else colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(
                                    if (isModelReady) colors.repostGreen else Color(0xFFFFA726)
                                )
                        )
                    }
                }
            }
        }

        // For you | Following tabs with signature X short blue pill indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            FeedTabItem(
                label = stringResource(R.string.tab_for_you),
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                testTag = "tab_for_you",
                modifier = Modifier.weight(1f)
            )
            FeedTabItem(
                label = stringResource(R.string.tab_following),
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                testTag = "tab_following",
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        // Compact live engine status banner (tap to open SmolLM2 hub)
        val bannerText = when {
            downloadState is DownloadState.Downloading -> {
                val pct = (downloadState.progress * 100).toInt()
                "Downloading SmolLM2-360M ($pct%) · Using warm-up templates"
            }
            runtimeState is ModelRuntimeState.Loading -> runtimeState.label
            runtimeState is ModelRuntimeState.Generating -> "SmolLM2 writing: ${runtimeState.taskLabel}…"
            isModelReady -> "SmolLM2-360M active on-device · Pull down for new AI posts"
            else -> "Warm-up templates active · Tap to download SmolLM2 (259 MB)"
        }
        Surface(
            color = if (isModelReady) colors.accentContainer.copy(alpha = 0.5f) else colors.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenModelHub)
                .testTag("home_model_status_banner")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Memory,
                        contentDescription = null,
                        tint = if (isModelReady) colors.repostGreen else colors.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = bannerText,
                        color = if (isModelReady) colors.textPrimary else colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (isModelReady) "Ready" else "Manage",
                        color = colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (downloadState is DownloadState.Downloading) {
                    LinearProgressIndicator(
                        progress = { downloadState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = colors.accent,
                        trackColor = colors.divider
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.65.dp, color = colors.divider)

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefreshWithAi,
            modifier = Modifier.fillMaxSize()
        ) {
            if (posts.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Outlined.DynamicFeed,
                    title = "Your timeline is quiet",
                    subtitle = "Pull down or tap the sparkle button to generate fresh AI posts locally."
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_feed_list")
                ) {
                    items(items = posts, key = { it.id }) { post ->
                        val quoted = post.quotedPostId?.let { allPostsMap[it] }
                        PostCard(
                            post = post,
                            author = accountsMap[post.authorHandle],
                            showSourceBadge = showSourceBadges,
                            onPostClick = { onPostClick(post.id) },
                            onAuthorClick = { onAuthorClick(post.authorHandle) },
                            onReplyClick = { onReplyClick(post) },
                            onRepostClick = { onRepostClick(post) },
                            onLikeClick = { onLikeClick(post) },
                            onBookmarkClick = { onBookmarkClick(post) },
                            onVotePoll = { idx -> onVotePoll(post, idx) },
                            onDeleteClick = { onDeletePost(post.id) },
                            onTagClick = onTagClick,
                            onMentionClick = onAuthorClick,
                            quotedPost = quoted,
                            quotedAuthor = quoted?.let { accountsMap[it.authorHandle] }
                        )
                    }

                    item(key = "load_more_footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = colors.accentContainer,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(enabled = !isRefreshing, onClick = onRefreshWithAi)
                                    .testTag("load_more_ai_posts_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = colors.accent
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isRefreshing) "Generating posts…"
                                        else if (isModelReady) "Generate more with SmolLM2"
                                        else "Load more warm-up posts",
                                        color = colors.accent,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(84.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) colors.textPrimary else colors.textSecondary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(56.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(colors.accent)
            )
        }
    }
}
