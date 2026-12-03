package com.example.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object WishlistNotificationHelper {

    const val CHANNEL_ID = "wishlist_price_drops"
    const val CHANNEL_NAME = "Wishlist Price Drops"
    const val CHANNEL_DESC = "Notifications when your wishlisted games drop in price or hit all-time lows"
    private const val TAG = "WishlistNotification"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableLights(true)
                lightColor = 0xFF00FFCC.toInt()
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 150, 250)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun sendPriceDropNotification(
        context: Context,
        gameId: String,
        gameTitle: String,
        currentPrice: Double,
        previousPrice: Double,
        originalPrice: Double,
        discountPercent: Int,
        targetAlertPrice: Double,
        storeUrl: String = "",
        isAllTimeLow: Boolean = false
    ) {
        createNotificationChannel(context)

        // Check POST_NOTIFICATIONS permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                Log.w(TAG, "POST_NOTIFICATIONS permission not granted. Skipping notification.")
                return
            }
        }

        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_GAME_ID", gameId)
            putExtra("EXTRA_NAVIGATE_TO", "wishlist")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            gameId.hashCode(),
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priceStr = String.format("$%.2f", currentPrice)
        val prevStr = String.format("$%.2f", previousPrice)
        val origStr = String.format("$%.2f", originalPrice)
        val targetStr = String.format("$%.2f", targetAlertPrice)

        val title = if (isAllTimeLow) {
            "⚡ ALL-TIME LOW: $gameTitle"
        } else {
            "🔥 PRICE DROP: $gameTitle"
        }

        val shortMessage = "Dropped to $priceStr (-$discountPercent% off, was $prevStr)!"
        val bigMessage = buildString {
            append("$gameTitle is now $priceStr (original: $origStr). ")
            if (previousPrice > currentPrice) {
                val savings = previousPrice - currentPrice
                append("Save an extra ${String.format("$%.2f", savings)} from previous price! ")
            }
            if (targetAlertPrice > 0 && currentPrice <= targetAlertPrice) {
                append("Met your target alert threshold of $targetStr! ")
            }
            if (isAllTimeLow) {
                append("THIS IS AN ALL-TIME LOWEST PRICE RECORD.")
            }
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(title)
            .setContentText(shortMessage)
            .setSubText("PRICE RADAR")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .bigText(bigMessage)
                    .setSummaryText("Price Alert Triggered")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setColor(0xFF00FFCC.toInt()) // CyberNeonCyan
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        // Add action button to open store directly if URL is present
        if (storeUrl.isNotBlank()) {
            val storeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(storeUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val storePendingIntent = PendingIntent.getActivity(
                context,
                (gameId + "_store").hashCode(),
                storeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val storeLabel = if (storeUrl.contains("steampowered.com")) "Open Steam" else "Open Store"
            builder.addAction(android.R.drawable.ic_menu_view, storeLabel, storePendingIntent)
        }

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(gameId.hashCode(), builder.build())
            Log.d(TAG, "Dispatched price drop notification for $gameTitle ($gameId)")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException sending notification", e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send notification", e)
        }
    }
}
