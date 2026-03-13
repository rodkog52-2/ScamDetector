package com.scamdetector.ui

import android.app.Application
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scamdetector.ScamDetectorApp
import com.scamdetector.data.ScanEntry
import com.scamdetector.detector.RiskLevel
import com.scamdetector.detector.ScamDetector
import com.scamdetector.detector.ScamResult
import kotlinx.coroutines.launch

@Composable
fun ScanScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as ScamDetectorApp
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var inputText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ScamResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Paste a message or email below to check if it's a scam:",
            style = MaterialTheme.typography.bodyLarge
        )

        OutlinedTextField(
            value = inputText,
            onValueChange = {
                inputText = it
                result = null
            },
            label = { Text("Message or email content") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp),
            maxLines = 15
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Paste from clipboard
            OutlinedButton(
                onClick = {
                    clipboardManager.getText()?.let { inputText = it.text }
                }
            ) {
                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Paste")
            }

            // Scan button
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val scanResult = ScamDetector.analyze(inputText)
                        result = scanResult
                        // Save to history
                        scope.launch {
                            app.database.scanDao().insert(
                                ScanEntry(
                                    message = inputText.take(500),
                                    isScam = scanResult.isScam,
                                    confidence = scanResult.confidence,
                                    riskLevel = scanResult.riskLevel.label,
                                    reasons = scanResult.reasons.joinToString("; "),
                                    source = "manual"
                                )
                            )
                        }
                    }
                },
                enabled = inputText.isNotBlank()
            ) {
                Text("Scan for Scam")
            }

            // Clear
            if (inputText.isNotBlank()) {
                TextButton(onClick = {
                    inputText = ""
                    result = null
                }) {
                    Text("Clear")
                }
            }
        }

        // --- Results ---
        result?.let { res ->
            ResultCard(res)
        }
    }
}

@Composable
fun ResultCard(result: ScamResult) {
    val bgColor by animateColorAsState(
        targetValue = when (result.riskLevel) {
            RiskLevel.SAFE -> Color(0xFFE8F5E9)
            RiskLevel.LOW -> Color(0xFFFFF8E1)
            RiskLevel.MEDIUM -> Color(0xFFFFF3E0)
            RiskLevel.HIGH -> Color(0xFFFFEBEE)
        },
        label = "resultBg"
    )
    val accentColor = when (result.riskLevel) {
        RiskLevel.SAFE -> Color(0xFF2E7D32)
        RiskLevel.LOW -> Color(0xFFF9A825)
        RiskLevel.MEDIUM -> Color(0xFFEF6C00)
        RiskLevel.HIGH -> Color(0xFFC62828)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (result.isScam) Icons.Default.Warning else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (result.isScam) "Potential Scam Detected!" else "Looks Safe",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            Text(
                "Risk Level: ${result.riskLevel.label}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            LinearProgressIndicator(
                progress = { result.confidence },
                modifier = Modifier.fillMaxWidth(),
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.2f)
            )

            Text(
                "Confidence: ${(result.confidence * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall
            )

            if (result.reasons.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Reasons:", fontWeight = FontWeight.SemiBold)
                result.reasons.forEach { reason ->
                    Text("• $reason", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
