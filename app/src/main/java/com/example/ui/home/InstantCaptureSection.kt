package com.example.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.model.MemoryWithDetails
import com.example.ui.theme.AppTypography
import com.example.ui.theme.LocalAppTheme
import com.example.ui.viewmodel.MemoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Capture First, Organize Later strip for HomeScreen.
 * Allows saving photos, voice notes, gallery images, and quick text directly into Inbox
 * with zero mandatory metadata fields.
 */
@Composable
fun InstantCaptureSection(
    viewModel: MemoryViewModel,
    inboxMemories: List<MemoryWithDetails>,
    onOpenMemory: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appTheme = LocalAppTheme.current

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var showQuickTextDialog by remember { mutableStateOf(false) }
    var quickTextInput by remember { mutableStateOf("") }

    var showVoiceDialog by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentVoiceFile by remember { mutableStateOf<File?>(null) }

    fun ensureAttachmentsDir(): File = File(context.filesDir, "attachments").apply { mkdirs() }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null && file.exists() && file.length() > 0L) {
            viewModel.saveInstantCapture(
                title = MemoryViewModel.defaultInstantTitle("Photo"),
                photoPath = file.absolutePath
            )
        } else {
            file?.delete()
        }
    }

    fun launchCamera() {
        runCatching {
            val file = File(ensureAttachmentsDir(), "photo_${UUID.randomUUID()}.jpg")
            pendingCameraFile = file
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            cameraLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, "Unable to open camera", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(context, "Camera permission is required to capture photos", Toast.LENGTH_SHORT).show()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val savedFile = runCatching {
                    val mime = context.contentResolver.getType(uri).orEmpty()
                    val ext = when {
                        mime.contains("png") -> "png"
                        mime.contains("webp") -> "webp"
                        mime.contains("pdf") -> "pdf"
                        else -> "jpg"
                    }
                    val dest = File(ensureAttachmentsDir(), "gallery_${UUID.randomUUID()}.$ext")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Cannot read selected file")
                    dest
                }.getOrNull()

                withContext(Dispatchers.Main) {
                    if (savedFile != null && savedFile.length() > 0L) {
                        viewModel.saveInstantCapture(
                            title = MemoryViewModel.defaultInstantTitle("Gallery"),
                            photoPath = savedFile.absolutePath
                        )
                    } else {
                        Toast.makeText(context, "Could not save selected media", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun stopAndSaveVoice(save: Boolean) {
        val activeRecorder = recorder
        recorder = null
        isRecording = false
        runCatching {
            activeRecorder?.stop()
        }
        runCatching {
            activeRecorder?.release()
        }
        val file = currentVoiceFile
        currentVoiceFile = null
        showVoiceDialog = false
        if (save && file != null && file.exists() && file.length() > 0L) {
            viewModel.saveInstantCapture(
                title = MemoryViewModel.defaultInstantTitle("Voice Note"),
                voicePath = file.absolutePath
            )
        } else {
            file?.delete()
        }
    }

    fun startVoiceRecording() {
        runCatching {
            val file = File(ensureAttachmentsDir(), "voice_${UUID.randomUUID()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            currentVoiceFile = file
            recorder = mediaRecorder
            recordingSeconds = 0
            isRecording = true
            showVoiceDialog = true
        }.onFailure {
            Toast.makeText(context, "Could not start recording", Toast.LENGTH_SHORT).show()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecording()
        else Toast.makeText(context, "Microphone permission is required for voice notes", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            recordingSeconds++
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Instant Capture",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (inboxMemories.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.clickable { onOpenMemory(inboxMemories.first().memory.id) }
                ) {
                    Text(
                        text = "${inboxMemories.size} in Inbox",
                        style = AppTypography.badge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InstantActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.CameraAlt,
                label = "Photo",
                accent = MaterialTheme.colorScheme.primary,
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    if (granted) launchCamera() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )
            InstantActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Mic,
                label = "Voice",
                accent = MaterialTheme.colorScheme.error,
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (granted) startVoiceRecording() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
            InstantActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.PhotoLibrary,
                label = "Gallery",
                accent = appTheme.success,
                onClick = {
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            InstantActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.EditNote,
                label = "Text",
                accent = appTheme.warning,
                onClick = {
                    quickTextInput = ""
                    showQuickTextDialog = true
                }
            )
        }
    }

    if (showQuickTextDialog) {
        AlertDialog(
            onDismissRequest = { showQuickTextDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Quick Text Capture", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = quickTextInput,
                    onValueChange = { quickTextInput = it },
                    placeholder = { Text("Type anything to save to Inbox...", style = MaterialTheme.typography.bodyMedium) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6
                )
            },
            dismissButton = {
                TextButton(onClick = { showQuickTextDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.saveQuickText(quickTextInput)) {
                            showQuickTextDialog = false
                        } else {
                            Toast.makeText(context, "Please enter some text first", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save")
                }
            }
        )
    }

    if (showVoiceDialog) {
        val mm = recordingSeconds / 60
        val ss = recordingSeconds % 60
        AlertDialog(
            onDismissRequest = { stopAndSaveVoice(save = false) },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Recording Voice Note", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Recording",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = String.format("%02d:%02d", mm, ss),
                        style = AppTypography.statNumber,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap Stop & Save to keep in Inbox",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { stopAndSaveVoice(save = false) }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = { stopAndSaveVoice(save = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Stop & Save", color = MaterialTheme.colorScheme.onError)
                }
            }
        )
    }
}

@Composable
private fun InstantActionTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
