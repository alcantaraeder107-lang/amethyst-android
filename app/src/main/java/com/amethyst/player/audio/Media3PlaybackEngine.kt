package com.amethyst.player.audio

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

/**
 * Initial playback adapter using AndroidX Media3 ExoPlayer.
 *
 * This baseline does not claim bit-perfect output or guaranteed
 * high-resolution output. Those require device and route validation.
 */
class Media3PlaybackEngine(context: Context) : PlaybackEngine {
    private val player = ExoPlayer.Builder(context.applicationContext).build()

    override fun setMedia(uri: Uri) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
    }

    override fun play() {
        player.play()
    }

    override fun pause() {
        player.pause()
    }

    override fun stop() {
        player.stop()
    }

    override fun release() {
        player.release()
    }
}
