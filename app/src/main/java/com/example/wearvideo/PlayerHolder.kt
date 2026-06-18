package com.example.wearvideo

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer

/**
 * App-scoped single ExoPlayer instance — the single source of truth for playback.
 *
 * Both PlaybackService (for the MediaSession) and the UI (for the video surface) use
 * THIS same instance. The session handles foreground/notification/system-controls;
 * the UI attaches its SurfaceView directly to this player.
 *
 * NOTE: lifecycle ownership is intentionally simple here — see CLAUDE.md TODO.
 */
object PlayerHolder {

    private var player: ExoPlayer? = null

    fun getPlayer(context: Context): ExoPlayer =
        player ?: build(context.applicationContext).also { player = it }

    private fun build(appContext: Context): ExoPlayer {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        return ExoPlayer.Builder(appContext)
            // handleAudioFocus = true: duck/pause correctly around other audio.
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            // Pause when audio "becomes noisy" (e.g. BT disconnects). Optional for speaker use.
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    fun release() {
        player?.release()
        player = null
    }
}
