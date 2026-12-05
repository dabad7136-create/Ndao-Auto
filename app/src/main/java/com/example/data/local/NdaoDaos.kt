package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:query) OR phone = :query LIMIT 1")
    suspend fun findByUsernameOrPhone(query: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'OWNER' LIMIT 1")
    suspend fun getOwner(): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'USER'")
    suspend fun getAllClientUsersOnce(): List<UserEntity>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'USER' AND isFollowingOwner = 1")
    fun observeOwnerFollowerCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface RecoveryDao {
    @Query("SELECT * FROM recovery_requests ORDER BY createdAt DESC")
    fun observeAllRequests(): Flow<List<RecoveryRequestEntity>>

    @Query("SELECT * FROM recovery_requests WHERE phone = :phone ORDER BY createdAt DESC")
    fun observeByPhone(phone: String): Flow<List<RecoveryRequestEntity>>

    @Query("SELECT * FROM recovery_requests WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RecoveryRequestEntity?

    @Query("SELECT * FROM recovery_requests WHERE phone = :phone ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestByPhone(phone: String): RecoveryRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(req: RecoveryRequestEntity): Long

    @Update
    suspend fun update(req: RecoveryRequestEntity)
}

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY displayOrder ASC, createdAt DESC")
    fun observeAllVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<VehicleEntity?>

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE availability != 'ARCHIVED'")
    suspend fun getActiveVehiclesOnce(): List<VehicleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: VehicleEntity): Long

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM price_history WHERE vehicleId = :vehicleId ORDER BY recordedAt ASC")
    fun observePriceHistory(vehicleId: Long): Flow<List<PriceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(entry: PriceHistoryEntity): Long
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AnnouncementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AnnouncementEntity): Long

    @Update
    suspend fun update(item: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AnnouncementLikeDao {
    @Query("SELECT * FROM announcement_likes WHERE userId = :userId")
    fun observeLikesForUser(userId: Long): Flow<List<AnnouncementLikeEntity>>

    @Query("SELECT * FROM announcement_likes WHERE announcementId = :announcementId AND userId = :userId LIMIT 1")
    suspend fun getLike(announcementId: Long, userId: Long): AnnouncementLikeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(like: AnnouncementLikeEntity): Long

    @Query("DELETE FROM announcement_likes WHERE announcementId = :announcementId AND userId = :userId")
    suspend fun deleteByAnnouncementAndUser(announcementId: Long, userId: Long)

    @Query("DELETE FROM announcement_likes WHERE announcementId = :announcementId")
    suspend fun deleteByAnnouncement(announcementId: Long)
}

@Dao
interface AnnouncementCommentDao {
    @Query("SELECT * FROM announcement_comments ORDER BY createdAt DESC")
    fun observeAllComments(): Flow<List<AnnouncementCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: AnnouncementCommentEntity): Long

    @Query("DELETE FROM announcement_comments WHERE announcementId = :announcementId")
    suspend fun deleteByAnnouncement(announcementId: Long)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeOrdersForUser(userId: Long): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity): Long

    @Update
    suspend fun update(order: OrderEntity)
}

@Dao
interface NegotiationDao {
    @Query("SELECT * FROM negotiations ORDER BY updatedAt DESC")
    fun observeAllNegotiations(): Flow<List<NegotiationEntity>>

    @Query("SELECT * FROM negotiations WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeNegotiationsForUser(userId: Long): Flow<List<NegotiationEntity>>

    @Query("SELECT * FROM negotiations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): NegotiationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(negotiation: NegotiationEntity): Long

    @Update
    suspend fun update(negotiation: NegotiationEntity)
}

@Dao
interface MessagingDao {
    @Query("SELECT * FROM conversations ORDER BY isFavorite DESC, lastMessageAt DESC")
    fun observeAllConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE userId = :userId LIMIT 1")
    fun observeConversationForUser(userId: Long): Flow<ConversationEntity?>

    @Query("SELECT * FROM conversations WHERE userId = :userId LIMIT 1")
    suspend fun getConversationForUser(userId: Long): ConversationEntity?

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    suspend fun getConversationById(id: Long): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conv: ConversationEntity): Long

    @Update
    suspend fun updateConversation(conv: ConversationEntity)

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun getMessageById(id: Long): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: MessageEntity): Long

    @Update
    suspend fun updateMessage(msg: MessageEntity)

    @Query("SELECT * FROM saved_messages WHERE ownerUserId = :ownerUserId ORDER BY savedAt DESC")
    fun observeSavedMessages(ownerUserId: Long): Flow<List<SavedMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMessage(saved: SavedMessageEntity): Long

    @Query("DELETE FROM saved_messages WHERE id = :id")
    suspend fun deleteSavedMessage(id: Long)
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY createdAt DESC")
    fun observeAllAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAppointmentsForUser(userId: Long): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AppointmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AppointmentEntity): Long

    @Update
    suspend fun update(item: AppointmentEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE recipientRole = 'OWNER' ORDER BY createdAt DESC")
    fun observeOwnerNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE recipientRole = 'USER' AND recipientUserId = :userId ORDER BY createdAt DESC")
    fun observeUserNotifications(userId: Long): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientRole = 'OWNER'")
    suspend fun markAllOwnerRead()

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientRole = 'USER' AND recipientUserId = :userId")
    suspend fun markAllUserRead(userId: Long)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeRecentLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity): Long
}

@Dao
interface PreferenceDao {
    @Query("SELECT * FROM user_car_preferences WHERE userId = :userId")
    fun observeUserPreferences(userId: Long): Flow<List<UserCarPreferenceEntity>>

    @Query("SELECT * FROM user_car_preferences WHERE userId = :userId AND vehicleId = :vehicleId LIMIT 1")
    suspend fun getPreference(userId: Long, vehicleId: Long): UserCarPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pref: UserCarPreferenceEntity): Long
}
