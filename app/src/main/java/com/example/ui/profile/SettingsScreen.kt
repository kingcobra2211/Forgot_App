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
import com.example.ui.theme.AppTypography
import com.example.ui.theme.LocalAppTheme
import com.example.ui.theme.ThemeRegistry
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
    onNavigateToThemes: () -> Unit = {},
    onNavigateToClassification: (String) -> Unit = {},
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

    val appTheme = LocalAppTheme.current
    val VaultDarkBg = MaterialTheme.colorScheme.background
    val VaultSurface = MaterialTheme.colorScheme.surface
    val VaultSurfaceHigh = MaterialTheme.colorScheme.surfaceVariant
    val VaultBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    val CyberBlue = MaterialTheme.colorScheme.primary
    val MintGreen = appTheme.success
    val AmberGold = appTheme.warning
    val CoralRed = MaterialTheme.colorScheme.error
    val onPrimaryText = MaterialTheme.colorScheme.onPrimary
    val onSurfaceText = MaterialTheme.colorScheme.onSurface
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant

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
                    .padding(horizontal = metrics.horizontalPadding, vertical = 14.dp)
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
                            color = onSurfaceText
                        )
                        Text(
                            text = "Vault Configuration & Security Controls",
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedText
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
                .padding(horizontal = metrics.horizontalPadding, vertical = 8.dp),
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
                                style = AppTypography.sectionOverline,
                                color = CyberBlue
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MintGreen.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "HEALTHY",
                                style = AppTypography.badge,
                                color = MintGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // 3-Column Count Matrix
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            label = "ACTIVE",
                            count = "${activeMemories.size}",
                            color = CyberBlue
                        )
                        StatTile(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            label = "ARCHIVED",
                            count = "${archivedMemories.size}",
                            color = AmberGold
                        )
                        StatTile(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            label = "TRASH",
                            count = "${trashMemories.size}",
                            color = CoralRed
                        )
                    }

                    HorizontalDivider(color = VaultBorder)

                    // Category Distribution (all existing classifications + Instant Capture, clickable)
                    Text(
                        "CLASSIFICATION",
                        style = AppTypography.sectionOverline,
                        color = mutedText
                    )

                    val allTelemetryMemories = activeMemories + archivedMemories
                    val instantCaptureCount = allTelemetryMemories.count {
                        MemoryViewModel.isInstantCapture(it.memory)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryRegistry.categories.forEach { catItem ->
                            val count = allTelemetryMemories.count {
                                !MemoryViewModel.isInstantCapture(it.memory) &&
                                    CategoryRegistry.getCategoryItem(it.memory.category).name.equals(catItem.name, ignoreCase = true)
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToClassification(catItem.name) },
                                shape = RoundedCornerShape(12.dp),
                                color = VaultSurfaceHigh.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, VaultBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(catItem.color.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = catItem.icon,
                                                contentDescription = catItem.name,
                                                tint = catItem.color,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = LanguageUtils.getString(catItem.name, language),
                                            color = onSurfaceText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "($count)",
                                            color = mutedText,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Open ${catItem.name}",
                                            tint = mutedText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Separate Instant Capture classification entry
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToClassification(MemoryViewModel.INSTANT_CAPTURE_CLASSIFICATION) },
                            shape = RoundedCornerShape(12.dp),
                            color = CyberBlue.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, CyberBlue.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CyberBlue.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = "Instant Capture",
                                            tint = CyberBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = MemoryViewModel.INSTANT_CAPTURE_CLASSIFICATION,
                                        color = CyberBlue,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "($instantCaptureCount)",
                                        color = CyberBlue,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Open Instant Capture",
                                        tint = CyberBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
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
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "LAYER: COLD STORAGE & RECOVERY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AmberGold,
                                    letterSpacing = 0.6.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Archived Vault & Trash Bin",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurfaceText
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isColdStorageExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle",
                            tint = mutedText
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

            // 3. APPEARANCE & THEMES (Navigates to dedicated Theme Gallery)
            val currentThemeDef = ThemeRegistry.resolve(themeKey)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToThemes),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Appearance & Themes",
                                tint = CyberBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Appearance & Themes",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceText
                            )
                            Text(
                                text = "${currentThemeDef.name} • ${ThemeRegistry.themes.size} multi-color themes",
                                fontSize = 11.sp,
                                color = mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    currentThemeDef.colorScheme.background,
                                    currentThemeDef.colorScheme.primary,
                                    currentThemeDef.colorScheme.secondary,
                                    currentThemeDef.colorScheme.tertiary
                                ).forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(0.5.dp, VaultBorder, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Themes",
                        tint = mutedText,
                        modifier = Modifier.size(20.dp)
                    )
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
                            style = AppTypography.sectionOverline,
                            color = MintGreen
                        )
                    }

                    Text(
                        "Export complete database records, categories, and attachments to a local JSON file, or restore from a previous backup. Exported files are not encrypted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportBackup,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_backup_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VaultBorder)
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = "Export", tint = CyberBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Export Backup",
                                color = onSurfaceText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { showImportConfirmation = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("import_backup_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                            border = BorderStroke(1.dp, VaultBorder)
                        ) {
                            Icon(imageVector = Icons.Default.Folder, contentDescription = "Import", tint = MintGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Restore Backup",
                                color = onSurfaceText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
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
                                style = AppTypography.sectionOverline,
                                color = CyberBlue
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
                        subtitle = "View latest version changelog and release details",
                        onClick = {
                            if (latestReleaseInfo == null) updateViewModel.checkForUpdates(isAutoCheck = true)
                            showReleaseNotesDialog = true
                        }
                    )

                    if (privacyOptionsRequired) {
                        StitchSettingsListItem(
                            icon = Icons.Default.Tune,
                            title = "Ad privacy choices",
                            subtitle = "Review or update advertising consent",
                            onClick = { (context as? Activity)?.let(AdsManager::showPrivacyOptions) }
                        )
                    }

                    StitchSettingsListItem(
                        icon = Icons.Default.Security,
                        title = "Privacy Policy",
                        subtitle = "Local storage and ad data practices",
                        onClick = { showPrivacyDialog = true }
                    )

                    StitchSettingsListItem(
                        icon = Icons.Default.Share,
                        title = "Share Forgot App",
                        subtitle = "Share APK installer with another device",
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
            titleContentColor = onSurfaceText,
            textContentColor = mutedText,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Replace app data?", fontWeight = FontWeight.Black) },
            text = {
                Text("Importing this backup replaces the memories currently stored in Forgot. Export a backup of your current data first if you may need it later.")
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirmation = false }) {
                    Text("Cancel", color = mutedText)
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
                    Text("Continue", color = onPrimaryText, fontWeight = FontWeight.Black)
                }
            }
        )
    }

    // Privacy Policy Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = VaultSurface,
            titleContentColor = onSurfaceText,
            textContentColor = mutedText,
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
                    Text("I Understand", color = onPrimaryText, fontWeight = FontWeight.Black)
                }
            }
        )
    }

    // Release Notes Dialog
    if (showReleaseNotesDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseNotesDialog = false },
            containerColor = VaultSurface,
            titleContentColor = onSurfaceText,
            textContentColor = mutedText,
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
                        Text(text = buildFormattedReleaseNotes(release.body), color = onSurfaceText)
                    } else {
                        Text("Check for updates to inspect latest notes.", color = mutedText)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showReleaseNotesDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Close", color = onPrimaryText, fontWeight = FontWeight.Black)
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
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = AppTypography.badge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count,
                style = AppTypography.statNumber,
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
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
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
                        tint = MaterialTheme.colorScheme.primary,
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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Go",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
