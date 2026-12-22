package com.siuuunotifier.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.speech.tts.TextToSpeech
import java.util.Locale

class CelebrationSoundManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setPitch(0.75f)
                tts?.setSpeechRate(0.88f)
                ttsReady = true
            }
        }
    }

    fun playCelebrationSound() {
        if (!PreferencesStore.isSoundEnabled(context)) return

        // Respect Silent / Vibrate modes
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        val customUri = PreferencesStore.getCustomSoundUri(context)
        if (!customUri.isNullOrBlank()) {
            playUri(Uri.parse(customUri))
            return
        }

        // Optional built-in raw file fallback (if you drop res/raw/siuuu.mp3 in)
        val rawId = context.resources.getIdentifier("siuuu", "raw", context.packageName)
        if (rawId != 0) {
            playRaw(rawId)
            return
        }

        // Fallback spoken shout so it works immediately with zero extra files
        if (ttsReady) {
            tts?.speak("Siuuuuuuuu!", TextToSpeech.QUEUE_FLUSH, null, "siuuu_shout")
        }
    }

    private fun playUri(uri: Uri) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                setOnCompletionListener { it.release() }
                prepare()
                start()
            }
        } catch (_: Exception) {
        }
    }

    private fun playRaw(resId: Int) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(context, resId)?.apply {
                setOnCompletionListener { it.release() }
                start()
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        tts?.shutdown()
        tts = null
    }
}
