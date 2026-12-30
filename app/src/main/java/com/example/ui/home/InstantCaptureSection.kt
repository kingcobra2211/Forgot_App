package com.example.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.model.MemoryWithDetails
import com.example.ui.theme.AppTypography
import com.example.ui.viewmodel.MemoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

private enum class VoiceCaptureState { IDLE, RECORDING, PAUSED, STOPPED }

private data class PendingMediaPreview(
    val file: File,
    val titlePrefix: String,
    val isFromGallery: Boolean
)

/**
 * Add-only Instant Capture section placed between Quick Capture and Upcoming Reminders.
 * Matches the reference cyan-bordered container with four equal-width action cards:
 * Photo, Voice, Gallery, and Quick Text.
 */
@Composable
fun InstantCaptureSection(
    viewModel: MemoryViewModel,
    inboxMemories: List<MemoryWithDetails>,
    onOpenMemory: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var mediaPreview by remember { mutableStateOf<PendingMediaPreview?>(null) }
    var mediaCustomTitle by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    var showQuickTextDialog by remember { mutableStateOf(false) }
    var quickTextTitle by remember { mutableStateOf("") }
    var quickTextInput by remember { mutableStateOf("") }
    var quickTextError by remember { mutableStateOf<String?>(null) }

    var showVoiceDialog by remember { mutableStateOf(false) }
    var voiceCustomTitle by remember { mutableStateOf("") }
    var voiceState by remember { mutableStateOf(VoiceCaptureState.IDLE) }
    var recordingSeconds by remember { mutableStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlayingPreview by remember { mutableStateOf(false) }
    var currentVoiceFile by remember { mutableStateOf<File?>(null) }

    var permissionRationale by remember { mutableStateOf<String?>(null) }
    var permissionToRetry by remember { mutableStateOf<String?>(null) }

    fun ensureAttachmentsDir(): File = File(context.filesDir, "attachments").apply { mkdirs() }

    fun releaseRecorder() {
        val r = recorder
        recorder = null
        runCatching { r?.stop() }
        runCatching { r?.release() }
    }

    fun releasePlayer() {
        val p = previewPlayer
        previewPlayer = null
        isPlayingPreview = false
        runCatching { p?.stop() }
        runCatching { p?.release() }
    }

    DisposableEffect(Unit) {
        onDispose {
            releaseRecorder()
            releasePlayer()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null && file.exists() && file.length() > 0L) {
            mediaCustomTitle = ""
            mediaPreview = PendingMediaPreview(
                file = file,
                titlePrefix = "Photo Capture",
                isFromGallery = false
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
            pendingCameraFile?.delete()
            pendingCameraFile = null
            Toast.makeText(context, "Camera is unavailable on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            permissionRationale = "Camera permission is required to capture instant photos. You can allow it to take photos directly from Home."
            permissionToRetry = Manifest.permission.CAMERA
        }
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
                        else -> "jpg"
                    }
                    val dest = File(ensureAttachmentsDir(), "gallery_${UUID.randomUUID()}.$ext")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Cannot read selected image")
                    dest
                }.getOrNull()

                withContext(Dispatchers.Main) {
                    if (savedFile != null && savedFile.length() > 0L) {
                        mediaCustomTitle = ""
                        mediaPreview = PendingMediaPreview(
                            file = savedFile,
                            titlePrefix = "Gallery Image",
                            isFromGallery = true
                        )
                    } else {
                        savedFile?.delete()
                        Toast.makeText(context, "Could not load selected image.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun startRecording() {
        releasePlayer()
        releaseRecorder()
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
            voiceState = VoiceCaptureState.RECORDING
        }.onFailure {
            currentVoiceFile?.delete()
            currentVoiceFile = null
            voiceState = VoiceCaptureState.IDLE
            Toast.makeText(context, "Could not start voice recording.", Toast.LENGTH_SHORT).show()
        }
    }

    fun pauseRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && voiceState == VoiceCaptureState.RECORDING) {
            runCatching {
                recorder?.pause()
                voiceState = VoiceCaptureState.PAUSED
            }.onFailure {
                Toast.makeText(context, "Pause is not supported on this device.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun resumeRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && voiceState == VoiceCaptureState.PAUSED) {
            runCatching {
                recorder?.resume()
                voiceState = VoiceCaptureState.RECORDING
            }.onFailure {
                Toast.makeText(context, "Could not resume recording.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun stopRecording() {
        releaseRecorder()
        val file = currentVoiceFile
        voiceState = if (file != null && file.exists() && file.length() > 0L) {
            VoiceCaptureState.STOPPED
        } else {
            file?.delete()
            currentVoiceFile = null
            VoiceCaptureState.IDLE
        }
    }

    fun closeVoiceDialog(save: Boolean) {
        if (save && isSaving) return
        releasePlayer()
        if (voiceState == VoiceCaptureState.RECORDING || voiceState == VoiceCaptureState.PAUSED) {
            releaseRecorder()
        }
        val file = currentVoiceFile
        if (save && file != null && file.exists() && file.length() > 0L) {
            isSaving = true
            val sizeKb = maxOf(1L, file.length() / 1024L)
            val mm = recordingSeconds / 60
            val ss = recordingSeconds % 60
            val meta = String.format(Locale.getDefault(), "Duration: %02d:%02d • %d KB", mm, ss, sizeKb)
            val resolvedTitle = MemoryViewModel.resolveInstantTitle(voiceCustomTitle, "Voice Note")
            currentVoiceFile = null
            voiceCustomTitle = ""
            voiceState = VoiceCaptureState.IDLE
            showVoiceDialog = false
            viewModel.saveInstantCapture(
                title = resolvedTitle,
                description = meta,
                voicePath = file.absolutePath,
                onSaved = { isSaving = false }
            )
        } else {
            file?.delete()
            currentVoiceFile = null
            voiceCustomTitle = ""
            voiceState = VoiceCaptureState.IDLE
            recordingSeconds = 0
            showVoiceDialog = false
        }
    }

    fun toggleVoicePreview() {
        val file = currentVoiceFile ?: return
        if (!file.exists()) return
        if (isPlayingPreview) {
            releasePlayer()
        } else {
            runCatching {
                val player = MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    setOnCompletionListener { releasePlayer() }
                    prepare()
                    start()
                }
                previewPlayer = player
                isPlayingPreview = true
            }.onFailure {
                releasePlayer()
                Toast.makeText(context, "Unable to play recording.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceCustomTitle = ""
            voiceState = VoiceCaptureState.IDLE
            recordingSeconds = 0
            showVoiceDialog = true
        } else {
            permissionRationale = "Microphone permission is required to record voice notes. You can allow it to save voice memories quickly."
            permissionToRetry = Manifest.permission.RECORD_AUDIO
        }
    }

    LaunchedEffect(voiceState) {
        while (voiceState == VoiceCaptureState.RECORDING) {
            delay(1000)
            recordingSeconds++
        }
    }

    // Outer cyan-bordered container matching the supplied reference image
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("instant_capture_section"),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Instant Capture",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                if (inboxMemories.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.clickable { onOpenMemory(inboxMemories.first().memory.id) }
                    ) {
                        Text(
                            text = "${inboxMemories.size} in Inbox",
                            style = AppTypography.badge,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InstantActionCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("instant_capture_photo"),
                    icon = Icons.Default.PhotoCamera,
                    label = "Photo",
                    accent = accent,
                    enabled = !isSaving,
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (granted) launchCamera() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                )
                InstantActionCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("instant_capture_voice"),
                    icon = Icons.Default.Mic,
                    label = "Voice",
                    accent = accent,
                    enabled = !isSaving,
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            voiceCustomTitle = ""
                            voiceState = VoiceCaptureState.IDLE
                            recordingSeconds = 0
                            showVoiceDialog = true
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )
                InstantActionCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("instant_capture_gallery"),
                    icon = Icons.Default.Image,
                    label = "Gallery",
                    accent = accent,
                    enabled = !isSaving,
                    onClick = {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                InstantActionCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("instant_capture_text"),
                    icon = Icons.Default.EditNote,
                    label = "Quick Text",
                    accent = accent,
                    enabled = !isSaving,
                    onClick = {
                        quickTextTitle = ""
                        quickTextInput = ""
                        quickTextError = null
                        showQuickTextDialog = true
                    }
                )
            }
        }
    }

    // Photo / Gallery Preview Dialog with Retake / Change & Save
    mediaPreview?.let { preview ->
        val bitmap by produceState<Bitmap?>(initialValue = null, preview.file.absolutePath) {
            value = withContext(Dispatchers.IO) {
                decodeSampledBitmap(preview.file, maxSize = 1080)
            }
        }
        val sizeKb = maxOf(1L, preview.file.length() / 1024L)
        AlertDialog(
            onDismissRequest = {
                if (!isSaving) {
                    preview.file.delete()
                    mediaPreview = null
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = if (preview.isFromGallery) "Save Gallery Image" else "Save Photo Capture",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = bitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Captured preview image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), color = accent)
                        }
                    }
                    OutlinedTextField(
                        value = mediaCustomTitle,
                        onValueChange = { mediaCustomTitle = it },
                        label = { Text("Title (optional)", style = MaterialTheme.typography.labelMedium) },
                        placeholder = {
                            Text(
                                text = if (preview.isFromGallery) "e.g. Receipt screenshot" else "e.g. My Bike RC",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (mediaCustomTitle.isBlank()) {
                            "Auto title: ${MemoryViewModel.defaultInstantTitle(preview.titlePrefix)} • ${sizeKb} KB"
                        } else {
                            "Size: ${sizeKb} KB"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        preview.file.delete()
                        mediaCustomTitle = ""
                        mediaPreview = null
                        if (preview.isFromGallery) {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } else {
                            launchCamera()
                        }
                    }
                ) {
                    Text(if (preview.isFromGallery) "Change" else "Retake")
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSaving,
                    onClick = {
                        isSaving = true
                        val file = preview.file
                        val resolvedTitle = MemoryViewModel.resolveInstantTitle(mediaCustomTitle, preview.titlePrefix)
                        mediaCustomTitle = ""
                        mediaPreview = null
                        viewModel.saveInstantCapture(
                            title = resolvedTitle,
                            description = "Saved via Instant Capture • ${sizeKb} KB",
                            photoPath = file.absolutePath,
                            onSaved = { isSaving = false }
                        )
                    }
                ) {
                    Text(if (isSaving) "Saving..." else "Save")
                }
            }
        )
    }

    // Quick Text Dialog with empty-input validation
    if (showQuickTextDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) showQuickTextDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Quick Text",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quickTextTitle,
                        onValueChange = { quickTextTitle = it },
                        label = { Text("Title (optional)", style = MaterialTheme.typography.labelMedium) },
                        placeholder = { Text("e.g. WiFi Password", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = quickTextInput,
                        onValueChange = {
                            quickTextInput = it
                            if (quickTextError != null && it.isNotBlank()) quickTextError = null
                        },
                        label = { Text("Message *", style = MaterialTheme.typography.labelMedium) },
                        placeholder = { Text("Type something to save quickly...", style = MaterialTheme.typography.bodyMedium) },
                        isError = quickTextError != null,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6
                    )
                    if (quickTextError != null) {
                        Text(
                            text = quickTextError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(enabled = !isSaving, onClick = { showQuickTextDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    enabled = !isSaving,
                    onClick = {
                        if (quickTextInput.isBlank()) {
                            quickTextError = "Please enter some text before saving."
                        } else {
                            isSaving = true
                            val saved = viewModel.saveQuickText(
                                rawText = quickTextInput,
                                customTitle = quickTextTitle
                            ) {
                                isSaving = false
                            }
                            if (saved) {
                                quickTextTitle = ""
                                quickTextInput = ""
                                showQuickTextDialog = false
                            } else {
                                isSaving = false
                                quickTextError = "Please enter some text before saving."
                            }
                        }
                    }
                ) {
                    Text(if (isSaving) "Saving..." else "Save")
                }
            }
        )
    }

    // Voice Recording Dialog with Record / Pause / Resume / Stop / Preview / Save
    if (showVoiceDialog) {
        val mm = recordingSeconds / 60
        val ss = recordingSeconds % 60
        val statusText = when (voiceState) {
            VoiceCaptureState.IDLE -> "Tap Record to start capturing"
            VoiceCaptureState.RECORDING -> "Recording..."
            VoiceCaptureState.PAUSED -> "Paused"
            VoiceCaptureState.STOPPED -> "Ready to save"
        }
        val canPause = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N

        AlertDialog(
            onDismissRequest = { closeVoiceDialog(save = false) },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Voice Capture",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(
                                if (voiceState == VoiceCaptureState.RECORDING) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                                } else {
                                    accent.copy(alpha = 0.16f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (voiceState == VoiceCaptureState.RECORDING) Icons.Default.GraphicEq else Icons.Default.Mic,
                            contentDescription = statusText,
                            tint = if (voiceState == VoiceCaptureState.RECORDING) MaterialTheme.colorScheme.error else accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = String.format(Locale.getDefault(), "%02d:%02d", mm, ss),
                        style = AppTypography.statNumber,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (voiceState != VoiceCaptureState.IDLE) {
                        OutlinedTextField(
                            value = voiceCustomTitle,
                            onValueChange = { voiceCustomTitle = it },
                            label = { Text("Title (optional)", style = MaterialTheme.typography.labelMedium) },
                            placeholder = { Text("e.g. Doctor instruction", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Controls row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (voiceState) {
                            VoiceCaptureState.IDLE -> {
                                Button(
                                    onClick = { startRecording() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.FiberManualRecord, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Record")
                                }
                            }
                            VoiceCaptureState.RECORDING -> {
                                if (canPause) {
                                    OutlinedButton(onClick = { pauseRecording() }) {
                                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pause")
                                    }
                                }
                                Button(
                                    onClick = { stopRecording() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stop")
                                }
                            }
                            VoiceCaptureState.PAUSED -> {
                                if (canPause) {
                                    OutlinedButton(onClick = { resumeRecording() }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Resume")
                                    }
                                }
                                Button(
                                    onClick = { stopRecording() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stop")
                                }
                            }
                            VoiceCaptureState.STOPPED -> {
                                OutlinedButton(onClick = { toggleVoicePreview() }) {
                                    Icon(
                                        imageVector = if (isPlayingPreview) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isPlayingPreview) "Stop" else "Play")
                                }
                                OutlinedButton(onClick = { startRecording() }) {
                                    Text("Re-record")
                                }
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(enabled = !isSaving, onClick = { closeVoiceDialog(save = false) }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                if (voiceState != VoiceCaptureState.IDLE) {
                    Button(
                        enabled = !isSaving,
                        onClick = { closeVoiceDialog(save = true) }
                    ) {
                        Text(if (isSaving) "Saving..." else "Save")
                    }
                }
            }
        )
    }

    // Permission rationale dialog
    permissionRationale?.let { message ->
        AlertDialog(
            onDismissRequest = {
                permissionRationale = null
                permissionToRetry = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Permission Needed", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) },
            text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
            dismissButton = {
                TextButton(
                    onClick = {
                        permissionRationale = null
                        permissionToRetry = null
                    }
                ) { Text("Not now") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val perm = permissionToRetry
                        permissionRationale = null
                        permissionToRetry = null
                        when (perm) {
                            Manifest.permission.CAMERA -> cameraPermissionLauncher.launch(perm)
                            Manifest.permission.RECORD_AUDIO -> micPermissionLauncher.launch(perm)
                        }
                    }
                ) { Text("Grant") }
            }
        )
    }
}

@Composable
private fun InstantActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(72.dp)
            .semantics { contentDescription = "Instant Capture $label" }
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun decodeSampledBitmap(file: File, maxSize: Int): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxSize || bounds.outHeight / sampleSize > maxSize) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(file.absolutePath, opts)
    }.getOrNull()
}
