package com.monkey453qw.phone.core

/** Pure helpers for dial strings, T9 lookup and display formatting. */
object PhoneNumber {
    private const val T9_MAP = "22233344455566677778889999"

    fun digitsOf(raw: String): String = raw.filter { it.isDigit() }

    /** Last ten digits, so +91 and local forms compare equal. */
    fun normalize(raw: String): String {
        val digits = digitsOf(raw)
        return if (digits.length > 10) digits.takeLast(10) else digits
    }

    fun t9For(text: String): String = buildString {
        for (ch in text.lowercase()) {
            when {
                ch in 'a'..'z' -> append(T9_MAP[ch - 'a'])
                ch in '0'..'9' -> append(ch)
            }
        }
    }

    fun formatForDisplay(raw: String): String {
        if (raw.isBlank()) return ""
        if (raw.any { it == '*' || it == '#' }) return raw
        val digits = digitsOf(raw)
        if (digits.isEmpty()) return raw
        if (raw.startsWith("+")) {
            if (digits.length == 12 && digits.startsWith("91")) {
                return "+91 ${digits.substring(2, 7)} ${digits.substring(7)}"
            }
            return "+" + digits.chunked(5).joinToString(" ")
        }
        return digits.chunked(5).joinToString(" ")
    }

    fun formatDuration(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0)
        return "${(safe / 60).toString().padStart(2, '0')}:${(safe % 60).toString().padStart(2, '0')}"
    }

    fun sanitizeForUri(raw: String): String =
        raw.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
}
