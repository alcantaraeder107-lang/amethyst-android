package com.amethyst.player.audio

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Media3 playback adapter with detailed state diagnostics.
 * No claim of bit-perfect or guaranteed high-resolution output is made.
 */
class Media3PlaybackEngine(context: Context) : PlaybackEngine {
    private val player = ExoPlayer.Builder(context.applicationContext).build()
    private var eventListener: ((String) -> Unit)? = null

    init {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                report("STATE_CHANGED: ${stateName(playbackState)}")
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                report("IS_PLAYING_CHANGED: $isPlaying")
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                report("PLAY_WHEN_READY_CHANGED: value=$playWhenReady reason=${playWhenReadyReason(reason)}")
            }

            override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                report("SUPPRESSION_CHANGED: $playbackSuppressionReason")
            }

            override fun onPlayerError(error: PlaybackException) {
                val message = "PLAYER_ERROR: ${error.errorCodeName} - ${error.message ?: "sem detalhes"}"
                Log.e(TAG, message, error)
                eventListener?.invoke(message)
            }

            override fun onEvents(player: Player, events: Player.Events) {
                report(
                    "SNAPSHOT: state=${stateName(player.playbackState)}, " +
                        "playWhenReady=${player.playWhenReady}, isPlaying=${player.isPlaying}, " +
                        "suppression=${player.playbackSuppressionReason}, " +
                        "positionMs=${player.currentPosition}"
                )
            }
        })
    }

    private fun report(message: String) {
        Log.i(TAG, message)
        eventListener?.invoke(message)
    }

    private fun stateName(state: Int): String = when (state) {
        Player.STATE_IDLE -> "IDLE"
        Player.STATE_BUFFERING -> "BUFFERING"
        Player.STATE_READY -> "READY"
        Player.STATE_ENDED -> "ENDED"
        else -> "UNKNOWN"
    }

    private fun playWhenReadyReason(reason: Int): String = when (reason) {
        Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST -> "USER_REQUEST"
        Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS -> "AUDIO_FOCUS_LOSS"
        Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY -> "AUDIO_BECOMING_NOISY"
        Player.PLAY_WHEN_READY_CHANGE_REASON_REMOTE -> "REMOTE"
        Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM -> "END_OF_MEDIA_ITEM"
        else -> "OTHER($reason)"
    }

    override fun setEventListener(listener: (String) -> Unit) {
        eventListener = listener
    }

    override fun setMedia(uri: Uri) {
        report("SET_MEDIA: URI selecionada")
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
    }

    override fun play() {
        report("PLAY_REQUEST")
        player.play()
    }

    override fun pause() {
        report("PAUSE_REQUEST")
        player.pause()
    }

    override fun stop() {
        report("STOP_REQUEST")
        player.stop()
    }

    override fun release() {
        Log.i(TAG, "RELEASE_PLAYER")
        player.release()
        eventListener = null
    }

    private companion object {
        const val TAG = "AMETHYST_DIAG"
    }
}
