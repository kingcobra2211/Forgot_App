package com.example.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val scheduler = ReminderScheduler(context)
                    val activeMemories = db.memoryDao().getActiveMemories().first()
                    activeMemories.forEach { memoryWithDetails ->
                        val memory = memoryWithDetails.memory
                        if (memory.reminderDate != null || memory.category.equals("Medicine", ignoreCase = true)) {
                            val nextTime = scheduler.schedule(memory, medicineDetail = memoryWithDetails.medicineDetail)
                            if (nextTime != null && nextTime != memory.reminderDate) {
                                db.memoryDao().updateMemory(memory.copy(reminderDate = nextTime))
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
