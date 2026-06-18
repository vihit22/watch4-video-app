package com.example.wearvideo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var player: ExoPlayer

    /**
     * Screen ON/OFF must be registered at runtime (manifest receivers for these were
     * disallowed from API 26). On screen-off we disable the video track so only audio
     * decodes; on screen-on we re-enable it. This is the core battery optimization.
     */
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> setVideoEnabled(false)
                Intent.ACTION_SCREEN_ON -> setVideoEnabled(true)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure the foreground MediaSessionService exists so playback survives screen-off.
        startService(Intent(this, PlaybackService::class.java))

        player = PlayerHolder.getPlayer(this)

        // Load a local file from the app's external files dir.
        // Push it with:
        //   adb push clip.mp4 /sdcard/Android/data/com.example.wearvideo/files/clip.mp4
        val clip = File(getExternalFilesDir(null), "clip.mp4")
        player.setMediaItem(MediaItem.fromUri(Uri.fromFile(clip)))
        player.prepare()
        player.playWhenReady = true

        registerReceiver(
            screenReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            }
        )

        setContent {
            VideoScreen(player)
        }
    }

    private fun setVideoEnabled(enabled: Boolean) {
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, /* disabled = */ !enabled)
            .build()
    }

    override fun onDestroy() {
        unregisterReceiver(screenReceiver)
        // Player release intentionally NOT here — it's owned app-wide. See CLAUDE.md TODO.
        super.onDestroy()
    }
}
