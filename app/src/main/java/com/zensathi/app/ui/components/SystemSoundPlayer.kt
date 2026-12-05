package com.example.studyzen.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import com.example.studyzen.ui.viewmodels.SoundPlayer

class SystemSoundPlayer : SoundPlayer {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
        } catch (_: Throwable) {}
    }

    override fun playChime() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 300)
        } catch (_: Throwable) {}
    }

    fun playExamAlertTone() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)
        } catch (_: Throwable) {
            playChime()
        }
    }

    override fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (_: Throwable) {}
    }
}
