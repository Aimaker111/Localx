package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class VerifiedType {
    NONE,
    BLUE,
    GOLD
}

enum class PostSource {
    SMOLLM2,
    TEMPLATE,
    USER,
    OFFICIAL
}

enum class NotificationType {
    LIKE,
    REPOST,
    REPLY,
    FOLLOW,
    MENTION,
    SYSTEM,
    MONEY
}

enum class WalletTxType {
    PAYOUT,
    OBJECTIVE_REWARD,
    TIP_SENT,
    TIP_RECEIVED,
    TRANSFER_SENT,
    TRANSFER_RECEIVED
}

enum class ThemeMode {
    LIGHTS_OUT,
    DIM,
    LIGHT
}

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val handle: String,
    val displayName: String,
    val bio: String,
    val location: String = "Local Device",
    val joinedText: String = "Joined March 2025",
    val avatarColorHex: Long,
    val avatarAccentHex: Long,
    val avatarInitials: String,
    val avatarDrawable: String? = null,
    val avatarUri: String? = null,
    val bannerDrawable: String? = null,
    val bannerUri: String? = null,
    val verifiedType: String = VerifiedType.NONE.name,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowedByUser: Boolean = true,
    val isUserAccount: Boolean = false,
    val systemPrompt: String = "",
    val specialtyTag: String = "AI",
    val walletBalanceCents: Long = 0L,
    val totalEarnedCents: Long = 0L,
    val isMonetized: Boolean = false,
    val claimedObjectiveIds: String = ""
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorHandle: String,
    val parentPostId: String? = null,
    val quotedPostId: String? = null,
    val content: String,
    val mediaDrawable: String? = null,
    val mediaUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val likeCount: Int = 0,
    val repostCount: Int = 0,
    val replyCount: Int = 0,
    val viewCount: Int = 0,
    val isLiked: Boolean = false,
    val isReposted: Boolean = false,
    val isBookmarked: Boolean = false,
    val source: String = PostSource.TEMPLATE.name,
    val isPinned: Boolean = false,
    val pollOption1: String? = null,
    val pollOption2: String? = null,
    val pollOption3: String? = null,
    val pollVotes1: Int = 0,
    val pollVotes2: Int = 0,
    val pollVotes3: Int = 0,
    val selectedPollOption: Int = -1
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val actorHandle: String,
    val postId: String? = null,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey val id: String,
    val conversationHandle: String,
    val senderHandle: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val source: String = PostSource.TEMPLATE.name
)

@Entity(tableName = "trends")
data class TrendEntity(
    @PrimaryKey val id: String,
    val rank: Int,
    val category: String,
    val topic: String,
    val postCountText: String
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey val id: String,
    val ownerHandle: String,
    val counterpartyHandle: String,
    val amountCents: Long,
    val txType: String,
    val memo: String,
    val timestamp: Long = System.currentTimeMillis()
)
