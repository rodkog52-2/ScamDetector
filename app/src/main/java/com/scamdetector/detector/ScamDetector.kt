package com.scamdetector.detector

/**
 * On-device keyword and pattern-based scam detector.
 * No network calls — runs entirely on device for the MVP.
 */
object ScamDetector {

    fun analyze(message: String): ScamResult {
        val lower = message.lowercase()
        val matchedReasons = mutableListOf<String>()
        var score = 0f

        // --- 1. Urgency keywords ---
        val urgencyKeywords = listOf(
            "act now", "urgent", "immediately", "expire", "limited time",
            "hurry", "don't delay", "right away", "asap", "final notice",
            "last chance", "deadline", "within 24 hours", "within 48 hours"
        )
        val urgencyHits = urgencyKeywords.count { lower.contains(it) }
        if (urgencyHits > 0) {
            score += 0.15f * urgencyHits.coerceAtMost(3)
            matchedReasons.add("Urgency language detected ($urgencyHits match${if (urgencyHits > 1) "es" else ""})")
        }

        // --- 2. Financial / prize bait ---
        val financialKeywords = listOf(
            "won a prize", "you have won", "congratulations you've won",
            "free money", "cash prize", "lottery", "million dollars",
            "bitcoin giveaway", "crypto giveaway", "inheritance",
            "unclaimed funds", "tax refund", "wire transfer"
        )
        val financialHits = financialKeywords.count { lower.contains(it) }
        if (financialHits > 0) {
            score += 0.25f * financialHits.coerceAtMost(2)
            matchedReasons.add("Financial bait or prize language")
        }

        // --- 3. Credential / info phishing ---
        val phishingKeywords = listOf(
            "verify your account", "confirm your identity", "update your payment",
            "social security", "ssn", "bank account number", "credit card number",
            "login credentials", "reset your password", "verify your email",
            "confirm your details", "personal information"
        )
        val phishingHits = phishingKeywords.count { lower.contains(it) }
        if (phishingHits > 0) {
            score += 0.2f * phishingHits.coerceAtMost(2)
            matchedReasons.add("Requests for personal/financial information")
        }

        // --- 4. Suspicious links ---
        val suspiciousLinkPatterns = listOf(
            Regex("""https?://bit\.ly/\S+"""),
            Regex("""https?://tinyurl\.com/\S+"""),
            Regex("""https?://\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}"""),
            Regex("""https?://[a-z0-9-]+\.(xyz|top|click|buzz|gq|ml|tk|cf|ga)/"""),
        )
        val linkHits = suspiciousLinkPatterns.count { it.containsMatchIn(lower) }
        if (linkHits > 0) {
            score += 0.2f * linkHits.coerceAtMost(2)
            matchedReasons.add("Suspicious or shortened links detected")
        }

        // --- 5. Impersonation cues ---
        val impersonationKeywords = listOf(
            "irs", "hmrc", "amazon security", "apple support",
            "microsoft support", "paypal team", "bank of america",
            "wells fargo security", "google security alert",
            "whatsapp team", "facebook security"
        )
        val impersonationHits = impersonationKeywords.count { lower.contains(it) }
        if (impersonationHits > 0) {
            score += 0.15f * impersonationHits.coerceAtMost(2)
            matchedReasons.add("Possible impersonation of a known organization")
        }

        // --- 6. Threat language ---
        val threatKeywords = listOf(
            "account will be closed", "account suspended", "legal action",
            "arrest warrant", "police", "you owe", "pay immediately",
            "failure to respond", "your account has been compromised"
        )
        val threatHits = threatKeywords.count { lower.contains(it) }
        if (threatHits > 0) {
            score += 0.15f * threatHits.coerceAtMost(2)
            matchedReasons.add("Threatening or scare-tactic language")
        }

        // --- 7. Too-good-to-be-true ---
        val tgtbtKeywords = listOf(
            "100% free", "no cost", "guaranteed", "risk-free",
            "double your", "earn money fast", "work from home",
            "make money online", "get rich quick"
        )
        val tgtbtHits = tgtbtKeywords.count { lower.contains(it) }
        if (tgtbtHits > 0) {
            score += 0.1f * tgtbtHits.coerceAtMost(2)
            matchedReasons.add("Too-good-to-be-true promises")
        }

        val finalScore = score.coerceIn(0f, 1f)

        return ScamResult(
            isScam = finalScore >= 0.3f,
            confidence = finalScore,
            reasons = matchedReasons,
            originalMessage = message
        )
    }
}
