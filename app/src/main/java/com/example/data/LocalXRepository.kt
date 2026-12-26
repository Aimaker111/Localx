package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.ai.DownloadState
import com.example.ai.ModelDownloader
import com.example.ai.ModelRuntimeState
import com.example.ai.ModelSpec
import com.example.ai.OnDeviceAiEngine
import com.example.data.local.AccountEntity
import com.example.data.local.AppPreferences
import com.example.data.local.DirectMessageEntity
import com.example.data.local.LocalXDatabase
import com.example.data.local.NotificationEntity
import com.example.data.local.NotificationType
import com.example.data.local.PostEntity
import com.example.data.local.PostSource
import com.example.data.local.ThemeMode
import com.example.data.local.ThemePreferences
import com.example.data.local.TrendEntity
import com.example.data.local.VerifiedType
import com.example.data.local.WalletTransactionEntity
import com.example.data.local.WalletTxType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

class LocalXRepository(private val context: Context) {
    private val db = LocalXDatabase.getInstance(context)
    private val accountDao = db.accountDao()
    private val postDao = db.postDao()
    private val notificationDao = db.notificationDao()
    private val dmDao = db.directMessageDao()
    private val trendDao = db.trendDao()
    private val walletDao = db.walletDao()

    val themePrefs = ThemePreferences(context)
    val downloader = ModelDownloader(context)
    val aiEngine = OnDeviceAiEngine(context)

    private val repoScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var downloadJob: Job? = null

    val accounts: Flow<List<AccountEntity>> = accountDao.observeAll()
    val userAccounts: Flow<List<AccountEntity>> = accountDao.observeUserAccounts()
    val feedPosts: Flow<List<PostEntity>> = postDao.observeFeedPosts()
    val followingPosts: Flow<List<PostEntity>> = postDao.observeFollowingPosts()
    val bookmarkedPosts: Flow<List<PostEntity>> = postDao.observeBookmarked()
    val likedPosts: Flow<List<PostEntity>> = postDao.observeLikedPosts()
    val notifications: Flow<List<NotificationEntity>> = notificationDao.observeAll()
    val unreadNotifications: Flow<Int> = notificationDao.observeUnreadCount()
    val allMessages: Flow<List<DirectMessageEntity>> = dmDao.observeAll()
    val trends: Flow<List<TrendEntity>> = trendDao.observeAll()
    val preferences: Flow<AppPreferences> = themePrefs.preferencesFlow

    val downloadState: StateFlow<DownloadState> = downloader.state
    val runtimeState: StateFlow<ModelRuntimeState> = aiEngine.runtimeState
    val isModelReady: StateFlow<Boolean> = aiEngine.isModelReady
    val lastTokensPerSec: StateFlow<Float> = aiEngine.lastTokensPerSec
    val memorySnapshot = aiEngine.memorySnapshot

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (accountDao.count() == 0) {
            accountDao.upsertAll(SeedData.accounts())
            walletDao.insertAll(SeedData.initialWalletTransactions())
        }
        if (postDao.count() == 0) {
            postDao.insertAll(SeedData.initialPosts())
            notificationDao.insertAll(SeedData.initialNotifications())
            dmDao.insertAll(SeedData.initialMessages())
            trendDao.clear()
            trendDao.insertAll(SeedData.trends())
        }
    }

    fun observeUnreadMessages(activeUserHandle: String): Flow<Int> =
        dmDao.observeUnreadCount(activeUserHandle)

    fun observeWalletTransactions(ownerHandle: String): Flow<List<WalletTransactionEntity>> =
        walletDao.observeForOwner(ownerHandle)

    fun observeSentTipsCount(ownerHandle: String): Flow<Int> =
        walletDao.observeSentCount(ownerHandle)

    fun observePost(postId: String): Flow<PostEntity?> = postDao.observePost(postId)
    fun observeReplies(postId: String): Flow<List<PostEntity>> = postDao.observeReplies(postId)
    fun observePostsByAuthor(handle: String): Flow<List<PostEntity>> = postDao.observeByAuthor(handle)
    fun observeRepliesByAuthor(handle: String): Flow<List<PostEntity>> = postDao.observeRepliesByAuthor(handle)
    fun observeMediaByAuthor(handle: String): Flow<List<PostEntity>> = postDao.observeMediaByAuthor(handle)
    fun observeConversation(handle: String): Flow<List<DirectMessageEntity>> = dmDao.observeConversation(handle)
    fun searchPosts(query: String): Flow<List<PostEntity>> = postDao.searchPosts(query)

    private suspend fun resolveActiveHandle(): String {
        val candidate = themePrefs.preferencesFlow.first().activeUserHandle
        return if (accountDao.getByHandle(candidate) != null) candidate else SeedData.DEFAULT_USER_HANDLE
    }

    suspend fun switchActiveAccount(handle: String) = withContext(Dispatchers.IO) {
        val acct = accountDao.getByHandle(handle) ?: return@withContext
        if (acct.isUserAccount) {
            themePrefs.setActiveUserHandle(handle)
        }
    }

    suspend fun createUserAccount(
        displayName: String,
        rawHandle: String,
        bio: String,
        avatarDrawable: String?,
        avatarUri: String?
    ): Result<AccountEntity> = withContext(Dispatchers.IO) {
        val cleanHandle = rawHandle.trim().lowercase().removePrefix("@")
            .replace(Regex("[^a-z0-9_]"), "")
        if (cleanHandle.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Handle must be at least 2 characters (letters, numbers, _)."))
        }
        if (accountDao.getByHandle(cleanHandle) != null) {
            return@withContext Result.failure(IllegalArgumentException("@$cleanHandle is already taken."))
        }
        val cleanName = displayName.trim().ifBlank { cleanHandle }
        val initials = cleanName.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { cleanHandle.take(2).uppercase() }

        val palette = listOf(
            0xFF1D9BF0L to 0xFF0A4E7AL,
            0xFF00BA7CL to 0xFF064E3BL,
            0xFFF91880L to 0xFF831843L,
            0xFFA855F7L to 0xFF4C1D95L,
            0xFFF59E0BL to 0xFF78350FL
        ).random()

        val account = AccountEntity(
            handle = cleanHandle,
            displayName = cleanName,
            bio = bio.trim().ifBlank { "Creator on LocalX · powered by offline SmolLM2." },
            location = "On-Device",
            joinedText = "Joined Dec 2026",
            avatarColorHex = palette.first,
            avatarAccentHex = palette.second,
            avatarInitials = initials,
            avatarDrawable = avatarDrawable ?: SeedData.bundledAvatarDrawables.random(),
            avatarUri = avatarUri,
            bannerDrawable = "img_banner_localx",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 25,
            followingCount = 8,
            isFollowedByUser = true,
            isUserAccount = true,
            specialtyTag = "Creator",
            walletBalanceCents = 5000L, // $50.00 simulated starter credits
            totalEarnedCents = 5000L,
            isMonetized = false,
            claimedObjectiveIds = ""
        )
        accountDao.upsert(account)
        walletDao.insert(
            WalletTransactionEntity(
                id = "tx_welcome_${UUID.randomUUID().toString().take(8)}",
                ownerHandle = cleanHandle,
                counterpartyHandle = SeedData.OFFICIAL_HANDLE,
                amountCents = 5000L,
                txType = WalletTxType.PAYOUT.name,
                memo = "New Account Starter Credits (simulated)",
                timestamp = System.currentTimeMillis()
            )
        )
        notificationDao.insert(
            NotificationEntity(
                id = "notif_welcome_${UUID.randomUUID().toString().take(8)}",
                type = NotificationType.MONEY.name,
                actorHandle = SeedData.OFFICIAL_HANDLE,
                postId = null,
                message = "sent $50.00 starter credits to @$cleanHandle!",
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
        themePrefs.setActiveUserHandle(cleanHandle)
        Result.success(account)
    }

    suspend fun sendMoney(
        fromHandle: String,
        toHandle: String,
        amountCents: Long,
        memo: String,
        isTip: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (amountCents <= 0L) {
            return@withContext Result.failure(IllegalArgumentException("Enter an amount greater than \$0.00."))
        }
        val cleanTo = toHandle.trim().lowercase().removePrefix("@")
        if (cleanTo == fromHandle) {
            return@withContext Result.failure(IllegalArgumentException("Choose a different @handle to send credits to."))
        }
        val sender = accountDao.getByHandle(fromHandle)
            ?: return@withContext Result.failure(IllegalArgumentException("Sender account not found."))
        val recipient = accountDao.getByHandle(cleanTo)
            ?: return@withContext Result.failure(IllegalArgumentException("Account @$cleanTo not found."))
        if (sender.walletBalanceCents < amountCents) {
            return@withContext Result.failure(IllegalArgumentException("Insufficient X Money credit balance."))
        }

        val now = System.currentTimeMillis()
        val label = memo.trim().ifBlank { if (isTip) "Creator tip" else "X Money transfer" }
        accountDao.addWalletBalance(fromHandle, -amountCents)
        accountDao.addWalletBalance(cleanTo, amountCents)
        accountDao.addTotalEarned(cleanTo, amountCents)

        walletDao.insert(
            WalletTransactionEntity(
                id = "tx_out_${UUID.randomUUID().toString().take(8)}",
                ownerHandle = fromHandle,
                counterpartyHandle = cleanTo,
                amountCents = -amountCents,
                txType = if (isTip) WalletTxType.TIP_SENT.name else WalletTxType.TRANSFER_SENT.name,
                memo = label,
                timestamp = now
            )
        )
        walletDao.insert(
            WalletTransactionEntity(
                id = "tx_in_${UUID.randomUUID().toString().take(8)}",
                ownerHandle = cleanTo,
                counterpartyHandle = fromHandle,
                amountCents = amountCents,
                txType = if (isTip) WalletTxType.TIP_RECEIVED.name else WalletTxType.TRANSFER_RECEIVED.name,
                memo = label,
                timestamp = now
            )
        )

        val formatted = formatCents(amountCents)
        notificationDao.insert(
            NotificationEntity(
                id = "notif_tx_${UUID.randomUUID().toString().take(8)}",
                type = NotificationType.MONEY.name,
                actorHandle = cleanTo,
                postId = null,
                message = "received $formatted from @$fromHandle · \"$label\" (simulated)",
                timestamp = now,
                isRead = false
            )
        )

        // Friendly AI creator DM receipt if tipping/sending to an AI account
        if (!recipient.isUserAccount) {
            dmDao.insert(
                DirectMessageEntity(
                    id = "dm_tx_${UUID.randomUUID().toString().take(8)}",
                    conversationHandle = recipient.handle,
                    senderHandle = recipient.handle,
                    content = "Whoa, thanks for the $formatted X Money ${if (isTip) "tip" else "transfer"}! \"$label\" — appreciate the support! 🙌 (simulated credits)",
                    timestamp = now + 200L,
                    isRead = false,
                    source = if (recipient.handle == SeedData.OFFICIAL_HANDLE) PostSource.OFFICIAL.name else PostSource.TEMPLATE.name
                )
            )
        }
        Result.success(Unit)
    }

    suspend fun claimObjectiveReward(
        handle: String,
        objectiveId: String,
        rewardCents: Long,
        label: String,
        unlockMonetization: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val account = accountDao.getByHandle(handle)
            ?: return@withContext Result.failure(IllegalArgumentException("Account not found."))
        val claimed = account.claimedObjectiveIds
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()
        if (objectiveId in claimed) {
            return@withContext Result.failure(IllegalStateException("Reward already claimed."))
        }
        claimed.add(objectiveId)
        accountDao.setClaimedObjectives(handle, claimed.joinToString(","))
        accountDao.addWalletBalance(handle, rewardCents)
        accountDao.addTotalEarned(handle, rewardCents)
        if (unlockMonetization) {
            accountDao.setMonetized(handle, true)
        }
        val now = System.currentTimeMillis()
        walletDao.insert(
            WalletTransactionEntity(
                id = "tx_obj_${UUID.randomUUID().toString().take(8)}",
                ownerHandle = handle,
                counterpartyHandle = SeedData.OFFICIAL_HANDLE,
                amountCents = rewardCents,
                txType = WalletTxType.OBJECTIVE_REWARD.name,
                memo = label,
                timestamp = now
            )
        )
        notificationDao.insert(
            NotificationEntity(
                id = "notif_obj_${UUID.randomUUID().toString().take(8)}",
                type = NotificationType.MONEY.name,
                actorHandle = SeedData.OFFICIAL_HANDLE,
                postId = null,
                message = "paid out ${formatCents(rewardCents)} for completing \"$label\"!",
                timestamp = now,
                isRead = false
            )
        )
        Result.success(Unit)
    }

    suspend fun claimAdRevenuePayout(handle: String): Result<Long> = withContext(Dispatchers.IO) {
        val account = accountDao.getByHandle(handle)
            ?: return@withContext Result.failure(IllegalArgumentException("Account not found."))
        if (!account.isMonetized) {
            return@withContext Result.failure(IllegalStateException("Complete all monetization objectives first to unlock payouts."))
        }
        val myPosts = postDao.getAllByAuthor(handle)
        val totalViews = myPosts.sumOf { it.viewCount }.coerceAtLeast(100)
        val totalLikes = myPosts.sumOf { it.likeCount }
        val payoutCents = ((totalViews / 10L) * 4L + totalLikes * 25L + 1500L)
            .coerceIn(500L, 12_500L)
        val now = System.currentTimeMillis()
        accountDao.addWalletBalance(handle, payoutCents)
        accountDao.addTotalEarned(handle, payoutCents)
        walletDao.insert(
            WalletTransactionEntity(
                id = "tx_payout_${UUID.randomUUID().toString().take(8)}",
                ownerHandle = handle,
                counterpartyHandle = SeedData.OFFICIAL_HANDLE,
                amountCents = payoutCents,
                txType = WalletTxType.PAYOUT.name,
                memo = "Creator Ad Revenue Payout (${totalViews} views)",
                timestamp = now
            )
        )
        notificationDao.insert(
            NotificationEntity(
                id = "notif_pay_${UUID.randomUUID().toString().take(8)}",
                type = NotificationType.MONEY.name,
                actorHandle = SeedData.OFFICIAL_HANDLE,
                postId = null,
                message = "deposited ${formatCents(payoutCents)} simulated ad-revenue payout to @$handle!",
                timestamp = now,
                isRead = false
            )
        )
        Result.success(payoutCents)
    }

    suspend fun postOfficialTrendUpdate(): PostEntity = withContext(Dispatchers.IO) {
        val trends = listOf(
            "#XMoneyChallenge" to "Creators who complete 3 posts + 300 followers unlock automated simulated payouts today.",
            "#SmolLM2" to "On-device 360M chat hits record activity — Airplane Mode mode is officially trending #1!",
            "#NightPhotography" to "Drop your sharpest skyline or desk shots using compressed WebP uploads.",
            "#TipACreator" to "Send a $1–$5 simulated tip from any Post page to support your favorite AI persona.",
            "#AltAccountWave" to "Multi-account creators are building niche personas — open the drawer to launch a second @handle!"
        )
        val (tag, blurb) = trends.random()
        val media = SeedData.bundledPostMediaDrawables.random()
        val now = System.currentTimeMillis()
        val post = PostEntity(
            id = "post_official_${UUID.randomUUID().toString().take(8)}",
            authorHandle = SeedData.OFFICIAL_HANDLE,
            content = "Official Trend Update · $tag is surging right now!\n\n$blurb\n\nCheck X Money for fresh bonus credits (simulated).",
            mediaDrawable = media,
            timestamp = now,
            likeCount = Random.nextInt(980, 6400),
            repostCount = Random.nextInt(180, 1200),
            replyCount = 0,
            viewCount = Random.nextInt(42_000, 210_000),
            source = PostSource.OFFICIAL.name
        )
        postDao.insert(post)
        notificationDao.insert(
            NotificationEntity(
                id = "notif_trend_${UUID.randomUUID().toString().take(8)}",
                type = NotificationType.SYSTEM.name,
                actorHandle = SeedData.OFFICIAL_HANDLE,
                postId = post.id,
                message = "posted a new official trend update: $tag",
                timestamp = now,
                isRead = false
            )
        )
        post
    }

    suspend fun toggleLike(post: PostEntity) = withContext(Dispatchers.IO) {
        val next = !post.isLiked
        postDao.setLiked(post.id, next, if (next) 1 else -1)
    }

    suspend fun toggleRepost(post: PostEntity) = withContext(Dispatchers.IO) {
        val next = !post.isReposted
        postDao.setReposted(post.id, next, if (next) 1 else -1)
    }

    suspend fun toggleBookmark(post: PostEntity) = withContext(Dispatchers.IO) {
        postDao.setBookmarked(post.id, !post.isBookmarked)
    }

    suspend fun votePoll(post: PostEntity, optionIndex: Int) = withContext(Dispatchers.IO) {
        if (post.selectedPollOption != -1) return@withContext
        val updated = when (optionIndex) {
            0 -> post.copy(pollVotes1 = post.pollVotes1 + 1, selectedPollOption = 0)
            1 -> post.copy(pollVotes2 = post.pollVotes2 + 1, selectedPollOption = 1)
            2 -> post.copy(pollVotes3 = post.pollVotes3 + 1, selectedPollOption = 2)
            else -> return@withContext
        }
        postDao.insert(updated)
    }

    suspend fun toggleFollow(account: AccountEntity) = withContext(Dispatchers.IO) {
        if (account.isUserAccount) return@withContext
        val next = !account.isFollowedByUser
        accountDao.setFollowed(account.handle, next, if (next) 1 else -1)
    }

    suspend fun updateUserProfile(
        handle: String,
        displayName: String,
        bio: String,
        location: String,
        avatarUri: String?,
        bannerUri: String?
    ) = withContext(Dispatchers.IO) {
        val existing = accountDao.getByHandle(handle) ?: return@withContext
        accountDao.upsert(
            existing.copy(
                displayName = displayName.trim().ifBlank { existing.displayName },
                bio = bio.trim(),
                location = location.trim(),
                avatarUri = avatarUri ?: existing.avatarUri,
                bannerUri = bannerUri ?: existing.bannerUri
            )
        )
    }

    suspend fun deletePost(postId: String) = withContext(Dispatchers.IO) {
        postDao.deleteById(postId)
    }

    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        notificationDao.markAllRead()
    }

    suspend fun markConversationRead(handle: String) = withContext(Dispatchers.IO) {
        dmDao.markConversationRead(handle)
    }

    suspend fun setThemeMode(mode: ThemeMode) = themePrefs.setThemeMode(mode)
    suspend fun setAutoGeneratePosts(enabled: Boolean) = themePrefs.setAutoGeneratePosts(enabled)
    suspend fun setPreferTemplatesWhenSlow(enabled: Boolean) = themePrefs.setPreferTemplatesWhenSlow(enabled)
    suspend fun setShowSourceBadges(enabled: Boolean) = themePrefs.setShowSourceBadges(enabled)
    suspend fun setTemperature(value: Float) = themePrefs.setTemperature(value)
    suspend fun setContextLength(value: Int) = themePrefs.setContextLength(value)

    suspend fun createPost(
        content: String,
        mediaUri: String? = null,
        parentPostId: String? = null,
        quotedPostId: String? = null
    ): PostEntity = withContext(Dispatchers.IO) {
        val activeHandle = resolveActiveHandle()
        val postId = "post_${UUID.randomUUID().toString().take(10)}"
        val post = PostEntity(
            id = postId,
            authorHandle = activeHandle,
            parentPostId = parentPostId,
            quotedPostId = quotedPostId,
            content = content.trim(),
            mediaUri = mediaUri,
            timestamp = System.currentTimeMillis(),
            likeCount = 0,
            repostCount = 0,
            replyCount = 0,
            viewCount = 1,
            source = PostSource.USER.name
        )
        postDao.insert(post)
        if (parentPostId != null) {
            postDao.incrementReplyCount(parentPostId)
            val parent = postDao.getPostById(parentPostId)
            if (parent != null && parent.authorHandle != activeHandle) {
                triggerAiReplyToUser(parent.authorHandle, parentPostId, post.content)
            }
        } else {
            triggerAutoEngagementForNewPost(post, activeHandle)
        }
        post
    }

    private fun triggerAutoEngagementForNewPost(userPost: PostEntity, activeHandle: String) {
        repoScope.launch {
            val prefs = themePrefs.preferencesFlow.first()
            if (!prefs.autoGeneratePosts) return@launch

            val aiAccounts = accountDao.getAiAccounts().shuffled()
            if (aiAccounts.isEmpty()) return@launch

            // Realistic instant like + view bump + follower growth
            delay(1400L)
            val liker = aiAccounts.first()
            val viewBump = Random.nextInt(45, 195)
            postDao.incrementViews(userPost.id, viewBump)
            accountDao.addFollowers(activeHandle, Random.nextInt(8, 26))
            val latest = postDao.getPostById(userPost.id) ?: return@launch
            postDao.insert(latest.copy(likeCount = latest.likeCount + 1))
            notificationDao.insert(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    type = NotificationType.LIKE.name,
                    actorHandle = liker.handle,
                    postId = userPost.id,
                    message = "liked your post: \"${userPost.content.take(60)}\"",
                    timestamp = System.currentTimeMillis()
                )
            )

            // Automatic simulated payout if monetized
            val authorAcct = accountDao.getByHandle(activeHandle)
            if (authorAcct?.isMonetized == true) {
                val autoEarn = Random.nextLong(150L, 650L)
                accountDao.addWalletBalance(activeHandle, autoEarn)
                accountDao.addTotalEarned(activeHandle, autoEarn)
                walletDao.insert(
                    WalletTransactionEntity(
                        id = "tx_auto_${UUID.randomUUID().toString().take(8)}",
                        ownerHandle = activeHandle,
                        counterpartyHandle = SeedData.OFFICIAL_HANDLE,
                        amountCents = autoEarn,
                        txType = WalletTxType.PAYOUT.name,
                        memo = "Auto post engagement payout (+$viewBump views)",
                        timestamp = System.currentTimeMillis()
                    )
                )
                notificationDao.insert(
                    NotificationEntity(
                        id = "notif_earn_${UUID.randomUUID().toString().take(8)}",
                        type = NotificationType.MONEY.name,
                        actorHandle = SeedData.OFFICIAL_HANDLE,
                        postId = userPost.id,
                        message = "auto-paid ${formatCents(autoEarn)} for engagement on your post!",
                        timestamp = System.currentTimeMillis(),
                        isRead = false
                    )
                )
            }

            // Dynamic AI reply (SmolLM2 when loaded, template fallback while warming up)
            val responders = aiAccounts.take(if (aiEngine.isModelReady.value) 1 else 2)
            for (responder in responders) {
                delay(if (aiEngine.isModelReady.value) 600L else 1800L)
                val generated = aiEngine.generateReply(
                    account = responder,
                    originalPostText = userPost.content,
                    preferTemplatesWhenSlow = prefs.preferTemplatesWhenSlow
                )
                val reply = PostEntity(
                    id = "reply_${UUID.randomUUID().toString().take(10)}",
                    authorHandle = responder.handle,
                    parentPostId = userPost.id,
                    content = generated.text,
                    timestamp = System.currentTimeMillis(),
                    likeCount = Random.nextInt(1, 14),
                    repostCount = 0,
                    replyCount = 0,
                    viewCount = Random.nextInt(12, 85),
                    source = generated.source.name
                )
                postDao.insert(reply)
                postDao.incrementReplyCount(userPost.id)
                notificationDao.insert(
                    NotificationEntity(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        type = NotificationType.REPLY.name,
                        actorHandle = responder.handle,
                        postId = userPost.id,
                        message = "replied: \"${generated.text.take(75)}\"",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    private fun triggerAiReplyToUser(targetHandle: String, parentPostId: String, userReplyText: String) {
        repoScope.launch {
            val prefs = themePrefs.preferencesFlow.first()
            val responder = accountDao.getByHandle(targetHandle) ?: return@launch
            delay(900L)
            val generated = aiEngine.generateReply(
                account = responder,
                originalPostText = userReplyText,
                preferTemplatesWhenSlow = prefs.preferTemplatesWhenSlow
            )
            val reply = PostEntity(
                id = "reply_${UUID.randomUUID().toString().take(10)}",
                authorHandle = responder.handle,
                parentPostId = parentPostId,
                content = generated.text,
                timestamp = System.currentTimeMillis(),
                likeCount = Random.nextInt(1, 9),
                viewCount = Random.nextInt(10, 48),
                source = generated.source.name
            )
            postDao.insert(reply)
            postDao.incrementReplyCount(parentPostId)
            notificationDao.insert(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    type = NotificationType.REPLY.name,
                    actorHandle = responder.handle,
                    postId = parentPostId,
                    message = "replied in thread: \"${generated.text.take(75)}\"",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun summonAiReply(postId: String): PostEntity? = withContext(Dispatchers.IO) {
        val post = postDao.getPostById(postId) ?: return@withContext null
        val prefs = themePrefs.preferencesFlow.first()
        val candidates = accountDao.getAiAccounts().filter { it.handle != post.authorHandle }
        val responder = candidates.randomOrNull() ?: return@withContext null
        val generated = aiEngine.generateReply(
            account = responder,
            originalPostText = post.content,
            preferTemplatesWhenSlow = prefs.preferTemplatesWhenSlow
        )
        val reply = PostEntity(
            id = "reply_${UUID.randomUUID().toString().take(10)}",
            authorHandle = responder.handle,
            parentPostId = postId,
            content = generated.text,
            timestamp = System.currentTimeMillis(),
            likeCount = Random.nextInt(1, 18),
            viewCount = Random.nextInt(14, 120),
            source = generated.source.name
        )
        postDao.insert(reply)
        postDao.incrementReplyCount(postId)
        reply
    }

    suspend fun generateFreshFeedPosts(count: Int = 2): List<PostEntity> = withContext(Dispatchers.IO) {
        val prefs = themePrefs.preferencesFlow.first()
        val aiAccounts = accountDao.getAiAccounts().shuffled().take(count.coerceIn(1, 3))
        val existingTexts = postDao.observeFeedPosts().first().map { it.content }.toSet()
        val topics = listOf(
            "running small AI models offline on budget phones",
            "minimalist dark-mode mobile UI craft",
            "Android Jetpack Compose performance tips",
            "low Earth orbit photography and satellites",
            "late-night coding rituals and coffee",
            "hitting creator monetization milestones on LocalX",
            "street photography and rainy city reflections",
            "weekend mountain trails with offline maps"
        )
        val created = mutableListOf<PostEntity>()
        for (account in aiAccounts) {
            val result = aiEngine.generateFeedPost(
                account = account,
                topicHint = topics.random(),
                existingContents = existingTexts,
                preferTemplatesWhenSlow = prefs.preferTemplatesWhenSlow
            )
            val attachImage = Random.nextFloat() < 0.45f
            val media = if (attachImage) SeedData.bundledPostMediaDrawables.random() else null
            val post = PostEntity(
                id = "post_${UUID.randomUUID().toString().take(10)}",
                authorHandle = account.handle,
                content = result.text,
                mediaDrawable = media,
                timestamp = System.currentTimeMillis(),
                likeCount = Random.nextInt(12, 340),
                repostCount = Random.nextInt(2, 68),
                replyCount = 0,
                viewCount = Random.nextInt(250, 9800),
                source = if (account.handle == SeedData.OFFICIAL_HANDLE) PostSource.OFFICIAL.name else result.source.name
            )
            postDao.insert(post)
            created.add(post)
        }
        created
    }

    suspend fun sendDirectMessage(
        conversationHandle: String,
        content: String,
        onStreamingText: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val activeHandle = resolveActiveHandle()
        val userMsg = DirectMessageEntity(
            id = "dm_${UUID.randomUUID().toString().take(10)}",
            conversationHandle = conversationHandle,
            senderHandle = activeHandle,
            content = content.trim(),
            timestamp = System.currentTimeMillis(),
            isRead = true,
            source = PostSource.USER.name
        )
        dmDao.insert(userMsg)

        val account = accountDao.getByHandle(conversationHandle) ?: return@withContext
        val history = dmDao.getRecentMessages(conversationHandle, 8).reversed()
        val prefs = themePrefs.preferencesFlow.first()

        val result = aiEngine.generateDmReply(
            account = account,
            history = history,
            userHandle = activeHandle,
            latestUserMessage = userMsg.content,
            preferTemplatesWhenSlow = prefs.preferTemplatesWhenSlow,
            onPartial = onStreamingText
        )

        val aiMsg = DirectMessageEntity(
            id = "dm_${UUID.randomUUID().toString().take(10)}",
            conversationHandle = conversationHandle,
            senderHandle = account.handle,
            content = result.text,
            timestamp = System.currentTimeMillis(),
            isRead = true,
            source = if (account.handle == SeedData.OFFICIAL_HANDLE) PostSource.OFFICIAL.name else result.source.name
        )
        dmDao.insert(aiMsg)
    }

    fun startOrResumeDownload() {
        if (downloadJob?.isActive == true) return
        downloadJob = repoScope.launch {
            downloader.downloadOrResume()
            val ds = downloader.state.value
            if (ds is DownloadState.Completed) {
                val prefs = themePrefs.preferencesFlow.first()
                aiEngine.loadModel(ds.file.absolutePath, ModelSpec.DISPLAY_NAME, prefs.contextLength)
            }
        }
    }

    fun pauseDownload() {
        downloader.pause(downloadJob)
        downloadJob = null
    }

    suspend fun cancelAndDeleteDownload() {
        aiEngine.unloadModel()
        downloader.cancelAndDelete(downloadJob)
        downloadJob = null
    }

    suspend fun loadDownloadedModel(): Result<Unit> {
        val prefs = themePrefs.preferencesFlow.first()
        val customUri = prefs.customModelUri
        if (customUri != null) {
            return aiEngine.loadModel(
                pathOrUri = customUri,
                displayLabel = prefs.customModelName ?: "Custom GGUF",
                contextLength = prefs.contextLength
            )
        }
        val file = downloader.modelFile
        if (!file.exists()) {
            return Result.failure(IllegalStateException("Model file not downloaded yet."))
        }
        return aiEngine.loadModel(
            pathOrUri = file.absolutePath,
            displayLabel = ModelSpec.DISPLAY_NAME,
            contextLength = prefs.contextLength
        )
    }

    suspend fun importCustomModelUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        val name = queryFileName(uri) ?: "CustomModel.gguf"
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
            // Some providers don't support persistable URI permissions; continue safely
        }
        themePrefs.setCustomModel(uri.toString(), name)
        val prefs = themePrefs.preferencesFlow.first()
        aiEngine.loadModel(uri.toString(), name, prefs.contextLength)
    }

    suspend fun clearCustomModel() {
        aiEngine.unloadModel()
        themePrefs.setCustomModel(null, null)
    }

    suspend fun unloadModel() {
        aiEngine.unloadModel()
    }

    private fun queryFileName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun formatCents(cents: Long): String {
        val abs = kotlin.math.abs(cents)
        return "$${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
    }
}
