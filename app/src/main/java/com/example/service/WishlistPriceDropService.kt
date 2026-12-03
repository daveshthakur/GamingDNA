package com.example.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class WishlistPriceDropService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_CHECK_PRICES
        Log.d(TAG, "WishlistPriceDropService started with action: $action")

        serviceScope.launch {
            try {
                when (action) {
                    ACTION_CHECK_PRICES -> {
                        val drops = WishlistPriceMonitor.checkWishlistPriceDrops(applicationContext)
                        Log.i(TAG, "Background service price check complete: ${drops.size} drops found")
                    }
                    ACTION_SIMULATE_TEST -> {
                        val testDrop = WishlistPriceMonitor.simulatePriceDropForTest(applicationContext)
                        Log.i(TAG, "Background service test drop triggered: ${testDrop?.title}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in WishlistPriceDropService execution", e)
            } finally {
                stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.d(TAG, "WishlistPriceDropService destroyed")
    }

    companion object {
        private const val TAG = "WishlistPriceService"
        const val ACTION_CHECK_PRICES = "com.example.action.CHECK_WISHLIST_PRICES"
        const val ACTION_SIMULATE_TEST = "com.example.action.SIMULATE_PRICE_DROP"

        fun startCheckNow(context: Context) {
            val intent = Intent(context, WishlistPriceDropService::class.java).apply {
                action = ACTION_CHECK_PRICES
            }
            context.startService(intent)
        }

        fun startSimulateTest(context: Context) {
            val intent = Intent(context, WishlistPriceDropService::class.java).apply {
                action = ACTION_SIMULATE_TEST
            }
            context.startService(intent)
        }
    }
}
