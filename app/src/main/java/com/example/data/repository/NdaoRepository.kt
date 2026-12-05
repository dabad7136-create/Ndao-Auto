package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.AnnouncementCommentEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AnnouncementLikeEntity
import com.example.data.local.AppointmentEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NdaoDatabase
import com.example.data.local.NegotiationEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PriceHistoryEntity
import com.example.data.local.RecoveryRequestEntity
import com.example.data.local.SavedMessageEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserCarPreferenceEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.security.BCrypt
import com.example.util.formatPriceFcfa
import com.example.util.vehicleTypeLabelFr
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

sealed class ActionResult {
    data class Success(val message: String, val entityId: Long = 0L) : ActionResult()
    data class Error(val message: String) : ActionResult()
}

class NdaoRepository(
    private val db: NdaoDatabase,
    private val prefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val recoveryDao = db.recoveryDao()
    private val vehicleDao = db.vehicleDao()
    private val announcementDao = db.announcementDao()
    private val announcementLikeDao = db.announcementLikeDao()
    private val announcementCommentDao = db.announcementCommentDao()
    private val orderDao = db.orderDao()
    private val negotiationDao = db.negotiationDao()
    private val messagingDao = db.messagingDao()
    private val appointmentDao = db.appointmentDao()
    private val notificationDao = db.notificationDao()
    private val activityLogDao = db.activityLogDao()
    private val preferenceDao = db.preferenceDao()

    // Reactive streams
    val allUsers: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val allRecoveryRequests: Flow<List<RecoveryRequestEntity>> = recoveryDao.observeAllRequests()
    val allVehicles: Flow<List<VehicleEntity>> = vehicleDao.observeAllVehicles()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.observeAllAnnouncements()
    val allAnnouncementComments: Flow<List<AnnouncementCommentEntity>> = announcementCommentDao.observeAllComments()
    val ownerFollowerCount: Flow<Int> = userDao.observeOwnerFollowerCount()
    val allOrders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()
    val allNegotiations: Flow<List<NegotiationEntity>> = negotiationDao.observeAllNegotiations()
    val allConversations: Flow<List<ConversationEntity>> = messagingDao.observeAllConversations()
    val allAppointments: Flow<List<AppointmentEntity>> = appointmentDao.observeAllAppointments()
    val ownerNotifications: Flow<List<NotificationEntity>> = notificationDao.observeOwnerNotifications()
    val recentLogs: Flow<List<ActivityLogEntity>> = activityLogDao.observeRecentLogs()

    fun observeUser(userId: Long): Flow<UserEntity?> = userDao.observeUserById(userId)
    fun observeRecoveryByPhone(phone: String): Flow<List<RecoveryRequestEntity>> = recoveryDao.observeByPhone(normalizePhone(phone))
    fun observeVehicle(vehicleId: Long): Flow<VehicleEntity?> = vehicleDao.observeById(vehicleId)
    fun observePriceHistory(vehicleId: Long): Flow<List<PriceHistoryEntity>> = vehicleDao.observePriceHistory(vehicleId)
    fun observeUserOrders(userId: Long): Flow<List<OrderEntity>> = orderDao.observeOrdersForUser(userId)
    fun observeUserNegotiations(userId: Long): Flow<List<NegotiationEntity>> = negotiationDao.observeNegotiationsForUser(userId)
    fun observeUserConversation(userId: Long): Flow<ConversationEntity?> = messagingDao.observeConversationForUser(userId)
    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> = messagingDao.observeMessages(conversationId)
    fun observeSavedMessages(ownerUserId: Long): Flow<List<SavedMessageEntity>> = messagingDao.observeSavedMessages(ownerUserId)
    fun observeUserAppointments(userId: Long): Flow<List<AppointmentEntity>> = appointmentDao.observeAppointmentsForUser(userId)
    fun observeUserNotifications(userId: Long): Flow<List<NotificationEntity>> = notificationDao.observeUserNotifications(userId)
    fun observeUserPreferences(userId: Long): Flow<List<UserCarPreferenceEntity>> = preferenceDao.observeUserPreferences(userId)
    fun observeUserAnnouncementLikes(userId: Long): Flow<List<AnnouncementLikeEntity>> = announcementLikeDao.observeLikesForUser(userId)

    suspend fun ensureSeeded() {
        NdaoDatabase.seedInitialDataIfNeeded(db)
    }

    private fun normalizePhone(raw: String): String = raw.trim().replace(" ", "").replace("-", "")

    // ==================== AUTHENTICATION (NO OTP / NO SMS) ====================

    suspend fun registerUser(
        lastName: String,
        firstName: String,
        phone: String,
        username: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean
    ): ActionResult {
        ensureSeeded()
        val cleanLast = lastName.trim()
        val cleanFirst = firstName.trim()
        val cleanPhone = normalizePhone(phone)
        val cleanUser = username.trim()

        if (cleanLast.isEmpty() || cleanFirst.isEmpty() || cleanPhone.isEmpty() || cleanUser.isEmpty() || password.isEmpty()) {
            return ActionResult.Error("Veuillez remplir tous les champs obligatoires.")
        }
        if (!acceptedTerms) {
            return ActionResult.Error("Veuillez accepter les conditions générales d'utilisation.")
        }
        if (cleanPhone.length < 7) {
            return ActionResult.Error("Veuillez saisir un numéro de téléphone valide.")
        }
        if (cleanUser.equals("8383", ignoreCase = true) || cleanPhone == "777308383") {
            return ActionResult.Error("Cet identifiant ou numéro est réservé.")
        }
        if (password.length < 6) {
            return ActionResult.Error("Le mot de passe doit contenir au moins 6 caractères.")
        }
        if (password != confirmPassword) {
            return ActionResult.Error("Les deux mots de passe ne correspondent pas.")
        }
        if (userDao.findByPhone(cleanPhone) != null) {
            return ActionResult.Error("Ce numéro de téléphone est déjà utilisé par un autre compte.")
        }
        if (userDao.findByUsername(cleanUser) != null) {
            return ActionResult.Error("Cet identifiant est déjà utilisé. Veuillez en choisir un autre.")
        }

        val hash = BCrypt.hashpw(password, BCrypt.gensalt(10))
        val newUser = UserEntity(
            firstName = cleanFirst,
            lastName = cleanLast,
            phone = cleanPhone,
            username = cleanUser,
            passwordHash = hash,
            role = UserEntity.ROLE_USER,
            status = UserEntity.STATUS_ACTIVE
        )
        val userId = userDao.insert(newUser)

        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "INSCRIPTION",
                title = "Nouvel utilisateur inscrit",
                body = "$cleanFirst $cleanLast (@$cleanUser • $cleanPhone) vient de créer un compte.",
                relatedId = userId
            )
        )
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_USER,
                actorName = "$cleanFirst $cleanLast",
                action = "INSCRIPTION",
                details = "Compte créé pour @$cleanUser ($cleanPhone)"
            )
        )
        return ActionResult.Success("Compte créé avec succès ! Vous pouvez maintenant vous connecter.", userId)
    }

    suspend fun login(identifierOrPhone: String, password: String): AuthResult {
        ensureSeeded()
        val cleanQuery = normalizePhone(identifierOrPhone)
        if (cleanQuery.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Veuillez saisir votre identifiant (ou téléphone) et votre mot de passe.")
        }
        val user = userDao.findByUsernameOrPhone(cleanQuery)
            ?: return AuthResult.Error("Identifiant, numéro de téléphone ou mot de passe incorrect.")

        if (!BCrypt.checkpw(password, user.passwordHash)) {
            return AuthResult.Error("Identifiant, numéro de téléphone ou mot de passe incorrect.")
        }
        if (user.status == UserEntity.STATUS_BLACKLISTED) {
            val reasonPart = if (user.blacklistReason.isNotBlank()) " Motif : ${user.blacklistReason}" else ""
            return AuthResult.Error("Ce compte est inscrit sur la liste noire NDAO'AUTO.$reasonPart")
        }
        if (user.status == UserEntity.STATUS_BLOCKED) {
            return AuthResult.Error("Ce compte a été bloqué par le propriétaire NDAO'AUTO.")
        }
        if (user.status == UserEntity.STATUS_SUSPENDED) {
            return AuthResult.Error("Ce compte est temporairement suspendu. Contactez le propriétaire.")
        }

        val updated = user.copy(lastActiveAt = System.currentTimeMillis())
        userDao.update(updated)
        prefs.setLoggedInUserId(updated.id)
        if (updated.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "CONNEXION",
                    title = "Connexion client",
                    body = "${updated.fullName} (@${updated.username}) vient de se connecter.",
                    relatedId = updated.id
                )
            )
        }
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = updated.role,
                actorName = updated.fullName,
                action = "CONNEXION",
                details = "Connexion réussie (${updated.role})"
            )
        )
        return AuthResult.Success(updated)
    }

    suspend fun verifyOwnerPassword(password: String): Boolean {
        val owner = userDao.getOwner() ?: return false
        return BCrypt.checkpw(password, owner.passwordHash)
    }

    suspend fun logout() {
        prefs.setLoggedInUserId(null)
    }

    suspend fun updateUserProfile(userId: Long, firstName: String, lastName: String, phone: String, avatarUri: String?): ActionResult {
        val user = userDao.getUserById(userId) ?: return ActionResult.Error("Compte introuvable.")
        val cleanPhone = normalizePhone(phone)
        val existingPhone = userDao.findByPhone(cleanPhone)
        if (existingPhone != null && existingPhone.id != userId) {
            return ActionResult.Error("Ce numéro est déjà associé à un autre compte.")
        }
        userDao.update(
            user.copy(
                firstName = firstName.trim().ifEmpty { user.firstName },
                lastName = lastName.trim().ifEmpty { user.lastName },
                phone = cleanPhone.ifEmpty { user.phone },
                avatarUri = avatarUri ?: user.avatarUri
            )
        )
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "PROFIL",
                    title = "Profil modifié",
                    body = "${user.fullName} (@${user.username}) a mis à jour ses informations de profil.",
                    relatedId = user.id
                )
            )
        }
        return ActionResult.Success("Profil mis à jour.")
    }

    suspend fun changePassword(userId: Long, currentPass: String, newPass: String, confirmPass: String): ActionResult {
        val user = userDao.getUserById(userId) ?: return ActionResult.Error("Compte introuvable.")
        if (!BCrypt.checkpw(currentPass, user.passwordHash)) {
            return ActionResult.Error("Mot de passe actuel incorrect.")
        }
        if (newPass.length < 6) {
            return ActionResult.Error("Le nouveau mot de passe doit contenir au moins 6 caractères.")
        }
        if (newPass != confirmPass) {
            return ActionResult.Error("Les deux nouveaux mots de passe ne correspondent pas.")
        }
        userDao.update(user.copy(passwordHash = BCrypt.hashpw(newPass, BCrypt.gensalt(10))))
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "SECURITE",
                    title = "Mot de passe modifié",
                    body = "${user.fullName} (@${user.username}) a modifié son mot de passe.",
                    relatedId = user.id
                )
            )
        }
        return ActionResult.Success("Mot de passe modifié de manière sécurisée.")
    }

    // ==================== OWNER-APPROVED ACCOUNT RECOVERY (NO OTP) ====================

    suspend fun submitRecoveryRequest(lastName: String, firstName: String, phone: String): ActionResult {
        ensureSeeded()
        val cleanLast = lastName.trim()
        val cleanFirst = firstName.trim()
        val cleanPhone = normalizePhone(phone)
        if (cleanLast.isEmpty() || cleanFirst.isEmpty() || cleanPhone.isEmpty()) {
            return ActionResult.Error("Veuillez renseigner votre nom, prénom et numéro de téléphone.")
        }
        val matched = userDao.findByPhone(cleanPhone)
        // Owner account cannot be reset by user recovery form
        val safeMatched = if (matched?.role == UserEntity.ROLE_OWNER) null else matched

        val reqId = recoveryDao.insert(
            RecoveryRequestEntity(
                firstName = cleanFirst,
                lastName = cleanLast,
                phone = cleanPhone,
                matchedUserId = safeMatched?.id,
                matchedUsername = safeMatched?.username,
                status = RecoveryRequestEntity.STATUS_PENDING
            )
        )

        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "RECUPERATION",
                title = "Demande de récupération de compte",
                body = "$cleanFirst $cleanLast ($cleanPhone) demande l'autorisation de réinitialiser son mot de passe.",
                relatedId = reqId
            )
        )
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_USER,
                actorName = "$cleanFirst $cleanLast",
                action = "DEMANDE_RECUPERATION",
                details = "Téléphone : $cleanPhone (Compte : ${safeMatched?.username ?: "Non trouvé"})"
            )
        )
        return ActionResult.Success(
            "Votre demande a été envoyée au propriétaire. Veuillez attendre sa décision.",
            reqId
        )
    }

    suspend fun authorizeRecoveryRequest(requestId: Long): ActionResult {
        val req = recoveryDao.getById(requestId) ?: return ActionResult.Error("Demande introuvable.")
        if (req.matchedUserId == null) {
            return ActionResult.Error("Aucun compte client correspondant à ce numéro (${req.phone}).")
        }
        val now = System.currentTimeMillis()
        val token = UUID.randomUUID().toString().replace("-", "").take(16)
        recoveryDao.update(
            req.copy(
                status = RecoveryRequestEntity.STATUS_AUTHORIZED,
                resetToken = token,
                expiresAt = now + 24 * 60 * 60 * 1000L, // Valid 24h, single use
                decidedAt = now,
                decisionNote = "Autorisée par le propriétaire"
            )
        )
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_USER,
                recipientUserId = req.matchedUserId,
                category = "RECUPERATION",
                title = "Récupération autorisée",
                body = "Le propriétaire a autorisé la réinitialisation de votre mot de passe. Vous pouvez maintenant définir un nouveau mot de passe.",
                relatedId = req.id
            )
        )
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_OWNER,
                actorName = "Propriétaire NDAO'AUTO",
                action = "AUTORISATION_RECUPERATION",
                details = "Demande #$requestId autorisée pour @${req.matchedUsername}"
            )
        )
        return ActionResult.Success("Demande autorisée. L'utilisateur peut définir un nouveau mot de passe.")
    }

    suspend fun rejectRecoveryRequest(requestId: Long): ActionResult {
        val req = recoveryDao.getById(requestId) ?: return ActionResult.Error("Demande introuvable.")
        val now = System.currentTimeMillis()
        recoveryDao.update(
            req.copy(
                status = RecoveryRequestEntity.STATUS_REJECTED,
                decidedAt = now,
                decisionNote = "Refusée par le propriétaire"
            )
        )
        if (req.matchedUserId != null) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_USER,
                    recipientUserId = req.matchedUserId,
                    category = "RECUPERATION",
                    title = "Récupération refusée",
                    body = "Votre demande de réinitialisation de mot de passe a été refusée par le propriétaire.",
                    relatedId = req.id
                )
            )
        }
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_OWNER,
                actorName = "Propriétaire NDAO'AUTO",
                action = "REFUS_RECUPERATION",
                details = "Demande #$requestId refusée (${req.phone})"
            )
        )
        return ActionResult.Success("Demande refusée. Le compte reste inchangé.")
    }

    suspend fun completePasswordReset(
        requestId: Long,
        newPassword: String,
        confirmPassword: String
    ): ActionResult {
        val req = recoveryDao.getById(requestId) ?: return ActionResult.Error("Demande introuvable.")
        if (req.status != RecoveryRequestEntity.STATUS_AUTHORIZED) {
            return ActionResult.Error("Cette demande n'est pas autorisée ou a déjà été utilisée.")
        }
        if (System.currentTimeMillis() > req.expiresAt) {
            return ActionResult.Error("L'autorisation a expiré. Veuillez soumettre une nouvelle demande.")
        }
        val targetUserId = req.matchedUserId ?: return ActionResult.Error("Compte lié introuvable.")
        val user = userDao.getUserById(targetUserId) ?: return ActionResult.Error("Compte introuvable.")
        if (newPassword.length < 6) {
            return ActionResult.Error("Le nouveau mot de passe doit contenir au moins 6 caractères.")
        }
        if (newPassword != confirmPassword) {
            return ActionResult.Error("Les deux mots de passe ne correspondent pas.")
        }

        userDao.update(user.copy(passwordHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(10))))
        recoveryDao.update(req.copy(status = RecoveryRequestEntity.STATUS_USED))
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_USER,
                actorName = user.fullName,
                action = "MOT_DE_PASSE_REINITIALISE",
                details = "Mot de passe réinitialisé via demande autorisée #${req.id}"
            )
        )
        return ActionResult.Success("Nouveau mot de passe enregistré ! Vous pouvez maintenant vous connecter.")
    }

    // ==================== VEHICLES & CATALOG ====================

    suspend fun saveVehicle(vehicle: VehicleEntity): ActionResult {
        val existing = if (vehicle.id > 0L) vehicleDao.getById(vehicle.id) else null
        val savedId = vehicleDao.insert(vehicle)
        val finalId = if (vehicle.id > 0L) vehicle.id else savedId
        if (existing == null || existing.priceFcfa != vehicle.priceFcfa) {
            vehicleDao.insertPriceHistory(
                PriceHistoryEntity(
                    vehicleId = finalId,
                    priceFcfa = vehicle.priceFcfa,
                    note = if (existing == null) "Prix initial" else "Mise à jour tarifaire"
                )
            )
        }
        val typeLabel = vehicleTypeLabelFr(vehicle.vehicleType)
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_OWNER,
                actorName = "Propriétaire NDAO'AUTO",
                action = if (existing == null) "AJOUT_VEHICULE" else "MODIFICATION_VEHICULE",
                details = "[$typeLabel] ${vehicle.displayTitle} (${vehicle.reference})"
            )
        )
        if (existing == null) {
            val publishedVehicle = vehicle.copy(id = finalId)
            val msgText = "📢 Nouveau $typeLabel publié : ${publishedVehicle.displayTitle} (${publishedVehicle.year}) à ${formatPriceFcfa(publishedVehicle.priceFcfa)}. Réf : ${publishedVehicle.reference}."
            broadcastPublicationToAllUsers(
                notifTitle = "Nouveau $typeLabel au catalogue",
                messageText = msgText,
                vehicle = publishedVehicle
            )
        }
        return ActionResult.Success("$typeLabel enregistré dans le catalogue et diffusé aux clients.", finalId)
    }

    suspend fun duplicateVehicle(vehicle: VehicleEntity): ActionResult {
        val suffix = (100..999).random()
        val copy = vehicle.copy(
            id = 0L,
            reference = "${vehicle.reference}-C$suffix",
            model = "${vehicle.model} (Copie)",
            viewCount = 0,
            interestCount = 0,
            shareCount = 0,
            createdAt = System.currentTimeMillis()
        )
        val id = vehicleDao.insert(copy)
        vehicleDao.insertPriceHistory(PriceHistoryEntity(vehicleId = id, priceFcfa = copy.priceFcfa, note = "Fiche dupliquée"))
        return ActionResult.Success("Fiche véhicule dupliquée.", id)
    }

    suspend fun updateVehicleAvailability(vehicleId: Long, availability: String) {
        val v = vehicleDao.getById(vehicleId) ?: return
        vehicleDao.update(v.copy(availability = availability))
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_OWNER,
                actorName = "Propriétaire NDAO'AUTO",
                action = "DISPONIBILITE",
                details = "${v.displayTitle} -> $availability"
            )
        )
    }

    suspend fun deleteVehicle(vehicleId: Long) {
        vehicleDao.deleteById(vehicleId)
    }

    suspend fun recordVehicleView(user: UserEntity, vehicle: VehicleEntity) {
        vehicleDao.update(vehicle.copy(viewCount = vehicle.viewCount + 1))
        val existing = preferenceDao.getPreference(user.id, vehicle.id)
        preferenceDao.upsert(
            (existing ?: UserCarPreferenceEntity(
                userId = user.id,
                vehicleId = vehicle.id,
                brand = vehicle.brand,
                category = vehicle.category
            )).copy(viewedAt = System.currentTimeMillis())
        )
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "CONSULTATION",
                    title = "Véhicule consulté",
                    body = "${user.fullName} consulte la fiche ${vehicle.displayTitle} (${vehicle.reference}).",
                    relatedId = vehicle.id
                )
            )
        }
    }

    suspend fun toggleFavorite(user: UserEntity, vehicle: VehicleEntity): Boolean {
        val existing = preferenceDao.getPreference(user.id, vehicle.id)
        val newFav = !(existing?.isFavorite ?: false)
        preferenceDao.upsert(
            (existing ?: UserCarPreferenceEntity(
                userId = user.id,
                vehicleId = vehicle.id,
                brand = vehicle.brand,
                category = vehicle.category
            )).copy(isFavorite = newFav, viewedAt = System.currentTimeMillis())
        )
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "FAVORI",
                    title = if (newFav) "Ajout aux favoris" else "Retrait des favoris",
                    body = "${user.fullName} a ${if (newFav) "enregistré" else "retiré"} ${vehicle.displayTitle}.",
                    relatedId = vehicle.id
                )
            )
        }
        return newFav
    }

    suspend fun toggleInterested(user: UserEntity, vehicle: VehicleEntity): Boolean {
        val existing = preferenceDao.getPreference(user.id, vehicle.id)
        val newInt = !(existing?.isInterested ?: false)
        preferenceDao.upsert(
            (existing ?: UserCarPreferenceEntity(
                userId = user.id,
                vehicleId = vehicle.id,
                brand = vehicle.brand,
                category = vehicle.category
            )).copy(isInterested = newInt, isDisliked = if (newInt) false else existing?.isDisliked ?: false)
        )
        if (newInt) {
            vehicleDao.update(vehicle.copy(interestCount = vehicle.interestCount + 1))
        }
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "INTERET",
                    title = if (newInt) "Nouvel intérêt véhicule" else "Intérêt retiré",
                    body = "${user.fullName} ${if (newInt) "est intéressé par" else "a retiré son intérêt pour"} ${vehicle.displayTitle} (${vehicle.reference}).",
                    relatedId = vehicle.id
                )
            )
        }
        return newInt
    }

    suspend fun markNotInterested(user: UserEntity, vehicle: VehicleEntity) {
        val existing = preferenceDao.getPreference(user.id, vehicle.id)
        preferenceDao.upsert(
            (existing ?: UserCarPreferenceEntity(
                userId = user.id,
                vehicleId = vehicle.id,
                brand = vehicle.brand,
                category = vehicle.category
            )).copy(isDisliked = true, isInterested = false)
        )
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "PREFERENCE",
                    title = "Pas intéressé signalé",
                    body = "${user.fullName} a marqué « Pas intéressé » pour ${vehicle.displayTitle}.",
                    relatedId = vehicle.id
                )
            )
        }
    }

    suspend fun incrementVehicleShare(user: UserEntity?, vehicleId: Long) {
        val v = vehicleDao.getById(vehicleId) ?: return
        vehicleDao.update(v.copy(shareCount = v.shareCount + 1))
        if (user != null && user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "PARTAGE",
                    title = "Véhicule partagé",
                    body = "${user.fullName} a partagé ${v.displayTitle} (${v.reference}).",
                    relatedId = v.id
                )
            )
        }
    }

    suspend fun notifyOwnerUserActivity(user: UserEntity, category: String, title: String, body: String) {
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = category,
                    title = title,
                    body = body
                )
            )
            activityLogDao.insert(
                ActivityLogEntity(
                    actorRole = user.role,
                    actorName = user.fullName,
                    action = category,
                    details = body
                )
            )
        }
    }

    // ==================== ANNOUNCEMENTS (TIKTOK FEED) ====================

    suspend fun saveAnnouncement(item: AnnouncementEntity): Long {
        val isNew = item.id == 0L
        val id = announcementDao.insert(item)
        val typeLabel = vehicleTypeLabelFr(item.vehicleType)
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_OWNER,
                actorName = "Propriétaire NDAO'AUTO",
                action = "PUBLICATION_ANNONCE",
                details = "[$typeLabel] ${item.title}"
            )
        )
        if (isNew) {
            val linkedVehicle = if (item.vehicleId > 0L) vehicleDao.getById(item.vehicleId) else null
            val descPart = if (item.description.isNotBlank()) " — ${item.description.take(90)}" else ""
            val msgText = "🎬 Nouvelle annonce ($typeLabel) : ${item.title} à ${formatPriceFcfa(item.priceFcfa)}$descPart. Découvrez-la dans l'onglet Annonces !"
            broadcastPublicationToAllUsers(
                notifTitle = "Nouvelle annonce $typeLabel",
                messageText = msgText,
                vehicle = linkedVehicle
            )
        }
        return id
    }

    suspend fun deleteAnnouncement(id: Long) {
        announcementLikeDao.deleteByAnnouncement(id)
        announcementCommentDao.deleteByAnnouncement(id)
        announcementDao.deleteById(id)
    }

    suspend fun toggleAnnouncementLike(user: UserEntity, announcementId: Long): Boolean {
        val ann = announcementDao.getById(announcementId) ?: return false
        val existing = announcementLikeDao.getLike(announcementId, user.id)
        return if (existing != null) {
            announcementLikeDao.deleteByAnnouncementAndUser(announcementId, user.id)
            announcementDao.update(ann.copy(likesCount = (ann.likesCount - 1).coerceAtLeast(0)))
            false
        } else {
            announcementLikeDao.insert(AnnouncementLikeEntity(announcementId = announcementId, userId = user.id))
            announcementDao.update(ann.copy(likesCount = ann.likesCount + 1))
            if (user.role == UserEntity.ROLE_USER) {
                notificationDao.insert(
                    NotificationEntity(
                        recipientRole = UserEntity.ROLE_OWNER,
                        category = "ANNONCE",
                        title = "J'aime sur annonce",
                        body = "${user.fullName} a aimé l'annonce « ${ann.title} ».",
                        relatedId = ann.id
                    )
                )
                activityLogDao.insert(
                    ActivityLogEntity(
                        actorRole = user.role,
                        actorName = user.fullName,
                        action = "LIKE_ANNONCE",
                        details = ann.title
                    )
                )
            }
            true
        }
    }

    suspend fun addAnnouncementComment(user: UserEntity, announcementId: Long, rawContent: String): ActionResult {
        val content = rawContent.trim()
        if (content.isEmpty()) return ActionResult.Error("Veuillez écrire un commentaire.")
        val ann = announcementDao.getById(announcementId) ?: return ActionResult.Error("Annonce introuvable.")
        val commentId = announcementCommentDao.insert(
            AnnouncementCommentEntity(
                announcementId = announcementId,
                userId = user.id,
                userName = if (user.role == UserEntity.ROLE_OWNER) "Direction NDAO'AUTO" else user.fullName,
                content = content
            )
        )
        announcementDao.update(ann.copy(commentsCount = ann.commentsCount + 1))
        if (user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "COMMENTAIRE",
                    title = "Nouveau commentaire annonce",
                    body = "${user.fullName} sur « ${ann.title} » : ${content.take(90)}",
                    relatedId = ann.id
                )
            )
            activityLogDao.insert(
                ActivityLogEntity(
                    actorRole = user.role,
                    actorName = user.fullName,
                    action = "COMMENTAIRE_ANNONCE",
                    details = "${ann.title} — ${content.take(80)}"
                )
            )
        }
        return ActionResult.Success("Commentaire publié.", commentId)
    }

    suspend fun toggleFollowOwner(user: UserEntity): Boolean {
        if (user.role == UserEntity.ROLE_OWNER) return true
        val newState = !user.isFollowingOwner
        userDao.update(user.copy(isFollowingOwner = newState))
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "ABONNEMENT",
                title = if (newState) "Nouvel abonné NDAO'AUTO" else "Désabonnement client",
                body = "${user.fullName} (@${user.username}) ${if (newState) "suit désormais" else "ne suit plus"} votre chaîne d'annonces.",
                relatedId = user.id
            )
        )
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = user.role,
                actorName = user.fullName,
                action = if (newState) "ABONNEMENT_SUIVI" else "DESABONNEMENT",
                details = "@${user.username}"
            )
        )
        return newState
    }

    suspend fun likeAnnouncement(user: UserEntity?, id: Long) {
        if (user != null) {
            toggleAnnouncementLike(user, id)
        }
    }

    suspend fun shareAnnouncement(user: UserEntity?, id: Long) {
        val ann = announcementDao.getById(id) ?: return
        announcementDao.update(ann.copy(sharesCount = ann.sharesCount + 1))
        if (user != null && user.role == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "PARTAGE",
                    title = "Annonce partagée",
                    body = "${user.fullName} a partagé l'annonce « ${ann.title} ».",
                    relatedId = ann.id
                )
            )
        }
    }

    private suspend fun broadcastPublicationToAllUsers(
        notifTitle: String,
        messageText: String,
        vehicle: VehicleEntity? = null
    ) {
        val clients = userDao.getAllClientUsersOnce().filter {
            it.status != UserEntity.STATUS_BLOCKED && it.status != UserEntity.STATUS_BLACKLISTED
        }
        val now = System.currentTimeMillis()
        clients.forEach { client ->
            val conv = ensureConversationForUser(client)
            messagingDao.insertMessage(
                MessageEntity(
                    conversationId = conv.id,
                    senderRole = UserEntity.ROLE_OWNER,
                    senderName = "Direction NDAO'AUTO",
                    type = if (vehicle != null) MessageEntity.TYPE_CAR_CARD else MessageEntity.TYPE_TEXT,
                    content = messageText,
                    vehicleId = vehicle?.id,
                    priceValue = vehicle?.priceFcfa
                )
            )
            val refreshed = messagingDao.getConversationById(conv.id) ?: conv
            messagingDao.updateConversation(
                refreshed.copy(
                    lastMessagePreview = messageText.take(80),
                    lastMessageAt = now,
                    unreadForUser = refreshed.unreadForUser + 1
                )
            )
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_USER,
                    recipientUserId = client.id,
                    category = "PUBLICATION",
                    title = notifTitle,
                    body = messageText,
                    relatedId = vehicle?.id
                )
            )
        }
    }

    // ==================== MESSAGING ====================

    suspend fun ensureConversationForUser(user: UserEntity): ConversationEntity {
        val existing = messagingDao.getConversationForUser(user.id)
        if (existing != null) return existing
        val id = messagingDao.insertConversation(
            ConversationEntity(
                userId = user.id,
                userName = user.fullName,
                userPhone = user.phone,
                lastMessagePreview = "Bienvenue chez NDAO'AUTO"
            )
        )
        val created = messagingDao.getConversationById(id)!!
        messagingDao.insertMessage(
            MessageEntity(
                conversationId = created.id,
                senderRole = UserEntity.ROLE_OWNER,
                senderName = "Direction NDAO'AUTO",
                type = MessageEntity.TYPE_TEXT,
                content = "Bonjour ${user.firstName}, bienvenue dans votre espace concierge NDAO'AUTO. Comment puis-je vous accompagner aujourd'hui ?"
            )
        )
        return created
    }

    suspend fun sendMessage(
        conversationId: Long,
        senderRole: String,
        senderName: String,
        type: String = MessageEntity.TYPE_TEXT,
        content: String,
        attachmentUri: String? = null,
        attachmentLabel: String? = null,
        vehicleId: Long? = null,
        priceValue: Long? = null,
        replyToMessageId: Long? = null,
        replyPreview: String? = null
    ): Long {
        val conv = messagingDao.getConversationById(conversationId) ?: return 0L
        if (conv.isBlocked && senderRole == UserEntity.ROLE_USER) return 0L

        val msgId = messagingDao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                senderRole = senderRole,
                senderName = senderName,
                type = type,
                content = content,
                attachmentUri = attachmentUri,
                attachmentLabel = attachmentLabel,
                vehicleId = vehicleId,
                priceValue = priceValue,
                replyToMessageId = replyToMessageId,
                replyPreview = replyPreview
            )
        )
        val preview = when (type) {
            MessageEntity.TYPE_CAR_CARD -> "🚗 Fiche véhicule : $content"
            MessageEntity.TYPE_ORDER_SHEET -> "📋 Fiche de commande"
            MessageEntity.TYPE_PRICE_OFFER -> "💰 Offre de prix"
            MessageEntity.TYPE_VOICE -> "🎤 Message vocal"
            MessageEntity.TYPE_IMAGE -> "📷 Photo"
            MessageEntity.TYPE_VIDEO -> "🎬 Vidéo"
            MessageEntity.TYPE_PDF -> "📄 Document PDF"
            else -> content
        }
        messagingDao.updateConversation(
            conv.copy(
                lastMessagePreview = preview.take(80),
                lastMessageAt = System.currentTimeMillis(),
                unreadForOwner = if (senderRole == UserEntity.ROLE_USER) conv.unreadForOwner + 1 else conv.unreadForOwner,
                unreadForUser = if (senderRole == UserEntity.ROLE_OWNER) conv.unreadForUser + 1 else conv.unreadForUser
            )
        )
        if (senderRole == UserEntity.ROLE_USER) {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_OWNER,
                    category = "MESSAGE",
                    title = "Message de ${conv.userName}",
                    body = preview.take(100),
                    relatedId = conversationId
                )
            )
        } else {
            notificationDao.insert(
                NotificationEntity(
                    recipientRole = UserEntity.ROLE_USER,
                    recipientUserId = conv.userId,
                    category = "MESSAGE",
                    title = "Réponse de NDAO'AUTO",
                    body = preview.take(100),
                    relatedId = conversationId
                )
            )
        }
        return msgId
    }

    suspend fun markConversationRead(conversationId: Long, viewerRole: String) {
        val conv = messagingDao.getConversationById(conversationId) ?: return
        if (viewerRole == UserEntity.ROLE_OWNER && conv.unreadForOwner > 0) {
            messagingDao.updateConversation(conv.copy(unreadForOwner = 0))
        } else if (viewerRole == UserEntity.ROLE_USER && conv.unreadForUser > 0) {
            messagingDao.updateConversation(conv.copy(unreadForUser = 0))
        }
    }

    suspend fun deleteMessageForMe(messageId: Long, viewerRole: String) {
        val msg = messagingDao.getMessageById(messageId) ?: return
        val updated = if (viewerRole == UserEntity.ROLE_OWNER) {
            msg.copy(isDeletedForOwner = true)
        } else {
            msg.copy(isDeletedForUser = true)
        }
        messagingDao.updateMessage(updated)
    }

    suspend fun deleteMessageForEveryone(
        messageId: Long,
        requesterRole: String,
        windowMinutes: Int
    ): ActionResult {
        val msg = messagingDao.getMessageById(messageId) ?: return ActionResult.Error("Message introuvable.")
        if (msg.senderRole != requesterRole) {
            return ActionResult.Error("Vous ne pouvez supprimer pour tout le monde que vos propres messages.")
        }
        val ageMinutes = (System.currentTimeMillis() - msg.createdAt) / 60_000L
        if (ageMinutes > windowMinutes) {
            return ActionResult.Error("Délai dépassé ($windowMinutes min max) pour la suppression universelle.")
        }
        messagingDao.updateMessage(
            msg.copy(
                isDeletedForEveryone = true,
                content = "Ce message a été supprimé",
                attachmentUri = null,
                attachmentLabel = null
            )
        )
        return ActionResult.Success("Message supprimé pour tout le monde.")
    }

    suspend fun editMessage(messageId: Long, newContent: String) {
        val msg = messagingDao.getMessageById(messageId) ?: return
        if (newContent.isNotBlank() && !msg.isDeletedForEveryone) {
            messagingDao.updateMessage(msg.copy(content = newContent.trim(), isEdited = true))
        }
    }

    suspend fun togglePinMessage(messageId: Long) {
        val msg = messagingDao.getMessageById(messageId) ?: return
        messagingDao.updateMessage(msg.copy(isPinned = !msg.isPinned))
    }

    suspend fun toggleReaction(messageId: Long, emoji: String) {
        val msg = messagingDao.getMessageById(messageId) ?: return
        val list = msg.reactions.split(",").filter { it.isNotBlank() }.toMutableList()
        if (list.contains(emoji)) list.remove(emoji) else list.add(emoji)
        messagingDao.updateMessage(msg.copy(reactions = list.joinToString(",")))
    }

    suspend fun saveMessageIndependently(ownerUserId: Long, msg: MessageEntity) {
        // Stored independently so remote "delete for everyone" never erases saved copy
        messagingDao.insertSavedMessage(
            SavedMessageEntity(
                ownerUserId = ownerUserId,
                originalMessageId = msg.id,
                senderName = msg.senderName,
                content = msg.content,
                type = msg.type,
                vehicleId = msg.vehicleId
            )
        )
    }

    suspend fun deleteSavedMessage(id: Long) {
        messagingDao.deleteSavedMessage(id)
    }

    suspend fun reportMessage(msg: MessageEntity, reporterName: String) {
        messagingDao.updateMessage(msg.copy(isReported = true))
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "SIGNALEMENT",
                title = "Message signalé",
                body = "$reporterName a signalé un message : \"${msg.content.take(60)}\"",
                relatedId = msg.conversationId
            )
        )
    }

    suspend fun updateConversationFlags(
        conversationId: Long,
        isArchived: Boolean? = null,
        isFavorite: Boolean? = null,
        isMuted: Boolean? = null,
        isBlocked: Boolean? = null
    ) {
        val conv = messagingDao.getConversationById(conversationId) ?: return
        messagingDao.updateConversation(
            conv.copy(
                isArchived = isArchived ?: conv.isArchived,
                isFavorite = isFavorite ?: conv.isFavorite,
                isMuted = isMuted ?: conv.isMuted,
                isBlocked = isBlocked ?: conv.isBlocked
            )
        )
    }

    // ==================== ORDERS & NEGOTIATIONS ====================

    suspend fun placeOrder(user: UserEntity, vehicle: VehicleEntity): Long {
        val conv = ensureConversationForUser(user)
        val orderRef = "CMD-${(1000..9999).random()}"
        val orderId = orderDao.insert(
            OrderEntity(
                orderRef = orderRef,
                userId = user.id,
                userName = user.fullName,
                userPhone = user.phone,
                vehicleId = vehicle.id,
                vehicleTitle = vehicle.displayTitle,
                vehiclePriceFcfa = vehicle.priceFcfa,
                vehicleRef = vehicle.reference,
                vehicleDrawable = vehicle.drawableName,
                status = OrderEntity.STATUS_PENDING,
                note = "Demande de commande client"
            )
        )

        // 1. Send vehicle card automatically
        sendMessage(
            conversationId = conv.id,
            senderRole = UserEntity.ROLE_USER,
            senderName = user.fullName,
            type = MessageEntity.TYPE_CAR_CARD,
            content = "${vehicle.displayTitle} • Réf ${vehicle.reference}",
            vehicleId = vehicle.id,
            priceValue = vehicle.priceFcfa
        )
        // 2. Send order sheet message
        sendMessage(
            conversationId = conv.id,
            senderRole = UserEntity.ROLE_USER,
            senderName = user.fullName,
            type = MessageEntity.TYPE_ORDER_SHEET,
            content = "Bonjour, je souhaite commander le véhicule ${vehicle.displayTitle} (Réf. ${vehicle.reference}). Merci de me confirmer les prochaines étapes.",
            attachmentLabel = orderRef,
            vehicleId = vehicle.id,
            priceValue = vehicle.priceFcfa
        )

        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "COMMANDE",
                title = "Nouvelle commande ($orderRef)",
                body = "${user.fullName} souhaite commander ${vehicle.displayTitle}.",
                relatedId = orderId
            )
        )
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_USER,
                actorName = user.fullName,
                action = "COMMANDE",
                details = "$orderRef — ${vehicle.displayTitle}"
            )
        )
        return conv.id
    }

    suspend fun submitNegotiationOffer(
        user: UserEntity,
        vehicle: VehicleEntity,
        proposedPriceFcfa: Long
    ): ActionResult {
        if (proposedPriceFcfa <= 0L) {
            return ActionResult.Error("Veuillez saisir un montant valide.")
        }
        val conv = ensureConversationForUser(user)
        val stamp = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE).format(Date())
        val logEntry = "[$stamp] ${user.fullName} propose $proposedPriceFcfa FCFA"
        val negId = negotiationDao.insert(
            NegotiationEntity(
                vehicleId = vehicle.id,
                vehicleTitle = vehicle.displayTitle,
                vehicleRef = vehicle.reference,
                userId = user.id,
                userName = user.fullName,
                initialPriceFcfa = vehicle.priceFcfa,
                proposedPriceFcfa = proposedPriceFcfa,
                status = NegotiationEntity.STATUS_PENDING,
                historyLog = logEntry
            )
        )

        sendMessage(
            conversationId = conv.id,
            senderRole = UserEntity.ROLE_USER,
            senderName = user.fullName,
            type = MessageEntity.TYPE_PRICE_OFFER,
            content = "Proposition de prix pour ${vehicle.displayTitle} : $proposedPriceFcfa FCFA (Prix affiché : ${vehicle.priceFcfa} FCFA).",
            vehicleId = vehicle.id,
            priceValue = proposedPriceFcfa
        )

        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "NEGOCIATION",
                title = "Nouvelle proposition de prix",
                body = "${user.fullName} propose $proposedPriceFcfa FCFA pour ${vehicle.displayTitle}.",
                relatedId = negId
            )
        )
        return ActionResult.Success("Votre proposition a été envoyée au propriétaire.", negId)
    }

    suspend fun respondToNegotiation(
        negotiationId: Long,
        decision: String, // ACCEPTED, REJECTED, COUNTERED
        counterPriceFcfa: Long? = null
    ): ActionResult {
        val neg = negotiationDao.getById(negotiationId) ?: return ActionResult.Error("Négociation introuvable.")
        val stamp = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE).format(Date())
        val conv = messagingDao.getConversationForUser(neg.userId)

        val (newStatus, agreement, newLog, chatMsg, notifBody) = when (decision) {
            NegotiationEntity.STATUS_ACCEPTED -> {
                val agreedPrice = neg.counterPriceFcfa ?: neg.proposedPriceFcfa
                val code = "ACC-${(10000..99999).random()}"
                Tuple5(
                    NegotiationEntity.STATUS_ACCEPTED,
                    code,
                    "${neg.historyLog}\n[$stamp] Propriétaire ACCEPTE à $agreedPrice FCFA (Accord $code)",
                    "✅ Accord NDAO'AUTO ($code) : Votre proposition de $agreedPrice FCFA pour ${neg.vehicleTitle} est ACCEPTÉE !",
                    "Votre négociation pour ${neg.vehicleTitle} a été acceptée ($code)."
                )
            }
            NegotiationEntity.STATUS_COUNTERED -> {
                val counter = counterPriceFcfa ?: return ActionResult.Error("Veuillez indiquer le montant de la contre-proposition.")
                Tuple5(
                    NegotiationEntity.STATUS_COUNTERED,
                    null,
                    "${neg.historyLog}\n[$stamp] Propriétaire contre-propose $counter FCFA",
                    "🤝 Contre-proposition NDAO'AUTO pour ${neg.vehicleTitle} : $counter FCFA.",
                    "Le propriétaire propose $counter FCFA pour ${neg.vehicleTitle}."
                )
            }
            else -> {
                Tuple5(
                    NegotiationEntity.STATUS_REJECTED,
                    null,
                    "${neg.historyLog}\n[$stamp] Propriétaire REFUSE la proposition",
                    "❌ Votre proposition pour ${neg.vehicleTitle} n'a pas pu être retenue. N'hésitez pas à formuler une nouvelle offre.",
                    "Votre proposition pour ${neg.vehicleTitle} a été refusée."
                )
            }
        }

        negotiationDao.update(
            neg.copy(
                status = newStatus,
                counterPriceFcfa = if (decision == NegotiationEntity.STATUS_COUNTERED) counterPriceFcfa else neg.counterPriceFcfa,
                agreementCode = agreement ?: neg.agreementCode,
                historyLog = newLog,
                updatedAt = System.currentTimeMillis()
            )
        )

        if (conv != null) {
            sendMessage(
                conversationId = conv.id,
                senderRole = UserEntity.ROLE_OWNER,
                senderName = "Direction NDAO'AUTO",
                type = MessageEntity.TYPE_PRICE_OFFER,
                content = chatMsg,
                vehicleId = neg.vehicleId,
                priceValue = counterPriceFcfa ?: neg.proposedPriceFcfa
            )
        }
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_USER,
                recipientUserId = neg.userId,
                category = "NEGOCIATION",
                title = "Réponse négociation",
                body = notifBody,
                relatedId = neg.id
            )
        )
        return ActionResult.Success("Réponse enregistrée et transmise au client.")
    }

    suspend fun acceptCounterOfferByUser(negotiationId: Long): ActionResult {
        val neg = negotiationDao.getById(negotiationId) ?: return ActionResult.Error("Négociation introuvable.")
        val counter = neg.counterPriceFcfa ?: return ActionResult.Error("Aucune contre-proposition active.")
        val stamp = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE).format(Date())
        val code = "ACC-${(10000..99999).random()}"
        negotiationDao.update(
            neg.copy(
                status = NegotiationEntity.STATUS_ACCEPTED,
                proposedPriceFcfa = counter,
                agreementCode = code,
                historyLog = "${neg.historyLog}\n[$stamp] Client ACCEPTE la contre-proposition à $counter FCFA (Accord $code)",
                updatedAt = System.currentTimeMillis()
            )
        )
        val conv = messagingDao.getConversationForUser(neg.userId)
        if (conv != null) {
            sendMessage(
                conversationId = conv.id,
                senderRole = UserEntity.ROLE_USER,
                senderName = neg.userName,
                type = MessageEntity.TYPE_PRICE_OFFER,
                content = "✅ J'accepte votre contre-proposition de $counter FCFA pour ${neg.vehicleTitle} (Accord $code).",
                vehicleId = neg.vehicleId,
                priceValue = counter
            )
        }
        return ActionResult.Success("Accord conclu ! Fiche $code générée.")
    }

    suspend fun updateOrderStatus(orderId: Long, newStatus: String) {
        val order = orderDao.getById(orderId) ?: return
        orderDao.update(order.copy(status = newStatus))
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_USER,
                recipientUserId = order.userId,
                category = "COMMANDE",
                title = "Mise à jour commande ${order.orderRef}",
                body = "Statut de votre commande ${order.vehicleTitle} : $newStatus",
                relatedId = order.id
            )
        )
    }

    // ==================== APPOINTMENTS ====================

    suspend fun requestAppointment(
        user: UserEntity,
        vehicle: VehicleEntity,
        dateTimeLabel: String,
        type: String,
        notes: String = ""
    ): Long {
        val apptId = appointmentDao.insert(
            AppointmentEntity(
                userId = user.id,
                userName = user.fullName,
                userPhone = user.phone,
                vehicleId = vehicle.id,
                vehicleTitle = vehicle.displayTitle,
                dateTimeLabel = dateTimeLabel,
                type = type,
                status = "PENDING",
                notes = notes
            )
        )
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_OWNER,
                category = "RENDEZ_VOUS",
                title = "Nouveau rendez-vous demandé",
                body = "${user.fullName} souhaite : $type ($dateTimeLabel) pour ${vehicle.displayTitle}.",
                relatedId = apptId
            )
        )
        return apptId
    }

    suspend fun updateAppointmentStatus(id: Long, status: String) {
        val appt = appointmentDao.getById(id) ?: return
        appointmentDao.update(appt.copy(status = status))
        notificationDao.insert(
            NotificationEntity(
                recipientRole = UserEntity.ROLE_USER,
                recipientUserId = appt.userId,
                category = "RENDEZ_VOUS",
                title = "Rendez-vous $status",
                body = "Votre demande pour ${appt.vehicleTitle} (${appt.dateTimeLabel}) est désormais : $status.",
                relatedId = appt.id
            )
        )
    }

    // ==================== OWNER USER MODERATION & NOTIFICATIONS ====================

    suspend fun updateUserStatus(userId: Long, newStatus: String, reason: String = "") {
        val u = userDao.getUserById(userId) ?: return
        if (u.role == UserEntity.ROLE_OWNER) return
        val cleanReason = if (newStatus == UserEntity.STATUS_BLACKLISTED) reason.trim() else ""
        userDao.update(u.copy(status = newStatus, blacklistReason = cleanReason))
        val conv = messagingDao.getConversationForUser(userId)
        if (conv != null) {
            val shouldBlock = newStatus == UserEntity.STATUS_BLOCKED || newStatus == UserEntity.STATUS_BLACKLISTED
            messagingDao.updateConversation(conv.copy(isBlocked = shouldBlock))
        }
        val reasonSuffix = if (cleanReason.isNotBlank()) " ($cleanReason)" else ""
        activityLogDao.insert(
            ActivityLogEntity(
                actorRole = UserEntity.ROLE_OWNER,
                actorName = "Propriétaire NDAO'AUTO",
                action = when (newStatus) {
                    UserEntity.STATUS_BLACKLISTED -> "LISTE_NOIRE_UTILISATEUR"
                    UserEntity.STATUS_BLOCKED -> "BLOCAGE_UTILISATEUR"
                    else -> "MODERATION_UTILISATEUR"
                },
                details = "@${u.username} -> $newStatus$reasonSuffix"
            )
        )
    }

    suspend fun markNotificationRead(id: Long) = notificationDao.markRead(id)
    suspend fun markAllOwnerNotificationsRead() = notificationDao.markAllOwnerRead()
    suspend fun markAllUserNotificationsRead(userId: Long) = notificationDao.markAllUserRead(userId)

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
