package com.example.ui.screens.user

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AnnouncementEntity
import com.example.data.local.UserCarPreferenceEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.LuxuryVehicleCard
import com.example.ui.components.NdaoLogoHeader
import com.example.ui.components.VehiclePhoto
import com.example.ui.components.VehicleTypeBadge
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalNdaoBrandColors
import com.example.util.formatPriceFcfa
import java.util.Locale

@Composable
fun UserHomeScreen(
    user: UserEntity,
    vehicles: List<VehicleEntity>,
    announcements: List<AnnouncementEntity>,
    preferences: List<UserCarPreferenceEntity>,
    unreadNotifications: Int,
    dataSaver: Boolean,
    onOpenVehicle: (Long) -> Unit,
    onToggleFavorite: (VehicleEntity) -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenReels: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenComparator: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("ALL") }
    var selectedCategory by remember { mutableStateOf("Toutes") }
    val primaryColor = MaterialTheme.colorScheme.primary
    val brandColors = LocalNdaoBrandColors.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) searchQuery = spoken
        }
    }

    val activeVehicles = remember(vehicles) {
        vehicles.filter { it.availability != VehicleEntity.AVAIL_ARCHIVED }
    }
    val countCars = remember(activeVehicles) { activeVehicles.count { it.vehicleType == VehicleEntity.TYPE_VEHICLE } }
    val countMotos = remember(activeVehicles) { activeVehicles.count { it.vehicleType == VehicleEntity.TYPE_MOTO } }
    val countTricycles = remember(activeVehicles) { activeVehicles.count { it.vehicleType == VehicleEntity.TYPE_TRICYCLE } }
    val dislikedCategories = remember(preferences) {
        preferences.filter { it.isDisliked }.map { it.category }.toSet()
    }
    val dislikedVehicleIds = remember(preferences) {
        preferences.filter { it.isDisliked }.map { it.vehicleId }.toSet()
    }
    val favoriteIds = remember(preferences) {
        preferences.filter { it.isFavorite }.map { it.vehicleId }.toSet()
    }

    val categories = remember(activeVehicles, selectedType) {
        val base = if (selectedType == "ALL") activeVehicles else activeVehicles.filter { it.vehicleType == selectedType }
        listOf("Toutes") + base.map { it.category }.distinct()
    }

    val filtered = remember(activeVehicles, searchQuery, selectedType, selectedCategory) {
        activeVehicles.filter { v ->
            val matchType = selectedType == "ALL" || v.vehicleType == selectedType
            val matchCat = selectedCategory == "Toutes" || v.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchQ = q.isEmpty() ||
                v.brand.lowercase().contains(q) ||
                v.model.lowercase().contains(q) ||
                v.category.lowercase().contains(q) ||
                v.fuel.lowercase().contains(q) ||
                v.engineOrBatterySpec.lowercase().contains(q) ||
                v.reference.lowercase().contains(q)
            matchType && matchCat && matchQ
        }
    }

    val suggestions = remember(activeVehicles, dislikedCategories, dislikedVehicleIds) {
        activeVehicles
            .filter { it.id !in dislikedVehicleIds }
            .sortedBy { if (it.category in dislikedCategories) 1 else 0 }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = brandColors.headerContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NdaoLogoHeader(
                    subtitle = "BIENVENUE, ${user.firstName.uppercase()}",
                    onDarkHeader = true
                )
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("user_notifications_btn")
                ) {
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
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Smart + Voice Search
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher marque, modèle, carburant, réf...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.FRENCH.toLanguageTag())
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Dites le modèle ou la marque...")
                        }
                        runCatching { speechLauncher.launch(intent) }
                    }) {
                        Icon(Icons.Filled.Mic, contentDescription = "Recherche vocale", tint = primaryColor)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        // Solid Official Showroom Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.5.dp, primaryColor),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = primaryColor,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "SHOWROOM OFFICIEL NDAO'AUTO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        "Véhicules, Motos Électriques & Tricycles",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "$countCars voiture(s) • $countMotos moto(s) électrique(s) • $countTricycles tricycle(s) certifié(s) par le propriétaire.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenCatalog,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.DirectionsCar, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Explorer tout le catalogue (${activeVehicles.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Solid Smart Action Buttons: AI Assistant & Comparator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenAiAssistant,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_ai_assistant_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Assistant IA", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onOpenComparator,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_comparator_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Comparateur", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 4-Way Vehicle Type Filter (All, Véhicules, Motos Électriques, Tricycles)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == "ALL",
                        onClick = {
                            selectedType = "ALL"
                            selectedCategory = "Toutes"
                        },
                        label = { Text("Tout (${activeVehicles.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedType == VehicleEntity.TYPE_VEHICLE,
                        onClick = {
                            selectedType = VehicleEntity.TYPE_VEHICLE
                            selectedCategory = "Toutes"
                        },
                        leadingIcon = { Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Véhicules ($countCars)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedType == VehicleEntity.TYPE_MOTO,
                        onClick = {
                            selectedType = VehicleEntity.TYPE_MOTO
                            selectedCategory = "Toutes"
                        },
                        leadingIcon = { Icon(Icons.Filled.TwoWheeler, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Motos Élec. ($countMotos)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedType == VehicleEntity.TYPE_TRICYCLE,
                        onClick = {
                            selectedType = VehicleEntity.TYPE_TRICYCLE
                            selectedCategory = "Toutes"
                        },
                        leadingIcon = { Icon(Icons.Filled.ElectricRickshaw, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Tricycles ($countTricycles)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Categories
        if (categories.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primaryColor,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // Annonces Preview Strip (only real owner announcements)
        if (announcements.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Annonces officielles", style = MaterialTheme.typography.titleLarge)
                        Button(
                            onClick = onOpenReels,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Tout voir", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(announcements, key = { it.id }) { ann ->
                            val previewMedia = ann.thumbnailRes.ifBlank {
                                ann.customMediaUri?.takeUnless { it.endsWith(".mp4") }
                            }
                            Card(
                                modifier = Modifier
                                    .width(175.dp)
                                    .height(220.dp)
                                    .clickable(onClick = onOpenReels),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.5.dp, primaryColor)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    VehiclePhoto(
                                        customUri = previewMedia,
                                        dataSaver = dataSaver,
                                        contentDescription = ann.title,
                                        vehicleType = ann.vehicleType,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                                )
                                            )
                                    )
                                    VehicleTypeBadge(
                                        vehicleType = ann.vehicleType,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    )
                                    Icon(
                                        Icons.Filled.PlayCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(42.dp)
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            ann.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            formatPriceFcfa(ann.priceFcfa),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sélections du propriétaire / Résultats
        item {
            Text(
                text = if (searchQuery.isNotBlank() || selectedType != "ALL" || selectedCategory != "Toutes") {
                    "Résultats (${filtered.size})"
                } else {
                    "Catalogue du propriétaire"
                },
                style = MaterialTheme.typography.titleLarge
            )
        }

        val listToShow = if (searchQuery.isNotBlank() || selectedType != "ALL" || selectedCategory != "Toutes") filtered else suggestions
        if (listToShow.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Aucun véhicule publié pour le moment",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Le catalogue est géré exclusivement par le propriétaire. Dès qu'il publiera un véhicule avec ses photos ou vidéos, il apparaîtra ici.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(listToShow, key = { it.id }) { vehicle ->
                LuxuryVehicleCard(
                    vehicle = vehicle,
                    isFavorite = vehicle.id in favoriteIds,
                    dataSaver = dataSaver,
                    onClick = { onOpenVehicle(vehicle.id) },
                    onToggleFavorite = { onToggleFavorite(vehicle) }
                )
            }
        }
        }
    }
}

@Composable
fun CatalogScreen(
    vehicles: List<VehicleEntity>,
    preferences: List<UserCarPreferenceEntity>,
    dataSaver: Boolean,
    onOpenVehicle: (Long) -> Unit,
    onToggleFavorite: (VehicleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("ALL") }
    var category by remember { mutableStateOf("Toutes") }
    var onlyAvailable by remember { mutableStateOf(false) }

    val active = remember(vehicles) {
        vehicles.filter { it.availability != VehicleEntity.AVAIL_ARCHIVED }
    }
    val favoriteIds = remember(preferences) {
        preferences.filter { it.isFavorite }.map { it.vehicleId }.toSet()
    }
    val categories = remember(active, selectedType) {
        val base = if (selectedType == "ALL") active else active.filter { it.vehicleType == selectedType }
        listOf("Toutes") + base.map { it.category }.distinct()
    }
    val filtered = remember(active, query, selectedType, category, onlyAvailable) {
        active.filter { v ->
            val okType = selectedType == "ALL" || v.vehicleType == selectedType
            val okCat = category == "Toutes" || v.category == category
            val okAvail = !onlyAvailable || v.availability == VehicleEntity.AVAIL_AVAILABLE
            val q = query.trim().lowercase()
            val okQ = q.isEmpty() ||
                v.brand.lowercase().contains(q) ||
                v.model.lowercase().contains(q) ||
                v.engineOrBatterySpec.lowercase().contains(q) ||
                v.reference.lowercase().contains(q)
            okType && okCat && okAvail && okQ
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Catalogue Officiel", style = MaterialTheme.typography.headlineLarge)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Filtrer auto, moto, tricycle, réf...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == "ALL",
                        onClick = { selectedType = "ALL"; category = "Toutes" },
                        label = { Text("Tout") },
                        modifier = Modifier.testTag("catalog_filter_ALL")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedType == VehicleEntity.TYPE_VEHICLE,
                        onClick = { selectedType = VehicleEntity.TYPE_VEHICLE; category = "Toutes" },
                        leadingIcon = { Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Véhicules") },
                        modifier = Modifier.testTag("catalog_filter_VEHICULE")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedType == VehicleEntity.TYPE_MOTO,
                        onClick = { selectedType = VehicleEntity.TYPE_MOTO; category = "Toutes" },
                        leadingIcon = { Icon(Icons.Filled.TwoWheeler, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Motos Élec.") },
                        modifier = Modifier.testTag("catalog_filter_MOTO")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedType == VehicleEntity.TYPE_TRICYCLE,
                        onClick = { selectedType = VehicleEntity.TYPE_TRICYCLE; category = "Toutes" },
                        leadingIcon = { Icon(Icons.Filled.ElectricRickshaw, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Tricycles") },
                        modifier = Modifier.testTag("catalog_filter_TRICYCLE")
                    )
                }
                item {
                    FilterChip(
                        selected = onlyAvailable,
                        onClick = { onlyAvailable = !onlyAvailable },
                        label = { Text("Disponibles") }
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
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
                    Text(
                        "Aucun véhicule publié par le propriétaire ne correspond à votre recherche.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered, key = { it.id }) { vehicle ->
                    LuxuryVehicleCard(
                        vehicle = vehicle,
                        isFavorite = vehicle.id in favoriteIds,
                        dataSaver = dataSaver,
                        onClick = { onOpenVehicle(vehicle.id) },
                        onToggleFavorite = { onToggleFavorite(vehicle) }
                    )
                }
            }
        }
    }
}
