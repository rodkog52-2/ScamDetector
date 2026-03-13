package com.scamdetector.sms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.scamdetector.detector.ScamResult

object NotificationHelper {

    private const val CHANNEL_ID = "scam_alerts"
    private const val CHANNEL_NAME = "Scam Alerts"

    fun showScamAlert(context: Context, messageBody: String, result: ScamResult) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel (required for API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when a potential scam message is detected"
            }
            manager.createNotificationChannel(channel)
        }

        val preview = if (messageBody.length > 100) messageBody.take(100) + "…" else messageBody

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Scam Alert — ${result.riskLevel.label}")
            .setContentText(preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Risk: ${result.riskLevel.label} (${(result.confidence * 100).toInt()}%)\n\n" +
                result.reasons.joinToString("\n") { "• $it" } +
                "\n\nMessage: $preview"
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
