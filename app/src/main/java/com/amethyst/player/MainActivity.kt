package com.amethyst.player

import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.amethyst.player.audio.Media3PlaybackEngine
import com.amethyst.player.audio.PlaybackEngine

/**
 * Minimal diagnostic screen for the first local audio playback tests.
 * The playback engine is retained across configuration changes (such as rotation).
 */
class MainActivity : ComponentActivity() {
    private var playbackEngine: PlaybackEngine? = null
    private lateinit var status: TextView

    private val openAudio = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some document providers do not support persistable grants.
            }
            playbackEngine?.setMedia(uri)
            status.text = "Arquivo carregado. Toque em Reproduzir."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        status = TextView(this).apply {
            text = "AMETHYST\nSelecione um arquivo de áudio."
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
        }

        // Reuse the existing player after a rotation instead of creating a new one.
        playbackEngine = lastCustomNonConfigurationInstance as? PlaybackEngine
            ?: Media3PlaybackEngine(applicationContext)

        playbackEngine?.setEventListener { message ->
            runOnUiThread {
                if (::status.isInitialized) status.text = message
            }
        }

        val choose = Button(this).apply {
            text = "Selecionar áudio"
            setOnClickListener { openAudio.launch(arrayOf("audio/*")) }
        }
        val play = Button(this).apply {
            text = "Reproduzir"
            setOnClickListener {
                playbackEngine?.play()
                status.text = "Solicitando reprodução..."
            }
        }
        val pause = Button(this).apply {
            text = "Pausar"
            setOnClickListener {
                playbackEngine?.pause()
                status.text = "Solicitando pausa..."
            }
        }
        val stop = Button(this).apply {
            text = "Parar"
            setOnClickListener {
                playbackEngine?.stop()
                status.text = "Reprodução parada."
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            addView(status)
            addView(choose)
            addView(play)
            addView(pause)
            addView(stop)
        }
        setContentView(layout)
    }

    /**
     * Keep the ExoPlayer-backed engine alive when Android recreates this Activity
     * for a configuration change, including portrait/landscape rotation.
     */
    override fun onRetainCustomNonConfigurationInstance(): Any? = playbackEngine

    override fun onDestroy() {
        // Rotation destroys the old Activity, but must not release the retained player.
        if (!isChangingConfigurations) {
            playbackEngine?.release()
        }
        playbackEngine = null
        super.onDestroy()
    }
}
