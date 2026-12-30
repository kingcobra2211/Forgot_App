package com.example.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.MemoryCard
import com.example.ui.theme.AppTypography
import com.example.ui.utils.CategoryRegistry
import com.example.ui.utils.LanguageUtils
import com.example.ui.utils.LocalResponsiveMetrics
import com.example.ui.viewmodel.MemoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassificationMemoriesScreen(
    classification: String,
    viewModel: MemoryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val activeMemories by viewModel.activeMemories.collectAsState()
    val archivedMemories by viewModel.archivedMemories.collectAsState()
    val language by viewModel.language.collectAsState()
    val metrics = LocalResponsiveMetrics.current

    val isInstantCaptureView = classification.equals(MemoryViewModel.INSTANT_CAPTURE_CLASSIFICATION, ignoreCase = true)
    val categoryItem = remember(classification, isInstantCaptureView) {
        if (isInstantCaptureView) {
            CategoryRegistry.getCategoryItem("Inbox")
        } else {
            CategoryRegistry.getCategoryItem(classification)
        }
    }

    val accent = if (isInstantCaptureView) MaterialTheme.colorScheme.primary else categoryItem.color
    val displayTitle = if (isInstantCaptureView) {
        MemoryViewModel.INSTANT_CAPTURE_CLASSIFICATION
    } else {
        LanguageUtils.getString(categoryItem.name, language)
    }

    val filteredMemories = remember(activeMemories, archivedMemories, classification, isInstantCaptureView) {
        (activeMemories + archivedMemories)
            .filter { item ->
                if (isInstantCaptureView) {
                    MemoryViewModel.isInstantCapture(item.memory)
                } else {
                    !MemoryViewModel.isInstantCapture(item.memory) &&
                        CategoryRegistry.getCategoryItem(item.memory.category).name.equals(classification, ignoreCase = true)
                }
            }
            .sortedByDescending { it.memory.createdDate }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = metrics.horizontalPadding, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isInstantCaptureView) Icons.Default.Bolt else categoryItem.icon,
                        contentDescription = displayTitle,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${filteredMemories.size} ${if (filteredMemories.size == 1) "memory" else "memories"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) { paddingValues ->
        if (filteredMemories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isInstantCaptureView) Icons.Default.Inbox else categoryItem.icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "No $displayTitle memories saved yet.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isInstantCaptureView) {
                                "Use Photo, Voice, Gallery, or Quick Text on Home to save here instantly."
                            } else {
                                "Saved $displayTitle memories will appear here automatically."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(
                    horizontal = metrics.horizontalPadding,
                    vertical = 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredMemories, key = { it.memory.id }) { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isInstantCaptureView) {
                            val captureType = MemoryViewModel.detectInstantCaptureType(item.memory)
                            Row(
                                modifier = Modifier.padding(start = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = captureType.uppercase(),
                                        style = AppTypography.badge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (item.memory.status.equals("Archived", ignoreCase = true)) {
                                    Text(
                                        text = "Archived",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        MemoryCard(
                            memoryWithDetails = item,
                            language = language,
                            onEdit = { onNavigateToDetail(item.memory.id) },
                            onPinToggle = { viewModel.pinMemory(item.memory, !item.memory.isPinned) },
                            onFavoriteToggle = { viewModel.favoriteMemory(item.memory, !item.memory.isFavorite) },
                            onArchiveToggle = {
                                if (item.memory.status.equals("Archived", ignoreCase = true)) {
                                    viewModel.unarchiveMemory(item.memory)
                                } else {
                                    viewModel.archiveMemory(item.memory)
                                }
                            },
                            onDelete = { viewModel.moveMemoryToTrash(item.memory) }
                        )
                    }
                }
            }
        }
    }
}
