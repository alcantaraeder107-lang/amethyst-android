package com.amethyst.player.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor

/**
 * Activity-side adapter. All commands are sent through MediaController to the
 * one ExoPlayer owned by PlaybackService, never to an Activity-owned player.
 */
class Media3PlaybackEngine(context: Context) : PlaybackEngine {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val mainExecutor = Executor { command -> mainHandler.post(command) }
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var eventListener: ((String) -> Unit)? = null
    private var pendingUri: Uri? = null
    private var pendingPlay = false
    private var released = false

    init {
        val token = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )
        controllerFuture = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture?.addListener({
            try {
                val connected = controllerFuture?.get()
                if (released || connected == null) {
                    connected?.release()
                    return@addListener
                }
                controller = connected
                connected.addListener(playerListener)
                report("MEDIA_SESSION_CONNECTED")
                pendingUri?.let {
                    connected.setMediaItem(MediaItem.fromUri(it))
                    connected.prepare()
                    pendingUri = null
                }
                if (pendingPlay) {
                    connected.play()
                    pendingPlay = false
                }
            } catch (error: Exception) {
                report("MEDIA_SESSION_ERROR: ${error.message ?: "falha de conexão"}")
                Log.e(TAG, "Falha ao conectar ao PlaybackService", error)
            }
        }, mainExecutor)
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            report("STATE_CHANGED: ${stateName(playbackState)}")
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            report("IS_PLAYING_CHANGED: $isPlaying")
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            report("PLAY_WHEN_READY_CHANGED: value=$playWhenReady reason=$reason")
        }

        override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
            report("SUPPRESSION_CHANGED: $playbackSuppressionReason")
        }

        override fun onPlayerError(error: PlaybackException) {
            report("PLAYER_ERROR: ${error.errorCodeName} - ${error.message ?: "sem detalhes"}")
            Log.e(TAG, "Erro do player", error)
        }
    }

    private fun stateName(state: Int): String = when (state) {
        Player.STATE_IDLE -> "IDLE"
        Player.STATE_BUFFERING -> "BUFFERING"
        Player.STATE_READY -> "READY"
        Player.STATE_ENDED -> "ENDED"
        else -> "UNKNOWN"
    }

    private fun report(message: String) {
        Log.i(TAG, message)
        eventListener?.invoke(message)
    }

    override fun setEventListener(listener: (String) -> Unit) {
        eventListener = listener
    }

    override fun setMedia(uri: Uri) {
        val activeController = controller
        if (activeController == null) {
            pendingUri = uri
            report("MEDIA_SESSION_CONNECTING: áudio aguardando conexão")
            return
        }
        activeController.setMediaItem(MediaItem.fromUri(uri))
        activeController.prepare()
        report("SET_MEDIA: URI enviada à sessão")
    }

    override fun play() {
        val activeController = controller
        if (activeController == null) {
            pendingPlay = true
            report("PLAY_QUEUED: aguardando MediaSession")
            return
        }
        activeController.play()
        report("PLAY_REQUEST")
    }

    override fun pause() {
        pendingPlay = false
        controller?.pause()
        report("PAUSE_REQUEST")
    }

    override fun stop() {
        pendingPlay = false
        pendingUri = null
        controller?.stop()
        report("STOP_REQUEST")
    }

    override fun release() {
        if (released) return
        released = true
        controller?.removeListener(playerListener)
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        eventListener = null
        Log.i(TAG, "MEDIA_CONTROLLER_RELEASED")
    }

    private companion object {
        const val TAG = "AMETHYST_SESSION"
    }
}
