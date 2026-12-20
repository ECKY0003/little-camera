
package id.sidqi.kamerapro

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private lateinit var previewView: PreviewView
    private var camera: Camera? = null
    private var lens = CameraSelector.DEFAULT_BACK_CAMERA

    private val permission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else Toast.makeText(this, "Izin kamera diperlukan", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(255, 248, 251))
            setPadding(18, 20, 18, 20)
        }

        val title = TextView(this).apply {
            text = "♡ Little Moments ♡"
            textSize = 25f
            setTextColor(Color.rgb(190, 105, 145))
            gravity = 17
            setPadding(0, 15, 0, 15)
        }

        previewView = PreviewView(this).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }

        val previewBox = FrameLayout(this).apply {
            addView(previewView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }

        val buttons = LinearLayout(this).apply {
            gravity = 17
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 22, 0, 10)
        }

        fun button(label: String, action: () -> Unit) =
            Button(this).apply {
                text = label
                setTextColor(Color.WHITE)
                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        Color.rgb(224, 151, 181)
                    )
                )
                setOnClickListener { action() }
            }

        buttons.addView(button("♡ FOTO ♡") { takePhoto() })
        buttons.addView(button("↻ BALIK") {
            lens = if (lens == CameraSelector.DEFAULT_BACK_CAMERA)
                CameraSelector.DEFAULT_FRONT_CAMERA
            else CameraSelector.DEFAULT_BACK_CAMERA
            startCamera()
        })

        val sticker = TextView(this).apply {
            text = "୨୧  ♡  ✿  ♡  ୨୧"
            textSize = 23f
            gravity = 17
            setTextColor(Color.rgb(210, 130, 165))
            setPadding(0, 15, 0, 10)
        }

        root.addView(title)
        root.addView(previewBox, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(sticker)
        root.addView(buttons)

        setContentView(root)

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) startCamera()
        else permission.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)

        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(previewView.surfaceProvider)

            val selector = lens

            try {
                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    this, selector, preview
                )
            } catch (e: Exception) {
                Toast.makeText(this, "Kamera gagal dibuka", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val provider = ProcessCameraProvider.getInstance(this)

        provider.addListener({
            try {
                val imageCapture = ImageCapture.Builder().build()
                val cameraProvider = provider.get()

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    this, lens, preview, imageCapture
                )

                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME,
                        "LittleMoments_${System.currentTimeMillis()}.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/LittleMoments")
                }

                val options = ImageCapture.OutputFileOptions.Builder(
                    contentResolver,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
                ).build()

                imageCapture.takePicture(
                    options,
                    ContextCompat.getMainExecutor(this),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(
                            result: ImageCapture.OutputFileResults
                        ) {
                            Toast.makeText(
                                this@MainActivity,
                                "Foto berhasil disimpan ♡",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        override fun onError(error: ImageCaptureException) {
                            Toast.makeText(
                                this@MainActivity,
                                "Gagal mengambil foto",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal mengambil foto", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }
}
