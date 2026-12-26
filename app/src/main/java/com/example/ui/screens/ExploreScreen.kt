package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.PostEntity
import com.example.data.local.TrendEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.XTheme

@Composable
fun ExploreScreen(
    currentUser: AccountEntity?,
    searchQuery: String,
    searchResults: List<PostEntity>,
    trends: List<TrendEntity>,
    accounts: List<AccountEntity>,
    accountsMap: Map<String, AccountEntity>,
    showSourceBadges: Boolean,
    onOpenDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPostClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReplyClick: (PostEntity) -> Unit,
    onRepostClick: (PostEntity) -> Unit,
    onLikeClick: (PostEntity) -> Unit,
    onBookmarkClick: (PostEntity) -> Unit,
    onVotePoll: (PostEntity, Int) -> Unit,
    onToggleFollow: (AccountEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    val aiAccounts = accounts.filter { !it.isUserAccount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Top pill search bar matching X Explore
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("explore_drawer_btn")
            ) {
                UserAvatar(account = currentUser, size = 32.dp)
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        stringResource(R.string.search_placeholder),
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = colors.surfaceVariant,
                    unfocusedContainerColor = colors.elevated,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("explore_search_input")
            )
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        if (searchQuery.isNotBlank()) {
            if (searchResults.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Outlined.Search,
                    title = stringResource(R.string.empty_search),
                    subtitle = stringResource(R.string.empty_search_sub)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = searchResults, key = { it.id }) { post ->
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
                            onVotePoll = { onVotePoll(post, it) },
                            onTagClick = onSearchQueryChange,
                            onMentionClick = onAuthorClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(84.dp)) }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Text(
                        text = "Trends for you",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }

                items(items = trends, key = { it.id }) { trend ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSearchQueryChange(trend.topic.removePrefix("#").substringBefore(" ")) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("trend_item_${trend.id}")
                    ) {
                        Text(
                            text = "${trend.rank} · ${trend.category}",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = trend.topic,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = trend.postCountText,
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                item {
                    HorizontalDivider(thickness = 0.75.dp, color = colors.divider)
                    Text(
                        text = "Who to follow (AI Personas)",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }

                items(items = aiAccounts, key = { it.handle }) { account ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAuthorClick(account.handle) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(account = account, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = account.displayName,
                                    color = colors.textPrimary,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                VerifiedBadge(account.verifiedType)
                            }
                            Text(
                                text = "@${account.handle} · ${account.specialtyTag}",
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            Text(
                                text = account.bio,
                                color = colors.textPrimary.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (account.isFollowedByUser) {
                            OutlinedButton(
                                onClick = { onToggleFollow(account) },
                                shape = RoundedCornerShape(999.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, colors.divider),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("follow_btn_${account.handle}")
                            ) {
                                Text("Following", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { onToggleFollow(account) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.textPrimary,
                                    contentColor = colors.background
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("follow_btn_${account.handle}")
                            ) {
                                Text("Follow", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(84.dp)) }
            }
        }
    }
}
