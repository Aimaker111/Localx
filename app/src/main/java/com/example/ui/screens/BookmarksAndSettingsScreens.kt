package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.AppPreferences
import com.example.data.local.PostEntity
import com.example.data.local.ThemeMode
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PostCard
import com.example.ui.theme.DimBackground
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightsOutBackground
import com.example.ui.theme.XTheme

@Composable
fun BookmarksScreen(
    posts: List<PostEntity>,
    accountsMap: Map<String, AccountEntity>,
    showSourceBadges: Boolean,
    onBack: () -> Unit,
    onPostClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReplyClick: (PostEntity) -> Unit,
    onRepostClick: (PostEntity) -> Unit,
    onLikeClick: (PostEntity) -> Unit,
    onBookmarkClick: (PostEntity) -> Unit,
    onVotePoll: (PostEntity, Int) -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = XTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("bookmarks_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), tint = colors.textPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.bookmarks_title),
                color = colors.textPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        if (posts.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Outlined.BookmarkBorder,
                title = stringResource(R.string.empty_bookmarks),
                subtitle = stringResource(R.string.empty_bookmarks_sub)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = posts, key = { it.id }) { post ->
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
                        onTagClick = onTagClick,
                        onMentionClick = onAuthorClick
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleAutoGenerate: (Boolean) -> Unit,
    onTogglePreferTemplatesSlow: (Boolean) -> Unit,
    onToggleSourceBadges: (Boolean) -> Unit,
    onSelectContextLength: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = XTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), tint = colors.textPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.settings_title),
                color = colors.textPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Display theme",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionCard(
                        label = stringResource(R.string.theme_light),
                        swatch = LightBackground,
                        selected = prefs.themeMode == ThemeMode.LIGHT,
                        onClick = { onSelectTheme(ThemeMode.LIGHT) },
                        testTag = "theme_light_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionCard(
                        label = stringResource(R.string.theme_dim),
                        swatch = DimBackground,
                        selected = prefs.themeMode == ThemeMode.DIM,
                        onClick = { onSelectTheme(ThemeMode.DIM) },
                        testTag = "theme_dim_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionCard(
                        label = stringResource(R.string.theme_lights_out),
                        swatch = LightsOutBackground,
                        selected = prefs.themeMode == ThemeMode.LIGHTS_OUT,
                        onClick = { onSelectTheme(ThemeMode.LIGHTS_OUT) },
                        testTag = "theme_lights_out_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Offline AI behavior",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow(
                    title = "Auto-react to your posts",
                    subtitle = "AI accounts automatically like and reply whenever you publish a new post.",
                    checked = prefs.autoGeneratePosts,
                    onCheckedChange = onToggleAutoGenerate,
                    testTag = "toggle_auto_generate"
                )
                SettingToggleRow(
                    title = "Warm-up template fallback",
                    subtitle = "Fill posts & replies instantly with pre-written templates while SmolLM2 loads or runs slow.",
                    checked = prefs.preferTemplatesWhenSlow,
                    onCheckedChange = onTogglePreferTemplatesSlow,
                    testTag = "toggle_template_fallback"
                )
                SettingToggleRow(
                    title = "Show source badges",
                    subtitle = "Label AI posts and replies with SmolLM2 or Template tags.",
                    checked = prefs.showSourceBadges,
                    onCheckedChange = onToggleSourceBadges,
                    testTag = "toggle_source_badges"
                )
            }

            item {
                HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Context window (RAM tuning)",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Smaller context keeps 3–4 GB RAM phones smooth. Takes effect next time SmolLM2 is loaded.",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(512, 1024, 2048).forEach { ctx ->
                        val selected = prefs.contextLength == ctx
                        Surface(
                            color = if (selected) colors.accent else colors.surfaceVariant,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, if (selected) colors.accent else colors.divider),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectContextLength(ctx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$ctx tok",
                                    color = if (selected) Color.White else colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    label: String,
    swatch: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    Surface(
        color = colors.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.accent else colors.divider),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(swatch)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = XTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accent
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
