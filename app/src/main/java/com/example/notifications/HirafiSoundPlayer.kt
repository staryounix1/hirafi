package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.R
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Short in-app feedback sounds (tap / success / error) played through SoundPool so they stay
 * low latency and never block the UI thread. Respects the user's sound switch.
 */
object HirafiSoundPlayer {

    enum class UiSound { CLICK, SUCCESS, ERROR }

    @Volatile
    var enabled: Boolean = true

    private val loaded = AtomicBoolean(false)
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<UiSound, Int>()

    fun play(context: Context, sound: UiSound) {
        if (!enabled) return
        val pool = ensurePool(context) ?: return
        val id = soundIds[sound] ?: return
        pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    private fun ensurePool(context: Context): SoundPool? {
        if (loaded.get()) return soundPool
        synchronized(this) {
            if (loaded.get()) return soundPool
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attributes)
                .build()
            val appContext = context.applicationContext
            soundIds[UiSound.CLICK] = pool.load(appContext, R.raw.ui_click, 1)
            soundIds[UiSound.SUCCESS] = pool.load(appContext, R.raw.ui_success, 1)
            soundIds[UiSound.ERROR] = pool.load(appContext, R.raw.ui_error, 1)
            soundPool = pool
            loaded.set(true)
            return pool
        }
    }
}
