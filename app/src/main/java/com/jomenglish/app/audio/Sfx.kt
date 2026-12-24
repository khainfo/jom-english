package com.jomenglish.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.jomenglish.app.R

/** Short game sounds, made by tools/fun-sounds. */
enum class Fx(val res: Int) {
    CORRECT(R.raw.fx_correct),
    WRONG(R.raw.fx_wrong),
    POP(R.raw.fx_pop),
    FLIP(R.raw.fx_flip),
    FANFARE(R.raw.fx_fanfare),
    GIFT(R.raw.fx_gift),
    NEXT(R.raw.fx_next),
}

/** Plays [Fx] sounds, quieter than the voice. Parents can turn them off ([enabled]). */
class Sfx(context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build(),
    ).build()
    private val ids = Fx.entries.associateWith { pool.load(context.applicationContext, it.res, 1) }

    var enabled = true

    /** [pitch] above 1 is higher: a run of right answers climbs the scale. */
    fun play(fx: Fx, pitch: Float = 1f) {
        if (enabled) pool.play(ids.getValue(fx), 0.5f, 0.5f, 1, 0, pitch)
    }

    fun release() = pool.release()
}
