package com.haidertech.displaylineremover

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var positionSeek: SeekBar
    private lateinit var widthSeek: SeekBar
    private lateinit var opacitySeek: SeekBar
    private lateinit var positionValue: TextView
    private lateinit var widthValue: TextView
    private lateinit var opacityValue: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.statusText)
        positionSeek = findViewById(R.id.positionSeek)
        widthSeek = findViewById(R.id.widthSeek)
        opacitySeek = findViewById(R.id.opacitySeek)
        positionValue = findViewById(R.id.positionValue)
        widthValue = findViewById(R.id.widthValue)
        opacityValue = findViewById(R.id.opacityValue)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)

        positionSeek.setOnSeekBarChangeListener(SimpleSeekListener { value ->
            positionValue.text = "$value%"
        })
        widthSeek.setOnSeekBarChangeListener(SimpleSeekListener { value ->
            widthValue.text = "${value} px"
        })
        opacitySeek.setOnSeekBarChangeListener(SimpleSeekListener { value ->
            opacityValue.text = "$value%"
        })

        findViewById<Button>(R.id.permissionButton).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            } else {
                status.text = "Permission granted"
            }
        }

        startButton.setOnClickListener { startOverlay() }
        stopButton.setOnClickListener { stopOverlay() }
    }

    override fun onResume() {
        super.onResume()
        status.text = if (Settings.canDrawOverlays(this))
            "Ready — adjust and start the overlay"
        else
            "Overlay permission required"
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            status.text = "Please grant overlay permission first"
            return
        }

        val colorRadio = findViewById<RadioGroup>(R.id.colorGroup).checkedRadioButtonId
        val orientationRadio = findViewById<RadioGroup>(R.id.orientationGroup).checkedRadioButtonId
        val colorName = when (colorRadio) {
            R.id.colorWhite -> "White"
            R.id.colorGreen -> "Green"
            R.id.colorOrange -> "Orange"
            R.id.colorMagenta -> "Magenta"
            else -> "Black"
        }
        val orientation = if (orientationRadio == R.id.orientationHorizontal)
            "horizontal" else "vertical"

        Intent(this, OverlayService::class.java).also {
            it.putExtra("position", positionSeek.progress)
            it.putExtra("width", widthSeek.progress.coerceAtLeast(1))
            it.putExtra("opacity", opacitySeek.progress.coerceIn(0, 100))
            it.putExtra("color", colorName)
            it.putExtra("orientation", orientation)
            startService(it)
        }
        status.text = "Overlay active — return to the affected screen"
    }

    private fun stopOverlay() {
        stopService(Intent(this, OverlayService::class.java))
        status.text = "Overlay stopped"
    }

    private class SimpleSeekListener(
        private val onChange: (Int) -> Unit
    ) : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) =
            onChange(progress)
        override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
        override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
    }
}
