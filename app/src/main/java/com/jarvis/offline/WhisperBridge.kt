package com.jarvis.offline

import android.content.Context
import dev.ffmpegkit.maintained.whisper.Whisper
import dev.ffmpegkit.maintained.whisper.WhisperConfig
import dev.ffmpegkit.maintained.whisper.WhisperModel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.Dispatchers

object WhisperBridge {
    @Volatile private var model: WhisperModel? = null

    @Synchronized
    fun initialize(context: Context, modelPath: String) {
        if (model != null) return
        model = runBlocking(Dispatchers.IO) {
            Whisper.loadModel(context.applicationContext, modelPath)
        }
    }

    fun transcribe(audioPath: String): String {
        val current = model ?: throw IllegalStateException("Whisper n'est pas initialisé")
        return runBlocking(Dispatchers.IO) {
            Whisper.transcribe(current, audioPath, WhisperConfig(language = "fr")).text.trim()
        }
    }

    @Synchronized
    fun release() {
        model?.let { Whisper.releaseModel(it) }
        model = null
    }
}
