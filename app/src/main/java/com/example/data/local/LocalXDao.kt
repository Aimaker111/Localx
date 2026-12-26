package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY isUserAccount DESC, followersCount DESC")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE handle = :handle LIMIT 1")
    suspend fun getByHandle(handle: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE isUserAccount = 0")
    suspend fun getAiAccounts(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE isUserAccount = 1")
    fun observeUserAccounts(): Flow<List<AccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(accounts: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Query("UPDATE accounts SET isFollowedByUser = :followed, followersCount = followersCount + :delta WHERE handle = :handle")
    suspend fun setFollowed(handle: String, followed: Boolean, delta: Int)

    @Query("UPDATE accounts SET followersCount = followersCount + :delta WHERE handle = :handle")
    suspend fun addFollowers(handle: String, delta: Int)

    @Query("UPDATE accounts SET walletBalanceCents = walletBalanceCents + :delta WHERE handle = :handle")
    suspend fun addWalletBalance(handle: String, delta: Long)

    @Query("UPDATE accounts SET totalEarnedCents = totalEarnedCents + :delta WHERE handle = :handle")
    suspend fun addTotalEarned(handle: String, delta: Long)

    @Query("UPDATE accounts SET isMonetized = :monetized WHERE handle = :handle")
    suspend fun setMonetized(handle: String, monetized: Boolean)

    @Query("UPDATE accounts SET claimedObjectiveIds = :claimedIds WHERE handle = :handle")
    suspend fun setClaimedObjectives(handle: String, claimedIds: String)

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int
}

@Dao
interface PostDao {
    @Query("SELECT * FROM posts WHERE parentPostId IS NULL ORDER BY isPinned DESC, timestamp DESC")
    fun observeFeedPosts(): Flow<List<PostEntity>>

    @Query(
        "SELECT p.* FROM posts p INNER JOIN accounts a ON p.authorHandle = a.handle " +
            "WHERE p.parentPostId IS NULL AND (a.isFollowedByUser = 1 OR a.isUserAccount = 1) " +
            "ORDER BY p.isPinned DESC, p.timestamp DESC"
    )
    fun observeFollowingPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE parentPostId = :postId ORDER BY timestamp ASC")
    fun observeReplies(postId: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun observeBookmarked(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE authorHandle = :handle AND parentPostId IS NULL ORDER BY isPinned DESC, timestamp DESC")
    fun observeByAuthor(handle: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE authorHandle = :handle AND parentPostId IS NOT NULL ORDER BY timestamp DESC")
    fun observeRepliesByAuthor(handle: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE authorHandle = :handle AND (mediaDrawable IS NOT NULL OR mediaUri IS NOT NULL) ORDER BY timestamp DESC")
    fun observeMediaByAuthor(handle: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE authorHandle = :handle")
    suspend fun getAllByAuthor(handle: String): List<PostEntity>

    @Query("SELECT * FROM posts WHERE isLiked = 1 ORDER BY timestamp DESC")
    fun observeLikedPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE content LIKE '%' || :query || '%' OR authorHandle LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchPosts(query: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id LIMIT 1")
    fun observePost(id: String): Flow<PostEntity?>

    @Query("SELECT * FROM posts WHERE id = :id LIMIT 1")
    suspend fun getPostById(id: String): PostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<PostEntity>)

    @Query("UPDATE posts SET isLiked = :liked, likeCount = MAX(0, likeCount + :delta) WHERE id = :postId")
    suspend fun setLiked(postId: String, liked: Boolean, delta: Int)

    @Query("UPDATE posts SET isReposted = :reposted, repostCount = MAX(0, repostCount + :delta) WHERE id = :postId")
    suspend fun setReposted(postId: String, reposted: Boolean, delta: Int)

    @Query("UPDATE posts SET isBookmarked = :bookmarked WHERE id = :postId")
    suspend fun setBookmarked(postId: String, bookmarked: Boolean)

    @Query("UPDATE posts SET replyCount = replyCount + 1 WHERE id = :postId")
    suspend fun incrementReplyCount(postId: String)

    @Query("UPDATE posts SET viewCount = viewCount + :delta WHERE id = :postId")
    suspend fun incrementViews(postId: String, delta: Int)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deleteById(postId: String)

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun count(): Int
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllRead()
}

@Dao
interface DirectMessageDao {
    @Query("SELECT * FROM direct_messages ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<DirectMessageEntity>>

    @Query("SELECT * FROM direct_messages WHERE conversationHandle = :handle ORDER BY timestamp ASC")
    fun observeConversation(handle: String): Flow<List<DirectMessageEntity>>

    @Query("SELECT * FROM direct_messages WHERE conversationHandle = :handle ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessages(handle: String, limit: Int): List<DirectMessageEntity>

    @Query("SELECT COUNT(*) FROM direct_messages WHERE isRead = 0 AND senderHandle != :userHandle")
    fun observeUnreadCount(userHandle: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: DirectMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<DirectMessageEntity>)

    @Query("UPDATE direct_messages SET isRead = 1 WHERE conversationHandle = :handle")
    suspend fun markConversationRead(handle: String)
}

@Dao
interface TrendDao {
    @Query("SELECT * FROM trends ORDER BY rank ASC")
    fun observeAll(): Flow<List<TrendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trends: List<TrendEntity>)

    @Query("DELETE FROM trends")
    suspend fun clear()
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_transactions WHERE ownerHandle = :ownerHandle ORDER BY timestamp DESC")
    fun observeForOwner(ownerHandle: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT COUNT(*) FROM wallet_transactions WHERE ownerHandle = :ownerHandle AND (txType = 'TIP_SENT' OR txType = 'TRANSFER_SENT')")
    fun observeSentCount(ownerHandle: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: WalletTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(txs: List<WalletTransactionEntity>)
}
