package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.security.BCrypt

@Database(
    entities = [
        UserEntity::class,
        RecoveryRequestEntity::class,
        VehicleEntity::class,
        PriceHistoryEntity::class,
        AnnouncementEntity::class,
        AnnouncementLikeEntity::class,
        AnnouncementCommentEntity::class,
        OrderEntity::class,
        NegotiationEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        SavedMessageEntity::class,
        AppointmentEntity::class,
        NotificationEntity::class,
        ActivityLogEntity::class,
        UserCarPreferenceEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class NdaoDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recoveryDao(): RecoveryDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun announcementLikeDao(): AnnouncementLikeDao
    abstract fun announcementCommentDao(): AnnouncementCommentDao
    abstract fun orderDao(): OrderDao
    abstract fun negotiationDao(): NegotiationDao
    abstract fun messagingDao(): MessagingDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun preferenceDao(): PreferenceDao

    companion object {
        @Volatile
        private var INSTANCE: NdaoDatabase? = null

        fun getInstance(context: Context): NdaoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NdaoDatabase::class.java,
                    "ndao_auto_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedInitialDataIfNeeded(db: NdaoDatabase) {
            val userDao = db.userDao()
            if (userDao.getOwner() == null) {
                // Only the official Owner account is seeded; all vehicles and announcements are published strictly by the Owner.
                val ownerHash = BCrypt.hashpw("NdaoAuto8383", BCrypt.gensalt(10))
                userDao.insert(
                    UserEntity(
                        firstName = "Direction",
                        lastName = "NDAO'AUTO",
                        phone = "777308383",
                        username = "8383",
                        passwordHash = ownerHash,
                        role = UserEntity.ROLE_OWNER,
                        status = UserEntity.STATUS_ACTIVE
                    )
                )
            }
        }
    }
}
