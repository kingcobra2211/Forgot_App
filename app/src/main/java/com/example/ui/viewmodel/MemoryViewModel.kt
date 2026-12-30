package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.MemoryRepository
import com.example.data.repository.ReminderScheduler
import com.example.ui.utils.CategoryRegistry
import com.example.ui.utils.LanguageUtils
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class MemoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MemoryRepository
    private val reminderScheduler = ReminderScheduler(application)
    private val sharedPrefs = application.getSharedPreferences("forgot_prefs", Context.MODE_PRIVATE)

    val activeMemories: StateFlow<List<MemoryWithDetails>>
    val archivedMemories: StateFlow<List<MemoryWithDetails>>
    val trashMemories: StateFlow<List<MemoryWithDetails>>
    val activeReminders: StateFlow<List<MemoryWithDetails>>
    val inboxMemories: StateFlow<List<MemoryWithDetails>>

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)

    val themeKey = MutableStateFlow(sharedPrefs.getString("theme_key", "dark") ?: "dark")
    val language = MutableStateFlow(sharedPrefs.getString("language_key", "english") ?: "english")

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MemoryRepository(database, database.memoryDao())

        activeMemories = repository.activeMemories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        archivedMemories = repository.archivedMemories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        trashMemories = repository.trashMemories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        activeReminders = repository.activeReminders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        inboxMemories = repository.activeMemories.map { list ->
            list.filter {
                it.memory.category.equals("Inbox", ignoreCase = true) ||
                    it.memory.category.equals("Unsorted", ignoreCase = true)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        performTrashCleanup()
        rescheduleReminders()
    }

    val searchScope = MutableStateFlow("active") // "active", "archived", "all"

    // Reactive Search Results combining query, category filter and active/archived memories
    val searchResults: StateFlow<List<MemoryWithDetails>> = combine(
        activeMemories,
        archivedMemories,
        searchQuery,
        selectedCategory,
        searchScope
    ) { active, archived, query, category, scope ->
        val pool = when (scope) {
            "archived" -> archived
            "all" -> active + archived
            else -> active
        }
        pool.filter { memoryWithDetails ->
            val memory = memoryWithDetails.memory
            val matchesQuery = query.isEmpty() ||
                memory.title.contains(query, ignoreCase = true) ||
                memory.description.contains(query, ignoreCase = true) ||
                memory.category.contains(query, ignoreCase = true) ||
                (memoryWithDetails.person?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.location?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.parkingFloor?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.parkingSlot?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.documentDetail?.documentNumber?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.documentDetail?.documentType?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.parkingDetail?.vehicleName?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.medicineDetail?.doctorName?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.medicineDetail?.medicineName?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.shoppingDetail?.store?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.shoppingDetail?.shoppingItems?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.placeDetail?.contactPerson?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.urlLink?.contains(query, ignoreCase = true) ?: false) ||
                (memoryWithDetails.wishlistDetail?.productName?.contains(query, ignoreCase = true) ?: false)

            val matchesCategory = category == null ||
                CategoryRegistry.getCategoryItem(memory.category).name.equals(
                    CategoryRegistry.getCategoryItem(category).name,
                    ignoreCase = true
                )
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateTheme(newTheme: String) {
        themeKey.value = newTheme
        sharedPrefs.edit().putString("theme_key", newTheme).apply()
    }

    fun updateLanguage(newLanguage: String) {
        language.value = newLanguage
        sharedPrefs.edit().putString("language_key", newLanguage).apply()
    }

    fun saveMemory(memory: Memory, detail: Any? = null, isDaily: Boolean = false) {
        viewModelScope.launch {
            val previous = memory.id.takeIf { it != 0 }?.let { repository.getMemoryById(it) }
            val savedMemory = repository.saveMemoryWithDetails(
                memory.copy(isDailyReminder = isDaily || memory.isDailyReminder),
                detail
            )
            val savedDetails = repository.getMemoryById(savedMemory.id)
            val oldPaths = previous?.attachmentPaths().orEmpty()
            val newPaths = savedDetails?.attachmentPaths().orEmpty()
            cleanupOrphanAttachments(oldPaths - newPaths)
            scheduleMemory(savedMemory)
        }
    }

    fun updateMemory(memory: Memory, isDaily: Boolean = false) {
        viewModelScope.launch {
            val updated = memory.copy(isDailyReminder = isDaily || memory.isDailyReminder)
            repository.updateMemory(updated)
            scheduleMemory(updated)
        }
    }

    fun clearReminder(memory: Memory) {
        viewModelScope.launch {
            reminderScheduler.cancel(memory.id)
            repository.updateMemory(
                memory.copy(
                    reminderDate = null,
                    isDailyReminder = false,
                    updatedDate = System.currentTimeMillis()
                )
            )
        }
    }

    fun snoozeReminder(memory: Memory, durationMs: Long = 24 * 60 * 60 * 1000L) {
        viewModelScope.launch {
            val baseTime = maxOf(memory.reminderDate ?: System.currentTimeMillis(), System.currentTimeMillis())
            val updated = memory.copy(
                reminderDate = baseTime + durationMs,
                updatedDate = System.currentTimeMillis()
            )
            repository.updateMemory(updated)
            reminderScheduler.schedule(updated, isDaily = updated.isDailyReminder)
        }
    }

    fun pinMemory(memory: Memory, isPinned: Boolean) {
        viewModelScope.launch {
            repository.updateMemory(memory.copy(isPinned = isPinned, updatedDate = System.currentTimeMillis()))
        }
    }

    fun favoriteMemory(memory: Memory, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateMemory(memory.copy(isFavorite = isFavorite, updatedDate = System.currentTimeMillis()))
        }
    }

    fun archiveMemory(memory: Memory) {
        viewModelScope.launch {
            val archivedMemory = memory.copy(
                status = "Archived",
                isPinned = false,
                updatedDate = System.currentTimeMillis()
            )
            repository.updateMemory(archivedMemory)
            reminderScheduler.cancel(memory.id)
        }
    }

    fun unarchiveMemory(memory: Memory) {
        viewModelScope.launch {
            val restoredMemory = memory.copy(status = "Active", updatedDate = System.currentTimeMillis())
            repository.updateMemory(restoredMemory)
            scheduleMemory(restoredMemory)
        }
    }

    fun moveMemoryToTrash(memory: Memory) {
        viewModelScope.launch {
            repository.updateMemory(
                memory.copy(
                    status = "Trash",
                    isPinned = false,
                    isFavorite = false,
                    trashDate = System.currentTimeMillis(),
                    updatedDate = System.currentTimeMillis()
                )
            )
            reminderScheduler.cancel(memory.id)
        }
    }

    fun restoreMemoryFromTrash(memory: Memory) {
        viewModelScope.launch {
            val restoredMemory = memory.copy(
                status = "Active",
                trashDate = null,
                updatedDate = System.currentTimeMillis()
            )
            repository.updateMemory(restoredMemory)
            scheduleMemory(restoredMemory)
        }
    }

    fun deleteMemoryPermanently(memory: Memory) {
        viewModelScope.launch {
            val paths = repository.getMemoryById(memory.id)?.attachmentPaths().orEmpty()
            repository.deleteMemory(memory)
            reminderScheduler.cancel(memory.id)
            cleanupOrphanAttachments(paths)
        }
    }

    fun updateMoneySettlement(moneyDetail: MoneyDetail, isPaid: Boolean) {
        viewModelScope.launch {
            repository.updateMoneyDetail(moneyDetail.copy(status = if (isPaid) "Returned" else "Pending"))
        }
    }

    fun saveInstantCapture(
        title: String,
        description: String = "",
        photoPath: String? = null,
        voicePath: String? = null,
        attachmentPaths: List<String> = emptyList(),
        onSaved: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val allAttachments = buildList {
                photoPath?.takeIf { it.isNotBlank() }?.let(::add)
                attachmentPaths.filter { it.isNotBlank() }.forEach(::add)
            }.distinct()
            val memory = Memory(
                title = title.trim().ifEmpty { defaultInstantTitle("Capture") },
                description = description.trim(),
                category = "Inbox",
                priority = "Medium",
                status = "Active",
                photoPath = photoPath,
                voicePath = voicePath,
                attachmentPaths = allAttachments.joinToString("\n")
            )
            val saved = repository.saveMemoryWithDetails(memory, null)
            withContext(Dispatchers.Main) {
                Toast.makeText(getApplication(), "Saved to Inbox", Toast.LENGTH_SHORT).show()
                onSaved(saved.id)
            }
        }
    }

    fun saveQuickText(
        rawText: String,
        customTitle: String = "",
        onSaved: (Int) -> Unit = {}
    ): Boolean {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return false
        val title = customTitle.trim().ifEmpty { generateQuickTextTitle(trimmed) }
        saveInstantCapture(title = title, description = trimmed, onSaved = onSaved)
        return true
    }

    fun organizeInboxMemory(memory: Memory, newCategory: String) {
        viewModelScope.launch {
            repository.updateMemory(
                memory.copy(
                    category = newCategory,
                    updatedDate = System.currentTimeMillis()
                )
            )
        }
    }

    companion object {
        const val INSTANT_CAPTURE_CLASSIFICATION = "Instant Capture"

        fun defaultInstantTitle(prefix: String, nowMs: Long = System.currentTimeMillis()): String {
            val stamp = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
                .format(java.util.Date(nowMs))
            return "$prefix - $stamp"
        }

        fun resolveInstantTitle(
            customTitle: String,
            fallbackPrefix: String,
            nowMs: Long = System.currentTimeMillis()
        ): String {
            val trimmed = customTitle.trim()
            return if (trimmed.isNotEmpty()) trimmed else defaultInstantTitle(fallbackPrefix, nowMs)
        }

        fun generateQuickTextTitle(rawText: String, maxLen: Int = 40): String {
            val firstLine = rawText.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() }
                ?: return defaultInstantTitle("Quick Text")
            return if (firstLine.length <= maxLen) firstLine else firstLine.take(maxLen - 1).trimEnd() + "…"
        }

        fun isInstantCapture(memory: Memory): Boolean {
            return CategoryRegistry.getCategoryItem(memory.category).name.equals("Inbox", ignoreCase = true)
        }

        fun detectInstantCaptureType(memory: Memory): String {
            return when {
                !memory.voicePath.isNullOrBlank() -> "Voice"
                !memory.photoPath.isNullOrBlank() && memory.photoPath.contains("gallery_", ignoreCase = true) -> "Gallery"
                !memory.photoPath.isNullOrBlank() -> "Photo"
                else -> "Quick Text"
            }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            val trash = repository.trashMemories.first()
            val paths = trash.flatMap { it.attachmentPaths() }.toSet()
            trash.forEach { reminderScheduler.cancel(it.memory.id) }
            repository.emptyTrash()
            cleanupOrphanAttachments(paths)
        }
    }

    private fun performTrashCleanup() {
        viewModelScope.launch {
            val thirtyDaysAgo = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000L
            val expired = repository.trashMemories.first().filter { item ->
                item.memory.trashDate?.let { it < thirtyDaysAgo } == true
            }
            expired.forEach { memoryWithDetails ->
                val memory = memoryWithDetails.memory
                repository.deleteMemory(memory)
                reminderScheduler.cancel(memory.id)
            }
            cleanupOrphanAttachments(expired.flatMap { it.attachmentPaths() }.toSet())
        }
    }

    data class BackupAttachment(val path: String, val base64: String)

    data class BackupPayload(
        val memoryWithDetails: MemoryWithDetails,
        val photoBase64: String? = null,
        val voiceBase64: String? = null,
        val attachments: List<BackupAttachment> = emptyList()
    )

    // Export memories and all attachments as a local JSON string (runs off main thread).
    internal suspend fun exportBackup(): String {
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val listType = Types.newParameterizedType(List::class.java, BackupPayload::class.java)
        val adapter = moshi.adapter<List<BackupPayload>>(listType)
        val maxFileSizeBytes = 8 * 1024 * 1024L
        val payloads = repository.allMemories.first().map { item ->
            val attachments = item.attachmentPaths().mapNotNull { path ->
                val file = File(path)
                if (!file.isFile || file.length() > maxFileSizeBytes) return@mapNotNull null
                BackupAttachment(
                    path = path,
                    base64 = android.util.Base64.encodeToString(file.readBytes(), android.util.Base64.NO_WRAP)
                )
            }
            BackupPayload(item, attachments = attachments)
        }
        return adapter.toJson(payloads)
    }

    // Import memories and restore all attached files safely (backward compatible with legacy payloads).
    internal suspend fun importBackup(json: String): Boolean {
        return try {
            val context = getApplication<Application>()
            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

            val payloadListType = Types.newParameterizedType(List::class.java, BackupPayload::class.java)
            val payloadAdapter = moshi.adapter<List<BackupPayload>>(payloadListType)

            val payloads = try {
                payloadAdapter.fromJson(json)
            } catch (_: Exception) {
                null
            }

            val importedMemories = if (payloads != null) {
                val attachmentsDir = File(context.filesDir, "attachments").apply { mkdirs() }
                payloads.map { payload ->
                    val source = payload.memoryWithDetails
                    val rewrittenPaths = mutableMapOf<String, String>()
                    val legacyAttachments = buildList {
                        payload.photoBase64?.takeIf(String::isNotBlank)?.let { encoded ->
                            source.memory.photoPath?.let { add(BackupAttachment(it, encoded)) }
                        }
                        payload.voiceBase64?.takeIf(String::isNotBlank)?.let { encoded ->
                            source.memory.voicePath?.let { add(BackupAttachment(it, encoded)) }
                        }
                    }
                    (payload.attachments + legacyAttachments).distinctBy { it.path }.forEach { attachment ->
                        runCatching {
                            val extension = File(attachment.path).extension
                                .takeIf { it.matches(Regex("[A-Za-z0-9]{1,10}")) } ?: "bin"
                            val file = File(attachmentsDir, "import_${UUID.randomUUID()}.$extension")
                            file.writeBytes(android.util.Base64.decode(attachment.base64, android.util.Base64.DEFAULT))
                            rewrittenPaths[attachment.path] = file.absolutePath
                        }
                    }
                    fun rewrite(path: String?): String? = path?.let { rewrittenPaths[it] ?: it }
                    val memory = source.memory
                    source.copy(
                        memory = memory.copy(
                            id = 0,
                            photoPath = rewrite(memory.photoPath),
                            voicePath = rewrite(memory.voicePath),
                            attachmentPaths = memory.attachmentPaths.split("\n")
                                .mapNotNull { rewrite(it)?.takeIf(String::isNotBlank) }.joinToString("\n")
                        ),
                        parkingDetail = source.parkingDetail?.copy(photoPath = rewrite(source.parkingDetail.photoPath)),
                        moneyDetail = source.moneyDetail?.copy(receiptPhotoPath = rewrite(source.moneyDetail.receiptPhotoPath)),
                        documentDetail = source.documentDetail?.copy(photoPath = rewrite(source.documentDetail.photoPath)),
                        medicineDetail = source.medicineDetail?.copy(prescriptionPhotoPath = rewrite(source.medicineDetail.prescriptionPhotoPath)),
                        placeDetail = source.placeDetail?.copy(photoPath = rewrite(source.placeDetail.photoPath)),
                        wishlistDetail = source.wishlistDetail?.copy(photoPath = rewrite(source.wishlistDetail.photoPath))
                    )
                }
            } else {
                val listType = Types.newParameterizedType(List::class.java, MemoryWithDetails::class.java)
                val adapter = moshi.adapter<List<MemoryWithDetails>>(listType)
                adapter.fromJson(json)?.map { it.copy(memory = it.memory.copy(id = 0)) } ?: return false
            }

            if (importedMemories.isEmpty()) return false

            val oldPaths = repository.allMemories.first().flatMap { it.attachmentPaths() }.toSet()
            repository.restoreBackup(importedMemories)
            cleanupOrphanAttachments(oldPaths)
            rescheduleReminders()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun performExportBackup(uri: Uri) {
        val context = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = exportBackup()
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray())
                } ?: error("Could not open the backup destination.")
                val fileName = uri.lastPathSegment ?: "backup.json"
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, LanguageUtils.getString("export_success", language.value) + fileName, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, LanguageUtils.getString("export_failed", language.value) + ": ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun performImportBackup(uri: Uri) {
        val context = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }

                if (json != null && importBackup(json)) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, LanguageUtils.getString("import_success", language.value), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, LanguageUtils.getString("import_failed", language.value), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, LanguageUtils.getString("import_failed", language.value) + ": ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun rescheduleReminders() {
        viewModelScope.launch {
            repository.activeReminders.first().forEach { scheduleMemory(it.memory) }
        }
    }

    private suspend fun scheduleMemory(memory: Memory) {
        val current = repository.getMemoryById(memory.id)
        val nextTime = reminderScheduler.schedule(memory, medicineDetail = current?.medicineDetail)
        if (nextTime != null && nextTime != memory.reminderDate) {
            repository.updateMemory(memory.copy(reminderDate = nextTime))
        }
    }

    private suspend fun cleanupOrphanAttachments(candidates: Set<String>) {
        if (candidates.isEmpty()) return
        val referenced = repository.allMemories.first().flatMap { it.attachmentPaths() }.toSet()
        val root = File(getApplication<Application>().filesDir, "attachments").canonicalFile
        candidates.filterNot { it in referenced }.forEach { path ->
            runCatching {
                val file = File(path).canonicalFile
                if (file.parentFile == root) file.delete()
            }
        }
    }

    private fun MemoryWithDetails.attachmentPaths(): Set<String> = buildSet {
        fun addPath(path: String?) { if (!path.isNullOrBlank()) add(path) }
        addPath(memory.photoPath)
        addPath(memory.voicePath)
        memory.attachmentPaths.split("\n").forEach(::addPath)
        addPath(parkingDetail?.photoPath)
        addPath(moneyDetail?.receiptPhotoPath)
        addPath(documentDetail?.photoPath)
        addPath(medicineDetail?.prescriptionPhotoPath)
        addPath(placeDetail?.photoPath)
        addPath(wishlistDetail?.photoPath)
    }
}
