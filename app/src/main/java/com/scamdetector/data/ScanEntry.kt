package com.scamdetector.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val message: String,
    val isScam: Boolean,
    val confidence: Float,
    val riskLevel: String,
    val reasons: String,       // comma-joined
    val source: String,        // "sms", "manual", "email"
    val timestamp: Long = System.currentTimeMillis()
)
