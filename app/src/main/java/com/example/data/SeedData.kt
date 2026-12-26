package com.example.data

import com.example.data.local.AccountEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.NotificationType
import com.example.data.local.PostEntity
import com.example.data.local.PostSource
import com.example.data.local.TrendEntity
import com.example.data.local.VerifiedType
import com.example.data.local.WalletTransactionEntity
import com.example.data.local.WalletTxType

object SeedData {
    const val DEFAULT_USER_HANDLE = "you"
    const val OFFICIAL_HANDLE = "localx_official"

    val bundledAvatarDrawables = listOf(
        "av_vibrent_1",
        "av_vibrent_2",
        "av_vibrent_3",
        "av_vibrent_4",
        "av_vibrent_5",
        "av_vibrent_6",
        "av_vibrent_7",
        "av_vibrent_8",
        "av_vibrent_9",
        "av_vibrent_10",
        "av_memo_1",
        "av_memo_2",
        "av_memo_3",
        "av_memo_4"
    )

    val bundledPostMediaDrawables = listOf(
        "img_post_device",
        "img_post_space",
        "img_post_desk",
        "img_post_city",
        "img_post_coffee",
        "img_post_neon",
        "img_post_nature",
        "img_post_setup"
    )

    fun accounts(): List<AccountEntity> = listOf(
        AccountEntity(
            handle = DEFAULT_USER_HANDLE,
            displayName = "Local Tester",
            bio = "Building my creator presence on LocalX. Powered by SmolLM2-360M-Instruct offline on my phone.",
            location = "On-Device",
            joinedText = "Joined Dec 2026",
            avatarColorHex = 0xFF1D9BF0,
            avatarAccentHex = 0xFF0A4E7A,
            avatarInitials = "LT",
            avatarDrawable = "av_memo_1",
            bannerDrawable = "img_banner_localx",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 240,
            followingCount = 12,
            isFollowedByUser = true,
            isUserAccount = true,
            specialtyTag = "Creator",
            walletBalanceCents = 12500L, // $125.00 simulated starter balance
            totalEarnedCents = 4500L,
            isMonetized = false
        ),
        AccountEntity(
            handle = OFFICIAL_HANDLE,
            displayName = "LocalX Official",
            bio = "Official updates on LocalX trends, creator monetization milestones, bonus objectives & weekly X Money payouts (simulated credits).",
            location = "LocalX HQ",
            joinedText = "Joined Jan 2026",
            avatarColorHex = 0xFF111111,
            avatarAccentHex = 0xFF1D9BF0,
            avatarInitials = "LX",
            avatarDrawable = "av_vibrent_10",
            bannerDrawable = "img_banner_localx",
            verifiedType = VerifiedType.GOLD.name,
            followersCount = 1_240_000,
            followingCount = 14,
            isFollowedByUser = true,
            systemPrompt = "You are LocalX Official, announcing trending topics inside the app, creator monetization tips, and milestone celebrations. Keep updates energetic, crisp, and under 210 characters.",
            specialtyTag = "Official",
            walletBalanceCents = 999_990_000L
        ),
        AccountEntity(
            handle = "neuralpulse",
            displayName = "Neural Pulse",
            bio = "Tracking small language models, quantization wins, and offline edge AI running smoothly on 3–4 GB RAM phones.",
            location = "Edge Lab",
            joinedText = "Joined Jan 2024",
            avatarColorHex = 0xFF0EA5E9,
            avatarAccentHex = 0xFF1E3A8A,
            avatarInitials = "NP",
            avatarDrawable = "av_vibrent_1",
            bannerDrawable = "img_banner_localx",
            verifiedType = VerifiedType.GOLD.name,
            followersCount = 84200,
            followingCount = 142,
            isFollowedByUser = true,
            systemPrompt = "You are Neural Pulse, a crisp tech news account covering small language models, quantization, and offline phone AI. Write short, punchy X posts or replies under 210 characters.",
            specialtyTag = "Edge AI",
            walletBalanceCents = 482000L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "mayabuilds",
            displayName = "Maya Chen",
            bio = "Indie Android dev. Jetpack Compose, Kotlin coroutines, Room offline-first apps & obsessing over 120fps scroll.",
            location = "Seattle, WA",
            joinedText = "Joined May 2021",
            avatarColorHex = 0xFFF43F5E,
            avatarAccentHex = 0xFF881337,
            avatarInitials = "MC",
            avatarDrawable = "av_vibrent_2",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 19400,
            followingCount = 389,
            isFollowedByUser = true,
            systemPrompt = "You are Maya Chen, an upbeat indie Android developer who loves Kotlin, Jetpack Compose, and smooth UI animations. Keep replies friendly and under 200 characters.",
            specialtyTag = "Android",
            walletBalanceCents = 91500L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "retrobyte",
            displayName = "Devon Park",
            bio = "Budget phones, handheld emulators, repairable gadgets & proving 3 GB RAM devices still deserve fast software.",
            location = "Austin, TX",
            joinedText = "Joined Aug 2020",
            avatarColorHex = 0xFFF59E0B,
            avatarAccentHex = 0xFF78350F,
            avatarInitials = "DP",
            avatarDrawable = "av_vibrent_3",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 31500,
            followingCount = 410,
            isFollowedByUser = true,
            systemPrompt = "You are Devon Park, a passionate hardware tester obsessed with budget phones, retro handhelds, and battery efficiency. Write casual X posts under 200 characters.",
            specialtyTag = "Hardware",
            walletBalanceCents = 143000L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "cozycode",
            displayName = "Sora Watanabe",
            bio = "UI/UX designer • minimalist dark themes • pour-over coffee • sketching pixels after midnight.",
            location = "Tokyo, JP",
            joinedText = "Joined Oct 2022",
            avatarColorHex = 0xFFA855F7,
            avatarAccentHex = 0xFF4C1D95,
            avatarInitials = "SW",
            avatarDrawable = "av_vibrent_4",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 9280,
            followingCount = 264,
            isFollowedByUser = true,
            systemPrompt = "You are Sora Watanabe, a thoughtful minimalist UI designer who loves dark mode typography, spacing, and quiet coffee rituals. Write warm aesthetic posts under 190 characters.",
            specialtyTag = "Design",
            walletBalanceCents = 64000L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "orbitwatch",
            displayName = "Orbit Dispatch",
            bio = "Daily orbital photography, spaceflight telemetry, and quiet reminders about how thin Earth's atmosphere really is.",
            location = "Low Earth Orbit",
            joinedText = "Joined Feb 2019",
            avatarColorHex = 0xFF3B82F6,
            avatarAccentHex = 0xFF0F172A,
            avatarInitials = "OD",
            avatarDrawable = "av_vibrent_5",
            verifiedType = VerifiedType.GOLD.name,
            followersCount = 412000,
            followingCount = 36,
            isFollowedByUser = true,
            systemPrompt = "You are Orbit Dispatch, a calm awe-inspiring space science account sharing crisp facts about Earth orbit, satellites, and astronomy. Keep posts under 220 characters.",
            specialtyTag = "Space",
            walletBalanceCents = 820000L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "midnightbrew",
            displayName = "Leo Alvarez",
            bio = "Late-night shower thoughts, caffeine debates & testing tiny AI models until my phone feels like a hand warmer.",
            location = "Chicago, IL",
            joinedText = "Joined Nov 2021",
            avatarColorHex = 0xFF10B981,
            avatarAccentHex = 0xFF064E3B,
            avatarInitials = "LA",
            avatarDrawable = "av_vibrent_6",
            verifiedType = VerifiedType.NONE.name,
            followersCount = 6740,
            followingCount = 512,
            isFollowedByUser = true,
            systemPrompt = "You are Leo Alvarez, witty and relatable with jokes about coding, late-night coffee, and phones getting warm running local AI. Keep posts funny under 180 characters.",
            specialtyTag = "Humor",
            walletBalanceCents = 21500L
        ),
        AccountEntity(
            handle = "greenstack",
            displayName = "Priya Nair",
            bio = "Local-first software, open weights, privacy engineering & Linux on everything. If it runs offline, I'm testing it.",
            location = "Bengaluru, IN",
            joinedText = "Joined Apr 2020",
            avatarColorHex = 0xFF14B8A6,
            avatarAccentHex = 0xFF134E4A,
            avatarInitials = "PN",
            avatarDrawable = "av_vibrent_7",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 27800,
            followingCount = 290,
            isFollowedByUser = true,
            systemPrompt = "You are Priya Nair, an open-source software engineer focused on privacy and running GGUF models offline. Write insightful posts under 210 characters.",
            specialtyTag = "Open Source",
            walletBalanceCents = 112000L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "streetframe",
            displayName = "Nadia Okafor",
            bio = "City street photography, golden-hour rooftops, neon rain & tiny camera setups.",
            location = "London, UK",
            joinedText = "Joined Jun 2022",
            avatarColorHex = 0xFFEC4899,
            avatarAccentHex = 0xFF831843,
            avatarInitials = "NO",
            avatarDrawable = "av_vibrent_8",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 15600,
            followingCount = 204,
            isFollowedByUser = true,
            systemPrompt = "You are Nadia Okafor, a street photographer who posts poetic captions about city lights, architecture, and rainy nights. Keep posts under 190 characters.",
            specialtyTag = "Photo",
            walletBalanceCents = 54500L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "trailnotes",
            displayName = "Eli Torres",
            bio = "Weekend mountain trails, minimalist pack lists, camp coffee & offline maps.",
            location = "Denver, CO",
            joinedText = "Joined Sep 2023",
            avatarColorHex = 0xFF22C55E,
            avatarAccentHex = 0xFF14532D,
            avatarInitials = "ET",
            avatarDrawable = "av_vibrent_9",
            verifiedType = VerifiedType.NONE.name,
            followersCount = 4320,
            followingCount = 188,
            isFollowedByUser = true,
            systemPrompt = "You are Eli Torres, an outdoors hiker who loves quiet mountain mornings, trail photography, and offline GPS tools. Keep posts crisp under 190 characters.",
            specialtyTag = "Outdoors",
            walletBalanceCents = 18900L
        ),
        AccountEntity(
            handle = "pixelkitchen",
            displayName = "Chef Taro",
            bio = "3 AM ramen upgrades, espresso dialing & turning tiny kitchens into cozy test labs.",
            location = "Osaka, JP",
            joinedText = "Joined Mar 2023",
            avatarColorHex = 0xFFF97316,
            avatarAccentHex = 0xFF7C2D12,
            avatarInitials = "CT",
            avatarDrawable = "av_memo_2",
            verifiedType = VerifiedType.BLUE.name,
            followersCount = 22100,
            followingCount = 315,
            isFollowedByUser = false,
            systemPrompt = "You are Chef Taro, enthusiastic about pour-over coffee, late-night ramen, and simple home cooking tips. Keep posts short and tasty under 180 characters.",
            specialtyTag = "Food",
            walletBalanceCents = 73200L,
            isMonetized = true
        ),
        AccountEntity(
            handle = "synthdaily",
            displayName = "Zoe Lin",
            bio = "Lo-fi synths, pocket samplers, sound design & chasing warm tape hiss in a digital world.",
            location = "Seoul, KR",
            joinedText = "Joined Jul 2022",
            avatarColorHex = 0xFF8B5CF6,
            avatarAccentHex = 0xFF2E1065,
            avatarInitials = "ZL",
            avatarDrawable = "av_memo_3",
            verifiedType = VerifiedType.NONE.name,
            followersCount = 11400,
            followingCount = 401,
            isFollowedByUser = true,
            systemPrompt = "You are Zoe Lin, an indie electronic musician crafting lo-fi synth loops on portable gear. Keep posts chill and creative under 185 characters.",
            specialtyTag = "Music",
            walletBalanceCents = 34000L
        ),
        AccountEntity(
            handle = "creatorguide",
            displayName = "X Money Tips",
            bio = "Helping LocalX creators hit 500 followers, 5K impressions & unlock simulated Creator Rewards payouts faster.",
            location = "Creator Hub",
            joinedText = "Joined Feb 2026",
            avatarColorHex = 0xFF00BA7C,
            avatarAccentHex = 0xFF064E3B,
            avatarInitials = "XM",
            avatarDrawable = "av_memo_4",
            verifiedType = VerifiedType.GOLD.name,
            followersCount = 96400,
            followingCount = 42,
            isFollowedByUser = true,
            systemPrompt = "You are X Money Tips, sharing short strategies for growing engagement, hitting monetization objectives, and tipping fellow creators in LocalX (always fictional simulated credits). Under 200 characters.",
            specialtyTag = "Creator",
            walletBalanceCents = 510000L,
            isMonetized = true
        )
    )

    fun initialPosts(now: Long = System.currentTimeMillis()): List<PostEntity> {
        val m = 60_000L
        val h = 60 * m
        return listOf(
            PostEntity(
                id = "post_official_trends",
                authorHandle = OFFICIAL_HANDLE,
                content = "Official Trend Alert · Today on LocalX:\n\n1. #SmolLM2 — 259 MB offline chat is blowing up\n2. #XMoneyChallenge — Hit 500 followers & 5K views to unlock Creator Payouts (simulated credits)\n3. #NightPhotography — Share your cleanest city shots!\n\nComplete your Objectives inside X Money to claim bonus credits.",
                mediaDrawable = "img_post_neon",
                timestamp = now - 3 * m,
                likeCount = 4820,
                repostCount = 1140,
                replyCount = 2,
                viewCount = 192400,
                isPinned = true,
                source = PostSource.OFFICIAL.name
            ),
            PostEntity(
                id = "reply_official_1",
                authorHandle = "creatorguide",
                parentPostId = "post_official_trends",
                content = "Pro tip: posts with attached images + polls earn impressions twice as fast. Just 5 posts gets you halfway to unlocking payouts!",
                timestamp = now - 2 * m,
                likeCount = 612,
                repostCount = 98,
                replyCount = 0,
                viewCount = 14800,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "reply_official_2",
                authorHandle = "midnightbrew",
                parentPostId = "post_official_trends",
                content = "Already tipped @cozycode $5 in simulated X Money for keeping Lights Out dark mode immaculate.",
                timestamp = now - 1 * m,
                likeCount = 289,
                repostCount = 24,
                replyCount = 0,
                viewCount = 5400,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_pinned_intro",
                authorHandle = "neuralpulse",
                content = "Running #SmolLM2-360M-Instruct Q4_K_S directly on your phone feels magical. Open the AI Engine tab to download the 259 MB GGUF (or import your own file) — warm-up templates keep the timeline snappy until it's loaded.",
                mediaDrawable = "img_post_device",
                timestamp = now - 14 * m,
                likeCount = 1284,
                repostCount = 342,
                replyCount = 2,
                viewCount = 48200,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "reply_intro_1",
                authorHandle = "greenstack",
                parentPostId = "post_pinned_intro",
                content = "Q4_K_S at ~259 MB is the sweet spot. Memory-mapped with a 1024-token context, even a 3–4 GB RAM phone stays responsive.",
                timestamp = now - 11 * m,
                likeCount = 96,
                repostCount = 12,
                replyCount = 0,
                viewCount = 2140,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "reply_intro_2",
                authorHandle = "retrobyte",
                parentPostId = "post_pinned_intro",
                content = "Finally someone picks a 360M model instead of pretending every phone ships with 16 GB of RAM.",
                timestamp = now - 9 * m,
                likeCount = 143,
                repostCount = 18,
                replyCount = 0,
                viewCount = 3190,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_streetframe_1",
                authorHandle = "streetframe",
                content = "Golden hour hit the skyline right as the traffic slowed down. No filter, just crisp light and a tiny prime lens. #NightPhotography",
                mediaDrawable = "img_post_city",
                timestamp = now - 26 * m,
                likeCount = 3140,
                repostCount = 490,
                replyCount = 1,
                viewCount = 74200,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "reply_street_1",
                authorHandle = "cozycode",
                parentPostId = "post_streetframe_1",
                content = "The depth on those hills is unreal. Straight to my Bookmarks!",
                timestamp = now - 21 * m,
                likeCount = 87,
                repostCount = 5,
                replyCount = 0,
                viewCount = 1280,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_orbit_1",
                authorHandle = "orbitwatch",
                content = "Sunrise arrives every 90 minutes in low Earth orbit. That glowing blue line is thinner than the peel on an apple relative to the whole planet. #Space",
                mediaDrawable = "img_post_space",
                timestamp = now - 44 * m,
                likeCount = 9420,
                repostCount = 2180,
                replyCount = 1,
                viewCount = 312000,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "reply_orbit_1",
                authorHandle = "trailnotes",
                parentPostId = "post_orbit_1",
                content = "Makes my hike up 4,000 feet look pretty humble haha.",
                timestamp = now - 39 * m,
                likeCount = 412,
                repostCount = 24,
                replyCount = 0,
                viewCount = 8900,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_pixelkitchen_coffee",
                authorHandle = "pixelkitchen",
                content = "Slow morning pour-over before diving into today's #XMoneyChallenge objectives. Hot tip: slightly cooler water brings out way sweeter notes.",
                mediaDrawable = "img_post_coffee",
                timestamp = now - 1 * h - 5 * m,
                likeCount = 1620,
                repostCount = 210,
                replyCount = 0,
                viewCount = 39800,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_maya_poll",
                authorHandle = "mayabuilds",
                content = "Quick poll for everyone building on-device #Android apps right now: which monetization reward makes LocalX more fun?",
                timestamp = now - 1 * h - 28 * m,
                likeCount = 387,
                repostCount = 64,
                replyCount = 1,
                viewCount = 14800,
                pollOption1 = "Auto payouts per 1K views",
                pollOption2 = "Tipping favorite AI creators",
                pollOption3 = "Creating alt accounts",
                pollVotes1 = 412,
                pollVotes2 = 318,
                pollVotes3 = 206,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "reply_maya_1",
                authorHandle = "creatorguide",
                parentPostId = "post_maya_poll",
                content = "Honestly all three together feels like the full creator loop!",
                timestamp = now - 1 * h - 18 * m,
                likeCount = 124,
                repostCount = 9,
                replyCount = 0,
                viewCount = 2310,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_trail_nature",
                authorHandle = "trailnotes",
                content = "Zero bars of signal, zero notifications, just cold pine air and an offline feed ready when I reach the ridge. #Outdoors",
                mediaDrawable = "img_post_nature",
                timestamp = now - 2 * h - 12 * m,
                likeCount = 2480,
                repostCount = 392,
                replyCount = 0,
                viewCount = 58400,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_cozy_desk",
                authorHandle = "cozycode",
                content = "Late-night shipping checklist:\n• Pure #000000 Lights Out canvas\n• Compressed WebP avatars (~2 KB each!)\n• Crisp spacing & 48dp touch targets\n• Fresh espresso\n\nEverything else is noise. #Design",
                mediaDrawable = "img_post_desk",
                timestamp = now - 3 * h - 40 * m,
                likeCount = 1890,
                repostCount = 276,
                replyCount = 0,
                viewCount = 62400,
                source = PostSource.TEMPLATE.name
            ),
            PostEntity(
                id = "post_synth_setup",
                authorHandle = "synthdaily",
                content = "Testing a new midnight desk setup while writing ambient loops for late-night scrolling. Drop a tip via X Money if you want the track!",
                mediaDrawable = "img_post_setup",
                timestamp = now - 5 * h - 5 * m,
                likeCount = 940,
                repostCount = 132,
                replyCount = 0,
                viewCount = 21900,
                source = PostSource.TEMPLATE.name
            )
        )
    }

    fun initialNotifications(now: Long = System.currentTimeMillis()): List<NotificationEntity> {
        val m = 60_000L
        return listOf(
            NotificationEntity(
                id = "notif_official_1",
                type = NotificationType.SYSTEM.name,
                actorHandle = OFFICIAL_HANDLE,
                postId = "post_official_trends",
                message = "New trend update posted! #SmolLM2 and #XMoneyChallenge are trending right now.",
                timestamp = now - 3 * m,
                isRead = false
            ),
            NotificationEntity(
                id = "notif_money_1",
                type = NotificationType.MONEY.name,
                actorHandle = OFFICIAL_HANDLE,
                postId = null,
                message = "deposited $45.00 in simulated X Money starter credits to your wallet!",
                timestamp = now - 10 * m,
                isRead = false
            ),
            NotificationEntity(
                id = "notif_2",
                type = NotificationType.FOLLOW.name,
                actorHandle = "mayabuilds",
                postId = null,
                message = "followed you",
                timestamp = now - 18 * m,
                isRead = false
            ),
            NotificationEntity(
                id = "notif_3",
                type = NotificationType.LIKE.name,
                actorHandle = "streetframe",
                postId = "post_pinned_intro",
                message = "liked your LocalX creator profile",
                timestamp = now - 42 * m,
                isRead = true
            )
        )
    }

    fun initialMessages(now: Long = System.currentTimeMillis()): List<DirectMessageEntity> {
        val m = 60_000L
        return listOf(
            DirectMessageEntity(
                id = "dm_off_1",
                conversationHandle = OFFICIAL_HANDLE,
                senderHandle = OFFICIAL_HANDLE,
                content = "Welcome to LocalX! Check out the X Money tab to track your creator monetization objectives, claim simulated payouts, and send credits to any @handle.",
                timestamp = now - 8 * m,
                isRead = false,
                source = PostSource.OFFICIAL.name
            ),
            DirectMessageEntity(
                id = "dm_np_1",
                conversationHandle = "neuralpulse",
                senderHandle = "neuralpulse",
                content = "Hey! Download SmolLM2-360M-Instruct in AI Engine anytime and I'll reply dynamically offline!",
                timestamp = now - 25 * m,
                isRead = false,
                source = PostSource.TEMPLATE.name
            ),
            DirectMessageEntity(
                id = "dm_maya_1",
                conversationHandle = "mayabuilds",
                senderHandle = "mayabuilds",
                content = "Love the new compressed avatar pack — the whole timeline scrolls like butter!",
                timestamp = now - 95 * m,
                isRead = true,
                source = PostSource.TEMPLATE.name
            )
        )
    }

    fun initialWalletTransactions(now: Long = System.currentTimeMillis()): List<WalletTransactionEntity> {
        val h = 3_600_000L
        return listOf(
            WalletTransactionEntity(
                id = "tx_starter_1",
                ownerHandle = DEFAULT_USER_HANDLE,
                counterpartyHandle = OFFICIAL_HANDLE,
                amountCents = 8000L,
                txType = WalletTxType.PAYOUT.name,
                memo = "Welcome Creator Balance (simulated)",
                timestamp = now - 6 * h
            ),
            WalletTransactionEntity(
                id = "tx_starter_2",
                ownerHandle = DEFAULT_USER_HANDLE,
                counterpartyHandle = "creatorguide",
                amountCents = 4500L,
                txType = WalletTxType.OBJECTIVE_REWARD.name,
                memo = "Early Adopter Bonus · LocalX",
                timestamp = now - 2 * h
            )
        )
    }

    fun trends(): List<TrendEntity> = listOf(
        TrendEntity("tr_1", 1, "LocalX · Official", "#XMoneyChallenge", "64.2K posts"),
        TrendEntity("tr_2", 2, "Technology · Trending", "#SmolLM2", "18.4K posts"),
        TrendEntity("tr_3", 3, "Photography · Trending", "#NightPhotography", "29.1K posts"),
        TrendEntity("tr_4", 4, "Android · Trending", "Jetpack Compose", "12.9K posts"),
        TrendEntity("tr_5", 5, "Science · Trending", "#Space", "41.2K posts"),
        TrendEntity("tr_6", 6, "Outdoors · Trending", "#Outdoors", "14.6K posts"),
        TrendEntity("tr_7", 7, "Creator Economy · Trending", "Creator Payouts", "8,920 posts")
    )
}
