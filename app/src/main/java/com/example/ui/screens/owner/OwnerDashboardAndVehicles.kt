package com.example.ui.screens.owner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AppointmentEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.NegotiationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RecoveryRequestEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.NdaoMonogramBadge
import com.example.ui.components.OwnerSecurityVerifyDialog
import com.example.ui.components.ThemeSettingsSection
import com.example.ui.components.VehiclePhoto
import com.example.ui.components.VehicleTypeBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalNdaoBrandColors
import com.example.util.MediaStorageHelper
import com.example.util.formatDateTime
import com.example.util.formatPriceFcfa
import com.example.util.formatTimeShort
import com.example.util.vehicleTypeLabelFr
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerDashboardTab(
    vehicles: List<VehicleEntity>,
    announcements: List<AnnouncementEntity>,
    users: List<UserEntity>,
    orders: List<OrderEntity>,
    negotiations: List<NegotiationEntity>,
    conversations: List<ConversationEntity>,
    appointments: List<AppointmentEntity>,
    recoveryRequests: List<RecoveryRequestEntity>,
    recentLogs: List<ActivityLogEntity>,
    unreadNotifications: Int,
    isDarkTheme: Boolean,
    selectedThemeId: Int,
    deleteWindowMinutes: Int,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectTheme: (Int) -> Unit,
    onUpdateDeleteWindow: (Int) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenRecoveryCenter: () -> Unit,
    onOpenUserModeration: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenVehicles: () -> Unit,
    onOpenOperations: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val totalCars = vehicles.size
    val totalMotos = vehicles.count { it.vehicleType == VehicleEntity.TYPE_MOTO }
    val totalTricycles = vehicles.count { it.vehicleType == VehicleEntity.TYPE_TRICYCLE }
    val availCars = vehicles.count { it.availability == VehicleEntity.AVAIL_AVAILABLE }
    val reservedCars = vehicles.count { it.availability == VehicleEntity.AVAIL_RESERVED }
    val soldCars = vehicles.count { it.availability == VehicleEntity.AVAIL_SOLD }
    val totalClients = users.count { it.role == UserEntity.ROLE_USER }
    val blockedOrBlacklisted = users.count {
        it.role == UserEntity.ROLE_USER &&
            (it.status == UserEntity.STATUS_BLOCKED || it.status == UserEntity.STATUS_BLACKLISTED)
    }
    val totalViewsAndInterests = vehicles.sumOf { it.viewCount + it.interestCount }
    val totalInterests = vehicles.sumOf { it.interestCount }
    val totalShares = vehicles.sumOf { it.shareCount }
    val unreadMessages = conversations.sumOf { it.unreadForOwner }
    val ongoingOrders = orders.count { it.status != "DELIVERED" && it.status != "CANCELLED" }
    val pendingRecoveries = recoveryRequests.count { it.status == RecoveryRequestEntity.STATUS_PENDING }
    val recentConversations = remember(conversations) {
        conversations.filter { !it.isArchived }.sortedByDescending { it.lastMessageAt }.take(5)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val brandColors = LocalNdaoBrandColors.current
    val secondaryBarColor = EmeraldSuccess

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("owner_dashboard_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Deep Brand Header matching Screen 4
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = brandColors.headerContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NdaoMonogramBadge(
                                size = 36.dp,
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = brandColors.onHeaderContainer,
                                borderColor = Color.White.copy(alpha = 0.35f)
                            )
                            Text(
                                text = "NDAO' AUTO",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = CinzelFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = brandColors.onHeaderContainer
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onOpenNotifications) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifications > 0) {
                                            Badge(containerColor = CrimsonError, contentColor = Color.White) {
                                                Text(unreadNotifications.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.Notifications,
                                        contentDescription = "Notifications",
                                        tint = brandColors.onHeaderContainer
                                    )
                                }
                            }
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier.testTag("owner_logout_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Déconnexion",
                                    tint = brandColors.onHeaderContainer.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = brandColors.onHeaderContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Espace propriétaire",
                                style = MaterialTheme.typography.titleLarge,
                                color = brandColors.onHeaderContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Gérez vos annonces et vos échanges • Réf. 8383",
                                style = MaterialTheme.typography.bodyMedium,
                                color = brandColors.onHeaderContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (pendingRecoveries > 0) {
            item {
                Card(
                    onClick = onOpenRecoveryCenter,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, AmberWarning)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "$pendingRecoveries demande(s) de récupération de compte en attente",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberWarning,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onOpenRecoveryCenter,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Gérer", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Primary 2x2 KPI Grid matching Screen 4
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        value = announcements.size.toString(),
                        label = "Annonces actives",
                        subLabel = "$totalCars au parc",
                        icon = Icons.Filled.DirectionsCar,
                        accentColor = primaryColor,
                        onClick = onOpenAnnouncements,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        value = totalViewsAndInterests.toString(),
                        label = "Vues & Intérêts",
                        subLabel = "$totalInterests intéressés",
                        icon = Icons.Filled.BarChart,
                        accentColor = EmeraldSuccess,
                        onClick = onOpenVehicles,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        value = unreadMessages.toString(),
                        label = "Messages non lus",
                        subLabel = "${conversations.size} discussion(s)",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        accentColor = if (unreadMessages > 0) CrimsonError else primaryColor,
                        onClick = onOpenMessages,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        value = ongoingOrders.toString(),
                        label = "Commandes en cours",
                        subLabel = "${negotiations.size} négo • ${appointments.size} RDV",
                        icon = Icons.Filled.ShoppingCart,
                        accentColor = primaryColor,
                        onClick = onOpenOperations,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Prominent Emerald Teal CTAs
                Button(
                    onClick = onOpenAnnouncements,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Publier une annonce", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenVehicles,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, primaryColor)
                ) {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = primaryColor)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Ajouter véhicule / moto / tricycle",
                        color = primaryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Conversations Overview matching Screen 4
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Conversations",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onOpenMessages) {
                            Text("Voir tout", color = primaryColor, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (recentConversations.isEmpty()) {
                        Text(
                            "Aucune conversation client pour le moment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        recentConversations.forEachIndexed { idx, conv ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenChat(conv.id) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(primaryColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = conv.userName.firstOrNull()?.uppercase() ?: "C",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = primaryColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${conv.userName} (${conv.userPhone})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = conv.lastMessagePreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = formatTimeShort(conv.lastMessageAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (conv.unreadForOwner > 0) {
                                        Badge(containerColor = CrimsonError, contentColor = Color.White) {
                                            Text(conv.unreadForOwner.toString())
                                        }
                                    }
                                }
                            }
                            if (idx < recentConversations.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }

        // Detailed Inventory & Clients KPIs
        item {
            val kpis = listOf(
                "Motos Élec." to totalMotos.toString(),
                "Tricycles" to totalTricycles.toString(),
                "Disponibles" to availCars.toString(),
                "Réservés" to reservedCars.toString(),
                "Vendus" to soldCars.toString(),
                "Utilisateurs" to totalClients.toString(),
                "Bloqués / Noire" to blockedOrBlacklisted.toString(),
                "Négociations" to negotiations.size.toString(),
                "Partages" to totalShares.toString()
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 3
            ) {
                kpis.forEach { (label, value) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                value,
                                style = MaterialTheme.typography.titleLarge,
                                color = primaryColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Statistics Bar Chart
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Répartition du Parc & Activité",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )
                    val bars = listOf(
                        "Dispo" to availCars.toFloat(),
                        "Rés." to reservedCars.toFloat(),
                        "Vend." to soldCars.toFloat(),
                        "Cmd" to orders.size.toFloat(),
                        "Négo" to negotiations.size.toFloat(),
                        "RDV" to appointments.size.toFloat()
                    )
                    val maxVal = (bars.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val barW = size.width / (bars.size * 1.8f)
                        bars.forEachIndexed { idx, (_, value) ->
                            val x = idx * (size.width / bars.size) + barW * 0.4f
                            val h = (value / maxVal) * (size.height - 16f)
                            drawRoundRect(
                                color = if (idx % 2 == 0) primaryColor else secondaryBarColor,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h.coerceAtLeast(8f)),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        bars.forEach { (label, value) ->
                            Text(
                                "$label (${value.toInt()})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // 12 Themes & Light/Dark Settings
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                ThemeSettingsSection(
                    isDarkTheme = isDarkTheme,
                    selectedThemeId = selectedThemeId,
                    onToggleDarkTheme = onToggleDarkTheme,
                    onSelectTheme = onSelectTheme
                )
            }
        }

        // Security & Recovery Parameters Card
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Paramètres de sécurité & Récupération",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Délai suppression universelle : $deleteWindowMinutes min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { onUpdateDeleteWindow(15) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (deleteWindowMinutes == 15) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (deleteWindowMinutes == 15) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) { Text("15m") }
                            Button(
                                onClick = { onUpdateDeleteWindow(60) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (deleteWindowMinutes == 60) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (deleteWindowMinutes == 60) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) { Text("60m") }
                        }
                    }
                    Button(
                        onClick = onOpenRecoveryCenter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_settings_recovery_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Centre de récupération des comptes ($pendingRecoveries)", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onOpenUserModeration,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_settings_moderation_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = CrimsonError)
                        Spacer(Modifier.width(8.dp))
                        Text("Modération : Bloquer & Liste noire ($blockedOrBlacklisted)", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Déconnexion propriétaire sécurisée", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Recent Activity Log
        item {
            Text(
                "Activités des utilisateurs & Journal en temps réel",
                style = MaterialTheme.typography.titleMedium,
                color = primaryColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (recentLogs.isEmpty()) {
            item {
                Text(
                    "Aucune activité enregistrée pour le moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(recentLogs.take(20), key = { it.id }) { log ->
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelLarge, color = primaryColor, fontWeight = FontWeight.Bold)
                            Text(formatDateTime(log.createdAt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${log.actorName} — ${log.details}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    value: String,
    label: String,
    subLabel: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerVehiclesTab(
    vehicles: List<VehicleEntity>,
    onSaveVehicle: (VehicleEntity) -> Unit,
    onDuplicateVehicle: (VehicleEntity) -> Unit,
    onUpdateAvailability: (Long, String) -> Unit,
    onDeleteVehicle: (Long) -> Unit,
    onVerifyPin: suspend (String) -> Boolean
) {
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<VehicleEntity?>(null) }
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Parc & Catalogue (${vehicles.size})", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = {
                    editingVehicle = null
                    showCreateForm = true
                },
                modifier = Modifier.testTag("owner_add_vehicle_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Publier", fontWeight = FontWeight.Bold)
            }
        }

        if (vehicles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Aucun élément dans le parc",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Publiez vos véhicules, motos électriques ou tricycles avec leurs photos, vidéos et fiches exactes. Tous les utilisateurs reçoivent un message automatique.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                editingVehicle = null
                                showCreateForm = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Publier au catalogue", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vehicles, key = { it.id }) { v ->
                    val firstPhoto = remember(v.extraImageUris) {
                        v.extraImageUris.split("|").firstOrNull { it.isNotBlank() }
                    }
                    val photoCount = remember(v.extraImageUris) {
                        v.extraImageUris.split("|").count { it.isNotBlank() }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                VehiclePhoto(
                                    customUri = firstPhoto,
                                    contentDescription = v.displayTitle,
                                    vehicleType = v.vehicleType,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    VehicleTypeBadge(v.vehicleType)
                                    Text(v.displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${v.reference} • ${formatPriceFcfa(v.priceFcfa)}", color = primaryColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        "$photoCount photo(s) • ${if (!v.videoUri.isNullOrBlank()) "1 vidéo" else "0 vidéo"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AvailabilityBadge(v.availability)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    VehicleEntity.AVAIL_AVAILABLE to "Dispo",
                                    VehicleEntity.AVAIL_RESERVED to "Réservée",
                                    VehicleEntity.AVAIL_SOLD to "Vendue",
                                    VehicleEntity.AVAIL_ARCHIVED to "Archivée"
                                ).forEach { (status, label) ->
                                    val selected = v.availability == status
                                    Button(
                                        onClick = { onUpdateAvailability(v.id, status) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selected) primaryColor else MaterialTheme.colorScheme.surface,
                                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = {
                                    editingVehicle = v
                                    showCreateForm = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Modifier", tint = primaryColor)
                                }
                                IconButton(onClick = { onDuplicateVehicle(v) }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Dupliquer")
                                }
                                IconButton(onClick = { onSaveVehicle(v.copy(isFeatured = !v.isFeatured)) }) {
                                    Icon(Icons.Filled.Star, contentDescription = "Mettre en vedette", tint = if (v.isFeatured) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onUpdateAvailability(v.id, VehicleEntity.AVAIL_ARCHIVED) }) {
                                    Icon(Icons.Filled.Archive, contentDescription = "Archiver")
                                }
                                IconButton(onClick = { deleteCandidate = v }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateForm) {
        VehicleEditorDialog(
            initial = editingVehicle,
            onDismiss = { showCreateForm = false },
            onSave = { entity, keepAdding ->
                onSaveVehicle(entity)
                if (!keepAdding) {
                    showCreateForm = false
                }
            }
        )
    }

    if (deleteCandidate != null) {
        val target = deleteCandidate!!
        OwnerSecurityVerifyDialog(
            actionLabel = "Supprimer ${target.displayTitle}",
            onDismiss = { deleteCandidate = null },
            onVerify = onVerifyPin,
            onConfirmed = {
                onDeleteVehicle(target.id)
                deleteCandidate = null
            }
        )
    }
}

@Composable
private fun VehicleEditorDialog(
    initial: VehicleEntity?,
    onDismiss: () -> Unit,
    onSave: (VehicleEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var vehicleType by remember { mutableStateOf(initial?.vehicleType ?: VehicleEntity.TYPE_VEHICLE) }
    var brand by remember { mutableStateOf(initial?.brand ?: "") }
    var model by remember { mutableStateOf(initial?.model ?: "") }
    var version by remember { mutableStateOf(initial?.version ?: "") }
    var year by remember { mutableStateOf(initial?.year?.toString() ?: "") }
    var mileage by remember { mutableStateOf(initial?.mileageKm?.toString() ?: "") }
    var fuel by remember { mutableStateOf(initial?.fuel ?: "") }
    var transmission by remember { mutableStateOf(initial?.transmission ?: "") }
    var engineOrBatterySpec by remember { mutableStateOf(initial?.engineOrBatterySpec ?: "") }
    var batteryRangeKm by remember { mutableStateOf(initial?.batteryRangeKm?.takeIf { it > 0 }?.toString() ?: "") }
    var payloadKg by remember { mutableStateOf(initial?.payloadKg?.takeIf { it > 0 }?.toString() ?: "") }
    var color by remember { mutableStateOf(initial?.color ?: "") }
    var condition by remember { mutableStateOf(initial?.condition ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "") }
    var price by remember { mutableStateOf(initial?.priceFcfa?.toString() ?: "") }
    var reference by remember { mutableStateOf(initial?.reference ?: "NDAO-${(1000..9999).random()}") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: false) }
    var isPromo by remember { mutableStateOf(initial?.isPromo ?: false) }
    var promoLabel by remember { mutableStateOf(initial?.promoLabel ?: "") }
    var importedPhotoPaths by remember {
        mutableStateOf(
            initial?.extraImageUris?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
        )
    }
    var importedVideoPath by remember { mutableStateOf(initial?.videoUri) }
    var formError by remember { mutableStateOf<String?>(null) }
    var importingMedia by remember { mutableStateOf(false) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            importingMedia = true
            scope.launch {
                val copied = uris.mapNotNull { MediaStorageHelper.importMediaToInternal(context, it, "veh_img") }
                importedPhotoPaths = (importedPhotoPaths + copied).distinct()
                importingMedia = false
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importingMedia = true
            scope.launch {
                val copied = MediaStorageHelper.importMediaToInternal(context, uri, "veh_vid")
                if (copied != null) importedVideoPath = copied
                importingMedia = false
            }
        }
    }

    fun defaultCategoryForType(t: String): String = when (t) {
        VehicleEntity.TYPE_MOTO -> "Moto Électrique"
        VehicleEntity.TYPE_TRICYCLE -> "Tricycle"
        else -> "Automobile"
    }

    fun defaultFuelForType(t: String): String = when (t) {
        VehicleEntity.TYPE_MOTO -> "Électrique"
        else -> "Non précisé"
    }

    fun buildValidatedEntity(): VehicleEntity? {
        val b = brand.trim()
        val m = model.trim()
        val p = price.trim().toLongOrNull()
        val y = year.trim().toIntOrNull()
        if (b.isEmpty() || m.isEmpty() || p == null || p <= 0L || y == null || y < 1950) {
            formError = "Veuillez saisir la marque, le modèle, l'année et un prix valide (sans rien inventer)."
            return null
        }
        return (initial ?: VehicleEntity(
            reference = reference.trim().ifBlank { "NDAO-${(1000..9999).random()}" },
            vehicleType = vehicleType,
            brand = b,
            model = m,
            version = version.trim(),
            year = y,
            mileageKm = mileage.trim().toIntOrNull() ?: 0,
            fuel = fuel.trim().ifBlank { defaultFuelForType(vehicleType) },
            transmission = transmission.trim().ifBlank { "Non précisée" },
            engineOrBatterySpec = engineOrBatterySpec.trim(),
            batteryRangeKm = batteryRangeKm.trim().toIntOrNull() ?: 0,
            payloadKg = payloadKg.trim().toIntOrNull() ?: 0,
            color = color.trim().ifBlank { "Non précisée" },
            condition = condition.trim().ifBlank { "Non précisé" },
            category = category.trim().ifBlank { defaultCategoryForType(vehicleType) },
            priceFcfa = p,
            description = description.trim()
        )).copy(
            reference = reference.trim().ifBlank { "NDAO-${(1000..9999).random()}" },
            vehicleType = vehicleType,
            brand = b,
            model = m,
            version = version.trim(),
            year = y,
            mileageKm = mileage.trim().toIntOrNull() ?: 0,
            fuel = fuel.trim().ifBlank { defaultFuelForType(vehicleType) },
            transmission = transmission.trim().ifBlank { "Non précisée" },
            engineOrBatterySpec = engineOrBatterySpec.trim(),
            batteryRangeKm = batteryRangeKm.trim().toIntOrNull() ?: 0,
            payloadKg = payloadKg.trim().toIntOrNull() ?: 0,
            color = color.trim().ifBlank { "Non précisée" },
            condition = condition.trim().ifBlank { "Non précisé" },
            category = category.trim().ifBlank { defaultCategoryForType(vehicleType) },
            priceFcfa = p,
            previousPriceFcfa = initial?.priceFcfa?.takeIf { it != p },
            description = description.trim(),
            isFeatured = isFeatured,
            isNewArrival = initial?.isNewArrival ?: true,
            isPromo = isPromo,
            promoLabel = promoLabel.trim(),
            drawableName = "",
            extraImageUris = importedPhotoPaths.joinToString("|"),
            videoUri = importedVideoPath
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Publier : ${vehicleTypeLabelFr(vehicleType)}"
                else "Modifier ${initial.reference}"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Type d'engin *",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple(VehicleEntity.TYPE_VEHICLE, "Véhicule", Icons.Filled.DirectionsCar),
                        Triple(VehicleEntity.TYPE_MOTO, "Moto Élec.", Icons.Filled.TwoWheeler),
                        Triple(VehicleEntity.TYPE_TRICYCLE, "Tricycle", Icons.Filled.ElectricRickshaw)
                    ).forEach { (typeKey, label, icon) ->
                        val selected = vehicleType == typeKey
                        Button(
                            onClick = {
                                vehicleType = typeKey
                                if (initial == null) {
                                    if (typeKey == VehicleEntity.TYPE_MOTO && fuel.isBlank()) fuel = "Électrique"
                                    if (category.isBlank() || category in listOf("Automobile", "Moto Électrique", "Tricycle")) {
                                        category = defaultCategoryForType(typeKey)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("type_select_$typeKey")
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }

                // Solid Import Buttons for Photos and Videos
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !importingMedia,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_vehicle_photos_btn"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Importer photos", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        enabled = !importingMedia,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_vehicle_video_btn"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Importer vidéo", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (importedPhotoPaths.isNotEmpty()) {
                    Text(
                        "${importedPhotoPaths.size} photo(s) importée(s) :",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(importedPhotoPaths) { path ->
                            Box(modifier = Modifier.size(72.dp)) {
                                AsyncImage(
                                    model = if (path.startsWith("/")) File(path) else path,
                                    contentDescription = "Photo importée",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { importedPhotoPaths = importedPhotoPaths - path },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(22.dp)
                                        .background(CrimsonError, CircleShape)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Retirer", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                if (!importedVideoPath.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Vidéo importée prête à publier", style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(onClick = { importedVideoPath = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Supprimer vidéo", tint = CrimsonError, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                OutlinedTextField(value = reference, onValueChange = { reference = it }, label = { Text("Référence unique") })
                OutlinedTextField(value = brand, onValueChange = { brand = it; formError = null }, label = { Text("Marque *") }, modifier = Modifier.testTag("vehicle_brand_input"))
                OutlinedTextField(value = model, onValueChange = { model = it; formError = null }, label = { Text("Modèle *") }, modifier = Modifier.testTag("vehicle_model_input"))
                OutlinedTextField(value = version, onValueChange = { version = it }, label = { Text("Version / Finition") })
                OutlinedTextField(value = year, onValueChange = { year = it.filter { c -> c.isDigit() }; formError = null }, label = { Text("Année *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

                if (vehicleType == VehicleEntity.TYPE_MOTO || vehicleType == VehicleEntity.TYPE_TRICYCLE) {
                    OutlinedTextField(
                        value = engineOrBatterySpec,
                        onValueChange = { engineOrBatterySpec = it },
                        label = {
                            Text(
                                if (vehicleType == VehicleEntity.TYPE_MOTO) "Moteur & Batterie (ex: 3000W • 72V 45Ah)"
                                else "Motorisation / Batterie (ex: 1500W / 200cc)"
                            )
                        }
                    )
                    OutlinedTextField(
                        value = batteryRangeKm,
                        onValueChange = { batteryRangeKm = it.filter { c -> c.isDigit() } },
                        label = { Text("Autonomie estimée (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                } else {
                    OutlinedTextField(
                        value = engineOrBatterySpec,
                        onValueChange = { engineOrBatterySpec = it },
                        label = { Text("Motorisation (ex: V6 3.0L, Hybride...)") }
                    )
                }

                if (vehicleType == VehicleEntity.TYPE_TRICYCLE) {
                    OutlinedTextField(
                        value = payloadKg,
                        onValueChange = { payloadKg = it.filter { c -> c.isDigit() } },
                        label = { Text("Charge utile / Capacité (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                OutlinedTextField(value = mileage, onValueChange = { mileage = it.filter { c -> c.isDigit() } }, label = { Text("Kilométrage (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(
                    value = fuel,
                    onValueChange = { fuel = it },
                    label = { Text(if (vehicleType == VehicleEntity.TYPE_MOTO) "Énergie (Électrique...)" else "Carburant / Énergie") }
                )
                OutlinedTextField(value = transmission, onValueChange = { transmission = it }, label = { Text("Transmission / Boîte") })
                OutlinedTextField(value = color, onValueChange = { color = it }, label = { Text("Couleur") })
                OutlinedTextField(value = condition, onValueChange = { condition = it }, label = { Text("État (Neuf / Occasion...)") })
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = {
                        Text(
                            when (vehicleType) {
                                VehicleEntity.TYPE_MOTO -> "Catégorie (Moto Électrique, Scooter...)"
                                VehicleEntity.TYPE_TRICYCLE -> "Catégorie (Tricycle Cargo, Passagers...)"
                                else -> "Catégorie (SUV, Berline, Coupé...)"
                            }
                        )
                    }
                )
                OutlinedTextField(value = price, onValueChange = { price = it.filter { c -> c.isDigit() }; formError = null }, label = { Text("Prix exact (FCFA) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description détaillée") }, maxLines = 3)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it })
                    Text("Mettre en vedette")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPromo, onCheckedChange = { isPromo = it })
                    Text("Promotion active")
                }
                if (isPromo) {
                    OutlinedTextField(value = promoLabel, onValueChange = { promoLabel = it }, label = { Text("Libellé promo") })
                }
                if (initial == null) {
                    Text(
                        "Info : dès la publication, tous les utilisateurs actifs reçoivent une notification et un message automatique.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (formError != null) {
                    Text(formError!!, color = CrimsonError, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (initial == null) {
                    Button(
                        onClick = {
                            val built = buildValidatedEntity() ?: return@Button
                            onSave(built, true)
                            brand = ""
                            model = ""
                            version = ""
                            year = ""
                            mileage = ""
                            engineOrBatterySpec = ""
                            batteryRangeKm = ""
                            payloadKg = ""
                            price = ""
                            description = ""
                            importedPhotoPaths = emptyList()
                            importedVideoPath = null
                            reference = "NDAO-${(1000..9999).random()}"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) { Text("+ Ajouter autre") }
                }
                Button(
                    onClick = {
                        val built = buildValidatedEntity() ?: return@Button
                        onSave(built, false)
                    },
                    modifier = Modifier.testTag("save_vehicle_confirm_btn")
                ) { Text("Publier") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Fermer") } }
    )
}
