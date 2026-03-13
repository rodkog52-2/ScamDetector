package com.scamdetector.detector

/**
 * Result of analyzing a message for scam indicators.
 */
data class ScamResult(
    val isScam: Boolean,
    val confidence: Float,       // 0.0 to 1.0
    val reasons: List<String>,
    val originalMessage: String
) {
    val riskLevel: RiskLevel
        get() = when {
            confidence >= 0.7f -> RiskLevel.HIGH
            confidence >= 0.4f -> RiskLevel.MEDIUM
            confidence > 0f    -> RiskLevel.LOW
            else               -> RiskLevel.SAFE
        }
}

enum class RiskLevel(val label: String) {
    SAFE("Safe"),
    LOW("Low Risk"),
    MEDIUM("Medium Risk"),
    HIGH("High Risk")
}
