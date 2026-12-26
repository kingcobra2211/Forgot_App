package com.example.ui.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.ads.AdsManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MemoryCard
import com.example.ui.utils.CategoryRegistry
import com.example.ui.utils.LanguageUtils
import com.example.ui.utils.LocalResponsiveMetrics
import com.example.ui.utils.buildFormattedReleaseNotes
import com.example.ui.viewmodel.MemoryViewModel
import com.example.ui.viewmodel.UpdateViewModel
import java.util.*

private val VaultDarkBg = Color(0xFF111317)
private val VaultSurface = Color(0xFF1E2024)
private val VaultSurfaceHigh = Color(0xFF282A2E)
private val VaultBorder = Color(0xFF3B494B)
private val CyberBlue = Color(0xFF00F0FF)
private val MintGreen = Color(0xFF36FFC4)
private val CoralRed = Color(0xFFFF5353)
private val AmberGold = Color(0xFFFFD600)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MemoryViewModel,
    updateViewModel: UpdateViewModel,
    onNavigateToRemember: (memoryId: Int?, category: String?) -> Unit,
    onNavigateToAppVersion: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val language by viewModel.language.collectAsState()
    val themeKey by viewModel.themeKey.collectAsState()

    val activeMemories by viewModel.activeMemories.collectAsState()
    val archivedMemories by viewModel.archivedMemories.collectAsState()
    val trashMemories by viewModel.trashMemories.collectAsState()

    val isCheckingUpdates by updateViewModel.isCheckingUpdates.collectAsState()
    val isUpdateAvailable by updateViewModel.isUpdateAvailable.collectAsState()
    val autoCheckOnStartup by updateViewModel.autoCheckOnStartup.collectAsState()
    val latestReleaseInfo by updateViewModel.latestReleaseInfo.collectAsState()

    // Segmented tab for Cold Storage: "archived" vs "trash"
    var coldStorageTab by remember { mutableStateOf("archived") } // "archived" or "trash"
    var isColdStorageExpanded by remember { mutableStateOf(false) }

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showReleaseNotesDialog by remember { mutableStateOf(false) }
    var showImportConfirmation by remember { mutableStateOf(false) }
    val privacyOptionsRequired by AdsManager.privacyOptionsRequired.collectAsState()
    val context = LocalContext.current

    val scrollState = rememberScrollState()
    val metrics = LocalResponsiveMetrics.current

    LaunchedEffect(Unit) {
        updateViewModel.checkForUpdates(isAutoCheck = true)
    }

    Scaffold(
        containerColor = VaultDarkBg,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VaultDarkBg)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = LanguageUtils.getString("settings_tab", language),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Vault Configuration & Security Controls",
                            fontSize = 12.sp,
                            color = Color(0xFF8E918F)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VaultSurface,
                        border = BorderStroke(1.dp, VaultBorder)
                    ) {
                        Text(
                            text = "v${updateViewModel.currentVersion}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 1. STATS OVERVIEW BENTO CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = "Stats",
                                    tint = CyberBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "VAULT TELEMETRY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = CyberBlue,
                                letterSpacing = 0.8.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MintGreen.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "HEALTHY",
                                color = MintGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // 3-Column Count Matrix
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            modifier = Modifier.weight(1f),
                            label = "ACTIVE",
                            count = "${activeMemories.size}",
                            color = CyberBlue
                        )
                        StatTile(
                            modifier = Modifier.weight(1f),
                            label = "COLD STORAGE",
                            count = "${archivedMemories.size}",
                            color = AmberGold
                        )
                        StatTile(
                            modifier = Modifier.weight(1f),
                            label = "TRASH",
                            count = "${trashMemories.size}",
                            color = CoralRed
                        )
                    }

                    HorizontalDivider(color = VaultBorder)

                    // Category Distribution
                    Text(
                        "CLASSIFICATION DISTRIBUTION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF8E918F),
                        letterSpacing = 0.8.sp
                    )

                    CategoryRegistry.categories.forEach { catItem ->
                        val count = (activeMemories + archivedMemories).count { it.memory.category.lowercase() == catItem.name.lowercase() }
                        if (count > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(catItem.color.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = catItem.icon,
                                            contentDescription = catItem.name,
                                            tint = catItem.color,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                    Text(
                                        text = LanguageUtils.getString(catItem.name, language),
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "$count records",
                                    color = Color(0xFF8E918F),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. COLD STORAGE & TRASH (STITCH ARCHIVE SPECIFICATION)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isColdStorageExpanded = !isColdStorageExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AmberGold.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Archive,
                                    contentDescription = "Archive",
                                    tint = AmberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(MintGreen)
                                    )
                                    Text(
                                        text = "LAYER: COLD STORAGE & RECOVERY",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AmberGold,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                                Text(
                                    text = "Archived Vault & Trash Bin",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isColdStorageExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle",
                            tint = Color(0xFFC4C7C5)
                        )
                    }

                    AnimatedVisibility(visible = isColdStorageExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            HorizontalDivider(color = VaultBorder)

                            // Segmented Switcher
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VaultSurfaceHigh)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { coldStorageTab = "archived" },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (coldStorageTab == "archived") CyberBlue.copy(alpha = 0.2f) else Color.Transparent,
                                    border = BorderStroke(1.dp, if (coldStorageTab == "archived") CyberBlue else Color.Transparent)
                                ) {
                                    Text(
                                        text = "Archived (${archivedMemories.size})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (coldStorageTab == "archived") CyberBlue else Color(0xFF8E918F),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { coldStorageTab = "trash" },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (coldStorageTab == "trash") CoralRed.copy(alpha = 0.2f) else Color.Transparent,
                                    border = BorderStroke(1.dp, if (coldStorageTab == "trash") CoralRed else Color.Transparent)
                                ) {
                                    Text(
                                        text = "Trash Bin (${trashMemories.size})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (coldStorageTab == "trash") CoralRed else Color(0xFF8E918F),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }

                            // Tab Content
                            if (coldStorageTab == "archived") {
                                if (archivedMemories.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Cold storage layer is empty. Archived memories will appear here.",
                                            fontSize = 12.sp,
                                            color = Color(0xFF8E918F),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    archivedMemories.forEach { memoryWithDetails ->
                                        val memory = memoryWithDetails.memory
                                        MemoryCard(
                                            memoryWithDetails = memoryWithDetails,
                                            language = language,
                                            onEdit = { onNavigateToRemember(memory.id, null) },
                                            onPinToggle = { pinned -> viewModel.pinMemory(memory, pinned) },
                                            onFavoriteToggle = { fav -> viewModel.favoriteMemory(memory, fav) },
                                            onArchiveToggle = { viewModel.unarchiveMemory(memory) },
                                            onDelete = { viewModel.moveMemoryToTrash(memory) }
                                        )
                                    }
                                }
                            } else {
                                // Trash Tab
                                if (trashMemories.isNotEmpty()) {
                                    Button(
                                        onClick = { viewModel.emptyTrash() },
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralRed),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Purge", tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Purge All Trash Memories", color = Color.White, fontWeight = FontWeight.Black)
                                    }
                                }

                                if (trashMemories.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Trash bin is empty. Purged items are kept for 30 days before permanent deletion.",
                                            fontSize = 12.sp,
                                            color = Color(0xFF8E918F),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    trashMemories.forEach { memoryWithDetails ->
                                        val memory = memoryWithDetails.memory
                                        MemoryCard(
                                            memoryWithDetails = memoryWithDetails,
                                            language = language,
                                            onEdit = {},
                                            onPinToggle = {},
                                            onFavoriteToggle = {},
                                            onArchiveToggle = { viewModel.restoreMemoryFromTrash(memory) },
                                            onDelete = { viewModel.deleteMemoryPermanently(memory) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. THEME SELECTION BENTO
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Palette, contentDescription = "Themes", tint = CyberBlue, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "AESTHETICS & THEMES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = CyberBlue,
                            letterSpacing = 0.8.sp
                        )
                    }

                    val themesList = listOf(
                        Triple("dark", "Dark Vibe", Color(0xFF131316)),
                        Triple("light", "Light Vibe", Color(0xFFF4F5F8)),
                        Triple("amoled", "AMOLED Black", Color(0xFF000000)),
                        Triple("blue", "Cyber Blue", Color(0xFF0A192F)),
                        Triple("green", "Mint Green", Color(0xFF0F1E15)),
                        Triple("purple", "Neon Velvet", Color(0xFF12001F))
                    )

                    val columns = 2
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in themesList.indices step columns) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (j in 0 until columns) {
                                    if (i + j < themesList.size) {
                                        val (key, label, previewBg) = themesList[i + j]
                                        val selected = themeKey.lowercase() == key.lowercase()

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { viewModel.updateTheme(key) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = previewBg,
                                            border = BorderStroke(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) CyberBlue else VaultBorder
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (key == "light") Color.Black else Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = CyberBlue,
                                                        modifier = Modifier.size(16.dp)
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
            }

            // 4. BACKUP & LOCAL SYNC
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MintGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Sync", tint = MintGreen, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "BACKUP & LOCAL SYNC",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MintGreen,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Text(
                        "Export complete database records, categories, and attachments to a local JSON file, or restore from a previous backup. Exported files are not encrypted.",
                        fontSize = 12.sp,
                        color = Color(0xFF8E918F),
                        lineHeight = 18.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportBackup,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_backup_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VaultBorder)
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = "Export", tint = CyberBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Backup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = { showImportConfirmation = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("import_backup_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                            border = BorderStroke(1.dp, VaultBorder)
                        ) {
                            Icon(imageVector = Icons.Default.Folder, contentDescription = "Import", tint = MintGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore Backup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // 5. APP VERSION & SYSTEM UPDATES
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                "SYSTEM INTEGRITY & VERSION",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = CyberBlue,
                                letterSpacing = 0.8.sp
                            )
                        }

                        if (isUpdateAvailable) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AmberGold.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    "UPDATE AVAILABLE",
                                    color = AmberGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    StitchSettingsListItem(
                        icon = Icons.Default.Info,
                        title = "App Version & Details",
                        subtitle = if (isUpdateAvailable) "v${latestReleaseInfo?.tagName ?: "New"} available - Tap to download" else "Running v${updateViewModel.currentVersion} (Latest)",
                        onClick = onNavigateToAppVersion,
                        showBadge = isUpdateAvailable
                    )

                    StitchSettingsListItem(
                        icon = Icons.AutoMirrored.Filled.Feed,
                        title = "Release Notes",
                        subtitle = "View changelog and cryptographic build signatures",
                        onClick = {
                            if (latestReleaseInfo == null) updateViewModel.checkForUpdates(isAutoCheck = true)
                            showReleaseNotesDialog = true
                        }
                    )

                    if (privacyOptionsRequired) {
                        StitchSettingsListItem(
                            icon = Icons.Default.Tune,
                            title = "Ad privacy choices",
                            subtitle = "Review or change your advertising consent",
                            onClick = { (context as? Activity)?.let(AdsManager::showPrivacyOptions) }
                        )
                    }

                    StitchSettingsListItem(
                        icon = Icons.Default.Security,
                        title = "Privacy Policy",
                        subtitle = "On-device records and advertising data practices",
                        onClick = { showPrivacyDialog = true }
                    )

                    StitchSettingsListItem(
                        icon = Icons.Default.Share,
                        title = "Share Forgot App",
                        subtitle = "Transmit APK installer directly to another device",
                        onClick = { updateViewModel.shareApp() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showImportConfirmation) {
        AlertDialog(
            onDismissRequest = { showImportConfirmation = false },
            containerColor = VaultSurface,
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC4C7C5),
            shape = RoundedCornerShape(20.dp),
            title = { Text("Replace app data?", fontWeight = FontWeight.Black) },
            text = {
                Text("Importing this backup replaces the memories currently stored in Forgot. Export a backup of your current data first if you may need it later.")
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirmation = false }) {
                    Text("Cancel", color = Color(0xFFC4C7C5))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showImportConfirmation = false
                        onImportBackup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Continue", color = Color(0xFF002022), fontWeight = FontWeight.Black)
                }
            }
        )
    }

    // Privacy Policy Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = VaultSurface,
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC4C7C5),
            shape = RoundedCornerShape(20.dp),
            title = { Text("Privacy Policy", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "Forgot stores your memories, notes, category details, attachment paths, voice recordings, and saved location details in this app's private device storage.\n\n" +
                    "• The local SQLite database and attachment files are not currently encrypted.\n" +
                    "• Android cloud and device-transfer auto-backup are disabled. Manual JSON backups exported via SAF are not encrypted.\n" +
                    "• The app contacts GitHub to check release metadata. Your memories are never included in update requests.\n" +
                    "• Home banner ads use Google Mobile Ads (with UMP consent). Google may collect device IP, ad interactions, diagnostics, and identifiers for advertising, analytics, and fraud prevention. Forgot never sends your memories or attachments to ad requests."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("I Understand", color = Color(0xFF002022), fontWeight = FontWeight.Black)
                }
            }
        )
    }

    // Release Notes Dialog
    if (showReleaseNotesDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseNotesDialog = false },
            containerColor = VaultSurface,
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC4C7C5),
            shape = RoundedCornerShape(20.dp),
            title = { Text("What's New in Forgot", fontWeight = FontWeight.Black) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    val release = latestReleaseInfo
                    if (release != null) {
                        Text("Version ${release.tagName}", fontWeight = FontWeight.Black, color = CyberBlue, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(text = buildFormattedReleaseNotes(release.body), color = Color.White)
                    } else {
                        Text("Check for updates to inspect latest notes.", color = Color(0xFF8E918F))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showReleaseNotesDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Close", color = Color(0xFF002022), fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    modifier: Modifier = Modifier,
    label: String,
    count: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = VaultSurfaceHigh,
        border = BorderStroke(1.dp, VaultBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF8E918F),
                letterSpacing = 0.6.sp
            )
            Text(
                text = count,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = color
            )
        }
    }
}

@Composable
private fun StitchSettingsListItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showBadge: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = VaultSurfaceHigh,
        border = BorderStroke(1.dp, VaultBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = CyberBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    if (showBadge) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AmberGold)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
                Column {
                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = subtitle, fontSize = 11.sp, color = Color(0xFF8E918F), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Go",
                tint = Color(0xFF8E918F),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
