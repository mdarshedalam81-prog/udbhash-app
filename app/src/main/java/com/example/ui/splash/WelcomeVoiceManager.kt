package com.example.ui.splash

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.R
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages the premium Bengali Voice Welcome System for the UDBHASH Splash Screen.
 *
 * Requirements satisfied:
 * 1. Speaks: "উদ্ভাস আমার নাম। উজানগ্রাম মাধ্যমিক বিদ্যালয়ে আপনাকে স্বাগতম।"
 * 2. Natural, melodic, professional Bengali pronunciation (0.93x rate, 1.03x pitch).
 * 3. Plays once per application session (guarded by session flag).
 * 4. Dual-engine: Android TextToSpeech with Bengali voice detection, with seamless
 *    pre-bundled raw audio fallback (res/raw/welcome_voice.mp3) if TTS is unavailable.
 * 5. Sound On/Off control and clean resource release.
 */
class WelcomeVoiceManager(
    private val context: Context
) {
    private var textToSpeech: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private val isDisposed = AtomicBoolean(false)
    private var activeCompletionCallback: (() -> Unit)? = null

    companion object {
        private const val TAG = "WelcomeVoiceManager"
        const val WELCOME_MESSAGE_BN = "উদ্ভাস আমার নাম। উজানগ্রাম মাধ্যমিক বিদ্যালয়ে আপনাকে স্বাগতম।"
        private const val UTTERANCE_ID = "udbhash_welcome_speech_id"

        /**
         * Global guard ensuring the welcome voice plays only once per app launch session.
         */
        @Volatile
        var hasPlayedInSession: Boolean = false
            internal set

        fun resetSessionForTesting() {
            hasPlayedInSession = false
        }
    }

    /**
     * Initiates the welcome voice.
     *
     * @param isVoiceEnabled Whether sound/voice is enabled by user preference
     * @param onStart Callback invoked when speech/audio starts
     * @param onCompletion Callback invoked when voice finishes playing or fails gracefully
     */
    fun playWelcomeVoice(
        isVoiceEnabled: Boolean,
        onStart: () -> Unit = {},
        onCompletion: () -> Unit
    ) {
        if (!isVoiceEnabled || hasPlayedInSession || isDisposed.get()) {
            onCompletion()
            return
        }

        hasPlayedInSession = true
        activeCompletionCallback = onCompletion

        try {
            textToSpeech = TextToSpeech(context.applicationContext) { status ->
                if (isDisposed.get()) return@TextToSpeech

                if (status == TextToSpeech.SUCCESS) {
                    val tts = textToSpeech
                    if (tts != null) {
                        val configured = configureBengaliVoice(tts)
                        if (configured) {
                            speakWithTts(tts, onStart)
                            return@TextToSpeech
                        }
                    }
                }
                Log.i(TAG, "TTS Bengali unavailable or not ready. Falling back to pre-bundled high-quality Bengali audio.")
                playFallbackAudio(onStart)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error initializing TextToSpeech: ${e.message}. Using fallback audio.")
            playFallbackAudio(onStart)
        }
    }

    private fun configureBengaliVoice(tts: TextToSpeech): Boolean {
        val candidateLocales = listOf(
            Locale.forLanguageTag("bn-BD"),
            Locale("bn", "BD"),
            Locale.forLanguageTag("bn-IN"),
            Locale("bn", "IN"),
            Locale("bn")
        )

        var selectedLocale: Locale? = null
        for (locale in candidateLocales) {
            val availability = tts.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                val setResult = tts.setLanguage(locale)
                if (setResult >= TextToSpeech.LANG_AVAILABLE) {
                    selectedLocale = locale
                    break
                }
            }
        }

        if (selectedLocale == null) {
            return false
        }

        try {
            val voices: Set<Voice>? = tts.voices
            if (!voices.isNullOrEmpty()) {
                val bengaliVoice = voices.firstOrNull { voice ->
                    val name = voice.name.lowercase(Locale.ROOT)
                    voice.locale.language == "bn" &&
                            !voice.isNetworkConnectionRequired &&
                            (name.contains("female") || name.contains("sweet") || name.contains("local"))
                } ?: voices.firstOrNull { it.locale.language == "bn" }

                if (bengaliVoice != null) {
                    tts.voice = bengaliVoice
                }
            }
        } catch (_: Exception) {}

        // Natural, sweet, clear Bengali pacing and pitch
        tts.setSpeechRate(0.93f)
        tts.setPitch(1.03f)

        return true
    }

    private fun speakWithTts(tts: TextToSpeech, onStart: () -> Unit) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onStart()
            }

            override fun onDone(utteranceId: String?) {
                dispatchCompletion()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                Log.w(TAG, "TTS utterance error. Playing bundled audio fallback.")
                playFallbackAudio(onStart)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.w(TAG, "TTS error code: $errorCode. Playing bundled audio fallback.")
                playFallbackAudio(onStart)
            }
        })

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }

        val result = tts.speak(
            WELCOME_MESSAGE_BN,
            TextToSpeech.QUEUE_FLUSH,
            params,
            UTTERANCE_ID
        )

        if (result != TextToSpeech.SUCCESS) {
            Log.w(TAG, "tts.speak returned $result. Playing fallback audio.")
            playFallbackAudio(onStart)
        }
    }

    private fun playFallbackAudio(onStart: () -> Unit) {
        if (isDisposed.get()) return

        try {
            val mp = MediaPlayer.create(context.applicationContext, R.raw.welcome_voice)
            if (mp == null) {
                Log.w(TAG, "Raw welcome_voice resource could not be loaded into MediaPlayer.")
                dispatchCompletion()
                return
            }
            mediaPlayer = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .build()
            )
            mp.setOnCompletionListener {
                releaseMediaPlayer()
                dispatchCompletion()
            }
            mp.setOnErrorListener { _, what, extra ->
                Log.w(TAG, "MediaPlayer error: what=$what, extra=$extra")
                releaseMediaPlayer()
                dispatchCompletion()
                true
            }
            mp.start()
            onStart()
        } catch (e: Exception) {
            Log.e(TAG, "Error playing fallback raw audio", e)
            releaseMediaPlayer()
            dispatchCompletion()
        }
    }

    private fun dispatchCompletion() {
        val cb = activeCompletionCallback
        activeCompletionCallback = null
        cb?.invoke()
    }

    fun stop() {
        try {
            textToSpeech?.stop()
        } catch (_: Exception) {}
        releaseMediaPlayer()
        dispatchCompletion()
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    fun release() {
        isDisposed.set(true)
        activeCompletionCallback = null
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (_: Exception) {}
        textToSpeech = null
        releaseMediaPlayer()
    }
}
