
package com.dani.phonecctv

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var statusText: TextView
    private var useFrontCamera = false

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            statusText.text = "Izin kamera belum diberikan"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 24, 16, 16)
        }

        val title = TextView(this).apply {
            text = "DANI PHONE CCTV"
            textSize = 24f
            setPadding(0, 12, 0, 20)
        }

        statusText = TextView(this).apply {
            text = "Menyiapkan kamera..."
            textSize = 16f
        }

        previewView = PreviewView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val switchButton = Button(this).apply {
            text = "Ganti Kamera"
            setOnClickListener {
                useFrontCamera = !useFrontCamera
                startCamera()
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(previewView)
        layout.addView(switchButton)

        setContentView(layout)

        if (hasCameraPermission()) {
            startCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        if (!hasCameraPermission()) return

        val future = ProcessCameraProvider.getInstance(this)

        future.addListener({
            try {
                val provider = future.get()

                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(
                    previewView.surfaceProvider
                )

                provider.unbindAll()

                provider.bindToLifecycle(
                    this,
                    selector,
                    preview
                )

                statusText.text = "Kamera aktif"

            } catch (e: Exception) {
                statusText.text =
                    "Kamera gagal: ${e.message}"
            }
        }, ContextCompat.getMainExecutor(this))
    }
}
