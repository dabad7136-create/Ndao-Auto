package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["phone"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val username: String,
    val passwordHash: String,
    val role: String = ROLE_USER, // "OWNER" or "USER"
    val status: String = STATUS_ACTIVE, // "ACTIVE", "SUSPENDED", "BLOCKED", "BLACKLISTED"
    val blacklistReason: String = "",
    val isFollowingOwner: Boolean = false,
    val avatarUri: String? = null,
    val reportCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis()
) {
    val fullName: String get() = "$firstName $lastName".trim()

    companion object {
        const val ROLE_OWNER = "OWNER"
        const val ROLE_USER = "USER"
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_SUSPENDED = "SUSPENDED"
        const val STATUS_BLOCKED = "BLOCKED"
        const val STATUS_BLACKLISTED = "BLACKLISTED"
    }
}

@Entity(tableName = "recovery_requests")
data class RecoveryRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val matchedUserId: Long? = null,
    val matchedUsername: String? = null,
    val status: String = STATUS_PENDING, // "PENDING", "AUTHORIZED", "REJECTED", "USED"
    val resetToken: String = "",
    val expiresAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val decidedAt: Long? = null,
    val decisionNote: String = ""
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_AUTHORIZED = "AUTHORIZED"
        const val STATUS_REJECTED = "REJECTED"
        const val STATUS_USED = "USED"
    }
}

@Entity(
    tableName = "vehicles",
    indices = [Index(value = ["reference"], unique = true)]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val vehicleType: String = TYPE_VEHICLE, // VEHICULE, MOTO, TRICYCLE
    val brand: String,
    val model: String,
    val version: String,
    val year: Int,
    val mileageKm: Int,
    val fuel: String,
    val transmission: String,
    val engineOrBatterySpec: String = "",
    val batteryRangeKm: Int = 0,
    val payloadKg: Int = 0,
    val color: String,
    val condition: String,
    val category: String, // SUV, Berline, Moto Électrique, Tricycle, etc.
    val priceFcfa: Long,
    val previousPriceFcfa: Long? = null,
    val description: String,
    val availability: String = AVAIL_AVAILABLE, // AVAILABLE, RESERVED, SOLD, ARCHIVED
    val isFeatured: Boolean = false,
    val isNewArrival: Boolean = false,
    val isPromo: Boolean = false,
    val promoLabel: String = "",
    val displayOrder: Int = 0,
    val scheduledPublishAt: Long = 0L,
    val drawableName: String = "",
    val extraImageUris: String = "", // Pipe-separated imported photo paths/URIs
    val videoUri: String? = null, // Imported video path/URI
    val videoLabel: String = "Vidéo de présentation",
    val viewCount: Int = 0,
    val interestCount: Int = 0,
    val shareCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val displayTitle: String get() = "$brand $model $version".trim()

    companion object {
        const val TYPE_VEHICLE = "VEHICULE"
        const val TYPE_MOTO = "MOTO"
        const val TYPE_TRICYCLE = "TRICYCLE"

        const val AVAIL_AVAILABLE = "AVAILABLE"
        const val AVAIL_RESERVED = "RESERVED"
        const val AVAIL_SOLD = "SOLD"
        const val AVAIL_ARCHIVED = "ARCHIVED"
    }
}

@Entity(tableName = "price_history")
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val priceFcfa: Long,
    val recordedAt: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val vehicleType: String = VehicleEntity.TYPE_VEHICLE,
    val title: String,
    val description: String,
    val priceFcfa: Long,
    val thumbnailRes: String = "",
    val customMediaUri: String? = null,
    val videoDurationSec: Int = 28,
    val scheduledAt: Long = 0L,
    val isPublished: Boolean = true,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val viewsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "announcement_likes",
    indices = [Index(value = ["announcementId", "userId"], unique = true)]
)
data class AnnouncementLikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val announcementId: Long,
    val userId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcement_comments")
data class AnnouncementCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val announcementId: Long,
    val userId: Long,
    val userName: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderRef: String,
    val userId: Long,
    val userName: String,
    val userPhone: String,
    val vehicleId: Long,
    val vehicleTitle: String,
    val vehiclePriceFcfa: Long,
    val vehicleRef: String,
    val vehicleDrawable: String,
    val status: String = STATUS_PENDING, // PENDING, NEGOTIATING, VISIT_REQUESTED, CALLBACK_REQUESTED, CONFIRMED, CANCELLED
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_NEGOTIATING = "NEGOTIATING"
        const val STATUS_VISIT_REQUESTED = "VISIT_REQUESTED"
        const val STATUS_CALLBACK_REQUESTED = "CALLBACK_REQUESTED"
        const val STATUS_CONFIRMED = "CONFIRMED"
        const val STATUS_CANCELLED = "CANCELLED"
    }
}

@Entity(tableName = "negotiations")
data class NegotiationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val vehicleTitle: String,
    val vehicleRef: String,
    val userId: Long,
    val userName: String,
    val initialPriceFcfa: Long,
    val proposedPriceFcfa: Long,
    val counterPriceFcfa: Long? = null,
    val status: String = STATUS_PENDING, // PENDING, COUNTERED, ACCEPTED, REJECTED
    val historyLog: String = "", // Newline-separated audit trail
    val agreementCode: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_COUNTERED = "COUNTERED"
        const val STATUS_ACCEPTED = "ACCEPTED"
        const val STATUS_REJECTED = "REJECTED"
    }
}

@Entity(
    tableName = "conversations",
    indices = [Index(value = ["userId"], unique = true)]
)
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val userPhone: String,
    val lastMessagePreview: String = "",
    val lastMessageAt: Long = System.currentTimeMillis(),
    val unreadForUser: Int = 0,
    val unreadForOwner: Int = 0,
    val isArchived: Boolean = false,
    val isFavorite: Boolean = false,
    val isMuted: Boolean = false,
    val isBlocked: Boolean = false,
    val isReported: Boolean = false,
    val userTyping: Boolean = false,
    val ownerTyping: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val senderRole: String, // "USER" or "OWNER"
    val senderName: String,
    val type: String = TYPE_TEXT, // TEXT, IMAGE, VIDEO, VOICE, DOCUMENT, PDF, CAR_CARD, PRICE_OFFER, ORDER_SHEET
    val content: String,
    val attachmentUri: String? = null,
    val attachmentLabel: String? = null,
    val vehicleId: Long? = null,
    val priceValue: Long? = null,
    val replyToMessageId: Long? = null,
    val replyPreview: String? = null,
    val reactions: String = "", // Comma-separated emojis e.g. "❤️,👍"
    val isPinned: Boolean = false,
    val isEdited: Boolean = false,
    val isDeletedForUser: Boolean = false,
    val isDeletedForOwner: Boolean = false,
    val isDeletedForEveryone: Boolean = false,
    val isRead: Boolean = false,
    val isDelivered: Boolean = true,
    val isReported: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_TEXT = "TEXT"
        const val TYPE_IMAGE = "IMAGE"
        const val TYPE_VIDEO = "VIDEO"
        const val TYPE_VOICE = "VOICE"
        const val TYPE_DOCUMENT = "DOCUMENT"
        const val TYPE_PDF = "PDF"
        const val TYPE_CAR_CARD = "CAR_CARD"
        const val TYPE_PRICE_OFFER = "PRICE_OFFER"
        const val TYPE_ORDER_SHEET = "ORDER_SHEET"
    }
}

@Entity(tableName = "saved_messages")
data class SavedMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: Long, // Who saved it (userId or owner id)
    val originalMessageId: Long,
    val senderName: String,
    val content: String,
    val type: String,
    val vehicleId: Long? = null,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val userPhone: String,
    val vehicleId: Long,
    val vehicleTitle: String,
    val dateTimeLabel: String,
    val type: String = "SHOWROOM_VISIT", // SHOWROOM_VISIT, TEST_DRIVE, CALLBACK
    val status: String = "PENDING", // PENDING, CONFIRMED, COMPLETED, CANCELLED
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipientRole: String, // "OWNER" or "USER"
    val recipientUserId: Long? = null,
    val category: String, // INSCRIPTION, COMMANDE, INTERET, MESSAGE, NEGOCIATION, RENDEZ_VOUS, SIGNALEMENT, RECUPERATION, ANNONCE
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val relatedId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorRole: String,
    val actorName: String,
    val action: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_car_preferences",
    indices = [Index(value = ["userId", "vehicleId"], unique = true)]
)
data class UserCarPreferenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val vehicleId: Long,
    val brand: String,
    val category: String,
    val isFavorite: Boolean = false,
    val isInterested: Boolean = false,
    val isDisliked: Boolean = false,
    val viewedAt: Long = 0L
)
