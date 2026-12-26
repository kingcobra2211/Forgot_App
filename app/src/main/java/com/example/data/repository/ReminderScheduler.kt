package com.example.data.repository

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.data.database.AppDatabase
import com.example.data.model.MedicineDetail
import com.example.data.model.Memory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    /** Schedules all reminders for a memory and returns the next local occurrence, if any. */
    fun schedule(
        memory: Memory,
        isDaily: Boolean = memory.isDailyReminder,
        medicineDetail: MedicineDetail? = null
    ): Long? {
        cancel(memory.id)
        if (memory.status != "Active") return null

        if (memory.category.equals("Medicine", ignoreCase = true) && medicineDetail != null) {
            val doses = listOf(
                Triple(1, medicineDetail.morning, medicineDetail.morningTime),
                Triple(2, medicineDetail.afternoon, medicineDetail.afternoonTime),
                Triple(3, medicineDetail.night, medicineDetail.nightTime)
            ).filter { it.second }

            return doses.mapNotNull { (slot, _, time) ->
                nextDailyTime(time)?.also { scheduleAlarm(memory, slot, it, repeatsDaily = true) }
            }.minOrNull()
        }

        val reminderDate = memory.reminderDate ?: return null
        val repeatsDaily = isDaily || memory.isDailyReminder ||
            memory.category.equals("Medicine", ignoreCase = true)
        val scheduledTime = if (repeatsDaily) nextDailyTimeFrom(reminderDate) else reminderDate
        if (scheduledTime <= System.currentTimeMillis()) return null
        scheduleAlarm(memory, slot = 0, scheduledTime, repeatsDaily)
        return scheduledTime
    }

    fun cancel(memoryId: Int) {
        try {
            // Cancel the legacy request code used by earlier versions.
            val legacy = PendingIntent.getBroadcast(
                context, memoryId, Intent(context, ReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (legacy != null) {
                alarmManager?.cancel(legacy)
                legacy.cancel()
            }
            for (slot in 0..3) {
                val pendingIntent = pendingIntent(memoryId, slot, create = false) ?: continue
                alarmManager?.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun scheduleAlarm(memory: Memory, slot: Int, time: Long, repeatsDaily: Boolean) {
        if (time <= System.currentTimeMillis()) return
        try {
            val operation = pendingIntent(memory, slot, time, repeatsDaily)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager?.canScheduleExactAlarms() == true) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, operation)
            } else {
                alarmManager?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, operation)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun pendingIntent(memory: Memory, slot: Int, scheduledTime: Long, repeatsDaily: Boolean): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setData(Uri.parse("forgot://reminder/${memory.id}/$slot"))
            .putExtra(ReminderReceiver.EXTRA_MEMORY_ID, memory.id)
            .putExtra(ReminderReceiver.EXTRA_SLOT, slot)
            .putExtra(ReminderReceiver.EXTRA_TITLE, memory.title)
            .putExtra(ReminderReceiver.EXTRA_DESCRIPTION, memory.description)
            .putExtra(ReminderReceiver.EXTRA_CATEGORY, memory.category)
            .putExtra(ReminderReceiver.EXTRA_PHOTO_PATH, memory.photoPath)
            .putExtra(ReminderReceiver.EXTRA_IS_DAILY, repeatsDaily)
            .putExtra(ReminderReceiver.EXTRA_SCHEDULED_TIME, scheduledTime)
        return PendingIntent.getBroadcast(
            context, memory.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingIntent(memoryId: Int, slot: Int, create: Boolean): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setData(Uri.parse("forgot://reminder/$memoryId/$slot"))
        val flags = if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE
        return PendingIntent.getBroadcast(context, memoryId, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        fun nextDailyTimeFrom(timestamp: Long, nowMs: Long = System.currentTimeMillis()): Long {
            val source = Calendar.getInstance().apply { timeInMillis = timestamp }
            val next = Calendar.getInstance().apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, source.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, source.get(Calendar.MINUTE))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMs) add(Calendar.DAY_OF_MONTH, 1)
            }
            return next.timeInMillis
        }

        fun nextDailyTime(timeText: String, nowMs: Long = System.currentTimeMillis()): Long? {
            val parsed = runCatching {
                SimpleDateFormat("hh:mm a", Locale.US).apply { isLenient = false }.parse(timeText)
            }.getOrNull() ?: return null
            val time = Calendar.getInstance().apply { time = parsed }
            val next = Calendar.getInstance().apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, time.get(Calendar.MINUTE))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMs) add(Calendar.DAY_OF_MONTH, 1)
            }
            return next.timeInMillis
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        createNotificationChannel(context)
        val memoryId = intent.getIntExtra(EXTRA_MEMORY_ID, 0)
        val slot = intent.getIntExtra(EXTRA_SLOT, 0)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Memory reminder" }
        val description = intent.getStringExtra(EXTRA_DESCRIPTION).orEmpty()
        val category = intent.getStringExtra(EXTRA_CATEGORY).orEmpty()
        val photoPath = intent.getStringExtra(EXTRA_PHOTO_PATH)
        val repeatsDaily = intent.getBooleanExtra(EXTRA_IS_DAILY, false)
        val isMedicine = category.equals("Medicine", ignoreCase = true)

        val finalTitle = if (isMedicine) "MEDICINE REMINDER: $title" else title
        val finalDescription = if (isMedicine) "Time to take your medicine!\n$description".trim() else description
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_MEMORY_ID, memoryId)
        }
        val notificationId = memoryId * 4 + slot
        val contentIntent = PendingIntent.getActivity(
            context, notificationId, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.example.R.drawable.ic_app_logo)
            .setContentTitle(finalTitle)
            .setContentText(finalDescription)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        if (!photoPath.isNullOrBlank()) {
            val bitmap = try {
                if (photoPath.startsWith("content://")) {
                    val uri = Uri.parse(photoPath)
                    context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it) }
                } else {
                    val file = java.io.File(photoPath)
                    if (file.exists()) android.graphics.BitmapFactory.decodeFile(file.absolutePath) else null
                }
            } catch (e: Exception) {
                null
            }
            if (bitmap != null) {
                notificationBuilder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .setSummaryText(finalDescription)
                )
                notificationBuilder.setLargeIcon(bitmap)
            } else {
                notificationBuilder.setStyle(NotificationCompat.BigTextStyle().bigText(finalDescription))
            }
        } else {
            notificationBuilder.setStyle(NotificationCompat.BigTextStyle().bigText(finalDescription))
        }

        NotificationManagerCompat.from(context).notify(
            notificationId.takeIf { it != 0 } ?: System.currentTimeMillis().toInt(),
            notificationBuilder.build()
        )

        if (memoryId != 0 && repeatsDaily) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val database = AppDatabase.getDatabase(context)
                    val current = database.memoryDao().getMemoryById(memoryId) ?: return@launch
                    val memory = current.memory
                    if (memory.status != "Active") return@launch
                    val nextTime = ReminderScheduler(context).schedule(
                        memory,
                        isDaily = memory.isDailyReminder,
                        medicineDetail = current.medicineDetail
                    )
                    if (nextTime != null && nextTime != memory.reminderDate) {
                        database.memoryDao().updateMemory(memory.copy(reminderDate = nextTime))
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Memory reminders", NotificationManager.IMPORTANCE_HIGH)
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val EXTRA_MEMORY_ID = "reminder_memory_id"
        const val EXTRA_TITLE = "reminder_title"
        const val EXTRA_DESCRIPTION = "reminder_description"
        const val EXTRA_CATEGORY = "reminder_category"
        const val EXTRA_PHOTO_PATH = "reminder_photo_path"
        const val EXTRA_IS_DAILY = "reminder_is_daily"
        const val EXTRA_SCHEDULED_TIME = "reminder_scheduled_time"
        const val EXTRA_SLOT = "reminder_slot"
        private const val CHANNEL_ID = "forgot_memory_reminders"
    }
}
