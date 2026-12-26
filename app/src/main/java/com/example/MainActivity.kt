package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemeMode
import com.example.ui.AppOverlayScreen
import com.example.ui.LocalXViewModel
import com.example.ui.MainTab
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.XBrandLogo
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatUsd
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ComposePostDialog
import com.example.ui.screens.CreateAccountDialog
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.MessagesInboxScreen
import com.example.ui.screens.ModelHubScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.XMoneyScreen
import com.example.ui.theme.LocalXTheme
import com.example.ui.theme.XTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: LocalXViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()

            LocalXTheme(themeMode = prefs.themeMode) {
                val view = LocalView.current
                val isDark = XTheme.colors.isDark
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as? Activity)?.window ?: return@SideEffect
                        val controller = WindowCompat.getInsetsController(window, view)
                        controller.isAppearanceLightStatusBars = !isDark
                        controller.isAppearanceLightNavigationBars = !isDark
                    }
                }
                LocalXApp(vm = vm)
            }
        }
    }
}

@Composable
private fun LocalXApp(vm: LocalXViewModel) {
    val colors = XTheme.colors
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val activeUserHandle by vm.activeUserHandle.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val overlay by vm.currentOverlay.collectAsStateWithLifecycle()
    val composeState by vm.composeState.collectAsStateWithLifecycle()
    val showCreateAccount by vm.showCreateAccountDialog.collectAsStateWithLifecycle()

    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val userAccounts by vm.userAccounts.collectAsStateWithLifecycle()
    val accountsMap by vm.accountsMap.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val walletTxs by vm.walletTransactions.collectAsStateWithLifecycle()
    val objectives by vm.creatorObjectives.collectAsStateWithLifecycle()
    val feedPosts by vm.feedPosts.collectAsStateWithLifecycle()
    val followingPosts by vm.followingPosts.collectAsStateWithLifecycle()
    val allPostsMap by vm.allPostsMap.collectAsStateWithLifecycle()
    val bookmarkedPosts by vm.bookmarkedPosts.collectAsStateWithLifecycle()
    val likedPosts by vm.likedPosts.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val unreadNotifs by vm.unreadNotifications.collectAsStateWithLifecycle()
    val allMessages by vm.allMessages.collectAsStateWithLifecycle()
    val unreadMsgs by vm.unreadMessages.collectAsStateWithLifecycle()
    val trends by vm.trends.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()

    val isRefreshing by vm.isRefreshingFeed.collectAsStateWithLifecycle()
    val isSummoningReply by vm.isSummoningReply.collectAsStateWithLifecycle()
    val streamingDm by vm.streamingDmText.collectAsStateWithLifecycle()
    val isSendingDm by vm.isSendingDm.collectAsStateWithLifecycle()

    val downloadState by vm.downloadState.collectAsStateWithLifecycle()
    val runtimeState by vm.runtimeState.collectAsStateWithLifecycle()
    val isModelReady by vm.isModelReady.collectAsStateWithLifecycle()
    val lastTokSec by vm.lastTokensPerSec.collectAsStateWithLifecycle()
    val memorySnapshot by vm.memorySnapshot.collectAsStateWithLifecycle()
    val sandboxState by vm.sandboxState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = overlay is AppOverlayScreen.None,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = colors.background,
                drawerContentColor = colors.textPrimary,
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            account = currentUser,
                            size = 46.dp,
                            modifier = Modifier.clickable {
                                scope.launch { drawerState.close() }
                                vm.navigateTo(AppOverlayScreen.Profile(activeUserHandle))
                            }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(
                                    items = userAccounts.filter { it.handle != activeUserHandle },
                                    key = { it.handle }
                                ) { alt ->
                                    UserAvatar(
                                        account = alt,
                                        size = 32.dp,
                                        modifier = Modifier
                                            .border(1.5.dp, colors.divider, CircleShape)
                                            .clickable {
                                                vm.switchAccount(alt.handle)
                                                scope.launch { drawerState.close() }
                                            }
                                            .testTag("switch_account_${alt.handle}")
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    vm.openCreateAccountDialog()
                                },
                                modifier = Modifier
                                    .border(1.dp, colors.divider, CircleShape)
                                    .testTag("drawer_create_account_btn")
                            ) {
                                Icon(
                                    Icons.Outlined.PersonAdd,
                                    contentDescription = "Create account",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = currentUser?.displayName ?: "Local Tester",
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        VerifiedBadge(currentUser?.verifiedType, size = 16.dp)
                    }
                    Text(
                        text = "@${currentUser?.handle ?: activeUserHandle}",
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = formatCompactCount(currentUser?.followingCount ?: 0).ifEmpty { "0" },
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text("Following", color = colors.textSecondary, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = formatCompactCount(currentUser?.followersCount ?: 0).ifEmpty { "0" },
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text("Followers", color = colors.textSecondary, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
                    Spacer(modifier = Modifier.height(10.dp))

                    DrawerMenuRow(Icons.Outlined.PersonOutline, "Profile", "drawer_profile") {
                        scope.launch { drawerState.close() }
                        vm.navigateTo(AppOverlayScreen.Profile(activeUserHandle))
                    }
                    DrawerMenuRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = "X Money",
                        testTag = "drawer_xmoney",
                        trailingBadge = formatUsd(currentUser?.walletBalanceCents ?: 0L)
                    ) {
                        scope.launch { drawerState.close() }
                        vm.navigateTo(AppOverlayScreen.XMoney)
                    }
                    DrawerMenuRow(Icons.Outlined.BookmarkBorder, "Bookmarks", "drawer_bookmarks") {
                        scope.launch { drawerState.close() }
                        vm.navigateTo(AppOverlayScreen.Bookmarks)
                    }
                    DrawerMenuRow(Icons.Outlined.Memory, "AI Engine (SmolLM2)", "drawer_model") {
                        scope.launch { drawerState.close() }
                        vm.selectTab(MainTab.MODEL)
                    }
                    DrawerMenuRow(Icons.Outlined.Settings, "Display & Settings", "drawer_settings") {
                        scope.launch { drawerState.close() }
                        vm.navigateTo(AppOverlayScreen.Settings)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Live RAM + Theme quick bar at bottom of drawer
                    Surface(
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isModelReady) "SmolLM2-360M · Ready" else "SmolLM2-360M · Offline",
                                color = if (isModelReady) colors.repostGreen else colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Free RAM: ${memorySnapshot.availableRamMb} / ${memorySnapshot.totalRamMb} MB",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (prefs.themeMode) {
                                ThemeMode.LIGHTS_OUT -> "Lights out"
                                ThemeMode.DIM -> "Dim"
                                ThemeMode.LIGHT -> "Light"
                            },
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                        IconButton(
                            onClick = {
                                val next = when (prefs.themeMode) {
                                    ThemeMode.LIGHTS_OUT -> ThemeMode.DIM
                                    ThemeMode.DIM -> ThemeMode.LIGHT
                                    ThemeMode.LIGHT -> ThemeMode.LIGHTS_OUT
                                }
                                vm.setThemeMode(next)
                            },
                            modifier = Modifier.testTag("drawer_cycle_theme_btn")
                        ) {
                            XBrandLogo(modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            val isWide = maxWidth >= 700.dp

            Scaffold(
                containerColor = colors.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = colors.accent,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                floatingActionButton = {
                    val showFab = overlay is AppOverlayScreen.None &&
                        (selectedTab == MainTab.HOME || selectedTab == MainTab.EXPLORE || selectedTab == MainTab.NOTIFICATIONS)
                    if (showFab) {
                        FloatingActionButton(
                            onClick = { vm.openCompose() },
                            shape = CircleShape,
                            containerColor = colors.accent,
                            contentColor = Color.White,
                            modifier = Modifier
                                .padding(bottom = if (isWide) 12.dp else 6.dp)
                                .testTag("compose_fab")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_compose),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!isWide && overlay is AppOverlayScreen.None) {
                        XBottomBar(
                            selectedTab = selectedTab,
                            unreadNotifications = unreadNotifs,
                            unreadMessages = unreadMsgs,
                            isModelReady = isModelReady,
                            onSelectTab = vm::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                ) {
                    if (isWide) {
                        NavigationRail(
                            containerColor = colors.background,
                            contentColor = colors.textPrimary,
                            header = {
                                IconButton(
                                    onClick = { vm.selectTab(MainTab.HOME) },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    XBrandLogo(modifier = Modifier.size(28.dp))
                                }
                            }
                        ) {
                            MainTab.entries.forEach { tab ->
                                val (icon, label) = when (tab) {
                                    MainTab.HOME -> (if (selectedTab == tab) Icons.Rounded.Home else Icons.Outlined.Home) to "Home"
                                    MainTab.EXPLORE -> (if (selectedTab == tab) Icons.Rounded.Search else Icons.Outlined.Search) to "Explore"
                                    MainTab.MODEL -> (if (selectedTab == tab) Icons.Rounded.Memory else Icons.Outlined.Memory) to "AI"
                                    MainTab.NOTIFICATIONS -> (if (selectedTab == tab) Icons.Rounded.Notifications else Icons.Outlined.NotificationsNone) to "Alerts"
                                    MainTab.MESSAGES -> (if (selectedTab == tab) Icons.Rounded.Mail else Icons.Outlined.MailOutline) to "DMs"
                                }
                                NavigationRailItem(
                                    selected = selectedTab == tab && overlay is AppOverlayScreen.None,
                                    onClick = { vm.selectTab(tab) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                        VerticalDivider(thickness = 0.75.dp, color = colors.divider)
                    }

                    // Centered reading column on wide screens (X web/tablet style)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                        ) {
                            AnimatedContent(
                                targetState = Pair(overlay, selectedTab),
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "screenTransition"
                            ) { (activeOverlay, tab) ->
                                when (activeOverlay) {
                                    is AppOverlayScreen.PostDetail -> {
                                        val postFlow = remember(activeOverlay.postId) { vm.observePost(activeOverlay.postId) }
                                        val repliesFlow = remember(activeOverlay.postId) { vm.observeReplies(activeOverlay.postId) }
                                        val post by postFlow.collectAsStateWithLifecycle(initialValue = null)
                                        val replies by repliesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                                        PostDetailScreen(
                                            post = post,
                                            replies = replies,
                                            currentUser = currentUser,
                                            accountsMap = accountsMap,
                                            showSourceBadges = prefs.showSourceBadges,
                                            isSummoningReply = isSummoningReply,
                                            isModelReady = isModelReady,
                                            onBack = vm::popOverlay,
                                            onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) },
                                            onToggleFollow = vm::toggleFollow,
                                            onTipPost = vm::quickTipPost,
                                            onOpenXMoney = { vm.navigateTo(AppOverlayScreen.XMoney) },
                                            onLikeClick = vm::toggleLike,
                                            onRepostClick = vm::toggleRepost,
                                            onBookmarkClick = vm::toggleBookmark,
                                            onVotePoll = vm::votePoll,
                                            onDeletePost = vm::deletePost,
                                            onSendReply = { text ->
                                                val p = post ?: return@PostDetailScreen
                                                vm.openCompose(replyToPostId = p.id, replyToHandle = p.authorHandle)
                                                vm.publishPost(text, null)
                                            },
                                            onSummonAiReply = { vm.summonAiReply(activeOverlay.postId) },
                                            onOpenReplyCompose = { vm.openCompose(it.id, it.authorHandle) },
                                            onTagClick = vm::searchTopic
                                        )
                                    }

                                    is AppOverlayScreen.Profile -> {
                                        val postsFlow = remember(activeOverlay.handle) { vm.observePostsByAuthor(activeOverlay.handle) }
                                        val repliesFlow = remember(activeOverlay.handle) { vm.observeRepliesByAuthor(activeOverlay.handle) }
                                        val mediaFlow = remember(activeOverlay.handle) { vm.observeMediaByAuthor(activeOverlay.handle) }
                                        val userPosts by postsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                                        val userReplies by repliesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                                        val userMedia by mediaFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                                        ProfileScreen(
                                            account = accountsMap[activeOverlay.handle],
                                            userPosts = userPosts,
                                            userReplies = userReplies,
                                            userMedia = userMedia,
                                            userLikes = likedPosts,
                                            accountsMap = accountsMap,
                                            showSourceBadges = prefs.showSourceBadges,
                                            onBack = vm::popOverlay,
                                            onToggleFollow = vm::toggleFollow,
                                            onMessageClick = { vm.navigateTo(AppOverlayScreen.Chat(it)) },
                                            onSaveProfile = { name, bio, loc, av, bn ->
                                                vm.updateUserProfile(activeOverlay.handle, name, bio, loc, av, bn)
                                            },
                                            onPostClick = { vm.navigateTo(AppOverlayScreen.PostDetail(it)) },
                                            onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) },
                                            onReplyClick = { vm.openCompose(it.id, it.authorHandle) },
                                            onRepostClick = vm::toggleRepost,
                                            onLikeClick = vm::toggleLike,
                                            onBookmarkClick = vm::toggleBookmark,
                                            onVotePoll = vm::votePoll,
                                            onDeletePost = vm::deletePost,
                                            onTagClick = vm::searchTopic
                                        )
                                    }

                                    is AppOverlayScreen.Chat -> {
                                        val convoFlow = remember(activeOverlay.handle) { vm.observeConversation(activeOverlay.handle) }
                                        val messages by convoFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                                        ChatScreen(
                                            account = accountsMap[activeOverlay.handle],
                                            activeUserHandle = activeUserHandle,
                                            messages = messages,
                                            streamingText = streamingDm,
                                            isSending = isSendingDm,
                                            isModelReady = isModelReady,
                                            showSourceBadges = prefs.showSourceBadges,
                                            onBack = vm::popOverlay,
                                            onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) },
                                            onSendMessage = { vm.sendDirectMessage(activeOverlay.handle, it) }
                                        )
                                    }

                                    AppOverlayScreen.XMoney -> XMoneyScreen(
                                        currentUser = currentUser,
                                        accounts = accounts,
                                        objectives = objectives,
                                        transactions = walletTxs,
                                        onBack = vm::popOverlay,
                                        onClaimObjective = vm::claimObjective,
                                        onClaimPayout = vm::claimAdRevenuePayout,
                                        onSendMoney = { toHandle, amountCents, memo, isTip, onDone ->
                                            vm.sendMoney(toHandle, amountCents, memo, isTip) { res ->
                                                onDone(res.isSuccess)
                                            }
                                        },
                                        onPostOfficialTrendUpdate = vm::postOfficialTrendUpdate,
                                        onProfileClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) }
                                    )

                                    AppOverlayScreen.Bookmarks -> BookmarksScreen(
                                        posts = bookmarkedPosts,
                                        accountsMap = accountsMap,
                                        showSourceBadges = prefs.showSourceBadges,
                                        onBack = vm::popOverlay,
                                        onPostClick = { vm.navigateTo(AppOverlayScreen.PostDetail(it)) },
                                        onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) },
                                        onReplyClick = { vm.openCompose(it.id, it.authorHandle) },
                                        onRepostClick = vm::toggleRepost,
                                        onLikeClick = vm::toggleLike,
                                        onBookmarkClick = vm::toggleBookmark,
                                        onVotePoll = vm::votePoll,
                                        onTagClick = vm::searchTopic
                                    )

                                    AppOverlayScreen.Settings -> SettingsScreen(
                                        prefs = prefs,
                                        onBack = vm::popOverlay,
                                        onSelectTheme = vm::setThemeMode,
                                        onToggleAutoGenerate = vm::setAutoGeneratePosts,
                                        onTogglePreferTemplatesSlow = vm::setPreferTemplatesWhenSlow,
                                        onToggleSourceBadges = vm::setShowSourceBadges,
                                        onSelectContextLength = vm::setContextLength
                                    )

                                    AppOverlayScreen.None -> when (tab) {
                                        MainTab.HOME -> HomeFeedScreen(
                                            currentUser = currentUser,
                                            forYouPosts = feedPosts,
                                            followingPosts = followingPosts,
                                            accountsMap = accountsMap,
                                            allPostsMap = allPostsMap,
                                            showSourceBadges = prefs.showSourceBadges,
                                            isRefreshing = isRefreshing,
                                            downloadState = downloadState,
                                            runtimeState = runtimeState,
                                            isModelReady = isModelReady,
                                            onOpenDrawer = { scope.launch { drawerState.open() } },
                                            onRefreshWithAi = vm::refreshFeedWithAi,
                                            onOpenModelHub = { vm.selectTab(MainTab.MODEL) },
                                            onPostClick = { vm.navigateTo(AppOverlayScreen.PostDetail(it)) },
                                            onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) },
                                            onReplyClick = { vm.openCompose(it.id, it.authorHandle) },
                                            onRepostClick = vm::toggleRepost,
                                            onLikeClick = vm::toggleLike,
                                            onBookmarkClick = vm::toggleBookmark,
                                            onVotePoll = vm::votePoll,
                                            onDeletePost = vm::deletePost,
                                            onTagClick = vm::searchTopic
                                        )

                                        MainTab.EXPLORE -> ExploreScreen(
                                            currentUser = currentUser,
                                            searchQuery = searchQuery,
                                            searchResults = searchResults,
                                            trends = trends,
                                            accounts = accounts,
                                            accountsMap = accountsMap,
                                            showSourceBadges = prefs.showSourceBadges,
                                            onOpenDrawer = { scope.launch { drawerState.open() } },
                                            onSearchQueryChange = vm::updateSearchQuery,
                                            onPostClick = { vm.navigateTo(AppOverlayScreen.PostDetail(it)) },
                                            onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) },
                                            onReplyClick = { vm.openCompose(it.id, it.authorHandle) },
                                            onRepostClick = vm::toggleRepost,
                                            onLikeClick = vm::toggleLike,
                                            onBookmarkClick = vm::toggleBookmark,
                                            onVotePoll = vm::votePoll,
                                            onToggleFollow = vm::toggleFollow
                                        )

                                        MainTab.MODEL -> ModelHubScreen(
                                            currentUser = currentUser,
                                            prefs = prefs,
                                            downloadState = downloadState,
                                            runtimeState = runtimeState,
                                            isModelReady = isModelReady,
                                            lastTokensPerSec = lastTokSec,
                                            memory = memorySnapshot,
                                            sandbox = sandboxState,
                                            onOpenDrawer = { scope.launch { drawerState.open() } },
                                            onStartOrResumeDownload = vm::startOrResumeDownload,
                                            onPauseDownload = vm::pauseDownload,
                                            onDeleteDownload = vm::cancelAndDeleteDownload,
                                            onLoadModel = vm::loadModel,
                                            onUnloadModel = vm::unloadModel,
                                            onImportModel = vm::importCustomModel,
                                            onRefreshMemory = vm::refreshMemory,
                                            onToggleAutoGenerate = vm::setAutoGeneratePosts,
                                            onTogglePreferTemplatesSlow = vm::setPreferTemplatesWhenSlow,
                                            onUpdateSandboxPrompt = vm::updateSandboxPrompt,
                                            onRunSandbox = vm::runSandboxPrompt,
                                            onStopSandbox = vm::stopSandbox
                                        )

                                        MainTab.NOTIFICATIONS -> NotificationsScreen(
                                            currentUser = currentUser,
                                            notifications = notifications,
                                            accountsMap = accountsMap,
                                            onOpenDrawer = { scope.launch { drawerState.open() } },
                                            onNotificationClick = { notif ->
                                                val postId = notif.postId
                                                if (postId != null) {
                                                    vm.navigateTo(AppOverlayScreen.PostDetail(postId))
                                                } else {
                                                    vm.navigateTo(AppOverlayScreen.Profile(notif.actorHandle))
                                                }
                                            },
                                            onAuthorClick = { vm.navigateTo(AppOverlayScreen.Profile(it)) }
                                        )

                                        MainTab.MESSAGES -> MessagesInboxScreen(
                                            currentUser = currentUser,
                                            activeUserHandle = activeUserHandle,
                                            accounts = accounts,
                                            allMessages = allMessages,
                                            isModelReady = isModelReady,
                                            onOpenDrawer = { scope.launch { drawerState.open() } },
                                            onOpenChat = { vm.navigateTo(AppOverlayScreen.Chat(it)) },
                                            onOpenModelHub = { vm.selectTab(MainTab.MODEL) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val replyTargetPost = composeState.replyToPostId?.let { allPostsMap[it] }
    ComposePostDialog(
        state = composeState,
        currentUser = currentUser,
        replyToPost = replyTargetPost,
        replyToAuthor = replyTargetPost?.let { accountsMap[it.authorHandle] },
        isModelReady = isModelReady,
        onDismiss = vm::closeCompose,
        onPublish = vm::publishPost
    )

    if (showCreateAccount) {
        CreateAccountDialog(
            onDismiss = vm::closeCreateAccountDialog,
            onCreate = vm::createAccount
        )
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    val colors = XTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, contentDescription = label, tint = colors.textPrimary, modifier = Modifier.size(24.dp))
        Text(
            label,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        if (trailingBadge != null) {
            Surface(
                color = colors.repostGreen.copy(alpha = 0.16f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = trailingBadge,
                    color = colors.repostGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun XBottomBar(
    selectedTab: MainTab,
    unreadNotifications: Int,
    unreadMessages: Int,
    isModelReady: Boolean,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = XTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavIcon(
                selected = selectedTab == MainTab.HOME,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                contentDescription = stringResource(R.string.nav_home),
                testTag = "nav_home",
                onClick = { onSelectTab(MainTab.HOME) }
            )
            BottomNavIcon(
                selected = selectedTab == MainTab.EXPLORE,
                selectedIcon = Icons.Rounded.Search,
                unselectedIcon = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.nav_explore),
                testTag = "nav_explore",
                onClick = { onSelectTab(MainTab.EXPLORE) }
            )
            BottomNavIcon(
                selected = selectedTab == MainTab.MODEL,
                selectedIcon = Icons.Rounded.Memory,
                unselectedIcon = Icons.Outlined.Memory,
                contentDescription = stringResource(R.string.nav_model),
                badgeDotColor = if (isModelReady) colors.repostGreen else null,
                testTag = "nav_model",
                onClick = { onSelectTab(MainTab.MODEL) }
            )
            BottomNavIcon(
                selected = selectedTab == MainTab.NOTIFICATIONS,
                selectedIcon = Icons.Rounded.Notifications,
                unselectedIcon = Icons.Outlined.NotificationsNone,
                contentDescription = stringResource(R.string.nav_notifications),
                badgeDotColor = if (unreadNotifications > 0) colors.accent else null,
                testTag = "nav_notifications",
                onClick = { onSelectTab(MainTab.NOTIFICATIONS) }
            )
            BottomNavIcon(
                selected = selectedTab == MainTab.MESSAGES,
                selectedIcon = Icons.Rounded.Mail,
                unselectedIcon = Icons.Outlined.MailOutline,
                contentDescription = stringResource(R.string.nav_messages),
                badgeDotColor = if (unreadMessages > 0) colors.accent else null,
                testTag = "nav_messages",
                onClick = { onSelectTab(MainTab.MESSAGES) }
            )
        }
    }
}

@Composable
private fun BottomNavIcon(
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    contentDescription: String,
    testTag: String,
    badgeDotColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = XTheme.colors
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = contentDescription,
                tint = if (selected) colors.textPrimary else colors.textSecondary,
                modifier = Modifier.size(26.dp)
            )
            if (badgeDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(badgeDotColor)
                )
            }
        }
    }
}
