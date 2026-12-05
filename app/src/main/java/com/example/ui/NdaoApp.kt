package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.UserEntity
import com.example.ui.screens.auth.AuthFlowHost
import com.example.ui.screens.messaging.ChatScreen
import com.example.ui.screens.messaging.ConversationsListScreen
import com.example.ui.screens.messaging.NotificationsScreen
import com.example.ui.screens.messaging.SavedMessagesScreen
import com.example.ui.screens.owner.OwnerAnnouncementsTab
import com.example.ui.screens.owner.OwnerDashboardTab
import com.example.ui.screens.owner.OwnerOperationsTab
import com.example.ui.screens.owner.OwnerUsersAndRecoveryTab
import com.example.ui.screens.owner.OwnerVehiclesTab
import com.example.ui.screens.user.AiAssistantScreen
import com.example.ui.screens.user.AnnoncesReelsScreen
import com.example.ui.screens.user.CatalogScreen
import com.example.ui.screens.user.ComparatorScreen
import com.example.ui.screens.user.UserHomeScreen
import com.example.ui.screens.user.UserProfileScreen
import com.example.ui.screens.user.VehicleDetailScreen
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalNdaoBrandColors
import com.example.ui.theme.NdaoAutoTheme
import kotlinx.coroutines.launch

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class VehicleDetail(val vehicleId: Long) : OverlayRoute
    data class Chat(val conversationId: Long) : OverlayRoute
    data object SavedMessages : OverlayRoute
    data object Notifications : OverlayRoute
    data object AiAssistant : OverlayRoute
    data object Comparator : OverlayRoute
}

@Composable
fun NdaoApp(vm: NdaoViewModel = viewModel()) {
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val isDarkTheme by vm.isDarkTheme.collectAsStateWithLifecycle()
    val selectedThemeId by vm.selectedThemeId.collectAsStateWithLifecycle()
    val isDataSaver by vm.isDataSaver.collectAsStateWithLifecycle()
    val languageCode by vm.languageCode.collectAsStateWithLifecycle()
    val deleteWindowMinutes by vm.deleteWindowMinutes.collectAsStateWithLifecycle()

    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val announcements by vm.announcements.collectAsStateWithLifecycle()
    val allAnnouncementComments by vm.allAnnouncementComments.collectAsStateWithLifecycle()
    val ownerFollowerCount by vm.ownerFollowerCount.collectAsStateWithLifecycle()
    val likedAnnouncementIds by vm.userLikedAnnouncementIds.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val recoveryRequests by vm.allRecoveryRequests.collectAsStateWithLifecycle()
    val recoveryForPhone by vm.recoveryByPhone.collectAsStateWithLifecycle()
    val allOrders by vm.allOrders.collectAsStateWithLifecycle()
    val allNegotiations by vm.allNegotiations.collectAsStateWithLifecycle()
    val allConversations by vm.allConversations.collectAsStateWithLifecycle()
    val allAppointments by vm.allAppointments.collectAsStateWithLifecycle()
    val recentLogs by vm.recentLogs.collectAsStateWithLifecycle()

    val userOrders by vm.currentUserOrders.collectAsStateWithLifecycle()
    val userNegotiations by vm.currentUserNegotiations.collectAsStateWithLifecycle()
    val userAppointments by vm.currentUserAppointments.collectAsStateWithLifecycle()
    val userNotifications by vm.currentUserNotifications.collectAsStateWithLifecycle()
    val userConversation by vm.currentUserConversation.collectAsStateWithLifecycle()
    val userPreferences by vm.currentUserPreferences.collectAsStateWithLifecycle()
    val savedMessages by vm.savedMessages.collectAsStateWithLifecycle()

    val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()

    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val authSuccess by vm.authSuccess.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            snackbarHostState.showSnackbar(toastMessage!!)
            vm.clearToast()
        }
    }

    NdaoAutoTheme(darkTheme = isDarkTheme, themeId = selectedThemeId) {
        val user = currentUser
        var overlay by remember(user?.id) { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
        var userTab by remember(user?.id) { mutableIntStateOf(0) }
        var ownerTab by remember(user?.id) { mutableIntStateOf(0) }
        var ownerUsersSubTab by remember(user?.id) { mutableIntStateOf(0) }
        val scope = rememberCoroutineScope()

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (user != null && overlay == OverlayRoute.None) {
                    val brandColors = LocalNdaoBrandColors.current
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val navItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.16f),
                        unselectedIconColor = brandColors.onHeaderContainer.copy(alpha = 0.72f),
                        unselectedTextColor = brandColors.onHeaderContainer.copy(alpha = 0.72f)
                    )
                    if (user.role == UserEntity.ROLE_OWNER) {
                        val pendingRec = recoveryRequests.count { it.status == "PENDING" }
                        val unreadOwnerMsgs = allConversations.sumOf { it.unreadForOwner }
                        NavigationBar(
                            containerColor = brandColors.headerContainer,
                            contentColor = brandColors.onHeaderContainer
                        ) {
                            NavigationBarItem(
                                selected = ownerTab == 0,
                                onClick = { ownerTab = 0 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Tableau") },
                                label = { Text("Tableau", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("owner_nav_dashboard")
                            )
                            NavigationBarItem(
                                selected = ownerTab == 1,
                                onClick = { ownerTab = 1 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.DirectionsCar, contentDescription = "Parc") },
                                label = { Text("Parc", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("owner_nav_vehicles")
                            )
                            NavigationBarItem(
                                selected = ownerTab == 2,
                                onClick = { ownerTab = 2 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.PlayCircle, contentDescription = "Annonces") },
                                label = { Text("Annonces", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                            NavigationBarItem(
                                selected = ownerTab == 3,
                                onClick = { ownerTab = 3 },
                                colors = navItemColors,
                                icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Opérations") },
                                label = { Text("Gestion", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                            NavigationBarItem(
                                selected = ownerTab == 4,
                                onClick = { ownerTab = 4 },
                                colors = navItemColors,
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (unreadOwnerMsgs > 0) {
                                                Badge(containerColor = CrimsonError) { Text(unreadOwnerMsgs.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Messages")
                                    }
                                },
                                label = { Text("Messages", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                            NavigationBarItem(
                                selected = ownerTab == 5,
                                onClick = { ownerTab = 5 },
                                colors = navItemColors,
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (pendingRec > 0) {
                                                Badge(containerColor = CrimsonError) { Text(pendingRec.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Comptes")
                                    }
                                },
                                label = { Text("Comptes", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("owner_nav_users_recovery")
                            )
                        }
                    } else {
                        val unreadUserMsgs = userConversation?.unreadForUser ?: 0
                        NavigationBar(
                            containerColor = brandColors.headerContainer,
                            contentColor = brandColors.onHeaderContainer
                        ) {
                            NavigationBarItem(
                                selected = userTab == 0,
                                onClick = { userTab = 0 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.Home, contentDescription = "Accueil") },
                                label = { Text("Accueil", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("user_nav_home")
                            )
                            NavigationBarItem(
                                selected = userTab == 1,
                                onClick = { userTab = 1 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.DirectionsCar, contentDescription = "Catalogue") },
                                label = { Text("Catalogue", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("user_nav_catalog")
                            )
                            NavigationBarItem(
                                selected = userTab == 2,
                                onClick = { userTab = 2 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.PlayCircle, contentDescription = "Annonces") },
                                label = { Text("Annonces", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("user_nav_reels")
                            )
                            NavigationBarItem(
                                selected = userTab == 3,
                                onClick = { userTab = 3 },
                                colors = navItemColors,
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (unreadUserMsgs > 0) {
                                                Badge(containerColor = CrimsonError) { Text(unreadUserMsgs.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Messages")
                                    }
                                },
                                label = { Text("Messages", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("user_nav_messages")
                            )
                            NavigationBarItem(
                                selected = userTab == 4,
                                onClick = { userTab = 4 },
                                colors = navItemColors,
                                icon = { Icon(Icons.Filled.Person, contentDescription = "Profil") },
                                label = { Text("Profil", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("user_nav_profile")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (user == null) {
                    AuthFlowHost(
                        authError = authError,
                        authSuccess = authSuccess,
                        recoveryRequestsForPhone = recoveryForPhone,
                        onClearFeedback = vm::clearAuthFeedback,
                        onLogin = vm::login,
                        onRegister = vm::registerUser,
                        onSubmitRecovery = vm::submitRecoveryRequest,
                        onWatchRecoveryPhone = vm::watchRecoveryPhone,
                        onCompleteReset = vm::completePasswordReset
                    )
                } else {
                    when (val currentOverlay = overlay) {
                        is OverlayRoute.VehicleDetail -> {
                            val selectedVehicle by vm.observeVehicle(currentOverlay.vehicleId).collectAsStateWithLifecycle(initialValue = null)
                            val priceHistory by vm.observePriceHistory(currentOverlay.vehicleId).collectAsStateWithLifecycle(initialValue = emptyList())
                            val pref = userPreferences.firstOrNull { it.vehicleId == currentOverlay.vehicleId }
                            VehicleDetailScreen(
                                vehicle = selectedVehicle,
                                priceHistory = priceHistory,
                                preference = pref,
                                dataSaver = isDataSaver,
                                onBack = { overlay = OverlayRoute.None },
                                onRecordView = vm::recordView,
                                onOrder = { v ->
                                    vm.placeOrder(v) { convId ->
                                        overlay = OverlayRoute.Chat(convId)
                                    }
                                },
                                onInterested = vm::toggleInterested,
                                onNegotiate = vm::proposePrice,
                                onMessageOwner = {
                                    vm.openChatWithOwner { convId ->
                                        overlay = OverlayRoute.Chat(convId)
                                    }
                                },
                                onToggleSave = vm::toggleFavorite,
                                onRequestVisit = vm::requestAppointment,
                                onShare = { v -> vm.recordShare(v.id) }
                            )
                        }

                        is OverlayRoute.Chat -> {
                            val conv = allConversations.firstOrNull { it.id == currentOverlay.conversationId } ?: userConversation
                            val msgs by vm.observeMessages(currentOverlay.conversationId).collectAsStateWithLifecycle(initialValue = emptyList())
                            ChatScreen(
                                conversation = conv,
                                messages = msgs,
                                vehicles = vehicles,
                                currentUser = user,
                                allConversations = allConversations,
                                onMarkRead = vm::markConversationRead,
                                onSendMessage = { type, content, uri, label, vid, price, repId, repPrev ->
                                    vm.sendMessage(currentOverlay.conversationId, type, content, uri, label, vid, price, repId, repPrev)
                                },
                                onDeleteForMe = vm::deleteForMe,
                                onDeleteForEveryone = vm::deleteForEveryone,
                                onEditMessage = vm::editMessage,
                                onTogglePin = vm::togglePinMessage,
                                onToggleReaction = vm::toggleReaction,
                                onSaveMessage = vm::saveMessage,
                                onReportMessage = vm::reportMessage,
                                onForwardMessage = { targetConvId, msg ->
                                    vm.sendMessage(targetConvId, msg.type, msg.content, msg.attachmentUri, msg.attachmentLabel, msg.vehicleId, msg.priceValue)
                                    vm.showToast("Message transféré.")
                                },
                                onToggleConvFlag = vm::toggleConversationFlag,
                                onQuickOrderNegotiate = vm::proposePrice,
                                onQuickOrderVisit = { v ->
                                    vm.requestAppointment(v, "Prochain créneau disponible", "Visite Showroom", "Suite à ma commande")
                                },
                                onQuickOrderCallback = { v ->
                                    vm.requestAppointment(v, "Rappel immédiat", "Rappel téléphonique", "Suite à ma commande")
                                },
                                onOpenVehicle = { vid -> overlay = OverlayRoute.VehicleDetail(vid) },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        OverlayRoute.SavedMessages -> {
                            SavedMessagesScreen(
                                savedMessages = savedMessages,
                                onDeleteSaved = vm::deleteSavedMessage,
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        OverlayRoute.Notifications -> {
                            NotificationsScreen(
                                notifications = userNotifications,
                                onMarkRead = vm::markNotificationRead,
                                onMarkAllRead = vm::markAllNotificationsRead,
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        OverlayRoute.AiAssistant -> {
                            AiAssistantScreen(
                                messages = aiMessages,
                                aiState = aiState,
                                onAsk = vm::askAiAssistant,
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        OverlayRoute.Comparator -> {
                            ComparatorScreen(
                                vehicles = vehicles,
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        OverlayRoute.None -> {
                            if (user.role == UserEntity.ROLE_OWNER) {
                                when (ownerTab) {
                                    0 -> OwnerDashboardTab(
                                        vehicles = vehicles,
                                        announcements = announcements,
                                        users = allUsers,
                                        orders = allOrders,
                                        negotiations = allNegotiations,
                                        conversations = allConversations,
                                        appointments = allAppointments,
                                        recoveryRequests = recoveryRequests,
                                        recentLogs = recentLogs,
                                        unreadNotifications = userNotifications.count { !it.isRead },
                                        isDarkTheme = isDarkTheme,
                                        selectedThemeId = selectedThemeId,
                                        deleteWindowMinutes = deleteWindowMinutes,
                                        onToggleDarkTheme = vm::setDarkTheme,
                                        onSelectTheme = vm::setSelectedThemeId,
                                        onUpdateDeleteWindow = vm::setDeleteWindowMinutes,
                                        onOpenNotifications = { overlay = OverlayRoute.Notifications },
                                        onOpenRecoveryCenter = {
                                            ownerUsersSubTab = 0
                                            ownerTab = 5
                                        },
                                        onOpenUserModeration = {
                                            ownerUsersSubTab = 1
                                            ownerTab = 5
                                        },
                                        onOpenAnnouncements = { ownerTab = 2 },
                                        onOpenVehicles = { ownerTab = 1 },
                                        onOpenOperations = { ownerTab = 3 },
                                        onOpenMessages = { ownerTab = 4 },
                                        onOpenChat = { cid -> overlay = OverlayRoute.Chat(cid) },
                                        onLogout = vm::logout
                                    )
                                    1 -> OwnerVehiclesTab(
                                        vehicles = vehicles,
                                        onSaveVehicle = vm::saveVehicle,
                                        onDuplicateVehicle = vm::duplicateVehicle,
                                        onUpdateAvailability = vm::updateVehicleAvailability,
                                        onDeleteVehicle = vm::deleteVehicle,
                                        onVerifyPin = vm::verifyOwnerSensitivePin
                                    )
                                    2 -> OwnerAnnouncementsTab(
                                        announcements = announcements,
                                        vehicles = vehicles,
                                        onSaveAnnouncement = vm::saveAnnouncement,
                                        onDeleteAnnouncement = vm::deleteAnnouncement
                                    )
                                    3 -> OwnerOperationsTab(
                                        orders = allOrders,
                                        negotiations = allNegotiations,
                                        appointments = allAppointments,
                                        onUpdateOrderStatus = vm::updateOrderStatus,
                                        onRespondNegotiation = vm::respondToNegotiation,
                                        onUpdateAppointmentStatus = vm::updateAppointmentStatus
                                    )
                                    4 -> ConversationsListScreen(
                                        isOwner = true,
                                        conversations = allConversations,
                                        onOpenConversation = { cid -> overlay = OverlayRoute.Chat(cid) },
                                        onOpenSavedMessages = { overlay = OverlayRoute.SavedMessages }
                                    )
                                    else -> OwnerUsersAndRecoveryTab(
                                        users = allUsers,
                                        recoveryRequests = recoveryRequests,
                                        initialSubTab = ownerUsersSubTab,
                                        onAuthorizeRecovery = vm::authorizeRecovery,
                                        onRejectRecovery = vm::rejectRecovery,
                                        onUpdateUserStatus = vm::updateUserStatus,
                                        onVerifyPin = vm::verifyOwnerSensitivePin
                                    )
                                }
                            } else {
                                when (userTab) {
                                    0 -> UserHomeScreen(
                                        user = user,
                                        vehicles = vehicles,
                                        announcements = announcements,
                                        preferences = userPreferences,
                                        unreadNotifications = userNotifications.count { !it.isRead },
                                        dataSaver = isDataSaver,
                                        onOpenVehicle = { vid -> overlay = OverlayRoute.VehicleDetail(vid) },
                                        onToggleFavorite = vm::toggleFavorite,
                                        onOpenCatalog = { userTab = 1 },
                                        onOpenReels = { userTab = 2 },
                                        onOpenAiAssistant = { overlay = OverlayRoute.AiAssistant },
                                        onOpenComparator = { overlay = OverlayRoute.Comparator },
                                        onOpenNotifications = { overlay = OverlayRoute.Notifications }
                                    )
                                    1 -> CatalogScreen(
                                        vehicles = vehicles,
                                        preferences = userPreferences,
                                        dataSaver = isDataSaver,
                                        onOpenVehicle = { vid -> overlay = OverlayRoute.VehicleDetail(vid) },
                                        onToggleFavorite = vm::toggleFavorite
                                    )
                                    2 -> AnnoncesReelsScreen(
                                        announcements = announcements,
                                        vehicles = vehicles,
                                        preferences = userPreferences,
                                        currentUser = user,
                                        followerCount = ownerFollowerCount,
                                        likedAnnouncementIds = likedAnnouncementIds,
                                        comments = allAnnouncementComments,
                                        dataSaver = isDataSaver,
                                        onOpenVehicle = { vid -> overlay = OverlayRoute.VehicleDetail(vid) },
                                        onOrder = { v ->
                                            vm.placeOrder(v) { cid -> overlay = OverlayRoute.Chat(cid) }
                                        },
                                        onToggleLike = { ann -> vm.toggleAnnouncementLike(ann.id) },
                                        onAddComment = vm::addAnnouncementComment,
                                        onToggleFollow = vm::toggleFollowOwner,
                                        onNotInterested = { v, scrollNext ->
                                            vm.markNotInterested(v)
                                            scope.launch { scrollNext() }
                                        },
                                        onNegotiate = vm::proposePrice,
                                        onMessageOwner = {
                                            vm.openChatWithOwner { cid -> overlay = OverlayRoute.Chat(cid) }
                                        },
                                        onShare = { ann, v ->
                                            vm.shareAnnouncement(ann.id)
                                            v?.let { vm.recordShare(it.id) }
                                        },
                                        onSave = vm::toggleFavorite
                                    )
                                    3 -> {
                                        val userConvs = listOfNotNull(userConversation)
                                        ConversationsListScreen(
                                            isOwner = false,
                                            conversations = userConvs,
                                            onOpenConversation = { cid -> overlay = OverlayRoute.Chat(cid) },
                                            onOpenSavedMessages = { overlay = OverlayRoute.SavedMessages }
                                        )
                                    }
                                    else -> UserProfileScreen(
                                        user = user,
                                        vehicles = vehicles,
                                        preferences = userPreferences,
                                        orders = userOrders,
                                        negotiations = userNegotiations,
                                        appointments = userAppointments,
                                        recoveryRequestsForPhone = recoveryForPhone,
                                        isDarkTheme = isDarkTheme,
                                        selectedThemeId = selectedThemeId,
                                        isDataSaver = isDataSaver,
                                        languageCode = languageCode,
                                        onToggleDarkTheme = vm::setDarkTheme,
                                        onSelectTheme = vm::setSelectedThemeId,
                                        onToggleDataSaver = vm::setDataSaver,
                                        onToggleLanguage = vm::setLanguageCode,
                                        onUpdateProfile = vm::updateProfile,
                                        onChangePassword = vm::changePassword,
                                        onSubmitRecovery = vm::submitRecoveryRequest,
                                        onWatchRecoveryPhone = vm::watchRecoveryPhone,
                                        onCompleteReset = vm::completePasswordReset,
                                        onAcceptCounterOffer = vm::acceptCounterOffer,
                                        onOpenVehicle = { vid -> overlay = OverlayRoute.VehicleDetail(vid) },
                                        onOpenSavedMessages = { overlay = OverlayRoute.SavedMessages },
                                        onOpenNotifications = { overlay = OverlayRoute.Notifications },
                                        onUrgentContact = vm::logUrgentContactClick,
                                        onLogout = vm::logout
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
