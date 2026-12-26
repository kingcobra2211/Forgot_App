package com.example.ui.update

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UpdateState
import com.example.ui.utils.LocalResponsiveMetrics
import com.example.ui.utils.buildFormattedReleaseNotes
import com.example.ui.viewmodel.UpdateViewModel
import java.util.*

private val VaultDarkBg = Color(0xFF111317)
private val VaultSurface = Color(0xFF1E2024)
private val VaultSurfaceHigh = Color(0xFF282A2E)
private val VaultBorder = Color(0xFF3B494B)
private val CyberBlue = Color(0xFF00F0FF)
private val MintGreen = Color(0xFF36FFC4)
private val AmberGold = Color(0xFFFFD600)
private val CoralRed = Color(0xFFFF5353)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppVersionScreen(
    viewModel: UpdateViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val updateState by viewModel.updateState.collectAsState()
    val metrics = LocalResponsiveMetrics.current
    val currentVersion = viewModel.currentVersion

    Scaffold(
        containerColor = VaultDarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "System Update",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VaultDarkBg
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header & Subtitle
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "System Integrity & Updates",
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = "Verify cryptographic builds and download verified releases directly from the GitHub repository.",
                    fontSize = 13.sp,
                    color = Color(0xFF8E918F),
                    lineHeight = 18.sp
                )
            }

            // Current Version Monospace Hardware Pill
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = CyberBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "INSTALLED BUILD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF8E918F),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "v$currentVersion",
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MintGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MintGreen.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MintGreen)
                            )
                            Text(
                                text = "ACTIVE",
                                color = MintGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Main State-Driven Update Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = VaultSurface),
                border = BorderStroke(1.dp, VaultBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    when (val state = updateState) {
                        is UpdateState.Checking -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.padding(vertical = 24.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CyberBlue,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(44.dp)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Connecting to GitHub...",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Checking cryptographic release tags",
                                        color = Color(0xFF8E918F),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        is UpdateState.UpToDate -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(vertical = 14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MintGreen.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Up To Date",
                                        tint = MintGreen,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Text(
                                    text = "Vault Core Up to Date",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )

                                Text(
                                    text = "Your memory storage engines and database layers are running the latest verified release.",
                                    color = Color(0xFF8E918F),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                OutlinedButton(
                                    onClick = { viewModel.checkForUpdates(isAutoCheck = false) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VaultBorder)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Check for Updates Again", color = CyberBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        is UpdateState.UpdateAvailable -> {
                            val release = state.release
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "UPDATE AVAILABLE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AmberGold,
                                            letterSpacing = 0.8.sp
                                        )
                                        Text(
                                            text = release.tagName,
                                            fontSize = 20.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }

                                    Surface(
                                        color = CyberBlue.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, CyberBlue.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = "RECOMMENDED",
                                            color = CyberBlue,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = VaultBorder)

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "RELEASE NOTES",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF8E918F),
                                        letterSpacing = 0.8.sp
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 90.dp, max = 160.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(VaultSurfaceHigh)
                                            .border(BorderStroke(1.dp, VaultBorder), RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        val notesScroll = rememberScrollState()
                                        Text(
                                            text = buildFormattedReleaseNotes(release.body),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFC4C7C5),
                                            lineHeight = 18.sp,
                                            modifier = Modifier.verticalScroll(notesScroll)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { viewModel.startDownload(release) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF002022))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Download Update Now",
                                        color = Color(0xFF002022),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }

                        is UpdateState.Downloading -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "DOWNLOADING SYSTEM PACKAGE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberBlue,
                                            letterSpacing = 0.8.sp
                                        )
                                        Text(
                                            text = "${state.progress}%",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberBlue
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = VaultSurfaceHigh,
                                        border = BorderStroke(1.dp, VaultBorder)
                                    ) {
                                        Text(
                                            text = formatSpeedString(state.speedKb),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { state.progress / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = CyberBlue,
                                    trackColor = VaultSurfaceHigh
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Size transferred",
                                        fontSize = 12.sp,
                                        color = Color(0xFF8E918F)
                                    )
                                    Text(
                                        text = "${formatMbString(state.downloadedBytes)} / ${formatMbString(state.totalBytes)}",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.cancelDownload() },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.5f))
                                    ) {
                                        Text("Cancel", color = CoralRed, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { viewModel.pauseDownload() },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                                        border = BorderStroke(1.dp, VaultBorder)
                                    ) {
                                        Text("Pause", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        is UpdateState.DownloadCompleted -> {
                            val release = state.release
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MintGreen.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Package",
                                        tint = MintGreen,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Package Verified & Ready",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Text(
                                        text = release.tagName,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = MintGreen,
                                        fontSize = 14.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 70.dp, max = 130.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(VaultSurfaceHigh)
                                        .border(BorderStroke(1.dp, VaultBorder), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    val notesScroll = rememberScrollState()
                                    Text(
                                        text = buildFormattedReleaseNotes(release.body),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFC4C7C5),
                                        lineHeight = 18.sp,
                                        modifier = Modifier.verticalScroll(notesScroll)
                                    )
                                }

                                Button(
                                    onClick = { viewModel.installApk(state.file) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                                ) {
                                    Icon(Icons.Default.PlayForWork, contentDescription = null, tint = Color(0xFF002022))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Install Update Now",
                                        color = Color(0xFF002022),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }

                        is UpdateState.Error -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(CoralRed.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Error",
                                        tint = CoralRed,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text(
                                    text = "Update Verification Failed",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = state.message,
                                    color = CoralRed,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { viewModel.checkForUpdates(isAutoCheck = false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VaultSurfaceHigh),
                                    border = BorderStroke(1.dp, VaultBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Retry Connection", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        else -> {
                            LaunchedEffect(Unit) {
                                viewModel.checkForUpdates(isAutoCheck = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMbString(bytes: Long): String {
    return String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
}

private fun formatSpeedString(speedKb: Double): String {
    return if (speedKb > 1024.0) {
        String.format(Locale.getDefault(), "%.2f MB/s", speedKb / 1024.0)
    } else {
        String.format(Locale.getDefault(), "%.1f kB/s", speedKb)
    }
}
