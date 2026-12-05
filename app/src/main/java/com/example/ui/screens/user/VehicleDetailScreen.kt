package com.example.ui.screens.user

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.PriceHistoryEntity
import com.example.data.local.UserCarPreferenceEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.SolidVideoPlayer
import com.example.ui.components.VehiclePhoto
import com.example.ui.components.VehicleTypeBadge
import com.example.util.PdfGenerator
import com.example.util.formatDateTime
import com.example.util.formatMileage
import com.example.util.formatPriceFcfa
import com.example.util.vehicleTypeLabelFr

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VehicleDetailScreen(
    vehicle: VehicleEntity?,
    priceHistory: List<PriceHistoryEntity>,
    preference: UserCarPreferenceEntity?,
    dataSaver: Boolean,
    onBack: () -> Unit,
    onRecordView: (VehicleEntity) -> Unit,
    onOrder: (VehicleEntity) -> Unit,
    onInterested: (VehicleEntity) -> Unit,
    onNegotiate: (VehicleEntity, Long) -> Unit,
    onMessageOwner: (VehicleEntity) -> Unit,
    onToggleSave: (VehicleEntity) -> Unit,
    onRequestVisit: (VehicleEntity, String, String, String) -> Unit,
    onShare: (VehicleEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val primaryColor = MaterialTheme.colorScheme.primary

    if (vehicle == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Véhicule introuvable.")
        }
        return
    }

    LaunchedEffect(vehicle.id) {
        onRecordView(vehicle)
    }

    var showZoomGallery by remember { mutableStateOf(false) }
    var showNegotiateDialog by remember { mutableStateOf(false) }
    var showVisitDialog by remember { mutableStateOf(false) }
    var showVideoPlayer by remember { mutableStateOf(false) }

    val extraImages = remember(vehicle.extraImageUris) {
        vehicle.extraImageUris.split("|").filter { it.isNotBlank() }
    }
    val hasVideo = !vehicle.videoUri.isNullOrBlank()
    val photoPagerState = rememberPagerState(pageCount = { extraImages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vehicle.reference, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val file = PdfGenerator.generateVehiclePdf(context, vehicle)
                        PdfGenerator.sharePdfFile(context, file, "Fiche ${vehicle.displayTitle}")
                    }) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Fiche PDF", tint = primaryColor)
                    }
                    IconButton(onClick = { onToggleSave(vehicle) }) {
                        Icon(
                            if (preference?.isFavorite == true) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Enregistrer",
                            tint = if (preference?.isFavorite == true) primaryColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Imported Media Gallery (Photos + Optional Video)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasVideo) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showVideoPlayer = false },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!showVideoPlayer) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (!showVideoPlayer) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Photos (${extraImages.size})", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { showVideoPlayer = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showVideoPlayer) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (showVideoPlayer) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Vidéo importée", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    val videoPath = vehicle.videoUri
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(255.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        if (showVideoPlayer && !videoPath.isNullOrBlank()) {
                            SolidVideoPlayer(
                                videoPathOrUri = videoPath,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            HorizontalPager(
                                state = photoPagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                VehiclePhoto(
                                    customUri = extraImages.getOrNull(page),
                                    dataSaver = dataSaver,
                                    contentDescription = vehicle.displayTitle,
                                    vehicleType = vehicle.vehicleType,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (extraImages.isNotEmpty()) {
                                IconButton(
                                    onClick = { showZoomGallery = true },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                        .background(Color.Black.copy(alpha = 0.75f), CircleShape)
                                ) {
                                    Icon(Icons.Filled.ZoomIn, contentDescription = "Agrandir et zoomer", tint = Color.White)
                                }
                            }
                            if (extraImages.size > 1) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.75f),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        "Photo ${photoPagerState.currentPage + 1}/${extraImages.size}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        AvailabilityBadge(
                            status = vehicle.availability,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                    }
                }
            }

            // Title & Price
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleTypeBadge(vehicle.vehicleType)
                    Text(vehicle.brand.uppercase(), style = MaterialTheme.typography.labelLarge, color = primaryColor, fontWeight = FontWeight.Bold)
                    Text("${vehicle.model} ${vehicle.version}".trim(), style = MaterialTheme.typography.headlineLarge)
                    Text(
                        formatPriceFcfa(vehicle.priceFcfa),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = primaryColor
                    )
                }
            }

            // Solid Action Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onOrder(vehicle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("detail_order_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("COMMANDER CE VÉHICULE", fontWeight = FontWeight.Bold)
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val solidBtnColors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                        val activeBtnColors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Button(
                            onClick = { onInterested(vehicle) },
                            colors = if (preference?.isInterested == true) activeBtnColors else solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_interested_button")
                        ) {
                            Icon(
                                if (preference?.isInterested == true) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (preference?.isInterested == true) "Intéressé ✓" else "INTÉRESSÉ", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showNegotiateDialog = true },
                            colors = solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_negotiate_button")
                        ) {
                            Icon(Icons.Filled.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("NÉGOCIER", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onMessageOwner(vehicle) },
                            colors = solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_message_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("MESSAGE", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:777308383"))
                                context.startActivity(dial)
                            },
                            colors = solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_call_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("APPELER", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onShare(vehicle)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Découvrez ${vehicle.displayTitle} (${vehicle.year}) à ${formatPriceFcfa(vehicle.priceFcfa)} sur NDAO'AUTO ! Réf: ${vehicle.reference}"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Partager"))
                            },
                            colors = solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_share_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PARTAGER", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onToggleSave(vehicle) },
                            colors = if (preference?.isFavorite == true) activeBtnColors else solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_save_button")
                        ) {
                            Icon(
                                if (preference?.isFavorite == true) Icons.Filled.Favorite else Icons.Filled.Bookmark,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (preference?.isFavorite == true) "ENREGISTRÉ" else "ENREGISTRER", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showVisitDialog = true },
                            colors = solidBtnColors,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("detail_visit_button")
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("RENDEZ-VOUS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Technical Specifications
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Caractéristiques Techniques", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                        SpecRow("Type", vehicleTypeLabelFr(vehicle.vehicleType))
                        SpecRow("Année", vehicle.year.toString())
                        if (vehicle.engineOrBatterySpec.isNotBlank()) {
                            SpecRow("Moteur / Batterie", vehicle.engineOrBatterySpec)
                        }
                        if (vehicle.batteryRangeKm > 0) {
                            SpecRow("Autonomie", "${vehicle.batteryRangeKm} km")
                        }
                        if (vehicle.payloadKg > 0) {
                            SpecRow("Charge utile", "${vehicle.payloadKg} kg")
                        }
                        SpecRow("Kilométrage", formatMileage(vehicle.mileageKm))
                        SpecRow("Énergie / Carburant", vehicle.fuel)
                        SpecRow("Transmission", vehicle.transmission)
                        SpecRow("Couleur", vehicle.color)
                        SpecRow("État", vehicle.condition)
                        SpecRow("Catégorie", vehicle.category)
                    }
                }
            }

            // Description
            if (vehicle.description.isNotBlank()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Description du propriétaire", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                            Text(vehicle.description, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // Price History
            if (priceHistory.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Historique des prix", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                            priceHistory.forEach { entry ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${formatDateTime(entry.recordedAt)} (${entry.note})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        formatPriceFcfa(entry.priceFcfa),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showZoomGallery) {
        Dialog(onDismissRequest = { showZoomGallery = false }) {
            var scale by remember { mutableFloatStateOf(1f) }
            Surface(
                shape = MaterialTheme.shapes.large,
                color = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 3.5f)
                            }
                        }
                ) {
                    VehiclePhoto(
                        customUri = extraImages.getOrNull(photoPagerState.currentPage),
                        dataSaver = false,
                        contentDescription = vehicle.displayTitle,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                    )
                    Button(
                        onClick = { showZoomGallery = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text("Fermer")
                    }
                }
            }
        }
    }

    if (showNegotiateDialog) {
        var offerText by remember { mutableStateOf((vehicle.priceFcfa - 2_500_000L).coerceAtLeast(1_000_000L).toString()) }
        AlertDialog(
            onDismissRequest = { showNegotiateDialog = false },
            title = { Text("Proposer un prix") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Prix affiché : ${formatPriceFcfa(vehicle.priceFcfa)}")
                    OutlinedTextField(
                        value = offerText,
                        onValueChange = { offerText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Votre proposition (FCFA)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.testTag("negotiate_amount_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = offerText.toLongOrNull() ?: 0L
                        onNegotiate(vehicle, amount)
                        showNegotiateDialog = false
                    },
                    modifier = Modifier.testTag("negotiate_confirm_button")
                ) { Text("Envoyer l'offre") }
            },
            dismissButton = {
                TextButton(onClick = { showNegotiateDialog = false }) { Text("Annuler") }
            }
        )
    }

    if (showVisitDialog) {
        var dateText by remember { mutableStateOf("Demain • 15h00") }
        var visitType by remember { mutableStateOf("Visite Showroom") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showVisitDialog = false },
            title = { Text("Planifier un rendez-vous") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Visite Showroom", "Essai routier", "Rappel").forEach { t ->
                            Button(
                                onClick = { visitType = t },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (visitType == t) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (visitType == t) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(t, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("Date et heure souhaitées") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Précisions (optionnel)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRequestVisit(vehicle, dateText, visitType, notes)
                    showVisitDialog = false
                }) { Text("Confirmer") }
            },
            dismissButton = {
                TextButton(onClick = { showVisitDialog = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    }
}
