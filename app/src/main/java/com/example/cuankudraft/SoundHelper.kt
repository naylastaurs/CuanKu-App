package com.example.cuankudraft

import android.media.AudioManager
import android.media.ToneGenerator
import java.util.concurrent.Executors

object SoundHelper {
    private val executor = Executors.newSingleThreadExecutor()

    // Mainkan nada sukses singkat
    fun playSuccessSound() {
        executor.execute {
            var toneGen: ToneGenerator? = null
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, ToneGenerator.MAX_VOLUME)
                toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 150)
                Thread.sleep(160)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try {
                    toneGen?.release()
                } catch (_: Exception) {}
            }
        }
    }

    // Mainkan nada peringatan/error singkat
    fun playErrorSound() {
        executor.execute {
            var toneGen: ToneGenerator? = null
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, ToneGenerator.MAX_VOLUME)
                toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 200)
                Thread.sleep(210)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try {
                    toneGen?.release()
                } catch (_: Exception) {}
            }
        }
    }
}
