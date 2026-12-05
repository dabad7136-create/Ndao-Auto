package com.example.ui.screens.user

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AnnouncementCommentEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.UserCarPreferenceEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.NdaoMonogramBadge
import com.example.ui.components.SolidVideoPlayer
import com.example.ui.components.VehiclePhoto
import com.example.ui.components.VehicleTypeBadge
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalNdaoBrandColors
import com.example.util.formatDateTime
import com.example.util.formatMileage
import com.example.util.formatPriceFcfa
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnnoncesReelsScreen(
    announcements: List<AnnouncementEntity>,
    vehicles: List<VehicleEntity>,
    preferences: List<UserCarPreferenceEntity>,
    currentUser: UserEntity,
    followerCount: Int,
    likedAnnouncementIds: Set<Long>,
    comments: List<AnnouncementCommentEntity>,
    dataSaver: Boolean,
    onOpenVehicle: (Long) -> Unit,
    onOrder: (VehicleEntity) -> Unit,
    onToggleLike: (AnnouncementEntity) -> Unit,
    onAddComment: (Long, String) -> Unit,
    onToggleFollow: () -> Unit,
    onNotInterested: (VehicleEntity, suspend () -> Unit) -> Unit,
    onNegotiate: (VehicleEntity, Long) -> Unit,
    onMessageOwner: () -> Unit,
    onShare: (AnnouncementEntity, VehicleEntity?) -> Unit,
    onSave: (VehicleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val primaryColor = MaterialTheme.colorScheme.primary
    val brandColors = LocalNdaoBrandColors.current

    var selectedType by remember { mutableStateOf("ALL") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val dislikedVehicleIds = remember(preferences) {
        preferences.filter { it.isDisliked }.map { it.vehicleId }.toSet()
    }
    val favoriteVehicleIds = remember(preferences) {
        preferences.filter { it.isFavorite }.map { it.vehicleId }.toSet()
    }
    val ordered = remember(announcements, dislikedVehicleIds, selectedType, searchQuery) {
        val q = searchQuery.trim().lowercase()
        announcements
            .filter { it.isPublished }
            .filter { selectedType == "ALL" || it.vehicleType == selectedType }
            .filter {
                q.isEmpty() || it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
            }
            .sortedBy { if (it.vehicleId in dislikedVehicleIds) 1 else 0 }
    }

    var negotiateTarget by remember { mutableStateOf<VehicleEntity?>(null) }
    var commentSheetAnnouncement by remember { mutableStateOf<AnnouncementEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Top Header + 3-Category Pill Strip matching Screen 2 ("FIL CLIENT")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brandColors.headerContainer)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        size = 34.dp,
                        containerColor = brandColors.onHeaderContainer.copy(alpha = 0.14f),
                        contentColor = brandColors.onHeaderContainer,
                        borderColor = primaryColor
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
                IconButton(
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) searchQuery = ""
                    }
                ) {
                    Icon(
                        if (searchOpen) Icons.Filled.Close else Icons.Filled.Search,
                        contentDescription = "Rechercher une annonce",
                        tint = brandColors.onHeaderContainer
                    )
                }
            }

            if (searchOpen) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Rechercher une annonce...", color = brandColors.onHeaderContainer.copy(alpha = 0.7f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = brandColors.onHeaderContainer,
                        unfocusedTextColor = brandColors.onHeaderContainer,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = brandColors.onHeaderContainer.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val typeOptions = listOf(
                    Triple("ALL", "Tout", null),
                    Triple(VehicleEntity.TYPE_VEHICLE, "Voitures", Icons.Filled.DirectionsCar),
                    Triple(VehicleEntity.TYPE_MOTO, "Motos", Icons.Filled.TwoWheeler),
                    Triple(VehicleEntity.TYPE_TRICYCLE, "Tricycles", Icons.Filled.ElectricRickshaw)
                )
                typeOptions.forEach { (typeKey, label, icon) ->
                    val selected = selectedType == typeKey
                    Surface(
                        onClick = { selectedType = typeKey },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) primaryColor else brandColors.onHeaderContainer.copy(alpha = 0.10f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) primaryColor else brandColors.onHeaderContainer.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (icon != null) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else brandColors.onHeaderContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else brandColors.onHeaderContainer
                            )
                        }
                    }
                }
            }
        }

        if (ordered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Aucune annonce publiée", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Le propriétaire n'a pas encore publié d'annonce correspondant à ce filtre.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            return@Column
        }

        val pagerState = rememberPagerState(pageCount = { ordered.size })

        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .testTag("annonces_vertical_pager")
        ) { page ->
            val ann = ordered[page]
            val vehicle = vehicles.firstOrNull { it.id == ann.vehicleId }
            val mediaUri = ann.customMediaUri?.takeIf { it.isNotBlank() } ?: ann.thumbnailRes.takeIf { it.isNotBlank() }
            val isVideo = mediaUri?.endsWith(".mp4", ignoreCase = true) == true
            val isLiked = ann.id in likedAnnouncementIds
            val isSaved = vehicle != null && vehicle.id in favoriteVehicleIds
            val annCommentsCount = remember(comments, ann.id, ann.commentsCount) {
                maxOf(ann.commentsCount, comments.count { it.announcementId == ann.id })
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (isVideo && !dataSaver && mediaUri != null) {
                    SolidVideoPlayer(
                        videoPathOrUri = mediaUri,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    VehiclePhoto(
                        customUri = ann.thumbnailRes.ifBlank { mediaUri },
                        dataSaver = dataSaver,
                        contentDescription = ann.title,
                        vehicleType = ann.vehicleType,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.50f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                // Creator pill + Follow button inside reel viewport
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, primaryColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ndao_emblem),
                                contentDescription = "NDAO'AUTO",
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, primaryColor, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = "NDAO' AUTO • ${page + 1}/${ordered.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$followerCount abonné(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onToggleFollow,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentUser.isFollowingOwner) EmeraldSuccess else primaryColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("reel_follow_btn")
                    ) {
                        Icon(
                            if (currentUser.isFollowingOwner) Icons.Filled.Check else Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (currentUser.isFollowingOwner) "Abonné" else "Suivre",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right TikTok Action Rail: Like, Comment, Share, Save
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 10.dp, bottom = 165.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ReelRailButton(
                        icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        label = "${ann.likesCount}",
                        tint = Color.White,
                        bgColor = if (isLiked) CrimsonError else Color.Black.copy(alpha = 0.72f),
                        testTag = "reel_like_btn_${ann.id}",
                        onClick = { onToggleLike(ann) }
                    )
                    ReelRailButton(
                        icon = Icons.Filled.ChatBubble,
                        label = "$annCommentsCount",
                        tint = Color.White,
                        bgColor = Color.Black.copy(alpha = 0.72f),
                        testTag = "reel_comment_btn_${ann.id}",
                        onClick = { commentSheetAnnouncement = ann }
                    )
                    ReelRailButton(
                        icon = Icons.Filled.Share,
                        label = if (ann.sharesCount > 0) "${ann.sharesCount}" else "Partager",
                        tint = Color.White,
                        bgColor = Color.Black.copy(alpha = 0.72f),
                        onClick = {
                            onShare(ann, vehicle)
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${ann.title} — ${formatPriceFcfa(ann.priceFcfa)} sur NDAO'AUTO !"
                                )
                            }
                            context.startActivity(Intent.createChooser(share, "Partager l'annonce"))
                        }
                    )
                    ReelRailButton(
                        icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        label = if (isSaved) "Sauvé" else "Sauver",
                        tint = Color.White,
                        bgColor = if (isSaved) primaryColor else Color.Black.copy(alpha = 0.72f),
                        onClick = { if (vehicle != null) onSave(vehicle) }
                    )
                }

                // Bottom Overlay + 2x2 Action Grid matching Screen 2
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(end = 68.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VehicleTypeBadge(ann.vehicleType)
                            if (vehicle != null) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.clickable { onOpenVehicle(vehicle.id) }
                                ) {
                                    Text(
                                        "Voir la fiche",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = primaryColor.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, primaryColor),
                                    modifier = Modifier.clickable { negotiateTarget = vehicle }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.Handshake, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        Text(
                                            "Négocier",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = ann.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatPriceFcfa(ann.priceFcfa),
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                        if (ann.description.isNotBlank()) {
                            Text(
                                text = ann.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (vehicle != null) {
                            val specLine = buildList {
                                add("${vehicle.year}")
                                if (vehicle.batteryRangeKm > 0) add("Autonomie ${vehicle.batteryRangeKm} km")
                                else add(formatMileage(vehicle.mileageKm))
                                if (vehicle.payloadKg > 0) add("${vehicle.payloadKg} kg")
                                add(vehicle.fuel)
                            }.joinToString(" • ")
                            Text(
                                text = specLine,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Row 1: Intéressé | Pas intéressé
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onToggleLike(ann) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isLiked) primaryColor else Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isLiked) primaryColor.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.58f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isLiked) primaryColor else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Intéressé", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                if (vehicle != null) {
                                    onNotInterested(vehicle) {
                                        if (page + 1 < ordered.size) pagerState.scrollToPage(page + 1)
                                    }
                                } else if (page + 1 < ordered.size) {
                                    scope.launch { pagerState.scrollToPage(page + 1) }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Black.copy(alpha = 0.58f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pas intéressé", fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }

                    // Row 2: Commander (Emerald Teal) | Message (Dark Slate)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (vehicle != null) onOrder(vehicle) else onMessageOwner()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reel_order_btn_${ann.id}")
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Commander", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onMessageOwner,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = brandColors.headerContainer,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reel_message_btn_${ann.id}")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Message", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (commentSheetAnnouncement != null) {
        val ann = commentSheetAnnouncement!!
        val annComments = remember(comments, ann.id) {
            comments.filter { it.announcementId == ann.id }
        }
        var commentInput by remember(ann.id) { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { commentSheetAnnouncement = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Commentaires (${annComments.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()
                if (annComments.isEmpty()) {
                    Text(
                        "Soyez le premier à commenter cette annonce.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(annComments, key = { it.id }) { c ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(c.userName, style = MaterialTheme.typography.labelLarge, color = primaryColor, fontWeight = FontWeight.Bold)
                                        Text(formatDateTime(c.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(c.content, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        placeholder = { Text("Écrire un commentaire...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reel_comment_input")
                    )
                    Button(
                        enabled = commentInput.isNotBlank(),
                        onClick = {
                            onAddComment(ann.id, commentInput)
                            commentInput = ""
                        },
                        modifier = Modifier.testTag("reel_comment_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Publier commentaire")
                    }
                }
            }
        }
    }

    if (negotiateTarget != null) {
        val target = negotiateTarget!!
        var offerText by remember { mutableStateOf((target.priceFcfa - 2_000_000L).coerceAtLeast(500_000L).toString()) }
        AlertDialog(
            onDismissRequest = { negotiateTarget = null },
            title = { Text("Négocier ${target.displayTitle}") },
            text = {
                OutlinedTextField(
                    value = offerText,
                    onValueChange = { offerText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Votre offre (FCFA)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = offerText.toLongOrNull() ?: 0L
                    scope.launch { onNegotiate(target, v) }
                    negotiateTarget = null
                }) { Text("Envoyer") }
            },
            dismissButton = {
                TextButton(onClick = { negotiateTarget = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun ReelRailButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bgColor: Color,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .background(bgColor, CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        ) {
            Icon(icon, contentDescription = label, tint = tint)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
