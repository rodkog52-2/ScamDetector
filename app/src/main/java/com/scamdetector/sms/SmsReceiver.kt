package com.scamdetector.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.scamdetector.ScamDetectorApp
import com.scamdetector.data.ScanEntry
import com.scamdetector.detector.ScamDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val fullBody = messages.joinToString("") { it.messageBody ?: "" }

        if (fullBody.isBlank()) return

        val result = ScamDetector.analyze(fullBody)

        // Save to database
        val app = context.applicationContext as? ScamDetectorApp ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.database.scanDao().insert(
                    ScanEntry(
                        message = fullBody.take(500),
                        isScam = result.isScam,
                        confidence = result.confidence,
                        riskLevel = result.riskLevel.label,
                        reasons = result.reasons.joinToString("; "),
                        source = "sms"
                    )
                )

                // Show notification if scam detected
                if (result.isScam) {
                    NotificationHelper.showScamAlert(context, fullBody, result)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
