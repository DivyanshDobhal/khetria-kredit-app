package com.kshetrakredit.app.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class AudioTtsHelper(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            tts?.language = Locale.ENGLISH
        }
    }

    fun speak(text: String, isHindi: Boolean = false) {
        if (!isInitialized || tts == null) return

        val locale = Locale.Builder()
            .setLanguage(if (isHindi) "hi" else "en")
            .setRegion("IN")
            .build()
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "KshetraTTS")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
