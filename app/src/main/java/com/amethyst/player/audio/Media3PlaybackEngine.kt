package com.amethyst.player.audio

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Media3 playback adapter with temporary diagnostics for the first device test.
 * This baseline does not claim bit-perfect or guaranteed high-resolution output.
 */
class Media3PlaybackEngine(context: Context) : PlaybackEngine {
    private val player = ExoPlayer.Builder(context.applicationContext).build()
    private var eventListener: ((String) -> Unit)? = null

    init {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val message = when (playbackState) {
                    Player.STATE_IDLE -> "Estado do player: IDLE."
                    Player.STATE_BUFFERING -> "Estado do player: BUFFERING."
                    Player.STATE_READY -> "Estado do player: READY."
                    Player.STATE_ENDED -> "A faixa chegou ao fim (ENDED)."
                    else -> "Estado do player: desconhecido."
                }
                Log.d(TAG, message)
                eventListener?.invoke(message)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                val message = if (isPlaying) {
                    "O áudio está tocando."
                } else {
                    "O player não está reproduzindo neste momento."
                }
                Log.d(TAG, message)
                eventListener?.invoke(message)
            }

            override fun onPlayerError(error: PlaybackException) {
                val message = "Falha de reprodução: ${error.errorCodeName} - ${error.message ?: "sem detalhes"}"
                Log.e(TAG, message, error)
                eventListener?.invoke(message)
            }
        })
    }

    override fun setEventListener(listener: (String) -> Unit) {
        eventListener = listener
    }

    override fun setMedia(uri: Uri) {
        Log.d(TAG, "Carregando mídia: $uri")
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
        eventListener = null
    }

    private companion object {
        const val TAG = "AMETHYST_PLAYER"
    }
}
