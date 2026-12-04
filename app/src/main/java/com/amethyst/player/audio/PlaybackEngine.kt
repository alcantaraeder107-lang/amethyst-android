package com.amethyst.player.audio

import android.net.Uri

/**
 * Contract exposed to the AMETHYST app layer.
 * UI components should use this contract instead of depending on ExoPlayer.
 */
interface PlaybackEngine {
    fun setMedia(uri: Uri)
    fun setEventListener(listener: (String) -> Unit)
    fun play()
    fun pause()
    fun stop()
    fun release()
}
