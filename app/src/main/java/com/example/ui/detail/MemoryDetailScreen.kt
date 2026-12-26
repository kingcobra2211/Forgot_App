package com.example.ui.detail

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.utils.CategoryRegistry
import com.example.ui.utils.LanguageUtils
import com.example.ui.viewmodel.MemoryViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private val VaultDarkBg = Color(0xFF111317)
private val VaultSurface = Color(0xFF1E2024)
private val VaultSurfaceHigh = Color(0xFF282A2E)
private val VaultBorder = Color(0xFF3B494B)
private val CyberBlue = Color(0xFF00F0FF)
private val MintGreen = Color(0xFF36FFC4)
private val CoralRed = Color(0xFFFF5353)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryDetailScreen(
    memoryId: Int,
    viewModel: MemoryViewModel,
    onNavigateBack: () -> Unit,
    onEditMemory: (Int) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val language by viewModel.language.collectAsState()

    val activeMemories by viewModel.activeMemories.collectAsState()
    val archivedMemories by viewModel.archivedMemories.collectAsState()
    val trashMemories by viewModel.trashMemories.collectAsState()

    val memoryWithDetails = remember(memoryId, activeMemories, archivedMemories, trashMemories) {
        activeMemories.firstOrNull { it.memory.id == memoryId }
            ?: archivedMemories.firstOrNull { it.memory.id == memoryId }
            ?: trashMemories.firstOrNull { it.memory.id == memoryId }
    }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selectedFullImageUri by remember { mutableStateOf<String?>(null) }
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Audio playback state
    var isPlayingAudio by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    if (memoryWithDetails == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VaultDarkBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CyberBlue)
        }
        return
    }

    val memory = memoryWithDetails.memory
    val categoryItem = CategoryRegistry.getCategoryItem(memory.category)
    val activeCategoryColor = categoryItem.color

    val allAttachments = remember(memory) {
        val list = mutableListOf<String>()
        if (!memory.photoPath.isNullOrBlank()) list.add(memory.photoPath)
        memory.attachmentPaths.split("\n")
            .filter { it.isNotBlank() }
            .forEach { if (!list.contains(it)) list.add(it) }
        list
    }

    // Safety Delete Dialog
    if (showDeleteConfirmDialog) {
        val isTrash = memory.status == "Trash"
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = VaultSurface,
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC4C7C5),
            title = {
                Text(
                    text = if (isTrash) "Purge Permanently?" else "Move to Trash?",
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text(
                    text = if (isTrash)
                        "This will permanently erase \"${memory.title}\" and all attached records from your cryptographic vault. This action cannot be undone."
                    else
                        "Move \"${memory.title}\" to trash bin? You can restore it later from Settings."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        if (isTrash) viewModel.deleteMemoryPermanently(memory)
                        else viewModel.moveMemoryToTrash(memory)
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        if (isTrash) "Purge Permanently" else "Move to Trash",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = false },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VaultBorder)
                ) {
                    Text("Cancel", color = Color(0xFFC4C7C5))
                }
            }
        )
    }

    // Full Screen Image Preview Overlay
    if (selectedFullImageUri != null) {
        Dialog(onDismissRequest = { selectedFullImageUri = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(20.dp),
                color = VaultSurface,
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Vault Document Preview",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = { selectedFullImageUri = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close preview", tint = Color.White)
                        }
                    }

                    AsyncImage(
                        model = selectedFullImageUri,
                        contentDescription = "Full Image Preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Button(
                        onClick = { saveImageToGallery(context, selectedFullImageUri!!) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF002022))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download to Gallery", color = Color(0xFF002022), fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = VaultDarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Memory Preview",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Vault Index",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Share Memory
                    IconButton(onClick = {
                        val shareText = buildString {
                            append("[FORGOT VAULT MEMORY]\n")
                            append("Title: ${memory.title}\n")
                            append("Category: ${memory.category}\n")
                            if (memory.description.isNotBlank()) append("Notes: ${memory.description}\n")
                            if (!memory.location.isNullOrBlank()) append("Location: ${memory.location}\n")
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, memory.title)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Memory"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }

                    // Archive / Unarchive
                    if (memory.status != "Trash") {
                        IconButton(onClick = {
                            if (memory.status == "Archived") viewModel.unarchiveMemory(memory)
                            else viewModel.archiveMemory(memory)
                            Toast.makeText(
                                context,
                                if (memory.status == "Archived") "Restored to Active" else "Archived to Cold Storage",
                                Toast.LENGTH_SHORT
                            ).show()
                        }) {
                            Icon(
                                imageVector = if (memory.status == "Archived") Icons.Default.Unarchive else Icons.Default.Archive,
                                contentDescription = "Archive toggle",
                                tint = Color(0xFFC4C7C5)
                            )
                        }
                    }

                    // Delete
                    IconButton(onClick = { showDeleteConfirmDialog = true }) {
                        Icon(
                            imageVector = if (memory.status == "Trash") Icons.Default.DeleteForever else Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = CoralRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VaultDarkBg)
            )
        },
        bottomBar = {
            if (memory.status != "Trash") {
                Surface(
                    color = VaultDarkBg,
                    border = BorderStroke(1.dp, VaultSurfaceHigh),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onEditMemory(memory.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF002022))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Edit Memory",
                                color = Color(0xFF002022),
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Subheader: Category Pill + Monospace ID Badge + E2EE Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Category Badge Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = activeCategoryColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, activeCategoryColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryItem.icon,
                                contentDescription = null,
                                tint = activeCategoryColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = LanguageUtils.getString(memory.category, language).uppercase(),
                                fontWeight = FontWeight.Black,
                                color = activeCategoryColor,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    // Monospace ID Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VaultSurface,
                        border = BorderStroke(1.dp, VaultBorder)
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), "#CAP-%04d", memory.id),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF8E918F)
                        )
                    }
                }

                // Pulsing E2EE Shield Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MintGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MintGreen.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MintGreen)
                        )
                        Text(
                            text = "LOCAL STORAGE",
                            color = MintGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // Hero Memory Title & Timestamps
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = memory.title,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    color = Color(0xFFE2E2E6),
                    lineHeight = 32.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Color(0xFF8E918F),
                            modifier = Modifier.size(13.dp)
                        )
                        val formattedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(memory.createdDate))
                        Text(
                            text = formattedDate,
                            color = Color(0xFF8E918F),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (memory.priority != "Medium") {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (memory.priority == "High") CoralRed.copy(alpha = 0.15f) else Color(0xFF333539)
                        ) {
                            Text(
                                text = "${memory.priority} Priority",
                                color = if (memory.priority == "High") CoralRed else Color(0xFFC4C7C5),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Hero Category Bento Data Card (Stitch 2-Column High-Contrast Matrix)
            StitchCategoryBentoGrid(
                memoryWithDetails = memoryWithDetails,
                activeColor = activeCategoryColor,
                isPasswordVisible = isPasswordVisible,
                onTogglePasswordVisible = { isPasswordVisible = !isPasswordVisible },
                onToggleSettled = {
                    val currentPaid = memoryWithDetails.isPaid
                    val mDetail = memoryWithDetails.moneyDetail
                    if (mDetail != null) {
                        viewModel.updateMoneySettlement(mDetail, !currentPaid)
                        Toast.makeText(context, if (!currentPaid) "Marked as Settled" else "Marked as Pending", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            // Content & Notes Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(activeCategoryColor)
                            )
                            Text(
                                "VAULT NOTES & DESCRIPTION",
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = activeCategoryColor,
                                letterSpacing = 0.8.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(memory.description))
                                Toast.makeText(context, "Notes copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copy notes",
                                tint = Color(0xFFC4C7C5),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = memory.description.ifBlank { "No additional notes or description stored." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E2E6),
                        lineHeight = 22.sp
                    )
                }
            }

            // Scheduled Reminder Alert Card
            if (memory.reminderDate != null) {
                val formattedReminder = SimpleDateFormat("EEEE, dd MMM yyyy 'at' hh:mm a", Locale.getDefault()).format(Date(memory.reminderDate))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = VaultSurface),
                    border = BorderStroke(1.dp, activeCategoryColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(activeCategoryColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = activeCategoryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "SCHEDULED REMINDER",
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = activeCategoryColor,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                formattedReminder,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Audio Player Bar
            if (!memory.voicePath.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = VaultSurface),
                    border = BorderStroke(1.dp, VaultBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (isPlayingAudio) {
                                        mediaPlayer?.pause()
                                        isPlayingAudio = false
                                    } else {
                                        try {
                                            if (mediaPlayer == null) {
                                                mediaPlayer = MediaPlayer().apply {
                                                    setDataSource(memory.voicePath)
                                                    prepare()
                                                    setOnCompletionListener { isPlayingAudio = false }
                                                }
                                            }
                                            mediaPlayer?.start()
                                            isPlayingAudio = true
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Error playing audio", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(activeCategoryColor.copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause Audio",
                                    tint = activeCategoryColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column {
                                Text(
                                    "AUDIO NOTE",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    color = activeCategoryColor,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    if (isPlayingAudio) "Playing voice note..." else "Tap to listen to audio memo",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Vault Media & Photo Attachments Gallery
            if (allAttachments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "ATTACHMENTS (${allAttachments.size})",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = Color(0xFF8E918F),
                            letterSpacing = 0.8.sp
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(allAttachments) { path ->
                            Surface(
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedFullImageUri = path },
                                color = VaultSurface,
                                border = BorderStroke(1.dp, VaultBorder)
                            ) {
                                AsyncImage(
                                    model = path,
                                    contentDescription = "Vault Attachment",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun StitchCategoryBentoGrid(
    memoryWithDetails: MemoryWithDetails,
    activeColor: Color,
    isPasswordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    onToggleSettled: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val category = memoryWithDetails.memory.category.lowercase()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = VaultSurface),
        border = BorderStroke(1.dp, VaultBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (category) {
                "vehicle", "parking" -> {
                    val bay = memoryWithDetails.parkingSlot.takeIf { !it.isNullOrBlank() } ?: "N/A"
                    val level = memoryWithDetails.parkingFloor.takeIf { !it.isNullOrBlank() } ?: "Ground"
                    val vehicle = memoryWithDetails.vehicleName.takeIf { !it.isNullOrBlank() } ?: "Default Vehicle"
                    val location = memoryWithDetails.location.takeIf { !it.isNullOrBlank() } ?: "Stored Location"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Col 1: Bay / Slot
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "PARKING SPOT / BAY",
                            value = bay,
                            icon = Icons.Default.DirectionsCar,
                            accentColor = activeColor,
                            isHero = true
                        )
                        // Col 2: Level / Floor
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "LEVEL / ZONE",
                            value = level,
                            icon = Icons.Default.Layers,
                            accentColor = activeColor
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "VEHICLE PROFILE",
                            value = vehicle,
                            icon = Icons.Default.DriveEta,
                            accentColor = Color(0xFFC4C7C5)
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "PARKING STRUCTURE",
                            value = location,
                            icon = Icons.Default.LocationOn,
                            accentColor = Color(0xFFC4C7C5)
                        )
                    }
                }

                "money" -> {
                    val amount = memoryWithDetails.amount ?: 0.0
                    val person = memoryWithDetails.person.takeIf { !it.isNullOrBlank() } ?: "Counterparty"
                    val isPaid = memoryWithDetails.isPaid
                    val isLent = memoryWithDetails.moneyDetail?.type?.lowercase() != "borrowed"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1.2f),
                            label = "LEDGER AMOUNT",
                            value = String.format(Locale.getDefault(), "₹%,.2f", amount),
                            icon = Icons.Default.Payments,
                            accentColor = activeColor,
                            isHero = true
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "CLASSIFICATION",
                            value = if (isLent) "Lent / Owed" else "Borrowed",
                            icon = if (isLent) Icons.Default.ArrowOutward else Icons.Default.CallReceived,
                            accentColor = if (isLent) MintGreen else CoralRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "COUNTERPARTY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF8E918F),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                person,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPaid) MintGreen.copy(alpha = 0.15f) else CoralRed.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, if (isPaid) MintGreen.copy(alpha = 0.4f) else CoralRed.copy(alpha = 0.4f)),
                            modifier = Modifier.clickable { onToggleSettled() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPaid) Icons.Default.CheckCircle else Icons.Default.HourglassEmpty,
                                    contentDescription = null,
                                    tint = if (isPaid) MintGreen else CoralRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isPaid) "SETTLED" else "PENDING DUES",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = if (isPaid) MintGreen else CoralRed
                                )
                            }
                        }
                    }
                }

                "credentials" -> {
                    val account = memoryWithDetails.placeDetail?.placeName.takeIf { !it.isNullOrBlank() } ?: memoryWithDetails.memory.title
                    val username = memoryWithDetails.username.takeIf { !it.isNullOrBlank() } ?: "N/A"
                    val password = memoryWithDetails.password.takeIf { !it.isNullOrBlank() } ?: "••••••••"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "TARGET VAULT / SERVICE",
                            value = account,
                            icon = Icons.Default.VpnKey,
                            accentColor = activeColor
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "ENCRYPTION STANDARD",
                            value = "AES-256 GCM",
                            icon = Icons.Default.Security,
                            accentColor = MintGreen
                        )
                    }

                    // Username Row with Copy
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VaultSurfaceHigh,
                        border = BorderStroke(1.dp, VaultBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("LOGIN USERNAME / IDENTIFIER", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF8E918F))
                                Text(username, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(username))
                                Toast.makeText(context, "Username copied!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy username", tint = activeColor, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Password Row with Reveal & Copy
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VaultSurfaceHigh,
                        border = BorderStroke(1.dp, VaultBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("SECRET CREDENTIAL / PASSWORD", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF8E918F))
                                Text(
                                    text = if (isPasswordVisible) password else "••••••••••••",
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPasswordVisible) activeColor else Color.White
                                )
                            }
                            Row {
                                IconButton(onClick = onTogglePasswordVisible) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = Color(0xFFC4C7C5),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(password))
                                    Toast.makeText(context, "Password copied to clipboard!", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy password", tint = activeColor, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                "medicine" -> {
                    val m = memoryWithDetails.medicineDetail
                    val dosage = m?.dosage.takeIf { !it.isNullOrBlank() } ?: "Prescribed dose"
                    val doctor = m?.doctorName.takeIf { !it.isNullOrBlank() } ?: "Physician"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "PRESCRIBED DOSAGE",
                            value = dosage,
                            icon = Icons.Default.Medication,
                            accentColor = activeColor,
                            isHero = true
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "DOCTOR / CLINIC",
                            value = doctor,
                            icon = Icons.Default.LocalHospital,
                            accentColor = Color(0xFFC4C7C5)
                        )
                    }

                    // Dose Schedule Pills
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "DAILY TIMING PROTOCOL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF8E918F),
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DosePill(label = "☀️ Morning", isActive = memoryWithDetails.medicineDoseMorning, activeColor = activeColor, modifier = Modifier.weight(1f))
                            DosePill(label = "🌤️ Afternoon", isActive = memoryWithDetails.medicineDoseAfternoon, activeColor = activeColor, modifier = Modifier.weight(1f))
                            DosePill(label = "🌙 Night", isActive = memoryWithDetails.medicineDoseNight, activeColor = activeColor, modifier = Modifier.weight(1f))
                        }
                    }
                }

                "documents", "document" -> {
                    val d = memoryWithDetails.documentDetail
                    val docType = d?.documentType.takeIf { !it.isNullOrBlank() } ?: "Identification Doc"
                    val docNum = d?.documentNumber.takeIf { !it.isNullOrBlank() } ?: "N/A"
                    val issuer = d?.issuedBy.takeIf { !it.isNullOrBlank() } ?: "Issuing Authority"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "DOCUMENT TYPE",
                            value = docType,
                            icon = Icons.Default.Badge,
                            accentColor = activeColor
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1.2f),
                            label = "DOCUMENT NUMBER",
                            value = docNum,
                            icon = Icons.Default.Numbers,
                            accentColor = Color.White,
                            isHero = true
                        )
                    }

                    BentoMetricCell(
                        modifier = Modifier.fillMaxWidth(),
                        label = "ISSUING BODY / JURISDICTION",
                        value = issuer,
                        icon = Icons.Default.AccountBalance,
                        accentColor = Color(0xFFC4C7C5)
                    )
                }

                "people" -> {
                    val personName = memoryWithDetails.placeDetail?.placeName.takeIf { !it.isNullOrBlank() } ?: memoryWithDetails.memory.title
                    val phone = memoryWithDetails.phone.takeIf { !it.isNullOrBlank() } ?: "N/A"
                    val address = memoryWithDetails.address.takeIf { !it.isNullOrBlank() } ?: "No address registered"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "CONTACT NAME",
                            value = personName,
                            icon = Icons.Default.Person,
                            accentColor = activeColor
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "PHONE NUMBER",
                            value = phone,
                            icon = Icons.Default.Phone,
                            accentColor = MintGreen
                        )
                    }

                    if (phone != "N/A") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                    context.startActivity(callIntent)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                                border = BorderStroke(1.dp, VaultBorder)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, tint = MintGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Dial", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(phone))
                                    Toast.makeText(context, "Phone number copied!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                                border = BorderStroke(1.dp, VaultBorder)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = activeColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                "places", "place" -> {
                    val address = memoryWithDetails.placeDetail?.address.takeIf { !it.isNullOrBlank() } ?: memoryWithDetails.location.takeIf { !it.isNullOrBlank() } ?: "No address specified"
                    val contact = memoryWithDetails.placeDetail?.contactPerson.takeIf { !it.isNullOrBlank() } ?: "N/A"

                    BentoMetricCell(
                        modifier = Modifier.fillMaxWidth(),
                        label = "LOCATION ADDRESS",
                        value = address,
                        icon = Icons.Default.LocationOn,
                        accentColor = activeColor,
                        isHero = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "KEY CONTACT",
                            value = contact,
                            icon = Icons.Default.Person,
                            accentColor = Color(0xFFC4C7C5)
                        )
                        Button(
                            onClick = {
                                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(address)}"))
                                context.startActivity(mapIntent)
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                            border = BorderStroke(1.dp, VaultBorder)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null, tint = activeColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Map", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                "wishlist", "shopping" -> {
                    val item = memoryWithDetails.wishlistDetail?.productName ?: memoryWithDetails.shoppingDetail?.store ?: memoryWithDetails.memory.title
                    val price = memoryWithDetails.price ?: 0.0
                    val store = memoryWithDetails.urlLink ?: memoryWithDetails.wishlistDetail?.websiteStore ?: "Store / Web Link"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1.2f),
                            label = "ITEM SPECIFICATION",
                            value = item,
                            icon = Icons.Default.Favorite,
                            accentColor = activeColor
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "ESTIMATED PRICE",
                            value = String.format(Locale.getDefault(), "₹%,.2f", price),
                            icon = Icons.Default.Sell,
                            accentColor = MintGreen,
                            isHero = true
                        )
                    }

                    BentoMetricCell(
                        modifier = Modifier.fillMaxWidth(),
                        label = "STORE / PLATFORM",
                        value = store,
                        icon = Icons.Default.Storefront,
                        accentColor = Color(0xFFC4C7C5)
                    )
                }

                else -> {
                    // Notes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "RECORD CLASSIFICATION",
                            value = "Local Memo",
                            icon = Icons.Default.StickyNote2,
                            accentColor = activeColor
                        )
                        BentoMetricCell(
                            modifier = Modifier.weight(1f),
                            label = "CHARACTER VOLUME",
                            value = "${memoryWithDetails.memory.description.length} chars",
                            icon = Icons.Default.Notes,
                            accentColor = Color(0xFFC4C7C5)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoMetricCell(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    isHero: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = VaultSurfaceHigh,
        border = BorderStroke(1.dp, VaultBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF8E918F),
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                fontSize = if (isHero) 18.sp else 14.sp,
                fontWeight = FontWeight.Black,
                color = if (isHero) accentColor else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DosePill(
    label: String,
    isActive: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) activeColor.copy(alpha = 0.2f) else VaultSurfaceHigh,
        border = BorderStroke(1.dp, if (isActive) activeColor.copy(alpha = 0.5f) else VaultBorder)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Black else FontWeight.Normal,
            color = if (isActive) Color.White else Color(0xFF8E918F),
            modifier = Modifier.padding(vertical = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

private fun saveImageToGallery(context: Context, path: String) {
    try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        if (path.startsWith("content://")) {
            val uri = Uri.parse(path)
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        } else {
            BitmapFactory.decodeFile(path, options)
        }

        var sampleSize = 1
        val maxDim = maxOf(options.outWidth, options.outHeight)
        while (maxDim / sampleSize > 2048) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }

        val bitmap = if (path.startsWith("content://")) {
            val uri = Uri.parse(path)
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOptions) }
        } else {
            BitmapFactory.decodeFile(path, decodeOptions)
        }

        if (bitmap == null) {
            Toast.makeText(context, "Failed to load image for download", Toast.LENGTH_SHORT).show()
            return
        }

        val filename = "IMG_${System.currentTimeMillis()}.jpg"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ForgotApp")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
                }
                Toast.makeText(context, "Saved to Gallery (/Pictures/ForgotApp)", Toast.LENGTH_SHORT).show()
            }
        } else {
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val appDir = File(picturesDir, "ForgotApp").apply { if (!exists()) mkdirs() }
            val file = File(appDir, filename)
            file.outputStream().use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            }
            Toast.makeText(context, "Saved to Gallery (/Pictures/ForgotApp)", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to save image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}
