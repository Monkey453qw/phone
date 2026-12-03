package com.monkey453qw.phone.core

import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Small in-memory ring buffer so diagnostics never depend on logcat access. */
object LogBuffer {
    private const val MAX_LINES = 250
    private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
    private val lines = ArrayDeque<String>()

    fun log(tag: String, message: String) {
        synchronized(this) {
            if (lines.size >= MAX_LINES) lines.removeFirst()
            lines.addLast("${LocalTime.now().format(formatter)} [$tag] $message")
        }
    }

    fun dump(): String = synchronized(this) { lines.joinToString("\n") }

    fun clear() {
        synchronized(this) { lines.clear() }
    }
}
