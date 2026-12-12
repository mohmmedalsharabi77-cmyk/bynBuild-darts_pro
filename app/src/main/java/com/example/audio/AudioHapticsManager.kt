package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R

class SoundManager(context: Context) {
    private val appContext = context.applicationContext

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val throwId = soundPool.load(appContext, R.raw.sfx_throw, 1)
    private val hitBoardId = soundPool.load(appContext, R.raw.sfx_hit_board, 1)
    private val hitWireId = soundPool.load(appContext, R.raw.sfx_hit_wire, 1)
    private val bullseyeId = soundPool.load(appContext, R.raw.sfx_bullseye, 1)
    private val bustId = soundPool.load(appContext, R.raw.sfx_bust, 1)
    private val winId = soundPool.load(appContext, R.raw.sfx_win, 1)
    private val loseId = soundPool.load(appContext, R.raw.sfx_lose, 1)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var volume: Float = 0.85f

    fun playThrow() = play(throwId, 0.85f)
    fun playHitBoard(nearWire: Boolean) {
        play(hitBoardId, 1.0f)
        if (nearWire) play(hitWireId, 0.7f)
    }
    fun playBullseye() = play(bullseyeId, 1.0f)
    fun playBust() = play(bustId, 0.95f)
    fun playWin() = play(winId, 1.0f)
    fun playLose() = play(loseId, 0.9f)

    private fun play(soundId: Int, gain: Float) {
        if (!soundEnabled || volume <= 0.01f) return
        val v = (volume * gain).coerceIn(0f, 1f)
        soundPool.play(soundId, v, v, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}

class HapticsManager(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    var vibrationEnabled: Boolean = true

    fun vibrateImpact(isHighValue: Boolean) {
        if (!vibrationEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val duration = if (isHighValue) 42L else 22L
            val amplitude = if (isHighValue) 210 else 130
            vib.vibrate(VibrationEffect.createOneShot(duration, amplitude))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(if (isHighValue) 40L else 20L)
        }
    }

    fun vibrateBullseye() {
        if (!vibrationEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 35, 45, 65),
                    intArrayOf(0, 180, 0, 255),
                    -1
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(80L)
        }
    }

    fun vibrateBust() {
        if (!vibrationEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 55, 60, 55),
                    intArrayOf(0, 200, 0, 200),
                    -1
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(110L)
        }
    }
}
