package com.monkey453qw.phone.core

import android.media.AudioManager
import android.media.ToneGenerator

/** DTMF feedback for the keypad. Released with the screen. */
class TonePlayer {
    private var generator: ToneGenerator? = null

    fun play(key: Char) {
        val tone = toneFor(key) ?: return
        val player = generator ?: runCatching {
            ToneGenerator(AudioManager.STREAM_DTMF, 70)
        }.getOrNull()?.also { generator = it } ?: return
        runCatching { player.startTone(tone, 120) }
    }

    fun release() {
        runCatching { generator?.release() }
        generator = null
    }

    private fun toneFor(key: Char): Int? = when (key) {
        '1' -> ToneGenerator.TONE_DTMF_1
        '2' -> ToneGenerator.TONE_DTMF_2
        '3' -> ToneGenerator.TONE_DTMF_3
        '4' -> ToneGenerator.TONE_DTMF_4
        '5' -> ToneGenerator.TONE_DTMF_5
        '6' -> ToneGenerator.TONE_DTMF_6
        '7' -> ToneGenerator.TONE_DTMF_7
        '8' -> ToneGenerator.TONE_DTMF_8
        '9' -> ToneGenerator.TONE_DTMF_9
        '0' -> ToneGenerator.TONE_DTMF_0
        '*' -> ToneGenerator.TONE_DTMF_S
        '#' -> ToneGenerator.TONE_DTMF_P
        else -> null
    }
}
