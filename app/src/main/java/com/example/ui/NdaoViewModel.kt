package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AnnouncementCommentEntity
import com.example.data.local.AnnouncementEntity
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
import com.example.data.repository.ActionResult
import com.example.data.repository.AiChatState
import com.example.data.repository.AuthResult
import com.example.data.repository.CarAiRepository
import com.example.data.repository.NdaoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiBubble(
    val isUser: Boolean,
    val text: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class NdaoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NdaoDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    val repo = NdaoRepository(db, prefs)
    private val aiRepo = CarAiRepository(db)

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    val isDarkTheme: StateFlow<Boolean> = prefs.isDarkTheme.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    val selectedThemeId: StateFlow<Int> = prefs.selectedThemeId.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )

    val isDataSaver: StateFlow<Boolean> = prefs.isDataSaver.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    val languageCode: StateFlow<String> = prefs.languageCode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "fr"
    )

    val deleteWindowMinutes: StateFlow<Int> = prefs.deleteWindowMinutes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 60
    )

    val loggedInUserId: StateFlow<Long?> = prefs.loggedInUserId.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val currentUser: StateFlow<UserEntity?> = loggedInUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repo.observeUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val vehicles: StateFlow<List<VehicleEntity>> = repo.allVehicles.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val announcements: StateFlow<List<AnnouncementEntity>> = repo.allAnnouncements.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allAnnouncementComments: StateFlow<List<AnnouncementCommentEntity>> = repo.allAnnouncementComments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val ownerFollowerCount: StateFlow<Int> = repo.ownerFollowerCount.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )

    val userLikedAnnouncementIds: StateFlow<Set<Long>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptySet())
        else repo.observeUserAnnouncementLikes(u.id).map { list -> list.map { it.announcementId }.toSet() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allUsers: StateFlow<List<UserEntity>> = repo.allUsers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allRecoveryRequests: StateFlow<List<RecoveryRequestEntity>> = repo.allRecoveryRequests.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allOrders: StateFlow<List<OrderEntity>> = repo.allOrders.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allNegotiations: StateFlow<List<NegotiationEntity>> = repo.allNegotiations.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allConversations: StateFlow<List<ConversationEntity>> = repo.allConversations.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allAppointments: StateFlow<List<AppointmentEntity>> = repo.allAppointments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val ownerNotifications: StateFlow<List<NotificationEntity>> = repo.ownerNotifications.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val recentLogs = repo.recentLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val currentUserOrders: StateFlow<List<OrderEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeUserOrders(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserNegotiations: StateFlow<List<NegotiationEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeUserNegotiations(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserAppointments: StateFlow<List<AppointmentEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeUserAppointments(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserNotifications: StateFlow<List<NotificationEntity>> = currentUser.flatMapLatest { u ->
        when {
            u == null -> flowOf(emptyList())
            u.role == UserEntity.ROLE_OWNER -> repo.ownerNotifications
            else -> repo.observeUserNotifications(u.id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserConversation: StateFlow<ConversationEntity?> = currentUser.flatMapLatest { u ->
        if (u == null || u.role == UserEntity.ROLE_OWNER) flowOf(null) else repo.observeUserConversation(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUserPreferences: StateFlow<List<UserCarPreferenceEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeUserPreferences(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedMessages: StateFlow<List<SavedMessageEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeSavedMessages(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<String?>(null)
    val authSuccess: StateFlow<String?> = _authSuccess.asStateFlow()

    private val _recoveryCheckPhone = MutableStateFlow("")
    val recoveryByPhone: StateFlow<List<RecoveryRequestEntity>> = _recoveryCheckPhone.flatMapLatest { p ->
        if (p.isBlank()) flowOf(emptyList()) else repo.observeRecoveryByPhone(p)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Assistant state
    private val _aiMessages = MutableStateFlow(
        listOf(
            AiBubble(
                isUser = false,
                text = "Bienvenue dans l'Assistant Automobile NDAO'AUTO. Je réponds exclusivement sur la base du catalogue validé par le propriétaire. Quel véhicule recherchez-vous ?"
            )
        )
    )
    val aiMessages: StateFlow<List<AiBubble>> = _aiMessages.asStateFlow()

    private val _aiState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiState: StateFlow<AiChatState> = _aiState.asStateFlow()

    fun clearToast() { _toastMessage.value = null }
    fun clearAuthFeedback() {
        _authError.value = null
        _authSuccess.value = null
    }

    fun showToast(msg: String) { _toastMessage.value = msg }

    fun setDarkTheme(dark: Boolean) = viewModelScope.launch { prefs.setDarkTheme(dark) }
    fun setSelectedThemeId(themeId: Int) = viewModelScope.launch { prefs.setSelectedThemeId(themeId) }
    fun setDataSaver(enabled: Boolean) = viewModelScope.launch { prefs.setDataSaver(enabled) }
    fun setLanguageCode(code: String) = viewModelScope.launch { prefs.setLanguageCode(code) }
    fun setDeleteWindowMinutes(min: Int) = viewModelScope.launch { prefs.setDeleteWindowMinutes(min) }

    // ==================== AUTH ====================

    fun login(identifierOrPhone: String, password: String) {
        viewModelScope.launch {
            clearAuthFeedback()
            when (val res = repo.login(identifierOrPhone, password)) {
                is AuthResult.Success -> _authSuccess.value = "Bienvenue ${res.user.fullName}"
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun registerUser(
        lastName: String,
        firstName: String,
        phone: String,
        username: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            clearAuthFeedback()
            when (val res = repo.registerUser(lastName, firstName, phone, username, password, confirmPassword, acceptedTerms)) {
                is ActionResult.Success -> {
                    _authSuccess.value = res.message
                    onSuccess()
                }
                is ActionResult.Error -> _authError.value = res.message
            }
        }
    }

    fun submitRecoveryRequest(lastName: String, firstName: String, phone: String) {
        viewModelScope.launch {
            clearAuthFeedback()
            _recoveryCheckPhone.value = phone
            when (val res = repo.submitRecoveryRequest(lastName, firstName, phone)) {
                is ActionResult.Success -> _authSuccess.value = res.message
                is ActionResult.Error -> _authError.value = res.message
            }
        }
    }

    fun watchRecoveryPhone(phone: String) {
        _recoveryCheckPhone.value = phone
    }

    fun completePasswordReset(requestId: Long, newPass: String, confirmPass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            clearAuthFeedback()
            when (val res = repo.completePasswordReset(requestId, newPass, confirmPass)) {
                is ActionResult.Success -> {
                    _authSuccess.value = res.message
                    onSuccess()
                }
                is ActionResult.Error -> _authError.value = res.message
            }
        }
    }

    fun logout() = viewModelScope.launch { repo.logout() }

    fun updateProfile(firstName: String, lastName: String, phone: String, avatarUri: String?) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.updateUserProfile(u.id, firstName, lastName, phone, avatarUri)) {
                is ActionResult.Success -> showToast(res.message)
                is ActionResult.Error -> showToast(res.message)
            }
        }
    }

    fun changePassword(currentPass: String, newPass: String, confirmPass: String, onDone: () -> Unit) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.changePassword(u.id, currentPass, newPass, confirmPass)) {
                is ActionResult.Success -> {
                    showToast(res.message)
                    onDone()
                }
                is ActionResult.Error -> showToast(res.message)
            }
        }
    }

    // ==================== VEHICLES & INTERACTIONS ====================

    fun observeVehicle(id: Long): Flow<VehicleEntity?> = repo.observeVehicle(id)
    fun observePriceHistory(id: Long): Flow<List<PriceHistoryEntity>> = repo.observePriceHistory(id)
    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> = repo.observeMessages(conversationId)

    fun recordView(vehicle: VehicleEntity) {
        val u = currentUser.value ?: return
        viewModelScope.launch { repo.recordVehicleView(u, vehicle) }
    }

    fun toggleFavorite(vehicle: VehicleEntity) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val fav = repo.toggleFavorite(u, vehicle)
            showToast(if (fav) "Ajouté aux favoris" else "Retiré des favoris")
        }
    }

    fun toggleInterested(vehicle: VehicleEntity) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val res = repo.toggleInterested(u, vehicle)
            showToast(if (res) "Intérêt signalé au propriétaire !" else "Intérêt retiré")
        }
    }

    fun markNotInterested(vehicle: VehicleEntity) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            repo.markNotInterested(u, vehicle)
            showToast("Recommandations similaires réduites.")
        }
    }

    fun recordShare(vehicleId: Long) = viewModelScope.launch { repo.incrementVehicleShare(currentUser.value, vehicleId) }

    fun placeOrder(vehicle: VehicleEntity, onOpenChat: (Long) -> Unit) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val convId = repo.placeOrder(u, vehicle)
            showToast("Fiche véhicule et commande envoyées au propriétaire.")
            onOpenChat(convId)
        }
    }

    fun openChatWithOwner(onOpenChat: (Long) -> Unit) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val conv = repo.ensureConversationForUser(u)
            onOpenChat(conv.id)
        }
    }

    fun proposePrice(vehicle: VehicleEntity, offeredPrice: Long) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.submitNegotiationOffer(u, vehicle, offeredPrice)) {
                is ActionResult.Success -> showToast(res.message)
                is ActionResult.Error -> showToast(res.message)
            }
        }
    }

    fun requestAppointment(vehicle: VehicleEntity, dateTimeLabel: String, type: String, notes: String) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            repo.requestAppointment(u, vehicle, dateTimeLabel, type, notes)
            showToast("Demande de rendez-vous transmise.")
        }
    }

    fun acceptCounterOffer(negId: Long) {
        viewModelScope.launch {
            when (val res = repo.acceptCounterOfferByUser(negId)) {
                is ActionResult.Success -> showToast(res.message)
                is ActionResult.Error -> showToast(res.message)
            }
        }
    }

    // ==================== ANNOUNCEMENTS & URGENT CONTACT ====================

    fun toggleAnnouncementLike(id: Long) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val liked = repo.toggleAnnouncementLike(u, id)
            showToast(if (liked) "Annonce aimée ❤️" else "Mention J'aime retirée")
        }
    }

    fun addAnnouncementComment(announcementId: Long, content: String) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.addAnnouncementComment(u, announcementId, content)) {
                is ActionResult.Success -> showToast(res.message)
                is ActionResult.Error -> showToast(res.message)
            }
        }
    }

    fun toggleFollowOwner() {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val nowFollowing = repo.toggleFollowOwner(u)
            showToast(if (nowFollowing) "Vous suivez maintenant NDAO'AUTO ✓" else "Abonnement retiré")
        }
    }

    fun logUrgentContactClick() {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            repo.notifyOwnerUserActivity(
                user = u,
                category = "CONTACT_URGENT",
                title = "Contact urgent WhatsApp",
                body = "${u.fullName} (@${u.username} • ${u.phone}) a ouvert le contact urgent WhatsApp (777308383)."
            )
        }
    }

    fun likeAnnouncement(id: Long) = viewModelScope.launch { repo.likeAnnouncement(currentUser.value, id) }
    fun shareAnnouncement(id: Long) = viewModelScope.launch { repo.shareAnnouncement(currentUser.value, id) }

    // ==================== MESSAGING ====================

    fun markConversationRead(convId: Long) {
        val u = currentUser.value ?: return
        viewModelScope.launch { repo.markConversationRead(convId, u.role) }
    }

    fun sendMessage(
        conversationId: Long,
        type: String = MessageEntity.TYPE_TEXT,
        content: String,
        attachmentUri: String? = null,
        attachmentLabel: String? = null,
        vehicleId: Long? = null,
        priceValue: Long? = null,
        replyToId: Long? = null,
        replyPreview: String? = null
    ) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            val id = repo.sendMessage(
                conversationId = conversationId,
                senderRole = u.role,
                senderName = if (u.role == UserEntity.ROLE_OWNER) "Direction NDAO'AUTO" else u.fullName,
                type = type,
                content = content,
                attachmentUri = attachmentUri,
                attachmentLabel = attachmentLabel,
                vehicleId = vehicleId,
                priceValue = priceValue,
                replyToMessageId = replyToId,
                replyPreview = replyPreview
            )
            if (id == 0L) showToast("Impossible d'envoyer le message.")
        }
    }

    fun deleteForMe(messageId: Long) {
        val u = currentUser.value ?: return
        viewModelScope.launch { repo.deleteMessageForMe(messageId, u.role) }
    }

    fun deleteForEveryone(messageId: Long) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.deleteMessageForEveryone(messageId, u.role, deleteWindowMinutes.value)) {
                is ActionResult.Success -> showToast(res.message)
                is ActionResult.Error -> showToast(res.message)
            }
        }
    }

    fun editMessage(messageId: Long, newContent: String) = viewModelScope.launch { repo.editMessage(messageId, newContent) }
    fun togglePinMessage(messageId: Long) = viewModelScope.launch { repo.togglePinMessage(messageId) }
    fun toggleReaction(messageId: Long, emoji: String) = viewModelScope.launch { repo.toggleReaction(messageId, emoji) }
    fun saveMessage(msg: MessageEntity) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            repo.saveMessageIndependently(u.id, msg)
            showToast("Message enregistré dans votre coffre indépendant.")
        }
    }
    fun deleteSavedMessage(id: Long) = viewModelScope.launch { repo.deleteSavedMessage(id) }
    fun reportMessage(msg: MessageEntity) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            repo.reportMessage(msg, u.fullName)
            showToast("Message signalé au propriétaire.")
        }
    }
    fun toggleConversationFlag(
        convId: Long,
        isArchived: Boolean? = null,
        isFavorite: Boolean? = null,
        isMuted: Boolean? = null,
        isBlocked: Boolean? = null
    ) = viewModelScope.launch {
        repo.updateConversationFlags(convId, isArchived, isFavorite, isMuted, isBlocked)
    }

    // ==================== OWNER ACTIONS ====================

    suspend fun verifyOwnerSensitivePin(password: String): Boolean = repo.verifyOwnerPassword(password)

    fun saveVehicle(vehicle: VehicleEntity) = viewModelScope.launch {
        when (val res = repo.saveVehicle(vehicle)) {
            is ActionResult.Success -> showToast(res.message)
            is ActionResult.Error -> showToast(res.message)
        }
    }

    fun duplicateVehicle(vehicle: VehicleEntity) = viewModelScope.launch {
        repo.duplicateVehicle(vehicle)
        showToast("Fiche véhicule dupliquée.")
    }

    fun updateVehicleAvailability(id: Long, status: String) = viewModelScope.launch {
        repo.updateVehicleAvailability(id, status)
        showToast("Disponibilité mise à jour : $status")
    }

    fun deleteVehicle(id: Long) = viewModelScope.launch {
        repo.deleteVehicle(id)
        showToast("Véhicule supprimé.")
    }

    fun saveAnnouncement(item: AnnouncementEntity) = viewModelScope.launch {
        repo.saveAnnouncement(item)
        showToast("Annonce publiée et diffusée à tous les utilisateurs.")
    }

    fun deleteAnnouncement(id: Long) = viewModelScope.launch {
        repo.deleteAnnouncement(id)
        showToast("Annonce supprimée.")
    }

    fun authorizeRecovery(requestId: Long) = viewModelScope.launch {
        when (val res = repo.authorizeRecoveryRequest(requestId)) {
            is ActionResult.Success -> showToast(res.message)
            is ActionResult.Error -> showToast(res.message)
        }
    }

    fun rejectRecovery(requestId: Long) = viewModelScope.launch {
        when (val res = repo.rejectRecoveryRequest(requestId)) {
            is ActionResult.Success -> showToast(res.message)
            is ActionResult.Error -> showToast(res.message)
        }
    }

    fun respondToNegotiation(negId: Long, decision: String, counterPrice: Long? = null) = viewModelScope.launch {
        when (val res = repo.respondToNegotiation(negId, decision, counterPrice)) {
            is ActionResult.Success -> showToast(res.message)
            is ActionResult.Error -> showToast(res.message)
        }
    }

    fun updateOrderStatus(orderId: Long, status: String) = viewModelScope.launch {
        repo.updateOrderStatus(orderId, status)
        showToast("Commande mise à jour.")
    }

    fun updateAppointmentStatus(id: Long, status: String) = viewModelScope.launch {
        repo.updateAppointmentStatus(id, status)
        showToast("Rendez-vous mis à jour.")
    }

    fun updateUserStatus(userId: Long, status: String, reason: String = "") = viewModelScope.launch {
        repo.updateUserStatus(userId, status, reason)
        showToast(
            when (status) {
                UserEntity.STATUS_BLACKLISTED -> "Utilisateur ajouté à la liste noire."
                UserEntity.STATUS_BLOCKED -> "Utilisateur bloqué."
                UserEntity.STATUS_SUSPENDED -> "Utilisateur suspendu."
                else -> "Compte utilisateur réactivé."
            }
        )
    }

    fun markNotificationRead(id: Long) = viewModelScope.launch { repo.markNotificationRead(id) }
    fun markAllNotificationsRead() {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            if (u.role == UserEntity.ROLE_OWNER) repo.markAllOwnerNotificationsRead()
            else repo.markAllUserNotificationsRead(u.id)
        }
    }

    // ==================== FIREBASE AI LOGIC ASSISTANT ====================

    fun askAiAssistant(question: String) {
        val q = question.trim()
        if (q.isEmpty()) return
        val u = currentUser.value
        _aiMessages.value = _aiMessages.value + AiBubble(isUser = true, text = q)
        viewModelScope.launch {
            if (u != null) {
                repo.notifyOwnerUserActivity(
                    u,
                    "ASSISTANT_IA",
                    "Question Assistant IA",
                    "${u.fullName} a demandé à l'assistant : « ${q.take(80)} »"
                )
            }
            aiRepo.askAssistantStream(q).collect { state ->
                _aiState.value = state
                when (state) {
                    is AiChatState.Success -> {
                        _aiMessages.value = _aiMessages.value + AiBubble(isUser = false, text = state.text)
                    }
                    is AiChatState.Error -> {
                        _aiMessages.value = _aiMessages.value + AiBubble(isUser = false, text = "⚠️ ${state.message}")
                    }
                    else -> Unit
                }
            }
        }
    }
}
