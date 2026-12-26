package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.PostEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.XTheme

@Composable
fun ProfileScreen(
    account: AccountEntity?,
    userPosts: List<PostEntity>,
    userReplies: List<PostEntity>,
    userMedia: List<PostEntity>,
    userLikes: List<PostEntity>,
    accountsMap: Map<String, AccountEntity>,
    showSourceBadges: Boolean,
    onBack: () -> Unit,
    onToggleFollow: (AccountEntity) -> Unit,
    onMessageClick: (String) -> Unit,
    onSaveProfile: (displayName: String, bio: String, location: String, avatarUri: String?, bannerUri: String?) -> Unit,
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
    BackHandler(onBack = onBack)
    val colors = XTheme.colors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }

    val displayed = when (selectedTab) {
        1 -> userReplies
        2 -> userMedia
        3 -> userLikes
        else -> userPosts
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item(key = "profile_header") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Banner
                    val bannerRes = resolveDrawableRes(account?.bannerDrawable)
                    val bannerUri = account?.bannerUri
                    if (bannerUri != null || bannerRes != null) {
                        val preview = if (LocalInspectionMode.current && bannerRes != null) {
                            painterResource(bannerRes)
                        } else null
                        AsyncImage(
                            model = bannerUri?.let { Uri.parse(it) } ?: bannerRes,
                            contentDescription = "Profile banner",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(account?.avatarColorHex ?: 0xFF1D9BF0),
                                            Color(account?.avatarAccentHex ?: 0xFF0A2A40)
                                        )
                                    )
                                )
                        )
                    }

                    // Floating back button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                            .testTag("profile_back_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                }

                // Overlapping avatar + action pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    UserAvatar(
                        account = account,
                        size = 78.dp,
                        showBorder = true,
                        modifier = Modifier.offset(y = (-28).dp)
                    )
                    if (account != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 10.dp)
                        ) {
                            if (account.isUserAccount) {
                                OutlinedButton(
                                    onClick = { showEditDialog = true },
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, colors.divider),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("edit_profile_btn")
                                ) {
                                    Text("Edit profile", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onMessageClick(account.handle) },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, colors.divider),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_message_btn")
                                ) {
                                    Icon(
                                        Icons.Outlined.MailOutline,
                                        contentDescription = "Send message",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (account.isFollowedByUser) {
                                    OutlinedButton(
                                        onClick = { onToggleFollow(account) },
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, colors.divider),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Following", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = { onToggleFollow(account) },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.textPrimary,
                                            contentColor = colors.background
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Follow", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Name, handle, bio, metadata, stats
                if (account != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-14).dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = account.displayName,
                                color = colors.textPrimary,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            VerifiedBadge(account.verifiedType, size = 18.dp)
                        }
                        Text(
                            text = "@${account.handle}",
                            color = colors.textSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = account.bio,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.LocationOn, null, tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                                Text(account.location, color = colors.textSecondary, fontSize = 13.sp)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, null, tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                                Text(account.joinedText, color = colors.textSecondary, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = formatCompactCount(account.followingCount).ifEmpty { "0" },
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text("Following", color = colors.textSecondary, fontSize = 14.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = formatCompactCount(account.followersCount).ifEmpty { "0" },
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text("Followers", color = colors.textSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                }

                // Profile tabs
                val tabs = if (account?.isUserAccount == true) {
                    listOf("Posts", "Replies", "Media", "Likes")
                } else {
                    listOf("Posts", "Replies", "Media")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable { selectedTab = idx },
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
                                        .width(44.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        .background(colors.accent)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 0.75.dp, color = colors.divider)
            }

            if (displayed.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Outlined.PhotoCamera,
                        title = "No posts here yet",
                        subtitle = "When posts appear in this tab, they'll be saved offline right on your phone."
                    )
                }
            } else {
                items(items = displayed, key = { it.id }) { post ->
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
                        onDeleteClick = { onDeletePost(post.id) },
                        onTagClick = onTagClick,
                        onMentionClick = onAuthorClick
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(48.dp)) }
        }
    }

    if (showEditDialog && account != null) {
        EditProfileDialog(
            account = account,
            onDismiss = { showEditDialog = false },
            onSave = { name, bio, loc, avatarUri, bannerUri ->
                onSaveProfile(name, bio, loc, avatarUri, bannerUri)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun EditProfileDialog(
    account: AccountEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, String?) -> Unit
) {
    val colors = XTheme.colors
    var name by remember { mutableStateOf(account.displayName) }
    var bio by remember { mutableStateOf(account.bio) }
    var location by remember { mutableStateOf(account.location) }
    var avatarUri by remember { mutableStateOf(account.avatarUri) }
    var bannerUri by remember { mutableStateOf(account.bannerUri) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) bannerUri = uri.toString()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = colors.surfaceVariant,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edit profile",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Avatar photo", fontSize = 12.sp, color = colors.accent)
                    }
                    OutlinedButton(
                        onClick = {
                            bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Banner photo", fontSize = 12.sp, color = colors.accent)
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Display name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(160) },
                    label = { Text("Bio") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it.take(40) },
                    label = { Text("Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                        Text("Cancel", color = colors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(name, bio, location, avatarUri, bannerUri) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
