package com.example.ui.remember

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.core.content.FileProvider
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.utils.CategoryRegistry
import com.example.ui.utils.CategoryItem
import com.example.ui.utils.LanguageUtils
import com.example.ui.utils.LocalResponsiveMetrics
import com.example.ui.viewmodel.MemoryViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RememberScreen(
    viewModel: MemoryViewModel,
    memoryId: Int?,
    initialCategory: String?,
    onSaveComplete: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val language by viewModel.language.collectAsState()
    val metrics = LocalResponsiveMetrics.current
    
    // Determine if we are editing or adding
    val isEditing = memoryId != null && memoryId != 0
    val existingMemoryWithDetails = remember(memoryId) {
        if (isEditing) {
            viewModel.activeMemories.value.firstOrNull { it.memory.id == memoryId }
                ?: viewModel.archivedMemories.value.firstOrNull { it.memory.id == memoryId }
        } else null
    }
    val existingMemory = existingMemoryWithDetails?.memory

    // Base form states
    var category by remember { mutableStateOf(CategoryRegistry.getCategoryItem(existingMemory?.category ?: initialCategory ?: "Notes").name) }
    var title by remember { mutableStateOf(existingMemory?.title ?: "") }
    var description by remember { mutableStateOf(existingMemory?.description ?: "") }
    var priority by remember { mutableStateOf(existingMemory?.priority ?: "Medium") }
    var reminderTimestamp by remember { mutableStateOf(existingMemory?.reminderDate) }
    var isPinned by remember { mutableStateOf(existingMemory?.isPinned ?: false) }
    var isFavorite by remember { mutableStateOf(existingMemory?.isFavorite ?: false) }
    
    // Credentials states
    var credentialAccount by remember { mutableStateOf(existingMemory?.title ?: "") }
    var credentialUsername by remember { mutableStateOf(existingMemoryWithDetails?.username ?: "") }
    var credentialPassword by remember { mutableStateOf(existingMemoryWithDetails?.password ?: "") }
    var credentialPasswordVisible by remember { mutableStateOf(false) }

    // People states
    var personPhone by remember { mutableStateOf(existingMemoryWithDetails?.phone ?: "") }
    var personAddress by remember { mutableStateOf(existingMemoryWithDetails?.address ?: "") }

    // Vehicle states
    var vehicleRegistration by remember { mutableStateOf(existingMemoryWithDetails?.parkingDetail?.parkingName ?: "") }

    // Money states
    var currency by remember { mutableStateOf(existingMemoryWithDetails?.moneyDetail?.currency ?: "INR") }
    var moneyType by remember { mutableStateOf(existingMemoryWithDetails?.moneyDetail?.type ?: "Lent") }
    
    // Category specific detail states (loaded from relational delegates)
    var amount by remember { mutableStateOf(existingMemoryWithDetails?.amount?.toString() ?: "") }
    var person by remember { mutableStateOf(existingMemoryWithDetails?.person ?: "") }
    var isPaid by remember { mutableStateOf(existingMemoryWithDetails?.isPaid ?: false) }
    
    // Parking states
    var parkingFloor by remember { mutableStateOf(existingMemoryWithDetails?.parkingFloor ?: "") }
    var parkingSlot by remember { mutableStateOf(existingMemoryWithDetails?.parkingSlot ?: "") }
    var locationText by remember { mutableStateOf(existingMemoryWithDetails?.location ?: "") }
    var vehicleName by remember { mutableStateOf(existingMemoryWithDetails?.parkingDetail?.vehicleName ?: "") }

    // Document states
    var docType by remember { mutableStateOf(existingMemoryWithDetails?.documentDetail?.documentType ?: "Passport") }
    var docNumber by remember { mutableStateOf(existingMemoryWithDetails?.documentDetail?.documentNumber ?: "") }
    var docIssuedBy by remember { mutableStateOf(existingMemoryWithDetails?.documentDetail?.issuedBy ?: "") }
    var docExpiryTimestamp by remember { mutableStateOf(existingMemoryWithDetails?.documentExpiry) }

    // Shopping states
    var shoppingStore by remember { mutableStateOf(existingMemoryWithDetails?.shoppingDetail?.store ?: "") }
    var shoppingBudget by remember { mutableStateOf(existingMemoryWithDetails?.shoppingDetail?.budget?.toString() ?: "") }
    val checklistItems = remember { mutableStateListOf<Pair<String, Boolean>>() }

    // Medicine states
    var medicineDoseMorning by remember { mutableStateOf(existingMemoryWithDetails?.medicineDoseMorning ?: false) }
    var medicineDoseAfternoon by remember { mutableStateOf(existingMemoryWithDetails?.medicineDoseAfternoon ?: false) }
    var medicineDoseNight by remember { mutableStateOf(existingMemoryWithDetails?.medicineDoseNight ?: false) }
    var morningTime by remember { mutableStateOf(existingMemoryWithDetails?.medicineDetail?.morningTime ?: "08:00 AM") }
    var afternoonTime by remember { mutableStateOf(existingMemoryWithDetails?.medicineDetail?.afternoonTime ?: "01:00 PM") }
    var nightTime by remember { mutableStateOf(existingMemoryWithDetails?.medicineDetail?.nightTime ?: "09:00 PM") }
    var doctorName by remember { mutableStateOf(existingMemoryWithDetails?.medicineDetail?.doctorName ?: "") }
    var dosage by remember { mutableStateOf(existingMemoryWithDetails?.medicineDetail?.dosage ?: "") }

    // Reminder Frequency state (Once vs Daily)
    var isDailyReminder by remember {
        mutableStateOf(existingMemory?.isDailyReminder ?: (existingMemory?.category?.equals("Medicine", ignoreCase = true) == true))
    }

    // Place states
    var contactPerson by remember { mutableStateOf(existingMemoryWithDetails?.placeDetail?.contactPerson ?: "") }
    var urlLinkText by remember { mutableStateOf(existingMemoryWithDetails?.urlLink ?: "") }

    // Gift states
    var giftOccasion by remember { mutableStateOf(existingMemoryWithDetails?.giftDetail?.occasion ?: "") }

    // Wishlist states
    var wishProduct by remember { mutableStateOf(existingMemoryWithDetails?.wishlistDetail?.productName ?: "") }
    var priceText by remember { mutableStateOf(existingMemoryWithDetails?.price?.toString() ?: "") }

    // Attachments states (Camera, Gallery, Audio, File Paths)
    var photoPathState by remember {
        mutableStateOf<String?>(
            existingMemoryWithDetails?.parkingDetail?.photoPath
                ?: existingMemoryWithDetails?.moneyDetail?.receiptPhotoPath
                ?: existingMemoryWithDetails?.documentDetail?.photoPath
                ?: existingMemoryWithDetails?.medicineDetail?.prescriptionPhotoPath
                ?: existingMemoryWithDetails?.placeDetail?.photoPath
                ?: existingMemoryWithDetails?.wishlistDetail?.photoPath
                ?: existingMemory?.photoPath
        )
    }
    val attachmentPaths = remember {
        mutableStateListOf<String>().apply {
            existingMemory?.attachmentPaths
                ?.split("\n")
                ?.filter { it.isNotBlank() }
                ?.forEach(::add)
            if (isEmpty() && photoPathState != null) add(photoPathState!!)
        }
    }
    
    var voiceFilePath by remember { mutableStateOf<String?>(existingMemory?.voicePath) }
    
    // Expandable Additional Details
    var showAdditionalDetails by remember { mutableStateOf(false) }

    // Load Shopping checklist if editing
    LaunchedEffect(existingMemoryWithDetails) {
        if (existingMemoryWithDetails != null) {
            checklistItems.clear()
            val shoppingDetail = existingMemoryWithDetails.shoppingDetail
            if (shoppingDetail != null && !shoppingDetail.shoppingItems.isNullOrEmpty()) {
                shoppingDetail.shoppingItems.split("\n").forEach { line ->
                    val parts = line.split("|")
                    if (parts.isNotEmpty()) {
                        val text = parts[0]
                        val checked = parts.getOrNull(1)?.toBoolean() ?: false
                        if (text.isNotEmpty()) {
                            checklistItems.add(Pair(text, checked))
                        }
                    }
                }
            }
        } else {
            if (title.isBlank() || isDefaultTitle(title)) {
                updateDefaultTitle(category) { title = it }
            }
        }
    }

    LaunchedEffect(category) {
        if (!isEditing && (title.isBlank() || isDefaultTitle(title))) {
            updateDefaultTitle(category) { title = it }
        }
    }

    var newChecklistItemText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val activeCategoryColor = CategoryRegistry.getCategoryItem(category).color

    // Recording and Media Player State
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var pendingRecordingPath by remember { mutableStateOf<String?>(null) }

    // Auto cleanup media resources on dispose
    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaRecorder?.release()
                mediaPlayer?.release()
                pendingRecordingPath?.let { File(it).delete() }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Media Recorders Helpers
    val startRecording = {
        try {
            val storageDir = File(context.filesDir, "attachments")
            if (!storageDir.exists()) storageDir.mkdirs()
            val voiceFile = File(storageDir, "audio_${System.currentTimeMillis()}.m4a")
            
            @Suppress("DEPRECATION")
            val recorder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(voiceFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            pendingRecordingPath = voiceFile.absolutePath
            isRecording = true
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to start recording: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    val stopRecording = {
        val recordingPath = pendingRecordingPath
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            mediaRecorder = null
            voiceFilePath = recordingPath
            Toast.makeText(context, "Voice note saved", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            recordingPath?.let { File(it).delete() }
            Toast.makeText(context, "Recording was not saved", Toast.LENGTH_SHORT).show()
        } finally {
            mediaRecorder = null
            pendingRecordingPath = null
            isRecording = false
        }
    }

    val startPlayback = {
        voiceFilePath?.let { path ->
            try {
                mediaPlayer?.runCatching { release() }
                mediaPlayer = null
                isPlaying = false
                val player = MediaPlayer().apply {
                    setDataSource(path)
                    prepare()
                    start()
                    setOnCompletionListener {
                        isPlaying = false
                        release()
                        mediaPlayer = null
                    }
                }
                mediaPlayer = player
                isPlaying = true
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Playback failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val stopPlayback = {
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
        isPlaying = false
    }

    val deleteRecording = {
        try {
            stopPlayback()
            voiceFilePath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    file.delete()
                }
            }
            voiceFilePath = null
            Toast.makeText(context, "Voice recording deleted", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val addAttachment = { path: String ->
        if (path !in attachmentPaths) attachmentPaths.add(path)
        if (photoPathState == null) photoPathState = path
    }
    val removeAttachment = { path: String ->
        attachmentPaths.remove(path)
        if (photoPathState == path) photoPathState = attachmentPaths.firstOrNull()
        File(path).takeIf { it.exists() }?.delete()
    }

    // Launchers
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startRecording()
        } else {
            Toast.makeText(context, "Microphone permission required for recordings", Toast.LENGTH_SHORT).show()
        }
    }

    var tempCameraPath by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraPath != null) {
            addAttachment(tempCameraPath!!)
        }
    }

    val launchFullCamera = {
        try {
            val storageDir = File(context.filesDir, "attachments").apply { if (!exists()) mkdirs() }
            val photoFile = File(storageDir, "img_${System.currentTimeMillis()}.jpg")
            val photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            tempCameraPath = photoFile.absolutePath
            takePictureLauncher.launch(photoUri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to launch camera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchFullCamera()
        } else {
            Toast.makeText(context, "Camera permission is required to capture photos", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { uri ->
            val fileName = "img_${System.currentTimeMillis()}_${getFileName(context, uri) ?: "photo.jpg"}"
            val path = copyUriToInternalStorage(context, uri, fileName)
            if (path != null) {
                addAttachment(path)
            }
        }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { uri ->
            val originalName = getFileName(context, uri) ?: "file"
            val fileName = "doc_${System.currentTimeMillis()}_$originalName"
            val path = copyUriToInternalStorage(context, uri, fileName)
            if (path != null) {
                addAttachment(path)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Memory" else LanguageUtils.getString("add_memory_title", language),
                        fontWeight = FontWeight.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconToggleButton(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it }
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin memory",
                            tint = if (isPinned) activeCategoryColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconToggleButton(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite memory",
                            tint = if (isFavorite) Color(0xFFE91E63) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(
                    start = metrics.horizontalPadding,
                    end = metrics.horizontalPadding,
                    top = metrics.verticalPadding,
                    bottom = metrics.verticalPadding * 2
                ),
            verticalArrangement = Arrangement.spacedBy(metrics.gridSpacing)
        ) {
            // ==========================================
            // FLOW SECTION 1: CATEGORY SELECTOR
            // ==========================================
            Text(
                text = "CLASSIFICATION",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.8.sp
            )
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryRegistry.categories.chunked(3).forEach { rowList ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowList.forEach { catItem ->
                            val selected = category.lowercase() == catItem.name.lowercase()
                            Surface(
                                onClick = { category = catItem.name },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(76.dp)
                                    .testTag("category_card_${catItem.name.lowercase()}"),
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) catItem.color.copy(alpha = 0.12f) else Color(0xFF1E2024),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) catItem.color else Color(0xFF3B494B)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = catItem.icon,
                                        contentDescription = catItem.name,
                                        tint = if (selected) catItem.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = LanguageUtils.getString(catItem.name, language),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) catItem.color else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = catItem.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = if (selected) catItem.color.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // FLOW SECTION 2: COMMON INFORMATION (Title & Description)
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(LanguageUtils.getString("title_label", language) + " *") },
                        placeholder = { Text("What would you like to remember?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("remember_title_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = activeCategoryColor,
                            focusedLabelColor = activeCategoryColor
                        )
                    )

                    // Description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(LanguageUtils.getString("description_label", language)) },
                        placeholder = { Text("Add notes, descriptions, or visual cues...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = activeCategoryColor,
                            focusedLabelColor = activeCategoryColor
                        )
                    )
                }
            }

            // ==========================================
            // FLOW SECTION 3: DYNAMIC CATEGORY FIELDS
            // ==========================================
            val isCustomCategory = category.lowercase() !in listOf("note", "notes")
            AnimatedVisibility(
                visible = isCustomCategory,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = activeCategoryColor.copy(alpha = 0.04f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, activeCategoryColor.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${LanguageUtils.getString(category, language)} Details",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = activeCategoryColor
                        )

                        // ------------------ REQUIRED FIELDS ------------------
                        Text(
                            text = "Required Information",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )

                        // Category specific inputs
                        when (category.lowercase()) {
                            "credentials", "credential" -> {
                                OutlinedTextField(
                                    value = credentialUsername,
                                    onValueChange = { credentialUsername = it },
                                    label = { Text("Username / Email *") },
                                    placeholder = { Text("user@domain.com or admin") },
                                    modifier = Modifier.fillMaxWidth().testTag("credential_username_input"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = credentialPassword,
                                    onValueChange = { credentialPassword = it },
                                    label = { Text("Password / Secret *") },
                                    placeholder = { Text("••••••••") },
                                    visualTransformation = if (credentialPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { credentialPasswordVisible = !credentialPasswordVisible }) {
                                            Icon(
                                                imageVector = if (credentialPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                contentDescription = if (credentialPasswordVisible) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("credential_password_input"),
                                    singleLine = true
                                )
                            }
                            "people", "contacts", "person" -> {
                                OutlinedTextField(
                                    value = personPhone,
                                    onValueChange = { personPhone = it },
                                    label = { Text("Phone Number") },
                                    placeholder = { Text("+1 (555) 000-0000") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("people_phone_input"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = personAddress,
                                    onValueChange = { personAddress = it; locationText = it },
                                    label = { Text("Address / Location") },
                                    placeholder = { Text("123 Main St, Suite 400...") },
                                    modifier = Modifier.fillMaxWidth().testTag("people_address_input"),
                                    singleLine = true
                                )
                            }
                            "money" -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { moneyType = "Lent" },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (moneyType.lowercase() == "lent") Color(0xFF36FFC4).copy(alpha = 0.15f) else Color(0xFF1E2024),
                                        border = BorderStroke(1.dp, if (moneyType.lowercase() == "lent") Color(0xFF36FFC4) else Color(0xFF3B494B))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.ArrowOutward, contentDescription = null, tint = if (moneyType.lowercase() == "lent") Color(0xFF36FFC4) else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Lent (Owed)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = if (moneyType.lowercase() == "lent") Color(0xFF36FFC4) else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                    Surface(
                                        onClick = { moneyType = "Borrowed" },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (moneyType.lowercase() == "borrowed") Color(0xFFFF9100).copy(alpha = 0.15f) else Color(0xFF1E2024),
                                        border = BorderStroke(1.dp, if (moneyType.lowercase() == "borrowed") Color(0xFFFF9100) else Color(0xFF3B494B))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = if (moneyType.lowercase() == "borrowed") Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Borrowed", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = if (moneyType.lowercase() == "borrowed") Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = person,
                                        onValueChange = { person = it },
                                        label = { Text("Counterparty Name") },
                                        placeholder = { Text("Friend, Vendor...") },
                                        modifier = Modifier.weight(1.3f).testTag("money_person_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = amount,
                                        onValueChange = { amount = it },
                                        label = { Text("Amount") },
                                        placeholder = { Text("500") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("money_amount_input"),
                                        singleLine = true
                                    )
                                }
                            }
                            "vehicle", "parking" -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = vehicleName,
                                        onValueChange = { vehicleName = it },
                                        label = { Text("Vehicle Name *") },
                                        placeholder = { Text("Tesla Model 3, Red Sedan...") },
                                        modifier = Modifier.weight(1f).testTag("vehicle_name_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = vehicleRegistration,
                                        onValueChange = { vehicleRegistration = it },
                                        label = { Text("Registration #") },
                                        placeholder = { Text("TS09EA1234") },
                                        modifier = Modifier.weight(1f).testTag("vehicle_reg_input"),
                                        singleLine = true
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = parkingFloor,
                                        onValueChange = { parkingFloor = it },
                                        label = { Text("Floor / Level") },
                                        placeholder = { Text("B2, Level 3...") },
                                        modifier = Modifier.weight(1f).testTag("parking_floor_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = parkingSlot,
                                        onValueChange = { parkingSlot = it },
                                        label = { Text("Bay / Slot") },
                                        placeholder = { Text("P-402, 11...") },
                                        modifier = Modifier.weight(1f).testTag("parking_slot_input"),
                                        singleLine = true
                                    )
                                }
                            }
                            "documents", "document" -> {
                                OutlinedTextField(
                                    value = docType,
                                    onValueChange = { docType = it },
                                    label = { Text("Document Type") },
                                    placeholder = { Text("Passport, License, Aadhaar...") },
                                    modifier = Modifier.fillMaxWidth().testTag("doc_type_input"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = docNumber,
                                    onValueChange = { docNumber = it },
                                    label = { Text("Document Number") },
                                    placeholder = { Text("AXX991823...") },
                                    modifier = Modifier.fillMaxWidth().testTag("doc_number_input"),
                                    singleLine = true
                                )
                            }
                            "places", "place" -> {
                                OutlinedTextField(
                                    value = locationText,
                                    onValueChange = { locationText = it },
                                    label = { Text("Address / GPS Location") },
                                    placeholder = { Text("Building, Street, Landmark...") },
                                    modifier = Modifier.fillMaxWidth().testTag("place_address_input"),
                                    singleLine = true
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = contactPerson,
                                        onValueChange = { contactPerson = it },
                                        label = { Text("Contact Person") },
                                        placeholder = { Text("Host, Concierge...") },
                                        modifier = Modifier.weight(1f).testTag("place_contact_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = urlLinkText,
                                        onValueChange = { urlLinkText = it },
                                        label = { Text("Map / Web Link") },
                                        placeholder = { Text("https://...") },
                                        modifier = Modifier.weight(1f).testTag("place_url_input"),
                                        singleLine = true
                                    )
                                }
                            }
                            "wishlist", "shopping", "gift idea" -> {
                                OutlinedTextField(
                                    value = wishProduct,
                                    onValueChange = { wishProduct = it },
                                    label = { Text("Product / Gift Idea") },
                                    placeholder = { Text("Sony Headphones, Watch...") },
                                    modifier = Modifier.fillMaxWidth().testTag("wish_product_input"),
                                    singleLine = true
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = priceText,
                                        onValueChange = { priceText = it },
                                        label = { Text("Price (₹)") },
                                        placeholder = { Text("4999") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("wish_price_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = urlLinkText,
                                        onValueChange = { urlLinkText = it },
                                        label = { Text("Store / Item Link") },
                                        placeholder = { Text("https://amazon.in/...") },
                                        modifier = Modifier.weight(1.3f).testTag("wish_url_input"),
                                        singleLine = true
                                    )
                                }
                            }
                            "medicine" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Select Daily Dose Schedule & Custom Times:",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Morning Chip & Time Picker
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    1.dp,
                                                    if (medicineDoseMorning) activeCategoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    medicineDoseMorning = !medicineDoseMorning
                                                },
                                            color = if (medicineDoseMorning) activeCategoryColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Checkbox(
                                                        checked = medicineDoseMorning,
                                                        onCheckedChange = { medicineDoseMorning = it },
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Text(
                                                        "Morning",
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedButton(
                                                    onClick = {
                                                        TimePickerDialog(context, { _, hour, minute ->
                                                            val amPm = if (hour >= 12) "PM" else "AM"
                                                            val h = if (hour % 12 == 0) 12 else hour % 12
                                                            morningTime = String.format("%02d:%02d %s", h, minute, amPm)
                                                            medicineDoseMorning = true
                                                        }, 8, 0, false).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Text(morningTime, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }

                                        // Afternoon Chip & Time Picker
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    1.dp,
                                                    if (medicineDoseAfternoon) activeCategoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    medicineDoseAfternoon = !medicineDoseAfternoon
                                                },
                                            color = if (medicineDoseAfternoon) activeCategoryColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Checkbox(
                                                        checked = medicineDoseAfternoon,
                                                        onCheckedChange = { medicineDoseAfternoon = it },
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Text(
                                                        "Afternoon",
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedButton(
                                                    onClick = {
                                                        TimePickerDialog(context, { _, hour, minute ->
                                                            val amPm = if (hour >= 12) "PM" else "AM"
                                                            val h = if (hour % 12 == 0) 12 else hour % 12
                                                            afternoonTime = String.format("%02d:%02d %s", h, minute, amPm)
                                                            medicineDoseAfternoon = true
                                                        }, 13, 0, false).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Text(afternoonTime, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }

                                        // Night Chip & Time Picker
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    1.dp,
                                                    if (medicineDoseNight) activeCategoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    medicineDoseNight = !medicineDoseNight
                                                },
                                            color = if (medicineDoseNight) activeCategoryColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Checkbox(
                                                        checked = medicineDoseNight,
                                                        onCheckedChange = { medicineDoseNight = it },
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Text(
                                                        "Night",
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedButton(
                                                    onClick = {
                                                        TimePickerDialog(context, { _, hour, minute ->
                                                            val amPm = if (hour >= 12) "PM" else "AM"
                                                            val h = if (hour % 12 == 0) 12 else hour % 12
                                                            nightTime = String.format("%02d:%02d %s", h, minute, amPm)
                                                            medicineDoseNight = true
                                                        }, 21, 0, false).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Text(nightTime, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }

                                    // Schedule Live Summary
                                    val selectedTimes = mutableListOf<String>()
                                    if (medicineDoseMorning) selectedTimes.add(morningTime)
                                    if (medicineDoseAfternoon) selectedTimes.add(afternoonTime)
                                    if (medicineDoseNight) selectedTimes.add(nightTime)
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(activeCategoryColor.copy(alpha = 0.08f))
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = if (selectedTimes.isNotEmpty()) "💊 Daily alarms scheduled for: ${selectedTimes.joinToString(", ")}"
                                                   else "⚠️ Select at least one dose time slot for daily reminders",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selectedTimes.isNotEmpty()) activeCategoryColor else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        // ------------------ OPTIONAL FIELDS ("Additional Details") ------------------
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdditionalDetails = !showAdditionalDetails }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Additional Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = if (showAdditionalDetails) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Toggle Additional Details"
                            )
                        }

                        AnimatedVisibility(
                            visible = showAdditionalDetails,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                when (category.lowercase()) {
                                    "money" -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Transaction Status",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                // Pending Card
                                                Surface(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        isPaid = false
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (!isPaid) Color(0xFFEF5350).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                    border = BorderStroke(1.5.dp, if (!isPaid) Color(0xFFEF5350) else Color.Transparent),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.HourglassEmpty,
                                                            contentDescription = "Pending",
                                                            tint = if (!isPaid) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Pending Return",
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (!isPaid) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }

                                                // Settled Card
                                                Surface(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        isPaid = true
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (isPaid) Color(0xFF4CAF50).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                    border = BorderStroke(1.5.dp, if (isPaid) Color(0xFF2E7D32) else Color.Transparent),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = "Settled",
                                                            tint = if (isPaid) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Settled / Returned",
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isPaid) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "parking" -> {
                                        OutlinedTextField(
                                            value = vehicleName,
                                            onValueChange = { vehicleName = it },
                                            label = { Text("Vehicle Name") },
                                            placeholder = { Text("Red Tesla, Activa...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = locationText,
                                            onValueChange = { locationText = it },
                                            label = { Text("GPS / Landmark Notes") },
                                            placeholder = { Text("Near pillar C4, Level -1...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "document" -> {
                                        OutlinedTextField(
                                            value = docIssuedBy,
                                            onValueChange = { docIssuedBy = it },
                                            label = { Text("Issued Authority") },
                                            placeholder = { Text("Govt of India, DMV...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        
                                        val expiryStr = if (docExpiryTimestamp != null) {
                                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(docExpiryTimestamp!!))
                                        } else "No Expiry Selected"

                                        Card(
                                            onClick = {
                                                val calendar = Calendar.getInstance()
                                                DatePickerDialog(
                                                    context,
                                                    { _, year, month, dayOfMonth ->
                                                        val cal = Calendar.getInstance()
                                                        cal.set(Calendar.YEAR, year)
                                                        cal.set(Calendar.MONTH, month)
                                                        cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                                        docExpiryTimestamp = cal.timeInMillis
                                                    },
                                                    calendar.get(Calendar.YEAR),
                                                    calendar.get(Calendar.MONTH),
                                                    calendar.get(Calendar.DAY_OF_MONTH)
                                                ).show()
                                            },
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(imageVector = Icons.Default.Event, contentDescription = "Expiry", tint = activeCategoryColor)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(text = expiryStr, fontWeight = FontWeight.Bold)
                                                }
                                                Text(text = "Change Date", style = MaterialTheme.typography.labelSmall, color = activeCategoryColor)
                                            }
                                        }

                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "shopping" -> {
                                        OutlinedTextField(
                                            value = shoppingStore,
                                            onValueChange = { shoppingStore = it },
                                            label = { Text("Store Name") },
                                            placeholder = { Text("D-Mart, Whole Foods...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = shoppingBudget,
                                            onValueChange = { shoppingBudget = it },
                                            label = { Text("Budget") },
                                            placeholder = { Text("2000") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "medicine" -> {
                                        OutlinedTextField(
                                            value = dosage,
                                            onValueChange = { dosage = it },
                                            label = { Text("Dosage / Intake Instructions") },
                                            placeholder = { Text("1 Tablet after food, 5ml syrup...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = doctorName,
                                            onValueChange = { doctorName = it },
                                            label = { Text("Prescribing Doctor / Hospital") },
                                            placeholder = { Text("Dr. Sharma, City Clinic...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CameraAlt,
                                                    contentDescription = "Attach Tablet Photo",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Attach tablet/box photo below to easily identify medicine in reminder notifications!",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }

                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "place" -> {
                                        OutlinedTextField(
                                            value = urlLinkText,
                                            onValueChange = { urlLinkText = it },
                                            label = { Text("Google Maps URL") },
                                            placeholder = { Text("https://maps.google.com...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = contactPerson,
                                            onValueChange = { contactPerson = it },
                                            label = { Text("Point of Contact Person") },
                                            placeholder = { Text("Manager, Friend, Host...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "gift idea" -> {
                                        OutlinedTextField(
                                            value = giftOccasion,
                                            onValueChange = { giftOccasion = it },
                                            label = { Text("Occasion") },
                                            placeholder = { Text("Birthday, Anniversary, Christmas...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = priceText,
                                            onValueChange = { priceText = it },
                                            label = { Text("Budget") },
                                            placeholder = { Text("200") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = urlLinkText,
                                            onValueChange = { urlLinkText = it },
                                            label = { Text("Gift Web Link") },
                                            placeholder = { Text("https://giftshop.com...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                    "wishlist" -> {
                                        OutlinedTextField(
                                            value = priceText,
                                            onValueChange = { priceText = it },
                                            label = { Text("Expected Price") },
                                            placeholder = { Text("15000") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = urlLinkText,
                                            onValueChange = { urlLinkText = it },
                                            label = { Text("Website Store Link") },
                                            placeholder = { Text("https://amazon.in...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        AttachmentPickerRow(
                                            category = category,
                                            photoPath = photoPathState,
                                            onPhotoSelected = { photoPathState = it },
                                            onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                            onGalleryClicked = { galleryLauncher.launch("image/*") },
                                            onDocClicked = { documentLauncher.launch("*/*") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }



            // ==========================================
            // FLOW SECTION 4: REMINDER (Once vs Daily)
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Set Reminder Alert",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = activeCategoryColor
                    )

                    // Redesigned Segmented Selector: Once vs Daily
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Once Card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.5.dp,
                                    if (!isDailyReminder) activeCategoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { isDailyReminder = false },
                            color = if (!isDailyReminder) activeCategoryColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = null,
                                    tint = if (!isDailyReminder) activeCategoryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Once",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (!isDailyReminder) activeCategoryColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Date & Time",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        // Daily Card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.5.dp,
                                    if (isDailyReminder) activeCategoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { isDailyReminder = true },
                            color = if (isDailyReminder) activeCategoryColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = null,
                                    tint = if (isDailyReminder) activeCategoryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Daily",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isDailyReminder) activeCategoryColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Everyday",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }

                    val reminderStr = if (reminderTimestamp != null) {
                        if (isDailyReminder) {
                            "Daily at " + SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(reminderTimestamp!!))
                        } else {
                            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(reminderTimestamp!!))
                        }
                    } else if (isDailyReminder) "Tap to Set Daily Time (e.g. 8:00 AM)" else "No Reminder Scheduled"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val calendar = Calendar.getInstance()
                                    if (isDailyReminder) {
                                        // Daily: Pick Time only
                                        TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                val finalCalendar = Calendar.getInstance()
                                                finalCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                                finalCalendar.set(Calendar.MINUTE, minute)
                                                finalCalendar.set(Calendar.SECOND, 0)
                                                if (finalCalendar.timeInMillis <= System.currentTimeMillis()) {
                                                    finalCalendar.add(Calendar.DAY_OF_MONTH, 1)
                                                }
                                                reminderTimestamp = finalCalendar.timeInMillis
                                            },
                                            calendar.get(Calendar.HOUR_OF_DAY),
                                            calendar.get(Calendar.MINUTE),
                                            false
                                        ).show()
                                    } else {
                                        // Once: Pick Date then Time
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, dayOfMonth ->
                                                val timeCalendar = Calendar.getInstance()
                                                TimePickerDialog(
                                                    context,
                                                    { _, hourOfDay, minute ->
                                                        val finalCalendar = Calendar.getInstance()
                                                        finalCalendar.set(Calendar.YEAR, year)
                                                        finalCalendar.set(Calendar.MONTH, month)
                                                        finalCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                                        finalCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                                        finalCalendar.set(Calendar.MINUTE, minute)
                                                        finalCalendar.set(Calendar.SECOND, 0)
                                                        reminderTimestamp = finalCalendar.timeInMillis
                                                    },
                                                    timeCalendar.get(Calendar.HOUR_OF_DAY),
                                                    timeCalendar.get(Calendar.MINUTE),
                                                    false
                                                ).show()
                                            },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    }
                                },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, activeCategoryColor.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDailyReminder) Icons.Default.Repeat else Icons.Default.NotificationsActive,
                                    contentDescription = "Notification reminder",
                                    tint = activeCategoryColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (reminderTimestamp != null) reminderStr else "Tap to Set Reminder Time",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (reminderTimestamp != null) MaterialTheme.colorScheme.onSurface else activeCategoryColor
                                    )
                                    if (reminderTimestamp != null) {
                                        Text(
                                            text = if (isDailyReminder) "Reschedules automatically everyday" else "Triggers once on date",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                        
                        if (reminderTimestamp != null) {
                            IconButton(
                                onClick = { reminderTimestamp = null },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = Color(0xFFEF5350).copy(alpha = 0.15f)
                                )
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear reminder", tint = Color(0xFFEF5350))
                            }
                        }
                    }
                }
            }

            // ==========================================
            // FLOW SECTION 5: PRIORITY
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = LanguageUtils.getString("priority_label", language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = activeCategoryColor
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Low", "Medium", "High").forEach { level ->
                            val selected = priority == level
                            val color = when (level) {
                                "High" -> Color(0xFFEF5350)
                                "Medium" -> Color(0xFFFFA726)
                                else -> Color(0xFF66BB6A)
                            }
                            val bg = if (selected) color else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            val tc = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable { priority = level }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = LanguageUtils.getString("priority_${level.lowercase()}", language),
                                    fontWeight = FontWeight.Bold,
                                    color = tc,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // FLOW SECTION 6: ATTACHMENTS (Real Audio/Photo Display)
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Memory Attachments",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = activeCategoryColor
                    )

                    // Display attached photo / document if it exists
                    photoPathState?.let { path ->
                        val isPdf = path.endsWith(".pdf", ignoreCase = true)
                        val isImage = path.substringAfterLast('.', "").lowercase() in setOf("jpg", "jpeg", "png", "webp", "gif")
                        if (!isImage) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = "Attached file",
                                        tint = Color(0xFFEF5350),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = path.substringAfterLast("/"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isPdf) "PDF Document" else "Attached file",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                                IconButton(onClick = { removeAttachment(path) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete document", tint = Color(0xFFEF5350))
                                }
                            }
                        } else {
                            // Image layout
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                            ) {
                                AsyncImage(
                                    model = File(path),
                                    contentDescription = "Attached Photo",
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { removeAttachment(path) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Photo", tint = Color.White)
                                }
                            }
                        }
                    }

                    if (attachmentPaths.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(attachmentPaths.filter { it != photoPathState }) { path ->
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            path.substringAfterLast('/'),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (path.endsWith(".pdf", true)) Icons.Default.Description else Icons.Default.AttachFile,
                                            contentDescription = null
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { removeAttachment(path) }) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove attachment")
                                        }
                                    }
                                )
                            }
                        }
                    }

                    AttachmentPickerRow(
                        category = category,
                        photoPath = photoPathState,
                        onPhotoSelected = { path -> path?.let(addAttachment) },
                        onCameraClicked = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                        onGalleryClicked = { galleryLauncher.launch("image/*") },
                        onDocClicked = { documentLauncher.launch("*/*") }
                    )

                    // Divider if we show both photo and voice
                    if (photoPathState != null || voiceFilePath != null) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    }

                    // Voice Notes Player / Recorder UI
                    voiceFilePath?.let { path ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isPlaying) stopPlayback() else startPlayback()
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = activeCategoryColor.copy(alpha = 0.2f))
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause recording",
                                            tint = activeCategoryColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPlaying) "Playing Audio..." else "Voice Note Attachment",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                IconButton(onClick = deleteRecording) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete voice note", tint = Color(0xFFEF5350))
                                }
                            }
                        }
                    } ?: run {
                        // Start recording UI
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (isRecording) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color.Red)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Recording Audio Note...", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 13.sp)
                                }
                                Button(
                                    onClick = stopRecording,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                ) {
                                    Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop recording")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stop", color = Color.White)
                                }
                            } else {
                                Text("No audio recorded.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                Button(
                                    onClick = {
                                        micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = activeCategoryColor)
                                ) {
                                    Icon(imageVector = Icons.Default.Mic, contentDescription = "Record audio")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Record", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ==========================================
            // FLOW SECTION 7: ACTION BUTTONS (Save Button)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(LanguageUtils.getString("cancel_button", language))
                }

                Button(
                    onClick = {
                        if (title.trim().isEmpty()) {
                            title = "Remember $category"
                        }

                        // Input validations per category (only genuinely mandatory fields block Save)
                        when (category.lowercase()) {
                            "money" -> {
                                if (amount.trim().isNotEmpty() && amount.trim().toDoubleOrNull() == null) {
                                    Toast.makeText(context, "Please enter a valid numeric amount", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                            }
                            "vehicle", "parking" -> {
                                if (vehicleName.trim().isEmpty()) {
                                    Toast.makeText(context, "Please enter the vehicle name", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                            }
                            "credentials", "credential" -> {
                                if (credentialUsername.trim().isEmpty()) {
                                    Toast.makeText(context, "Please enter the username or email", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (credentialPassword.trim().isEmpty()) {
                                    Toast.makeText(context, "Please enter the password or secret", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                            }
                        }

                        // Reminder Date Validation
                        if (reminderTimestamp != null && reminderTimestamp!! <= System.currentTimeMillis() && !isDailyReminder) {
                            Toast.makeText(context, "Reminder time is in the past. Please select a future time.", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        // Build memory object
                        val memory = Memory(
                            id = existingMemory?.id ?: 0,
                            title = title.trim().ifEmpty {
                                when (category.lowercase()) {
                                    "credentials", "credential" -> credentialAccount.trim().ifEmpty { "Credentials" }
                                    "people", "contacts" -> person.trim().ifEmpty { "Contact" }
                                    else -> "Remember $category"
                                }
                            },
                            description = description.trim(),
                            category = category,
                            createdDate = existingMemory?.createdDate ?: System.currentTimeMillis(),
                            updatedDate = System.currentTimeMillis(),
                            reminderDate = if (category.equals("Medicine", ignoreCase = true)) {
                                listOfNotNull(
                                    if (medicineDoseMorning) com.example.data.repository.ReminderScheduler.nextDailyTime(morningTime) else null,
                                    if (medicineDoseAfternoon) com.example.data.repository.ReminderScheduler.nextDailyTime(afternoonTime) else null,
                                    if (medicineDoseNight) com.example.data.repository.ReminderScheduler.nextDailyTime(nightTime) else null
                                ).minOrNull() ?: reminderTimestamp
                            } else reminderTimestamp,
                            isDailyReminder = isDailyReminder,
                            priority = priority,
                            status = existingMemory?.status ?: "Active",
                            location = if (category.lowercase() in listOf("parking", "vehicle", "place", "places", "people", "contacts")) (locationText.trim().ifEmpty { personAddress.trim() }).ifEmpty { null } else null,
                            latitude = existingMemory?.latitude,
                            longitude = existingMemory?.longitude,
                            photoPath = photoPathState,
                            voicePath = voiceFilePath,
                            attachmentPaths = attachmentPaths.joinToString("\n"),
                            isPinned = isPinned,
                            isFavorite = isFavorite,
                            trashDate = existingMemory?.trashDate
                        )

                        // Assemble category detail object dynamically with correct parameters
                        val detailObj = when (category.lowercase()) {
                            "money" -> MoneyDetail(
                                memoryId = memory.id,
                                personName = person.trim(),
                                amount = amount.trim().toDoubleOrNull() ?: 0.0,
                                currency = currency.trim().ifEmpty { "INR" },
                                type = moneyType.trim(),
                                dueDate = existingMemoryWithDetails?.moneyDetail?.dueDate,
                                status = if (isPaid) "Returned" else "Pending",
                                receiptPhotoPath = photoPathState
                            )
                            "vehicle", "parking" -> ParkingDetail(
                                memoryId = memory.id,
                                floorLevel = parkingFloor.trim(),
                                slotNumber = parkingSlot.trim(),
                                parkingName = vehicleRegistration.trim().ifEmpty { locationText.trim() },
                                gpsLocationDescription = locationText.trim(),
                                vehicleName = vehicleName.trim(),
                                photoPath = photoPathState
                            )
                            "documents", "document" -> DocumentDetail(
                                memoryId = memory.id,
                                documentType = docType.trim(),
                                documentNumber = docNumber.trim(),
                                issuedBy = docIssuedBy.trim(),
                                issueDate = existingMemoryWithDetails?.documentDetail?.issueDate,
                                expiryDate = docExpiryTimestamp,
                                photoPath = photoPathState
                            )
                            "shopping" -> ShoppingDetail(
                                memoryId = memory.id,
                                store = shoppingStore.trim(),
                                shoppingItems = checklistItems.joinToString("\n") { "${it.first.replace("|", "/")}|${it.second}" },
                                budget = shoppingBudget.trim().toDoubleOrNull(),
                                completed = existingMemoryWithDetails?.shoppingDetail?.completed ?: false,
                                purchaseDate = existingMemoryWithDetails?.shoppingDetail?.purchaseDate
                            )
                            "medicine" -> MedicineDetail(
                                memoryId = memory.id,
                                medicineName = title.trim(),
                                dosage = dosage.trim(),
                                morning = medicineDoseMorning,
                                afternoon = medicineDoseAfternoon,
                                night = medicineDoseNight,
                                doctorName = doctorName.trim(),
                                prescriptionPhotoPath = photoPathState,
                                startDate = existingMemoryWithDetails?.medicineDetail?.startDate,
                                endDate = existingMemoryWithDetails?.medicineDetail?.endDate,
                                morningTime = morningTime,
                                afternoonTime = afternoonTime,
                                nightTime = nightTime
                            )
                            "wishlist" -> WishlistDetail(
                                memoryId = memory.id,
                                productName = wishProduct.trim().ifEmpty { title.trim() },
                                expectedPrice = priceText.trim().toDoubleOrNull(),
                                websiteStore = urlLinkText.trim(),
                                priority = priority,
                                photoPath = photoPathState
                            )
                            "gift idea" -> GiftDetail(
                                memoryId = memory.id,
                                forPerson = person.trim(),
                                occasion = giftOccasion.trim(),
                                budget = priceText.trim().toDoubleOrNull(),
                                purchaseStatus = existingMemoryWithDetails?.giftDetail?.purchaseStatus ?: "Pending"
                            )
                            "places", "place" -> PlaceDetail(
                                memoryId = memory.id,
                                placeName = title.trim(),
                                address = locationText.trim(),
                                gpsLocation = "",
                                contactPerson = contactPerson.trim(),
                                website = urlLinkText.trim(),
                                photoPath = photoPathState
                            )
                            "credentials", "credential" -> PlaceDetail(
                                memoryId = memory.id,
                                placeName = title.trim().ifEmpty { credentialAccount.trim() },
                                address = credentialUsername.trim(),
                                gpsLocation = credentialPassword.trim(),
                                contactPerson = "",
                                website = "",
                                photoPath = photoPathState
                            )
                            "people", "contacts" -> PlaceDetail(
                                memoryId = memory.id,
                                placeName = title.trim().ifEmpty { person.trim() },
                                address = personAddress.trim().ifEmpty { locationText.trim() },
                                gpsLocation = "",
                                contactPerson = personPhone.trim(),
                                website = "",
                                photoPath = photoPathState
                            )
                            else -> null
                        }

                        // Save transactionally with Once vs Daily reminder status
                        viewModel.saveMemory(memory, detailObj, isDaily = isDailyReminder)
                        onSaveComplete()
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("save_memory_button"),
                    enabled = !isRecording,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeCategoryColor
                    )
                ) {
                    Text(
                        LanguageUtils.getString("save_button", language),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AttachmentPickerRow(
    category: String,
    photoPath: String?,
    onPhotoSelected: (String?) -> Unit,
    onCameraClicked: () -> Unit,
    onGalleryClicked: () -> Unit,
    onDocClicked: () -> Unit
) {
    val titleLabel = when (category.lowercase()) {
        "parking" -> "Attach Parking Photo"
        "money" -> "Attach Receipt Photo"
        "medicine" -> "Attach Prescription Photo"
        "document" -> "Attach PDF / Document Image"
        "place" -> "Attach Place Photo"
        "gift idea" -> "Attach Gift Photo"
        "wishlist" -> "Attach Wishlist Photo"
        "shopping" -> "Attach Purchase Receipt"
        else -> "Attach Optional Photo"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = titleLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (category.lowercase() == "document") {
                Button(
                    onClick = onDocClicked,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = "PDF File", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF / Files", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Button(
                    onClick = onGalleryClicked,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Image, contentDescription = "Gallery", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Image File", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            } else {
                Button(
                    onClick = onCameraClicked,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Camera", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Button(
                    onClick = onGalleryClicked,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Image, contentDescription = "Gallery", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gallery", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun isDefaultTitle(title: String): Boolean {
    return title.trim().isEmpty()
}

private fun updateDefaultTitle(category: String, onTitleUpdate: (String) -> Unit) {
    onTitleUpdate(
        when (category.lowercase()) {
            "parking" -> "Car Parking Location"
            "medicine" -> "Daily Medicine Reminders"
            "shopping" -> "Shopping Items"
            else -> ""
        }
    )
}

fun copyUriToInternalStorage(context: Context, uri: Uri, fileName: String): String? {
    return try {
        val storageDir = File(context.filesDir, "attachments")
        if (!storageDir.exists()) storageDir.mkdirs()
        val destFile = File(storageDir, File(fileName).name)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            destFile.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            destFile.absolutePath
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getFileName(context: Context, uri: Uri): String? {
    var name: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
    }
    if (name == null) {
        name = uri.path
        val cut = name?.lastIndexOf('/') ?: -1
        if (cut != -1) {
            name = name?.substring(cut + 1)
        }
    }
    return name
}
