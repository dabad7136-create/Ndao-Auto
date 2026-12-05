package com.example.ui.screens.user

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AppointmentEntity
import com.example.data.local.NegotiationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RecoveryRequestEntity
import com.example.data.local.UserCarPreferenceEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.ThemeSettingsSection
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.util.MediaStorageHelper
import com.example.util.PdfGenerator
import com.example.util.buildWhatsAppUrgentUrl
import com.example.util.formatDateTime
import com.example.util.formatPriceFcfa
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun UserProfileScreen(
    user: UserEntity,
    vehicles: List<VehicleEntity>,
    preferences: List<UserCarPreferenceEntity>,
    orders: List<OrderEntity>,
    negotiations: List<NegotiationEntity>,
    appointments: List<AppointmentEntity>,
    recoveryRequestsForPhone: List<RecoveryRequestEntity>,
    isDarkTheme: Boolean,
    selectedThemeId: Int,
    isDataSaver: Boolean,
    languageCode: String,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectTheme: (Int) -> Unit,
    onToggleDataSaver: (Boolean) -> Unit,
    onToggleLanguage: (String) -> Unit,
    onUpdateProfile: (String, String, String, String?) -> Unit,
    onChangePassword: (String, String, String, () -> Unit) -> Unit,
    onSubmitRecovery: (String, String, String) -> Unit,
    onWatchRecoveryPhone: (String) -> Unit,
    onCompleteReset: (Long, String, String, () -> Unit) -> Unit,
    onAcceptCounterOffer: (Long) -> Unit,
    onOpenVehicle: (Long) -> Unit,
    onOpenSavedMessages: () -> Unit,
    onOpenNotifications: () -> Unit,
    onUrgentContact: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val primaryColor = MaterialTheme.colorScheme.primary

    var selectedTab by remember { mutableIntStateOf(0) }
    var showProfileInfoDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = MediaStorageHelper.importMediaToInternal(context, uri, "avatar")
                if (savedPath != null) {
                    onUpdateProfile(user.firstName, user.lastName, user.phone, savedPath)
                }
            }
        }
    }

    val favoriteVehicles = remember(vehicles, preferences) {
        val ids = preferences.filter { it.isFavorite }.map { it.vehicleId }.toSet()
        vehicles.filter { it.id in ids }
    }
    val historyVehicles = remember(vehicles, preferences) {
        val viewedIds = preferences.filter { it.viewedAt > 0 }.sortedByDescending { it.viewedAt }.map { it.vehicleId }
        viewedIds.mapNotNull { vid -> vehicles.firstOrNull { it.id == vid } }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Clickable Profile Header showing full user info immediately
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("user_profile_info_card")
                .clickable { showProfileInfoDialog = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.5.dp, primaryColor)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(2.dp, primaryColor, CircleShape)
                            .clickable {
                                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!user.avatarUri.isNullOrBlank()) {
                            val avatarModel: Any = if (user.avatarUri.startsWith("/")) File(user.avatarUri) else user.avatarUri
                            AsyncImage(
                                model = avatarModel,
                                contentDescription = "Photo de profil",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = "${user.firstName.firstOrNull() ?: "N"}${user.lastName.firstOrNull() ?: ""}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = primaryColor,
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                        ) {
                            Icon(
                                Icons.Filled.CameraAlt,
                                contentDescription = "Changer photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Identifiant : @${user.username}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Téléphone : ${user.phone}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Modifier profil", tint = primaryColor)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = EmeraldSuccess,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "Statut : ${user.status}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        "Voir toutes mes infos →",
                        style = MaterialTheme.typography.labelLarge,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Activité") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Favoris & Hist.") })
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Paramètres") },
                modifier = Modifier.testTag("user_settings_tab")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenSavedMessages,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Messages sauvés", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onOpenNotifications,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Notifications", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item { Text("Mes commandes (${orders.size})", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold) }
                    if (orders.isEmpty()) {
                        item { Text("Aucune commande enregistrée.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        items(orders, key = { it.id }) { o ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${o.orderRef} • ${o.vehicleTitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${formatPriceFcfa(o.vehiclePriceFcfa)} • ${formatDateTime(o.createdAt)}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Surface(color = primaryColor, shape = RoundedCornerShape(8.dp)) {
                                        Text(o.status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }

                    item { Text("Mes négociations (${negotiations.size})", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold) }
                    items(negotiations, key = { it.id }) { n ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(n.vehicleTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Initial : ${formatPriceFcfa(n.initialPriceFcfa)} • Proposé : ${formatPriceFcfa(n.proposedPriceFcfa)}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (n.counterPriceFcfa != null) {
                                    Text(
                                        "Contre-proposition propriétaire : ${formatPriceFcfa(n.counterPriceFcfa)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = primaryColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text("Statut : ${n.status}", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (n.status == NegotiationEntity.STATUS_COUNTERED) {
                                        Button(onClick = { onAcceptCounterOffer(n.id) }) {
                                            Icon(Icons.Filled.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Accepter l'offre", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (n.status == NegotiationEntity.STATUS_ACCEPTED) {
                                        Button(onClick = {
                                            val file = PdfGenerator.generateAgreementPdf(context, n)
                                            PdfGenerator.sharePdfFile(context, file, "Accord ${n.agreementCode}")
                                        }) {
                                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Fiche d'accord PDF", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Text("Mes rendez-vous (${appointments.size})", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold) }
                    items(appointments, key = { it.id }) { a ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(a.vehicleTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${a.type} • ${a.dateTimeLabel}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(a.status, style = MaterialTheme.typography.labelMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = primaryColor)
                            Spacer(Modifier.width(8.dp))
                            Text("Favoris (${favoriteVehicles.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(favoriteVehicles, key = { "fav_${it.id}" }) { v ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenVehicle(v.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(v.displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(formatPriceFcfa(v.priceFcfa), color = primaryColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = primaryColor)
                            Spacer(Modifier.width(8.dp))
                            Text("Historique des consultations (${historyVehicles.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(historyVehicles, key = { "hist_${it.id}" }) { v ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenVehicle(v.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(v.displayTitle, style = MaterialTheme.typography.bodyLarge)
                                Text(v.reference, style = MaterialTheme.typography.labelMedium, color = primaryColor)
                            }
                        }
                    }
                }

                2 -> {
                    // 12 Themes + Light/Dark switch
                    item {
                        ThemeSettingsSection(
                            isDarkTheme = isDarkTheme,
                            selectedThemeId = selectedThemeId,
                            onToggleDarkTheme = onToggleDarkTheme,
                            onSelectTheme = onSelectTheme
                        )
                    }

                    // Preferences, Account Recovery & Security inside Settings
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    "Sécurité, Récupération & Préférences",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primaryColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Mode économie de données", color = MaterialTheme.colorScheme.onSurface)
                                    Switch(checked = isDataSaver, onCheckedChange = onToggleDataSaver)
                                }
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Langue (${if (languageCode == "fr") "Français" else "English"})", color = MaterialTheme.colorScheme.onSurface)
                                    Button(
                                        onClick = {
                                            onToggleLanguage(if (languageCode == "fr") "en" else "fr")
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Text(if (languageCode == "fr") "Passer en EN" else "Passer en FR", fontWeight = FontWeight.Bold)
                                    }
                                }
                                HorizontalDivider()
                                Button(
                                    onClick = { showProfileInfoDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Mes informations personnelles", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        onWatchRecoveryPhone(user.phone)
                                        showRecoveryDialog = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_recovery_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    border = BorderStroke(1.dp, primaryColor),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Key, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Récupération de compte (sans OTP)", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { showPasswordDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Changer mon mot de passe", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { showHelpDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Help, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Centre d'aide & Confidentialité", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Contact Urgent WhatsApp Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.5.dp, EmeraldSuccess)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = EmeraldSuccess)
                                    Text(
                                        "Contact urgent propriétaire",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    "Besoin d'une réponse immédiate ? Envoyez un message WhatsApp directement au propriétaire NDAO'AUTO (777308383).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        onUrgentContact()
                                        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(buildWhatsAppUrgentUrl("777308383")))
                                        runCatching { context.startActivity(waIntent) }
                                            .onFailure {
                                                Toast.makeText(context, "Impossible d'ouvrir WhatsApp.", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("settings_urgent_whatsapp_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Contact urgent (WhatsApp)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = onLogout,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("user_logout_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Déconnexion sécurisée", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showProfileInfoDialog) {
        AlertDialog(
            onDismissRequest = { showProfileInfoDialog = false },
            title = { Text("Mes informations personnelles") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileDetailRow("Nom", user.lastName)
                    ProfileDetailRow("Prénom", user.firstName)
                    ProfileDetailRow("Identifiant", "@${user.username}")
                    ProfileDetailRow("Téléphone", user.phone)
                    ProfileDetailRow("Rôle", "Client NDAO'AUTO")
                    ProfileDetailRow("Statut", user.status)
                    ProfileDetailRow("Inscrit le", formatDateTime(user.createdAt))
                }
            },
            confirmButton = {
                Button(onClick = {
                    showProfileInfoDialog = false
                    showEditDialog = true
                }) { Text("Modifier") }
            },
            dismissButton = {
                TextButton(onClick = { showProfileInfoDialog = false }) { Text("Fermer") }
            }
        )
    }

    if (showEditDialog) {
        var fName by remember { mutableStateOf(user.firstName) }
        var lName by remember { mutableStateOf(user.lastName) }
        var phone by remember { mutableStateOf(user.phone) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Modifier le profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = lName, onValueChange = { lName = it }, label = { Text("Nom") })
                    OutlinedTextField(value = fName, onValueChange = { fName = it }, label = { Text("Prénom") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(fName, lName, phone, null)
                    showEditDialog = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Annuler") } }
        )
    }

    if (showRecoveryDialog) {
        var recLast by remember { mutableStateOf(user.lastName) }
        var recFirst by remember { mutableStateOf(user.firstName) }
        var recPhone by remember { mutableStateOf(user.phone) }
        var newPass by remember { mutableStateOf("") }
        var confirmNewPass by remember { mutableStateOf("") }

        LaunchedEffect(recPhone) {
            if (recPhone.trim().length >= 6) {
                onWatchRecoveryPhone(recPhone.trim())
            }
        }
        val authorizedReq = recoveryRequestsForPhone.firstOrNull { it.status == RecoveryRequestEntity.STATUS_AUTHORIZED }

        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            title = { Text("Récupération de compte") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Demande transmise directement au propriétaire pour validation manuelle (aucun OTP / SMS).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(value = recLast, onValueChange = { recLast = it }, label = { Text("Nom") }, singleLine = true)
                    OutlinedTextField(value = recFirst, onValueChange = { recFirst = it }, label = { Text("Prénom") }, singleLine = true)
                    OutlinedTextField(value = recPhone, onValueChange = { recPhone = it }, label = { Text("Téléphone") }, singleLine = true)

                    recoveryRequestsForPhone.firstOrNull()?.let { latest ->
                        val statusColor = when (latest.status) {
                            RecoveryRequestEntity.STATUS_AUTHORIZED -> EmeraldSuccess
                            RecoveryRequestEntity.STATUS_REJECTED -> CrimsonError
                            else -> AmberWarning
                        }
                        Text(
                            "Dernière demande : ${latest.status}",
                            style = MaterialTheme.typography.labelLarge,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (authorizedReq != null) {
                        HorizontalDivider()
                        Text("Autorisation confirmée ! Définissez un nouveau mot de passe :", color = EmeraldSuccess, style = MaterialTheme.typography.labelLarge)
                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            label = { Text("Nouveau mot de passe") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = confirmNewPass,
                            onValueChange = { confirmNewPass = it },
                            label = { Text("Confirmer le mot de passe") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                if (authorizedReq != null) {
                    Button(onClick = {
                        onCompleteReset(authorizedReq.id, newPass, confirmNewPass) {
                            showRecoveryDialog = false
                        }
                    }) { Text("Valider le mot de passe") }
                } else {
                    Button(onClick = {
                        onSubmitRecovery(recLast, recFirst, recPhone)
                    }) { Text("Envoyer au propriétaire") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecoveryDialog = false }) { Text("Fermer") }
            }
        )
    }

    if (showPasswordDialog) {
        var cur by remember { mutableStateOf("") }
        var n1 by remember { mutableStateOf("") }
        var n2 by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Changer le mot de passe") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cur, onValueChange = { cur = it }, label = { Text("Mot de passe actuel") }, visualTransformation = PasswordVisualTransformation())
                    OutlinedTextField(value = n1, onValueChange = { n1 = it }, label = { Text("Nouveau mot de passe") }, visualTransformation = PasswordVisualTransformation())
                    OutlinedTextField(value = n2, onValueChange = { n2 = it }, label = { Text("Confirmer") }, visualTransformation = PasswordVisualTransformation())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onChangePassword(cur, n1, n2) { showPasswordDialog = false }
                }) { Text("Valider") }
            },
            dismissButton = { TextButton(onClick = { showPasswordDialog = false }) { Text("Annuler") } }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Centre d'aide & Confidentialité") },
            text = {
                Text(
                    "• Aucun paiement bancaire en ligne : toutes les commandes sont confirmées en direct avec le propriétaire NDAO'AUTO.\n" +
                        "• Vos mots de passe sont chiffrés via BCrypt ($2a$10$) et jamais stockés en clair.\n" +
                        "• La récupération de compte est validée personnellement par le propriétaire sans OTP.\n" +
                        "• Toutes vos interactions commerciales notifient directement le propriétaire."
                )
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) { Text("Fermer") }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}
