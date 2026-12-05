package com.example.ui.screens.owner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AppointmentEntity
import com.example.data.local.NegotiationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RecoveryRequestEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.OwnerSecurityVerifyDialog
import com.example.ui.components.VehiclePhoto
import com.example.ui.components.VehicleTypeBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.util.MediaStorageHelper
import com.example.util.PdfGenerator
import com.example.util.formatDateTime
import com.example.util.formatPriceFcfa
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun OwnerAnnouncementsTab(
    announcements: List<AnnouncementEntity>,
    vehicles: List<VehicleEntity>,
    onSaveAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showPublishDialog by remember { mutableStateOf(false) }
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Annonces (${announcements.size})", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = { showPublishDialog = true },
                modifier = Modifier.testTag("owner_add_announcement_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Publier", fontWeight = FontWeight.Bold)
            }
        }

        if (announcements.isEmpty()) {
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
                        Text("Aucune annonce publiée", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Importez vos photos ou vidéos depuis votre appareil pour publier une annonce officielle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { showPublishDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Publier une annonce", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(announcements, key = { it.id }) { ann ->
                    val thumbPath = ann.thumbnailRes.ifBlank {
                        ann.customMediaUri?.takeUnless { it.endsWith(".mp4") }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VehiclePhoto(
                                    customUri = thumbPath,
                                    contentDescription = ann.title,
                                    vehicleType = ann.vehicleType,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    VehicleTypeBadge(ann.vehicleType)
                                    Text(ann.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(formatPriceFcfa(ann.priceFcfa), color = primaryColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer", tint = CrimsonError)
                                }
                            }
                            if (ann.description.isNotBlank()) {
                                Text(ann.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                "${ann.likesCount} j'aime • ${ann.commentsCount} commentaires • ${ann.sharesCount} partages",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        var selectedVehicleId by remember { mutableStateOf<Long?>(vehicles.firstOrNull()?.id) }
        var vehicleType by remember { mutableStateOf(vehicles.firstOrNull()?.vehicleType ?: VehicleEntity.TYPE_VEHICLE) }
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var importedPhotoPath by remember { mutableStateOf<String?>(null) }
        var importedVideoPath by remember { mutableStateOf<String?>(null) }
        var importing by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }

        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                importing = true
                scope.launch {
                    val copied = MediaStorageHelper.importMediaToInternal(context, uri, "ann_img")
                    if (copied != null) importedPhotoPath = copied
                    importing = false
                }
            }
        }

        val videoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                importing = true
                scope.launch {
                    val copied = MediaStorageHelper.importMediaToInternal(context, uri, "ann_vid")
                    if (copied != null) importedVideoPath = copied
                    importing = false
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showPublishDialog = false },
            title = { Text("Publier une annonce officielle") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Catégorie d'annonce *",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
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
                                onClick = { vehicleType = typeKey },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) primaryColor else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ann_type_select_$typeKey")
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            enabled = !importing,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_announcement_photo_btn"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Importer photo", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            enabled = !importing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_announcement_video_btn"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Importer vidéo", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (!importedPhotoPath.isNullOrBlank()) {
                        Box(modifier = Modifier.height(100.dp).fillMaxWidth()) {
                            AsyncImage(
                                model = File(importedPhotoPath!!),
                                contentDescription = "Photo d'annonce importée",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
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
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Vidéo importée prête", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    if (vehicles.isNotEmpty()) {
                        Text("Associer à un élément du parc (optionnel) :", style = MaterialTheme.typography.labelMedium)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            vehicles.take(6).forEach { veh ->
                                val isSel = selectedVehicleId == veh.id
                                Button(
                                    onClick = {
                                        selectedVehicleId = veh.id
                                        vehicleType = veh.vehicleType
                                        if (title.isBlank()) title = veh.displayTitle
                                        if (price.isBlank()) price = veh.priceFcfa.toString()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSel) primaryColor else MaterialTheme.colorScheme.surface,
                                        contentColor = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("${veh.displayTitle} (${veh.reference})", maxLines = 1)
                                }
                            }
                        }
                    }

                    OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text("Titre de l'annonce *") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description détaillée") }, maxLines = 3)
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter { c -> c.isDigit() }; err = null },
                        label = { Text("Prix exact (FCFA) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Text(
                        "Info : la publication envoie automatiquement un message et une notification à tous les utilisateurs.",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor
                    )
                    if (err != null) {
                        Text(err!!, color = CrimsonError, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanTitle = title.trim()
                    val cleanPrice = price.trim().toLongOrNull()
                    if (cleanTitle.isEmpty() || cleanPrice == null || cleanPrice <= 0L) {
                        err = "Veuillez saisir le titre et le prix réel de l'annonce."
                        return@Button
                    }
                    val v = vehicles.firstOrNull { it.id == selectedVehicleId }
                    val fallbackThumb = importedPhotoPath
                        ?: v?.extraImageUris?.split("|")?.firstOrNull { it.isNotBlank() }
                        ?: ""
                    onSaveAnnouncement(
                        AnnouncementEntity(
                            vehicleId = v?.id ?: 0L,
                            vehicleType = vehicleType,
                            title = cleanTitle,
                            description = desc.trim(),
                            priceFcfa = cleanPrice,
                            thumbnailRes = fallbackThumb,
                            customMediaUri = importedVideoPath ?: importedPhotoPath ?: fallbackThumb.ifBlank { null }
                        )
                    )
                    showPublishDialog = false
                }) { Text("Publier") }
            },
            dismissButton = { TextButton(onClick = { showPublishDialog = false }) { Text("Annuler") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerUsersAndRecoveryTab(
    users: List<UserEntity>,
    recoveryRequests: List<RecoveryRequestEntity>,
    initialSubTab: Int = 0,
    onAuthorizeRecovery: (Long) -> Unit,
    onRejectRecovery: (Long) -> Unit,
    onUpdateUserStatus: (Long, String, String) -> Unit,
    onVerifyPin: suspend (String) -> Boolean
) {
    var subTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    var userSearch by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, ACTIVE, RESTRICTED
    var blacklistTarget by remember { mutableStateOf<UserEntity?>(null) }
    var pendingSecurityAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    val primaryColor = MaterialTheme.colorScheme.primary

    val allClients = remember(users) {
        users.filter { it.role == UserEntity.ROLE_USER }
    }
    val clients = remember(allClients, userSearch, statusFilter) {
        allClients.filter { u ->
            val matchFilter = when (statusFilter) {
                "ACTIVE" -> u.status == UserEntity.STATUS_ACTIVE
                "RESTRICTED" -> u.status != UserEntity.STATUS_ACTIVE
                else -> true
            }
            val q = userSearch.trim().lowercase()
            val matchQ = q.isEmpty() || u.firstName.lowercase().contains(q) || u.lastName.lowercase().contains(q) || u.phone.contains(q) || u.username.lowercase().contains(q)
            matchFilter && matchQ
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text("Récupération (${recoveryRequests.count { it.status == RecoveryRequestEntity.STATUS_PENDING }})") },
                modifier = Modifier.testTag("owner_recovery_tab")
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Utilisateurs & Liste noire (${allClients.size})") },
                modifier = Modifier.testTag("owner_users_tab")
            )
        }

        if (subTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "CENTRE DE RÉCUPÉRATION DES COMPTES",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (recoveryRequests.isEmpty()) {
                    item {
                        Text(
                            "Aucune demande de récupération de mot de passe.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(recoveryRequests, key = { it.id }) { req ->
                        val statusColor = when (req.status) {
                            RecoveryRequestEntity.STATUS_AUTHORIZED -> EmeraldSuccess
                            RecoveryRequestEntity.STATUS_REJECTED -> CrimsonError
                            RecoveryRequestEntity.STATUS_USED -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> AmberWarning
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.5.dp, statusColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${req.firstName} ${req.lastName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Surface(color = statusColor, shape = RoundedCornerShape(8.dp)) {
                                        Text(req.status, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                Text("Téléphone : ${req.phone}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "Compte correspondant : ${req.matchedUsername?.let { "@$it" } ?: "Non retrouvé"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (req.matchedUsername != null) primaryColor else CrimsonError,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Date : ${formatDateTime(req.createdAt)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                if (req.status == RecoveryRequestEntity.STATUS_PENDING) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { onAuthorizeRecovery(req.id) },
                                            enabled = req.matchedUserId != null,
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("authorize_recovery_btn_${req.id}")
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("AUTORISER", fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = { onRejectRecovery(req.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("reject_recovery_btn_${req.id}")
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("REFUSER", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = userSearch,
                    onValueChange = { userSearch = it },
                    placeholder = { Text("Rechercher par nom, prénom ou téléphone...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == "ALL",
                        onClick = { statusFilter = "ALL" },
                        label = { Text("Tous (${allClients.size})") }
                    )
                    FilterChip(
                        selected = statusFilter == "ACTIVE",
                        onClick = { statusFilter = "ACTIVE" },
                        label = { Text("Actifs") }
                    )
                    FilterChip(
                        selected = statusFilter == "RESTRICTED",
                        onClick = { statusFilter = "RESTRICTED" },
                        label = { Text("Bloqués / Liste noire") }
                    )
                }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (clients.isEmpty()) {
                        item {
                            Text(
                                "Aucun utilisateur dans cette catégorie.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(clients, key = { it.id }) { u ->
                            val badgeColor = when (u.status) {
                                UserEntity.STATUS_ACTIVE -> EmeraldSuccess
                                UserEntity.STATUS_SUSPENDED -> AmberWarning
                                UserEntity.STATUS_BLACKLISTED -> Color(0xFF1F1F1F)
                                else -> CrimsonError
                            }
                            val statusLabel = when (u.status) {
                                UserEntity.STATUS_BLACKLISTED -> "LISTE NOIRE"
                                UserEntity.STATUS_BLOCKED -> "BLOQUÉ"
                                UserEntity.STATUS_SUSPENDED -> "SUSPENDU"
                                else -> "ACTIF"
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (u.status == UserEntity.STATUS_BLACKLISTED || u.status == UserEntity.STATUS_BLOCKED) CrimsonError
                                    else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(u.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("@${u.username} • ${u.phone}", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Surface(
                                            color = badgeColor,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                statusLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (u.status == UserEntity.STATUS_BLACKLISTED && u.blacklistReason.isNotBlank()) {
                                        Text(
                                            "Motif liste noire : ${u.blacklistReason}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CrimsonError,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                pendingSecurityAction = "Suspendre @${u.username}" to {
                                                    onUpdateUserStatus(u.id, UserEntity.STATUS_SUSPENDED, "")
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) { Text("Suspendre", fontWeight = FontWeight.Bold) }
                                        Button(
                                            onClick = {
                                                onUpdateUserStatus(u.id, UserEntity.STATUS_ACTIVE, "")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) { Text("Réactiver", fontWeight = FontWeight.Bold) }
                                        Button(
                                            onClick = {
                                                pendingSecurityAction = "Bloquer @${u.username}" to {
                                                    onUpdateUserStatus(u.id, UserEntity.STATUS_BLOCKED, "")
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("block_user_btn_${u.id}")
                                        ) { Text("Bloquer", fontWeight = FontWeight.Bold) }
                                        Button(
                                            onClick = { blacklistTarget = u },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F), contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("blacklist_user_btn_${u.id}")
                                        ) {
                                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Liste noire", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (blacklistTarget != null) {
        val target = blacklistTarget!!
        var reason by remember { mutableStateOf(target.blacklistReason) }
        AlertDialog(
            onDismissRequest = { blacklistTarget = null },
            title = { Text("Mettre sur liste noire") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("L'utilisateur ${target.fullName} (@${target.username}) sera banni de la connexion et de la messagerie.")
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Motif (optionnel)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White),
                    onClick = {
                        val savedReason = reason
                        blacklistTarget = null
                        pendingSecurityAction = "Inscrire @${target.username} sur liste noire" to {
                            onUpdateUserStatus(target.id, UserEntity.STATUS_BLACKLISTED, savedReason)
                        }
                    }
                ) { Text("Confirmer", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { blacklistTarget = null }) { Text("Annuler") }
            }
        )
    }

    if (pendingSecurityAction != null) {
        val (label, act) = pendingSecurityAction!!
        OwnerSecurityVerifyDialog(
            actionLabel = label,
            onDismiss = { pendingSecurityAction = null },
            onVerify = onVerifyPin,
            onConfirmed = {
                act()
                pendingSecurityAction = null
            }
        )
    }
}

@Composable
fun OwnerOperationsTab(
    orders: List<OrderEntity>,
    negotiations: List<NegotiationEntity>,
    appointments: List<AppointmentEntity>,
    onUpdateOrderStatus: (Long, String) -> Unit,
    onRespondNegotiation: (Long, String, Long?) -> Unit,
    onUpdateAppointmentStatus: (Long, String) -> Unit
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var counterTarget by remember { mutableStateOf<NegotiationEntity?>(null) }
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Commandes (${orders.size})") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Négociations (${negotiations.size})") })
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("RDV (${appointments.size})") })
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (subTab) {
                0 -> items(orders, key = { it.id }) { o ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${o.orderRef} • ${o.vehicleTitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Client : ${o.userName} (${o.userPhone})", style = MaterialTheme.typography.bodyMedium)
                            Text("Prix : ${formatPriceFcfa(o.vehiclePriceFcfa)} • Statut : ${o.status}", color = primaryColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdateOrderStatus(o.id, OrderEntity.STATUS_CONFIRMED) }) { Text("Confirmer", fontWeight = FontWeight.Bold) }
                                Button(
                                    onClick = { onUpdateOrderStatus(o.id, OrderEntity.STATUS_CANCELLED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White)
                                ) { Text("Annuler", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }

                1 -> items(negotiations, key = { it.id }) { n ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${n.vehicleTitle} (${n.vehicleRef})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Client : ${n.userName}", style = MaterialTheme.typography.bodyMedium)
                            Text("Initial : ${formatPriceFcfa(n.initialPriceFcfa)}", style = MaterialTheme.typography.bodyMedium)
                            Text("Proposition : ${formatPriceFcfa(n.proposedPriceFcfa)}", color = primaryColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("Statut : ${n.status}", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            if (n.status == NegotiationEntity.STATUS_PENDING || n.status == NegotiationEntity.STATUS_COUNTERED) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { onRespondNegotiation(n.id, NegotiationEntity.STATUS_ACCEPTED, null) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White)
                                    ) { Text("Accepter", fontWeight = FontWeight.Bold) }
                                    Button(
                                        onClick = { counterTarget = n },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) { Text("Contre-offre", fontWeight = FontWeight.Bold) }
                                    Button(
                                        onClick = { onRespondNegotiation(n.id, NegotiationEntity.STATUS_REJECTED, null) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White)
                                    ) { Text("Refuser", fontWeight = FontWeight.Bold) }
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

                else -> items(appointments, key = { it.id }) { a ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(a.vehicleTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${a.userName} (${a.userPhone}) • ${a.type}", style = MaterialTheme.typography.bodyMedium)
                            Text("Créneau : ${a.dateTimeLabel} • ${a.status}", color = primaryColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdateAppointmentStatus(a.id, "CONFIRMED") }) { Text("Confirmer", fontWeight = FontWeight.Bold) }
                                Button(
                                    onClick = { onUpdateAppointmentStatus(a.id, "COMPLETED") },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White)
                                ) { Text("Terminer", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (counterTarget != null) {
        val target = counterTarget!!
        var counterText by remember { mutableStateOf(((target.initialPriceFcfa + target.proposedPriceFcfa) / 2).toString()) }
        AlertDialog(
            onDismissRequest = { counterTarget = null },
            title = { Text("Faire une contre-proposition") },
            text = {
                OutlinedTextField(
                    value = counterText,
                    onValueChange = { counterText = it.filter { c -> c.isDigit() } },
                    label = { Text("Contre-proposition (FCFA)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amount = counterText.toLongOrNull()
                    if (amount != null && amount > 0) {
                        onRespondNegotiation(target.id, NegotiationEntity.STATUS_COUNTERED, amount)
                    }
                    counterTarget = null
                }) { Text("Envoyer") }
            },
            dismissButton = { TextButton(onClick = { counterTarget = null }) { Text("Annuler") } }
        )
    }
}
