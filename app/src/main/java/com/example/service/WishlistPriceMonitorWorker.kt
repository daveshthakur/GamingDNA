package com.example.service

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class WishlistPriceMonitorWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "WishlistPriceMonitorWorker starting background price scan...")
        return try {
            val priceDrops = WishlistPriceMonitor.checkWishlistPriceDrops(applicationContext)
            Log.d(TAG, "Background scan complete. Found ${priceDrops.size} price drops.")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Background scan failed with exception", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "WishlistMonitorWorker"
        private const val WORK_NAME = "wishlist_price_monitor_work"

        /**
         * Schedules periodic background monitoring of wishlisted games in Room.
         * Runs every 15 minutes whenever network is available.
         */
        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<WishlistPriceMonitorWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
            Log.d(TAG, "Scheduled periodic WishlistPriceMonitorWorker (15m interval)")
        }

        /**
         * Triggers an immediate one-off background scan of the Room wishlist database.
         */
        fun runImmediate(context: Context) {
            val workRequest = OneTimeWorkRequestBuilder<WishlistPriceMonitorWorker>().build()
            WorkManager.getInstance(context).enqueue(workRequest)
            Log.d(TAG, "Enqueued immediate one-time WishlistPriceMonitorWorker")
        }

        /**
         * Cancels periodic background monitoring.
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            Log.d(TAG, "Cancelled WishlistPriceMonitorWorker")
        }
    }
}
