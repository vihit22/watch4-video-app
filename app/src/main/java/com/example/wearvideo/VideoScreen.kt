package com.example.wearvideo

import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player

/**
 * Full-screen video surface.
 *
 * The SurfaceHolder callbacks attach the player's video output when the surface exists
 * and clear it when the surface is destroyed — which is what happens when the screen
 * sleeps. Combined with disabling the video track on screen-off (see MainActivity),
 * a dark screen decodes AUDIO ONLY, then video re-attaches on wake.
 */
@Composable
fun VideoScreen(player: Player, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            SurfaceView(ctx).apply {
                holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) {
                        player.setVideoSurface(holder.surface)
                    }

                    override fun surfaceChanged(h: SurfaceHolder, format: Int, w: Int, height: Int) {
                        // no-op
                    }

                    override fun surfaceDestroyed(holder: SurfaceHolder) {
                        player.clearVideoSurface()
                    }
                })
            }
        }
    )
}
