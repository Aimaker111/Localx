package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.DeviceMemorySnapshot
import com.example.ai.DownloadState
import com.example.ai.ModelRuntimeState
import com.example.data.LocalXRepository
import com.example.data.SeedData
import com.example.data.local.AccountEntity
import com.example.data.local.AppPreferences
import com.example.data.local.DirectMessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PostEntity
import com.example.data.local.ThemeMode
import com.example.data.local.TrendEntity
import com.example.data.local.WalletTransactionEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    EXPLORE,
    MODEL,
    NOTIFICATIONS,
    MESSAGES
}

sealed interface AppOverlayScreen {
    data object None : AppOverlayScreen
    data class PostDetail(val postId: String) : AppOverlayScreen
    data class Profile(val handle: String) : AppOverlayScreen
    data class Chat(val handle: String) : AppOverlayScreen
    data object XMoney : AppOverlayScreen
    data object Bookmarks : AppOverlayScreen
    data object Settings : AppOverlayScreen
}

data class CreatorObjectiveUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val current: Int,
    val target: Int,
    val rewardCents: Long,
    val isClaimed: Boolean,
    val unlocksMonetization: Boolean = false
) {
    val progress: Float get() = if (target <= 0) 1f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val isMet: Boolean get() = current >= target
}

data class ComposeSheetState(
    val isOpen: Boolean = false,
    val replyToPostId: String? = null,
    val replyToHandle: String? = null,
    val quotePostId: String? = null,
    val prefillText: String = ""
)

data class SandboxState(
    val prompt: String = "Write one witty tweet about running a 360M AI model on a phone in airplane mode.",
    val isRunning: Boolean = false,
    val output: String = "",
    val statusNote: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class LocalXViewModel(application: Application) : AndroidViewModel(application) {
    val repository = LocalXRepository(application.applicationContext)

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppOverlayScreen>>(emptyList())
    val currentOverlay: StateFlow<AppOverlayScreen> = _backStack
        .map { it.lastOrNull() ?: AppOverlayScreen.None }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppOverlayScreen.None)

    private val _composeState = MutableStateFlow(ComposeSheetState())
    val composeState: StateFlow<ComposeSheetState> = _composeState.asStateFlow()

    private val _showCreateAccountDialog = MutableStateFlow(false)
    val showCreateAccountDialog: StateFlow<Boolean> = _showCreateAccountDialog.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshingFeed = MutableStateFlow(false)
    val isRefreshingFeed: StateFlow<Boolean> = _isRefreshingFeed.asStateFlow()

    private val _isSummoningReply = MutableStateFlow(false)
    val isSummoningReply: StateFlow<Boolean> = _isSummoningReply.asStateFlow()

    private val _streamingDmText = MutableStateFlow<String?>(null)
    val streamingDmText: StateFlow<String?> = _streamingDmText.asStateFlow()

    private val _isSendingDm = MutableStateFlow(false)
    val isSendingDm: StateFlow<Boolean> = _isSendingDm.asStateFlow()

    private val _sandboxState = MutableStateFlow(SandboxState())
    val sandboxState: StateFlow<SandboxState> = _sandboxState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val preferences: StateFlow<AppPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val activeUserHandle: StateFlow<String> = preferences
        .map { it.activeUserHandle }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.DEFAULT_USER_HANDLE)

    val accounts: StateFlow<List<AccountEntity>> = repository.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userAccounts: StateFlow<List<AccountEntity>> = repository.userAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accountsMap: StateFlow<Map<String, AccountEntity>> = accounts
        .map { list -> list.associateBy { it.handle } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val currentUser: StateFlow<AccountEntity?> = combine(accountsMap, activeUserHandle) { map, handle ->
        map[handle] ?: map[SeedData.DEFAULT_USER_HANDLE] ?: map.values.firstOrNull { it.isUserAccount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val feedPosts: StateFlow<List<PostEntity>> = repository.feedPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followingPosts: StateFlow<List<PostEntity>> = repository.followingPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPostsMap: StateFlow<Map<String, PostEntity>> = feedPosts
        .map { list -> list.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val bookmarkedPosts: StateFlow<List<PostEntity>> = repository.bookmarkedPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedPosts: StateFlow<List<PostEntity>> = repository.likedPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotifications: StateFlow<Int> = repository.unreadNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allMessages: StateFlow<List<DirectMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadMessages: StateFlow<Int> = activeUserHandle
        .flatMapLatest { repository.observeUnreadMessages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val walletTransactions: StateFlow<List<WalletTransactionEntity>> = activeUserHandle
        .flatMapLatest { repository.observeWalletTransactions(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sentTipsCount: StateFlow<Int> = activeUserHandle
        .flatMapLatest { repository.observeSentTipsCount(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val creatorObjectives: StateFlow<List<CreatorObjectiveUi>> = combine(
        currentUser,
        feedPosts,
        sentTipsCount
    ) { user, posts, sentCount ->
        if (user == null) {
            emptyList()
        } else {
            val claimed = user.claimedObjectiveIds
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            val myPosts = posts.filter { it.authorHandle == user.handle }
            val myViews = myPosts.sumOf { it.viewCount }
            val baseReadyCount = listOf(
                1 >= 1,
                myPosts.size >= 3,
                user.followersCount >= 300,
                myViews >= 150,
                sentCount >= 1
            ).count { it }
            listOf(
                CreatorObjectiveUi(
                    id = "obj_active_creator",
                    title = "Active LocalX Account",
                    subtitle = "Set up your profile & wallet (simulated credits)",
                    current = 1,
                    target = 1,
                    rewardCents = 1000L,
                    isClaimed = "obj_active_creator" in claimed
                ),
                CreatorObjectiveUi(
                    id = "obj_3_posts",
                    title = "Publish 3 Posts",
                    subtitle = "Create posts on your timeline to boost impressions",
                    current = myPosts.size,
                    target = 3,
                    rewardCents = 2500L,
                    isClaimed = "obj_3_posts" in claimed
                ),
                CreatorObjectiveUi(
                    id = "obj_300_followers",
                    title = "Reach 300 Followers",
                    subtitle = "Each new post attracts new followers automatically",
                    current = user.followersCount,
                    target = 300,
                    rewardCents = 4000L,
                    isClaimed = "obj_300_followers" in claimed
                ),
                CreatorObjectiveUi(
                    id = "obj_150_views",
                    title = "Reach 150 Post Views",
                    subtitle = "Total views across your published posts",
                    current = myViews,
                    target = 150,
                    rewardCents = 3500L,
                    isClaimed = "obj_150_views" in claimed
                ),
                CreatorObjectiveUi(
                    id = "obj_first_tip",
                    title = "Send 1 Tip or Transfer",
                    subtitle = "Send simulated X Money to any @handle",
                    current = sentCount,
                    target = 1,
                    rewardCents = 1500L,
                    isClaimed = "obj_first_tip" in claimed
                ),
                CreatorObjectiveUi(
                    id = "obj_monetize_unlock",
                    title = "Unlock Monetization Payouts",
                    subtitle = "Complete 4 of 5 requirements for automatic ad-revenue payouts",
                    current = baseReadyCount,
                    target = 4,
                    rewardCents = 10_000L,
                    isClaimed = "obj_monetize_unlock" in claimed || user.isMonetized,
                    unlocksMonetization = true
                )
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trends: StateFlow<List<TrendEntity>> = repository.trends
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults: StateFlow<List<PostEntity>> = _searchQuery
        .flatMapLatest { q ->
            if (q.isBlank()) flowOf(emptyList()) else repository.searchPosts(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadState: StateFlow<DownloadState> = repository.downloadState
    val runtimeState: StateFlow<ModelRuntimeState> = repository.runtimeState
    val isModelReady: StateFlow<Boolean> = repository.isModelReady
    val lastTokensPerSec: StateFlow<Float> = repository.lastTokensPerSec
    val memorySnapshot: StateFlow<DeviceMemorySnapshot> = repository.memorySnapshot

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.downloader.refreshState()
            repository.aiEngine.readDeviceMemory()
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _backStack.value = emptyList()
        if (tab == MainTab.NOTIFICATIONS) {
            viewModelScope.launch { repository.markAllNotificationsRead() }
        }
    }

    fun navigateTo(screen: AppOverlayScreen) {
        if (screen is AppOverlayScreen.None) {
            _backStack.value = emptyList()
            return
        }
        val current = _backStack.value
        if (current.lastOrNull() == screen) return
        _backStack.value = current + screen
        if (screen is AppOverlayScreen.Chat) {
            viewModelScope.launch { repository.markConversationRead(screen.handle) }
        }
    }

    fun popOverlay() {
        val current = _backStack.value
        if (current.isNotEmpty()) {
            _backStack.value = current.dropLast(1)
        }
    }

    fun openCreateAccountDialog() {
        _showCreateAccountDialog.value = true
    }

    fun closeCreateAccountDialog() {
        _showCreateAccountDialog.value = false
    }

    fun switchAccount(handle: String) {
        viewModelScope.launch {
            repository.switchActiveAccount(handle)
            _snackbarEvents.emit("Switched to @$handle")
        }
    }

    fun createAccount(
        displayName: String,
        rawHandle: String,
        bio: String,
        avatarDrawable: String?,
        avatarUri: String?,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.createUserAccount(displayName, rawHandle, bio, avatarDrawable, avatarUri)
            res.onSuccess { created ->
                _showCreateAccountDialog.value = false
                _snackbarEvents.emit("Created @${created.handle} · $50.00 starter credits!")
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Could not create account.")
            }
        }
    }

    fun sendMoney(
        toHandle: String,
        amountCents: Long,
        memo: String,
        isTip: Boolean = false,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        val from = currentUser.value?.handle ?: activeUserHandle.value
        viewModelScope.launch {
            val res = repository.sendMoney(from, toHandle, amountCents, memo, isTip)
            res.onSuccess {
                val formatted = "$${amountCents / 100}.${(amountCents % 100).toString().padStart(2, '0')}"
                _snackbarEvents.emit("Sent $formatted (credits) to @${toHandle.removePrefix("@")}")
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Transfer failed")
            }
            onResult(res)
        }
    }

    fun quickTipPost(post: PostEntity, amountCents: Long = 100L) {
        val from = currentUser.value?.handle ?: activeUserHandle.value
        if (post.authorHandle == from) {
            viewModelScope.launch { _snackbarEvents.emit("Switch accounts to tip your own post!") }
            return
        }
        sendMoney(
            toHandle = post.authorHandle,
            amountCents = amountCents,
            memo = "Tip on post: ${post.content.take(32)}",
            isTip = true
        )
    }

    fun claimObjective(objective: CreatorObjectiveUi) {
        if (!objective.isMet || objective.isClaimed) return
        val handle = currentUser.value?.handle ?: activeUserHandle.value
        viewModelScope.launch {
            val res = repository.claimObjectiveReward(
                handle = handle,
                objectiveId = objective.id,
                rewardCents = objective.rewardCents,
                label = objective.title,
                unlockMonetization = objective.unlocksMonetization
            )
            res.onSuccess {
                val reward = "$${objective.rewardCents / 100}.${(objective.rewardCents % 100).toString().padStart(2, '0')}"
                val msg = if (objective.unlocksMonetization) {
                    "Monetization unlocked! +$reward credited"
                } else {
                    "Claimed +$reward (simulated X Money)"
                }
                _snackbarEvents.emit(msg)
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Could not claim objective")
            }
        }
    }

    fun claimAdRevenuePayout() {
        val handle = currentUser.value?.handle ?: activeUserHandle.value
        viewModelScope.launch {
            val res = repository.claimAdRevenuePayout(handle)
            res.onSuccess { cents ->
                val formatted = "$${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
                _snackbarEvents.emit("Payout deposited: +$formatted (simulated credits)")
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Payout unavailable")
            }
        }
    }

    fun postOfficialTrendUpdate() {
        viewModelScope.launch {
            val post = repository.postOfficialTrendUpdate()
            _snackbarEvents.emit("@${SeedData.OFFICIAL_HANDLE} posted a new trend update!")
            navigateTo(AppOverlayScreen.PostDetail(post.id))
        }
    }

    fun openCompose(
        replyToPostId: String? = null,
        replyToHandle: String? = null,
        quotePostId: String? = null,
        prefillText: String = ""
    ) {
        _composeState.value = ComposeSheetState(
            isOpen = true,
            replyToPostId = replyToPostId,
            replyToHandle = replyToHandle,
            quotePostId = quotePostId,
            prefillText = prefillText
        )
    }

    fun closeCompose() {
        _composeState.value = ComposeSheetState(isOpen = false)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun searchTopic(topic: String) {
        _searchQuery.value = topic
        _selectedTab.value = MainTab.EXPLORE
        _backStack.value = emptyList()
    }

    fun publishPost(content: String, mediaUri: String?) {
        val trimmed = content.trim()
        if (trimmed.isEmpty() && mediaUri == null) return
        val compose = _composeState.value
        closeCompose()
        viewModelScope.launch {
            repository.createPost(
                content = trimmed,
                mediaUri = mediaUri,
                parentPostId = compose.replyToPostId,
                quotedPostId = compose.quotePostId
            )
            val msg = if (compose.replyToPostId != null) {
                "Reply sent · AI account is responding"
            } else {
                "Your post was sent · AI accounts reacting"
            }
            _snackbarEvents.emit(msg)
        }
    }

    fun toggleLike(post: PostEntity) {
        viewModelScope.launch { repository.toggleLike(post) }
    }

    fun toggleRepost(post: PostEntity) {
        viewModelScope.launch { repository.toggleRepost(post) }
    }

    fun toggleBookmark(post: PostEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(post)
            _snackbarEvents.emit(
                if (!post.isBookmarked) "Added to your Bookmarks" else "Removed from your Bookmarks"
            )
        }
    }

    fun votePoll(post: PostEntity, optionIndex: Int) {
        viewModelScope.launch { repository.votePoll(post, optionIndex) }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            _snackbarEvents.emit("Post deleted")
        }
    }

    fun toggleFollow(account: AccountEntity) {
        viewModelScope.launch {
            repository.toggleFollow(account)
            _snackbarEvents.emit(
                if (!account.isFollowedByUser) "Following @${account.handle}" else "Unfollowed @${account.handle}"
            )
        }
    }

    fun updateUserProfile(
        handle: String,
        displayName: String,
        bio: String,
        location: String,
        avatarUri: String?,
        bannerUri: String?
    ) {
        viewModelScope.launch {
            repository.updateUserProfile(handle, displayName, bio, location, avatarUri, bannerUri)
            _snackbarEvents.emit("Profile updated")
        }
    }

    fun refreshFeedWithAi() {
        if (_isRefreshingFeed.value) return
        viewModelScope.launch {
            _isRefreshingFeed.value = true
            try {
                val created = repository.generateFreshFeedPosts(2)
                val usedModel = created.any { it.source == "SMOLLM2" }
                _snackbarEvents.emit(
                    if (usedModel) {
                        "Generated ${created.size} new posts with SmolLM2"
                    } else {
                        "Added ${created.size} new posts with avatars & media"
                    }
                )
            } finally {
                _isRefreshingFeed.value = false
            }
        }
    }

    fun summonAiReply(postId: String) {
        if (_isSummoningReply.value) return
        viewModelScope.launch {
            _isSummoningReply.value = true
            try {
                val reply = repository.summonAiReply(postId)
                if (reply != null) {
                    val label = if (reply.source == "SMOLLM2") "SmolLM2" else "template"
                    _snackbarEvents.emit("@${reply.authorHandle} replied ($label)")
                }
            } finally {
                _isSummoningReply.value = false
            }
        }
    }

    fun sendDirectMessage(handle: String, content: String) {
        val text = content.trim()
        if (text.isEmpty() || _isSendingDm.value) return
        viewModelScope.launch {
            _isSendingDm.value = true
            _streamingDmText.value = ""
            try {
                repository.sendDirectMessage(handle, text) { partial ->
                    _streamingDmText.value = partial
                }
            } finally {
                _streamingDmText.value = null
                _isSendingDm.value = false
            }
        }
    }

    fun observePost(postId: String): Flow<PostEntity?> = repository.observePost(postId)
    fun observeReplies(postId: String): Flow<List<PostEntity>> = repository.observeReplies(postId)
    fun observePostsByAuthor(handle: String): Flow<List<PostEntity>> = repository.observePostsByAuthor(handle)
    fun observeRepliesByAuthor(handle: String): Flow<List<PostEntity>> = repository.observeRepliesByAuthor(handle)
    fun observeMediaByAuthor(handle: String): Flow<List<PostEntity>> = repository.observeMediaByAuthor(handle)
    fun observeConversation(handle: String): Flow<List<DirectMessageEntity>> = repository.observeConversation(handle)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAutoGeneratePosts(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoGeneratePosts(enabled) }
    }

    fun setPreferTemplatesWhenSlow(enabled: Boolean) {
        viewModelScope.launch { repository.setPreferTemplatesWhenSlow(enabled) }
    }

    fun setShowSourceBadges(enabled: Boolean) {
        viewModelScope.launch { repository.setShowSourceBadges(enabled) }
    }

    fun setTemperature(value: Float) {
        viewModelScope.launch { repository.setTemperature(value) }
    }

    fun setContextLength(value: Int) {
        viewModelScope.launch { repository.setContextLength(value) }
    }

    fun startOrResumeDownload() {
        repository.startOrResumeDownload()
        viewModelScope.launch { _snackbarEvents.emit("Downloading SmolLM2-360M-Instruct…") }
    }

    fun pauseDownload() {
        repository.pauseDownload()
        viewModelScope.launch { _snackbarEvents.emit("Download paused") }
    }

    fun cancelAndDeleteDownload() {
        viewModelScope.launch {
            repository.cancelAndDeleteDownload()
            _snackbarEvents.emit("Model file removed")
        }
    }

    fun loadModel() {
        viewModelScope.launch {
            val res = repository.loadDownloadedModel()
            res.onSuccess {
                _snackbarEvents.emit("SmolLM2-360M ready on-device!")
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Failed to load model")
            }
        }
    }

    fun unloadModel() {
        viewModelScope.launch {
            repository.unloadModel()
            _snackbarEvents.emit("Model unloaded · RAM freed")
        }
    }

    fun importCustomModel(uri: Uri) {
        viewModelScope.launch {
            val res = repository.importCustomModelUri(uri)
            res.onSuccess {
                _snackbarEvents.emit("Custom GGUF model loaded!")
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Could not load selected GGUF file")
            }
        }
    }

    fun refreshMemory() {
        repository.aiEngine.readDeviceMemory()
    }

    fun updateSandboxPrompt(text: String) {
        _sandboxState.value = _sandboxState.value.copy(prompt = text)
    }

    fun runSandboxPrompt() {
        val state = _sandboxState.value
        if (state.isRunning || state.prompt.isBlank()) return
        viewModelScope.launch {
            _sandboxState.value = state.copy(isRunning = true, output = "", statusNote = "Running on-device…")
            val res = repository.aiEngine.runRawStream(
                systemPrompt = "You are a witty, concise social media writer. Reply in one short post under 220 characters.",
                userPrompt = state.prompt,
                taskLabel = "Sandbox test",
                timeoutMs = 35_000L,
                maxChars = 320,
                onToken = { partial ->
                    _sandboxState.value = _sandboxState.value.copy(output = partial)
                }
            )
            res.onSuccess { gen ->
                _sandboxState.value = _sandboxState.value.copy(
                    isRunning = false,
                    output = gen.text,
                    statusNote = "Done in ${gen.durationMs} ms · ${"%.1f".format(gen.tokensPerSec)} tok/s"
                )
            }.onFailure { err ->
                _sandboxState.value = _sandboxState.value.copy(
                    isRunning = false,
                    statusNote = err.localizedMessage ?: "Load SmolLM2 first to run live prompts."
                )
            }
        }
    }

    fun stopSandbox() {
        repository.aiEngine.stopActiveGeneration()
        _sandboxState.value = _sandboxState.value.copy(isRunning = false, statusNote = "Stopped")
    }
}
