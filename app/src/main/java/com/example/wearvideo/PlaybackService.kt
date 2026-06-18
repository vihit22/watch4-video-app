package com.example.wearvideo

import android.content.Intent
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Foreground media service. Wraps the shared ExoPlayer in a MediaSession so playback
 * survives the screen turning off and the system can show media controls.
 *
 * Media3 manages the foreground-service + notification lifecycle while the player is
 * playing — we just provide the session.
 */
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = PlayerHolder.getPlayer(this)
        mediaSession = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        // If the user swipes the app away and nothing is playing, stop the service.
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        // Release only the session here. The shared player is owned app-wide and may
        // still be used by the UI — see CLAUDE.md TODO on ownership.
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }
}
