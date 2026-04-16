package com.cst3115.enterprise.fieldforce360.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cst3115.enterprise.fieldforce360.data.local.AppDatabase
import kotlinx.coroutines.delay

class TicketSyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val dao = AppDatabase.getInstance(applicationContext).ticketDao()
            val pending = dao.getUnsyncedTickets()

            delay(300L)

            for (entity in pending) {
                Log.i(TAG, "Syncing ticket ${entity.id}")
                delay(300L)
                dao.markTicketAsSynced(entity.id)
            }

            Log.i(TAG, "Sync complete")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "TicketSyncWorker"
    }
}
