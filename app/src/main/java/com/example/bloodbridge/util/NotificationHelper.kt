package com.example.bloodbridge.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.bloodbridge.R
import android.Manifest

object NotificationHelper {

    private const val CHANNEL_ID = "blood_bridge_channel_01"
    private const val CHANNEL_NAME = "Emergency Alerts"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Notifications for Blood Requests and SOS Alerts"
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(context: Context, title: String, message: String) {
        showDetailedNotification(context, title, message, null)
    }

    fun showDetailedNotification(
        context: Context, 
        title: String, 
        message: String,
        data: com.example.bloodbridge.model.NotificationData?
    ) {
        // Check for permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        // Create Intent
        val intent = android.content.Intent(context, com.example.bloodbridge.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            if (data != null) {
                // Pass data keys that MainActivity/LoginScreen will look for
                putExtra("REQUEST_ID", data.requestId)
                putExtra("BLOOD_GROUP", data.bloodGroup)
                putExtra("HOSPITAL", data.hospital)
                putExtra("LOCATION", data.location)
                putExtra("URGENCY", if (data.type == "SOS") "Emergency" else "Normal")
                putExtra("MESSAGE", data.message)
                
                // Add specific extra to signal it's a deep link
                putExtra("IS_DEEP_LINK", true)
            }
        }

        val pendingIntent: android.app.PendingIntent = android.app.PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert) // Ideally use app icon
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
}
