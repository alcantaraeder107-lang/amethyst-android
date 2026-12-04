package com.amethyst.player

import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.amethyst.player.audio.Media3PlaybackEngine
import com.amethyst.player.audio.PlaybackEngine

/**
 * Diagnostic screen. Lifecycle and configuration events are logged to Logcat.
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
                Log.w(TAG, "O provedor não permitiu acesso persistente ao arquivo.")
            }
            playbackEngine?.setMedia(uri)
            status.text = "Arquivo carregado. Toque em Reproduzir."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "ACTIVITY onCreate; savedInstanceState=${savedInstanceState != null}")

        status = TextView(this).apply {
            text = "AMETHYST\nDiagnóstico de rotação ativo. Selecione um áudio."
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
        }

        playbackEngine = lastCustomNonConfigurationInstance as? PlaybackEngine
            ?: Media3PlaybackEngine(applicationContext)

        playbackEngine?.setEventListener { message ->
            Log.i(TAG, "PLAYER_EVENT: $message")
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
                Log.i(TAG, "UI: botão Reproduzir")
                playbackEngine?.play()
                status.text = "Solicitando reprodução..."
            }
        }
        val pause = Button(this).apply {
            text = "Pausar"
            setOnClickListener {
                Log.i(TAG, "UI: botão Pausar")
                playbackEngine?.pause()
                status.text = "Solicitando pausa..."
            }
        }
        val stop = Button(this).apply {
            text = "Parar"
            setOnClickListener {
                Log.i(TAG, "UI: botão Parar")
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

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val orientation = when (newConfig.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> "LANDSCAPE"
            Configuration.ORIENTATION_PORTRAIT -> "PORTRAIT"
            else -> "OTHER"
        }
        Log.i(TAG, "CONFIGURATION_CHANGED: $orientation")
        if (::status.isInitialized) status.text = "Rotação detectada: $orientation"
    }

    override fun onStart() {
        super.onStart()
        Log.i(TAG, "ACTIVITY onStart")
    }

    override fun onStop() {
        Log.i(TAG, "ACTIVITY onStop")
        super.onStop()
    }

    override fun onRetainCustomNonConfigurationInstance(): Any? {
        Log.i(TAG, "ACTIVITY retaining playback engine")
        return playbackEngine
    }

    override fun onDestroy() {
        Log.i(TAG, "ACTIVITY onDestroy; isChangingConfigurations=$isChangingConfigurations")
        if (!isChangingConfigurations) playbackEngine?.release()
        playbackEngine = null
        super.onDestroy()
    }

    private companion object {
        const val TAG = "AMETHYST_DIAG"
    }
}
