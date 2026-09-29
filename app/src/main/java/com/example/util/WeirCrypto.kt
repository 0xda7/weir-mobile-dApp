package com.example.util

import java.security.MessageDigest

object WeirCrypto {
    /**
     * Exact content digest hashing algorithm used by weir.social:
     * sha256("${preview.length}:${preview}${text.length}:${text}")
     */
    fun computeContentDigest(preview: String, text: String): String {
        val payload = "${preview.length}:$preview${text.length}:$text"
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(payload.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Format Sui MIST to human-readable SUI string (1 SUI = 1,000,000,000 MIST)
     */
    fun mistToSui(mist: Long): Double {
        return mist.toDouble() / 1_000_000_000.0
    }

    fun formatSui(mist: Long): String {
        val sui = mistToSui(mist)
        return if (sui < 0.001 && sui > 0) {
            String.format("%.6f SUI", sui)
        } else {
            String.format("%.3f SUI", sui)
        }
    }

    /**
     * Truncate long 64-char hex Sui address for safe UI display
     */
    fun truncateAddress(address: String): String {
        if (address.length <= 14) return address
        val prefix = if (address.startsWith("0x")) address.take(8) else "0x" + address.take(6)
        val suffix = address.takeLast(6)
        return "$prefix...$suffix"
    }

    /**
     * Generates simulated Sui Intent signature for PTB validation
     */
    fun generateSuiSignature(address: String, actionKind: String, timestampMs: Long): String {
        val raw = "SuiIntent::$address::$actionKind::$timestampMs"
        val md = MessageDigest.getInstance("SHA-256")
        val signatureBytes = md.digest(raw.toByteArray())
        return "0x" + signatureBytes.joinToString("") { "%02x".format(it) }
    }
}
