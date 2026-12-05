package com.example.ui.screens.messaging

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.ui.components.SolidVideoPlayer
import com.example.ui.components.VehiclePhoto
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalNdaoBrandColors
import com.example.util.MediaStorageHelper
import com.example.util.formatPriceFcfa
import com.example.util.formatTimeShort
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    conversation: ConversationEntity?,
    messages: List<MessageEntity>,
    vehicles: List<VehicleEntity>,
    currentUser: UserEntity,
    allConversations: List<ConversationEntity>,
    onMarkRead: (Long) -> Unit,
    onSendMessage: (String, String, String?, String?, Long?, Long?, Long?, String?) -> Unit,
    onDeleteForMe: (Long) -> Unit,
    onDeleteForEveryone: (Long) -> Unit,
    onEditMessage: (Long, String) -> Unit,
    onTogglePin: (Long) -> Unit,
    onToggleReaction: (Long, String) -> Unit,
    onSaveMessage: (MessageEntity) -> Unit,
    onReportMessage: (MessageEntity) -> Unit,
    onForwardMessage: (Long, MessageEntity) -> Unit,
    onToggleConvFlag: (Long, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onQuickOrderNegotiate: (VehicleEntity, Long) -> Unit,
    onQuickOrderVisit: (VehicleEntity) -> Unit,
    onQuickOrderCallback: (VehicleEntity) -> Unit,
    onOpenVehicle: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isOwner = currentUser.role == UserEntity.ROLE_OWNER
    val convId = conversation?.id ?: 0L
    val isBlockedForClient = !isOwner && (
        conversation?.isBlocked == true ||
            currentUser.status == UserEntity.STATUS_BLOCKED ||
            currentUser.status == UserEntity.STATUS_BLACKLISTED
    )

    LaunchedEffect(convId, messages.size) {
        if (convId > 0L) onMarkRead(convId)
    }

    var input by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf("") }
    var showConvMenu by remember { mutableStateOf(false) }

    var replyTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var editTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var contextMenuMessage by remember { mutableStateOf<MessageEntity?>(null) }
    var deleteEveryoneConfirm by remember { mutableStateOf<MessageEntity?>(null) }
    var forwardTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var multiSelectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var quickNegotiateVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            recordingSeconds = 0
            while (isRecordingVoice) {
                delay(1000L)
                recordingSeconds++
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val reply = replyTarget
            replyTarget = null
            scope.launch {
                val savedPath = MediaStorageHelper.importMediaToInternal(context, uri, "chat_img") ?: uri.toString()
                onSendMessage(MessageEntity.TYPE_IMAGE, "Photo partagée", savedPath, "Image", null, null, reply?.id, reply?.content)
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val reply = replyTarget
            replyTarget = null
            scope.launch {
                val savedPath = MediaStorageHelper.importMediaToInternal(context, uri, "chat_vid") ?: uri.toString()
                onSendMessage(MessageEntity.TYPE_VIDEO, "Vidéo partagée", savedPath, "Vidéo", null, null, reply?.id, reply?.content)
            }
        }
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val label = uri.lastPathSegment ?: "Document.pdf"
            onSendMessage(MessageEntity.TYPE_PDF, "Document envoyé : $label", uri.toString(), label, null, null, replyTarget?.id, replyTarget?.content)
            replyTarget = null
        }
    }

    val visibleMessages = remember(messages, isOwner, searchQuery, dateFilter) {
        messages.filter { msg ->
            val hidden = if (isOwner) msg.isDeletedForOwner else msg.isDeletedForUser
            if (hidden) return@filter false
            val okSearch = searchQuery.isBlank() || msg.content.contains(searchQuery, ignoreCase = true)
            val msgDate = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(msg.createdAt))
            val okDate = dateFilter.isBlank() || msgDate.contains(dateFilter.trim())
            okSearch && okDate
        }
    }

    val peerName = if (isOwner) (conversation?.userName ?: "Client") else "Direction NDAO' AUTO"
    val pinnedHeaderVehicle = remember(messages, vehicles) {
        messages.lastOrNull { it.vehicleId != null }?.vehicleId?.let { vid ->
            vehicles.firstOrNull { it.id == vid }
        }
    }
    val brandColors = LocalNdaoBrandColors.current
    val pinnedMessage = remember(visibleMessages) { visibleMessages.lastOrNull { it.isPinned && !it.isDeletedForEveryone } }
    val listState = rememberLazyListState()
    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) listState.animateScrollToItem(visibleMessages.lastIndex)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = brandColors.headerContainer,
                    titleContentColor = brandColors.onHeaderContainer,
                    navigationIconContentColor = brandColors.onHeaderContainer,
                    actionIconContentColor = brandColors.onHeaderContainer
                ),
                title = {
                    if (multiSelectMode) {
                        Text("${selectedIds.size} sélectionné(s)")
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = peerName.firstOrNull()?.uppercase() ?: "N",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = peerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (input.isNotBlank()) "En train d'écrire..." else "En ligne",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (multiSelectMode) {
                            multiSelectMode = false
                            selectedIds = emptySet()
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(
                            if (multiSelectMode) Icons.Filled.Close else Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                actions = {
                    if (multiSelectMode) {
                        IconButton(onClick = {
                            val combined = visibleMessages.filter { it.id in selectedIds }.joinToString("\n") { "${it.senderName}: ${it.content}" }
                            copyToClipboard(context, combined)
                            multiSelectMode = false
                            selectedIds = emptySet()
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copier sélection")
                        }
                        IconButton(onClick = {
                            selectedIds.forEach { onDeleteForMe(it) }
                            multiSelectMode = false
                            selectedIds = emptySet()
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer sélection", tint = CrimsonError)
                        }
                    } else {
                        IconButton(onClick = { searchOpen = !searchOpen }) {
                            Icon(Icons.Filled.Search, contentDescription = "Rechercher")
                        }
                        Box {
                            IconButton(onClick = { showConvMenu = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "Options")
                            }
                            DropdownMenu(expanded = showConvMenu, onDismissRequest = { showConvMenu = false }) {
                                if (conversation != null) {
                                    DropdownMenuItem(
                                        text = { Text(if (conversation.isFavorite) "Retirer des favoris" else "Marquer favorite") },
                                        onClick = {
                                            onToggleConvFlag(conversation.id, null, !conversation.isFavorite, null, null)
                                            showConvMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (conversation.isArchived) "Désarchiver" else "Archiver") },
                                        onClick = {
                                            onToggleConvFlag(conversation.id, !conversation.isArchived, null, null, null)
                                            showConvMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (conversation.isMuted) "Réactiver notifications" else "Mode silencieux") },
                                        onClick = {
                                            onToggleConvFlag(conversation.id, null, null, !conversation.isMuted, null)
                                            showConvMenu = false
                                        }
                                    )
                                    if (isOwner) {
                                        DropdownMenuItem(
                                            text = { Text(if (conversation.isBlocked) "Débloquer client" else "Bloquer client") },
                                            onClick = {
                                                onToggleConvFlag(conversation.id, null, null, null, !conversation.isBlocked)
                                                showConvMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (pinnedHeaderVehicle != null) {
                val vehPhoto = pinnedHeaderVehicle.extraImageUris.split("|").firstOrNull { it.isNotBlank() }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenVehicle(pinnedHeaderVehicle.id) }
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VehiclePhoto(
                                customUri = vehPhoto,
                                contentDescription = pinnedHeaderVehicle.displayTitle,
                                vehicleType = pinnedHeaderVehicle.vehicleType,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pinnedHeaderVehicle.displayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatPriceFcfa(pinnedHeaderVehicle.priceFcfa),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = "Voir la fiche",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            if (searchOpen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Mot-clé") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dateFilter,
                        onValueChange = { dateFilter = it },
                        label = { Text("Date (jj/mm)") },
                        singleLine = true,
                        modifier = Modifier.width(120.dp)
                    )
                }
            }

            if (pinnedMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Épinglé : ${pinnedMessage.content}",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visibleMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderRole == currentUser.role
                    val isSelected = msg.id in selectedIds
                    val linkedVehicle = msg.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
                    val bubbleBg = when {
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        isMine -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val bubbleContentColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                        isMine -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    val bubbleMetaColor = bubbleContentColor.copy(alpha = 0.78f)
                    val bubbleShape = if (isMine) {
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
                    } else {
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (!isMine) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = msg.senderName.firstOrNull()?.uppercase() ?: "N",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                        }

                        Surface(
                            color = bubbleBg,
                            contentColor = bubbleContentColor,
                            shape = bubbleShape,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isMine -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            modifier = Modifier
                                .widthIn(max = 295.dp)
                                .combinedClickable(
                                    onClick = {
                                        if (multiSelectMode) {
                                            selectedIds = if (isSelected) selectedIds - msg.id else selectedIds + msg.id
                                        }
                                    },
                                    onLongClick = {
                                        contextMenuMessage = msg
                                    }
                                )
                                .testTag("chat_msg_${msg.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!msg.replyPreview.isNullOrBlank()) {
                                    Surface(
                                        color = Color.Black.copy(alpha = if (isMine) 0.16f else 0.06f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "↩ ${msg.replyPreview}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = bubbleContentColor,
                                            modifier = Modifier.padding(6.dp),
                                            maxLines = 2
                                        )
                                    }
                                }

                                if (msg.isDeletedForEveryone) {
                                    Text(
                                        text = "🚫 Ce message a été supprimé",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                        color = bubbleMetaColor
                                    )
                                } else {
                                    when (msg.type) {
                                        MessageEntity.TYPE_IMAGE -> {
                                            val imgPath = msg.attachmentUri
                                            if (!imgPath.isNullOrBlank()) {
                                                val imgModel: Any = if (imgPath.startsWith("/")) File(imgPath) else imgPath
                                                AsyncImage(
                                                    model = imgModel,
                                                    contentDescription = "Photo envoyée",
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(170.dp)
                                                        .clip(RoundedCornerShape(10.dp)),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            Text(msg.content, style = MaterialTheme.typography.bodyMedium, color = bubbleContentColor)
                                        }
                                        MessageEntity.TYPE_VIDEO -> {
                                            val vidPath = msg.attachmentUri
                                            if (!vidPath.isNullOrBlank()) {
                                                SolidVideoPlayer(
                                                    videoPathOrUri = vidPath,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(190.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                            }
                                            Text(msg.content, style = MaterialTheme.typography.bodyMedium, color = bubbleContentColor)
                                        }
                                        MessageEntity.TYPE_VOICE -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isMine) Color.White else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Filled.PlayArrow,
                                                            contentDescription = "Lecture vocale",
                                                            tint = if (isMine) MaterialTheme.colorScheme.primary else Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                StaticVoiceWaveform(
                                                    barColor = bubbleContentColor,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(24.dp)
                                                )
                                                Text(
                                                    text = msg.content.substringAfter("(").substringBefore(")").ifBlank { "Vocal" },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = bubbleContentColor
                                                )
                                            }
                                        }
                                        MessageEntity.TYPE_PDF, MessageEntity.TYPE_DOCUMENT -> {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = bubbleContentColor)
                                                Spacer(Modifier.width(8.dp))
                                                Text(msg.attachmentLabel ?: msg.content, style = MaterialTheme.typography.bodyMedium, color = bubbleContentColor)
                                            }
                                        }
                                        MessageEntity.TYPE_CAR_CARD -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable {
                                                    linkedVehicle?.let { onOpenVehicle(it.id) }
                                                }
                                            ) {
                                                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = bubbleContentColor)
                                                Spacer(Modifier.width(8.dp))
                                                Column {
                                                    Text(msg.content, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bubbleContentColor)
                                                    if (msg.priceValue != null) {
                                                        Text(formatPriceFcfa(msg.priceValue), color = bubbleContentColor, style = MaterialTheme.typography.labelLarge)
                                                    }
                                                }
                                            }
                                        }
                                        MessageEntity.TYPE_ORDER_SHEET -> {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text("📋 FICHE DE COMMANDE ${msg.attachmentLabel ?: ""}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                                Text(msg.content, style = MaterialTheme.typography.bodyMedium)
                                                if (!isOwner && linkedVehicle != null) {
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = { quickNegotiateVehicle = linkedVehicle },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Icon(Icons.Filled.Handshake, contentDescription = null, modifier = Modifier.size(14.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Négocier", style = MaterialTheme.typography.labelMedium)
                                                        }
                                                        OutlinedButton(
                                                            onClick = { onQuickOrderVisit(linkedVehicle) },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                        ) { Text("Demander visite", style = MaterialTheme.typography.labelMedium) }
                                                        OutlinedButton(
                                                            onClick = { onQuickOrderCallback(linkedVehicle) },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                        ) { Text("Être rappelé", style = MaterialTheme.typography.labelMedium) }
                                                    }
                                                }
                                            }
                                        }
                                        else -> {
                                            Text(msg.content, style = MaterialTheme.typography.bodyLarge)
                                        }
                                    }
                                }

                                if (msg.reactions.isNotBlank() && !msg.isDeletedForEveryone) {
                                    Text(
                                        text = msg.reactions.replace(",", " "),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (msg.isEdited) {
                                        Text("modifié", style = MaterialTheme.typography.labelMedium, color = bubbleMetaColor)
                                    }
                                    Text(
                                        formatTimeShort(msg.createdAt),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = bubbleMetaColor
                                    )
                                    if (isMine) {
                                        Icon(
                                            Icons.Filled.DoneAll,
                                            contentDescription = "Lu",
                                            tint = if (msg.isRead) bubbleContentColor else bubbleMetaColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reply / Edit banner
            if (replyTarget != null || editTarget != null) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (editTarget != null) "Modification : ${editTarget!!.content}" else "Répondre à : ${replyTarget!!.content}",
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        IconButton(onClick = {
                            replyTarget = null
                            editTarget = null
                            input = ""
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Annuler")
                        }
                    }
                }
            }

            if (isBlockedForClient) {
                Surface(
                    color = CrimsonError.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CrimsonError),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = CrimsonError)
                        Text(
                            text = if (currentUser.status == UserEntity.STATUS_BLACKLISTED)
                                "Votre compte est sur liste noire. L'envoi de messages est désactivé."
                            else
                                "Cette conversation a été bloquée par la direction NDAO'AUTO.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonError
                        )
                    }
                }
            } else {
                if (!isOwner && editTarget == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Infos Véhicule" to "Bonjour, je souhaite plus d'informations sur un véhicule.",
                            "Moto Électrique" to "Bonjour, quelles motos électriques sont disponibles actuellement ?",
                            "Tricycle" to "Bonjour, je cherche des détails sur vos tricycles disponibles.",
                            "Prendre RDV" to "Bonjour, je souhaite fixer un rendez-vous au showroom NDAO'AUTO."
                        ).forEach { (chipLabel, templateText) ->
                            AssistChip(
                                onClick = { input = templateText },
                                label = { Text(chipLabel, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }

                // Input Bar with Photo, Video, Document, Voice Message
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Filled.Image, contentDescription = "Photo")
                    }
                    IconButton(onClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    }) {
                        Icon(Icons.Filled.Videocam, contentDescription = "Vidéo")
                    }
                    IconButton(onClick = {
                        docPicker.launch(arrayOf("application/pdf", "*/*"))
                    }) {
                        Icon(Icons.Filled.AttachFile, contentDescription = "Document PDF")
                    }

                    if (isRecordingVoice) {
                        Text(
                            "● Enregistrement ${recordingSeconds}s",
                            color = CrimsonError,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = {
                            isRecordingVoice = false
                            onSendMessage(
                                MessageEntity.TYPE_VOICE,
                                "Message vocal (${recordingSeconds.coerceAtLeast(1)}s)",
                                null,
                                "Vocal",
                                null,
                                null,
                                replyTarget?.id,
                                replyTarget?.content
                            )
                            replyTarget = null
                        }) {
                            Icon(Icons.Filled.Stop, contentDescription = "Envoyer vocal", tint = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            placeholder = { Text("Écrire un message...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input"),
                            maxLines = 3
                        )
                        if (input.isBlank()) {
                            IconButton(onClick = { isRecordingVoice = true }) {
                                Icon(Icons.Filled.Mic, contentDescription = "Message vocal", tint = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val editing = editTarget
                                    if (editing != null) {
                                        onEditMessage(editing.id, input)
                                        editTarget = null
                                    } else {
                                        onSendMessage(
                                            MessageEntity.TYPE_TEXT,
                                            input.trim(),
                                            null,
                                            null,
                                            null,
                                            null,
                                            replyTarget?.id,
                                            replyTarget?.content
                                        )
                                        replyTarget = null
                                    }
                                    input = ""
                                },
                                modifier = Modifier.testTag("chat_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Envoyer", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    // 12-Option Message Context Menu BottomSheet
    if (contextMenuMessage != null) {
        val msg = contextMenuMessage!!
        val isMine = msg.senderRole == currentUser.role
        ModalBottomSheet(onDismissRequest = { contextMenuMessage = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 10. Emoji Reactions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("❤️", "👍", "🔥", "🤝", "👏").forEach { emoji ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable {
                                onToggleReaction(msg.id, emoji)
                                contextMenuMessage = null
                            }
                        ) {
                            Text(emoji, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(10.dp))
                        }
                    }
                }

                val menuItems = buildList<Pair<String, () -> Unit>> {
                    add("1. Copier" to {
                        copyToClipboard(context, msg.content)
                    })
                    add("2. Supprimer pour moi" to {
                        onDeleteForMe(msg.id)
                    })
                    if (isMine && !msg.isDeletedForEveryone) {
                        add("3. Supprimer pour tout le monde" to {
                            deleteEveryoneConfirm = msg
                        })
                    }
                    add("4. Partager" to {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, msg.content)
                        }
                        context.startActivity(Intent.createChooser(share, "Partager le message"))
                    })
                    add("5. Enregistrer" to {
                        onSaveMessage(msg)
                    })
                    add("6. Répondre" to {
                        replyTarget = msg
                    })
                    add("7. Transférer" to {
                        forwardTarget = msg
                    })
                    if (isMine && !msg.isDeletedForEveryone && msg.type == MessageEntity.TYPE_TEXT) {
                        add("8. Modifier mon message" to {
                            editTarget = msg
                            input = msg.content
                        })
                    }
                    add((if (msg.isPinned) "9. Désépingler" else "9. Épingler") to {
                        onTogglePin(msg.id)
                    })
                    add("10. Réagir avec un emoji" to {
                        onToggleReaction(msg.id, "👍")
                    })
                    add("11. Sélectionner plusieurs messages" to {
                        multiSelectMode = true
                        selectedIds = setOf(msg.id)
                    })
                    add("12. Signaler" to {
                        onReportMessage(msg)
                    })
                }

                menuItems.forEach { (label, action) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                action()
                                contextMenuMessage = null
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CheckBox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (deleteEveryoneConfirm != null) {
        val target = deleteEveryoneConfirm!!
        AlertDialog(
            onDismissRequest = { deleteEveryoneConfirm = null },
            title = { Text("Supprimer pour tout le monde ?") },
            text = { Text("Ce message disparaîtra pour vous et votre interlocuteur (remplacé par « Ce message a été supprimé »). Les copies déjà enregistrées restent indépendantes.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                    onClick = {
                        onDeleteForEveryone(target.id)
                        deleteEveryoneConfirm = null
                    },
                    modifier = Modifier.testTag("confirm_delete_everyone_btn")
                ) { Text("Supprimer") }
            },
            dismissButton = {
                TextButton(onClick = { deleteEveryoneConfirm = null }) { Text("Annuler") }
            }
        )
    }

    if (forwardTarget != null) {
        val msg = forwardTarget!!
        AlertDialog(
            onDismissRequest = { forwardTarget = null },
            title = { Text("Transférer vers une conversation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allConversations.forEach { conv ->
                        OutlinedButton(
                            onClick = {
                                onForwardMessage(conv.id, msg)
                                forwardTarget = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isOwner) conv.userName else "Direction NDAO'AUTO")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { forwardTarget = null }) { Text("Annuler") }
            }
        )
    }

    if (quickNegotiateVehicle != null) {
        val v = quickNegotiateVehicle!!
        var offer by remember { mutableStateOf((v.priceFcfa - 2_000_000L).coerceAtLeast(500_000L).toString()) }
        AlertDialog(
            onDismissRequest = { quickNegotiateVehicle = null },
            title = { Text("Négocier ${v.displayTitle}") },
            text = {
                OutlinedTextField(
                    value = offer,
                    onValueChange = { offer = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Votre offre (FCFA)") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onQuickOrderNegotiate(v, offer.toLongOrNull() ?: 0L)
                    quickNegotiateVehicle = null
                }) { Text("Envoyer") }
            },
            dismissButton = {
                TextButton(onClick = { quickNegotiateVehicle = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun StaticVoiceWaveform(
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val amplitudes = remember {
        listOf(0.35f, 0.7f, 0.5f, 0.95f, 0.65f, 0.45f, 0.85f, 1.0f, 0.6f, 0.4f, 0.75f, 0.9f, 0.5f, 0.65f, 0.85f, 0.4f, 0.7f, 0.55f)
    }
    Canvas(modifier = modifier) {
        val count = amplitudes.size
        val step = size.width / count.coerceAtLeast(1)
        val barWidth = (step * 0.55f).coerceAtLeast(3f)
        amplitudes.forEachIndexed { idx, amp ->
            val barH = (size.height * amp).coerceAtLeast(6f)
            val x = idx * step + (step - barWidth) / 2f
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("NDAO'AUTO", text))
}
