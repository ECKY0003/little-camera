package id.sidqi.kamerapro

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var previewView: PreviewView
    private var imageCapture: ImageCapture? = null
    private var camera: Camera? = null
    private var lens = CameraSelector.LENS_FACING_BACK
    private var flashOn = false
    private var zoom = 1f

    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else toast("Izin kamera diperlukan untuk mengambil foto.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCamera()
        else permission.launch(Manifest.permission.CAMERA)
    }

    private fun buildUi() {
        val base = FrameLayout(this).apply { setBackgroundColor(0xFFFFFBF8.toInt()) }
        previewView = PreviewView(this).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
        val previewCard = FrameLayout(this).apply {
            background = rounded(0xFFECE8E4.toInt(), 34)
            clipToOutline = true
        }
        previewCard.addView(previewView, FrameLayout.LayoutParams(-1, -1))
        val previewParams = FrameLayout.LayoutParams(-1, 0).apply {
            setMargins(16, dp(116), 16, dp(158))
            height = 0
            gravity = Gravity.TOP
        }
        // Preview fills the space between the header and the control panel.
        base.addView(previewCard, previewParams)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(12))
        }
        val titleRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "little moments ♡"
            textSize = 25f
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
            setTextColor(0xFF514B49.toInt())
        }
        titleRow.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        titleRow.addView(sticker("✿  CAM"), LinearLayout.LayoutParams(-2, -2))
        header.addView(titleRow)
        val subtitle = TextView(this).apply {
            text = "make today a memory  ˚ ༘♡"
            textSize = 12f
            letterSpacing = .05f
            setTextColor(0xFF9A8E88.toInt())
            setPadding(2, dp(4), 0, 0)
        }
        header.addView(subtitle)
        base.addView(header, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(22))
            background = rounded(0xFFFFFDFC.toInt(), 28)
            elevation = dp(10).toFloat()
        }
        val bottomParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            setMargins(dp(12), 0, dp(12), dp(12))
        }

        val stickerRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        stickerRow.addView(sticker("♡ soft filter"))
        stickerRow.addView(space(8))
        stickerRow.addView(sticker("✧ dreamy day"))
        stickerRow.addView(space(8))
        stickerRow.addView(sticker("୨୧ cute shot"))
        bottom.addView(stickerRow)

        val zoomRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(2))
        }
        zoomRow.addView(controlButton("−") { setZoom((zoom - .5f).coerceAtLeast(1f)) })
        val zoomLabel = TextView(this).apply {
            text = "  1.0×  "
            textSize = 14f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(0xFF655B56.toInt())
            gravity = Gravity.CENTER
            tag = "zoom"
        }
        zoomRow.addView(zoomLabel)
        zoomRow.addView(controlButton("+") { setZoom((zoom + .5f).coerceAtMost(8f)) })
        bottom.addView(zoomRow)

        val actions = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(7), 0, 0)
        }
        actions.addView(controlButton("↺  flip") { switchCamera() })
        val shutter = Button(this).apply {
            text = "♡"
            textSize = 34f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(0xFFFFFFFF.toInt())
            background = rounded(0xFFE9AEBB.toInt(), 100)
            contentDescription = "Ambil foto"
            setOnClickListener { takePhoto() }
        }
        actions.addView(shutter, LinearLayout.LayoutParams(dp(78), dp(68)).apply {
            setMargins(dp(18), 0, dp(18), 0)
        })
        actions.addView(controlButton("☼  flash") { toggleFlash() })
        bottom.addView(actions)

        val gallery = TextView(this).apply {
            text = "open my gallery  ›"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFF9A777D.toInt())
            setPadding(0, dp(8), 0, 0)
            setOnClickListener { openGallery() }
        }
        bottom.addView(gallery)
        base.addView(bottom, bottomParams)
        setContentView(base)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun sticker(label: String) = TextView(this).apply {
        text = label
        textSize = 10f
        setTextColor(0xFF9B777D.toInt())
        gravity = Gravity.CENTER
        setPadding(dp(10), dp(7), dp(10), dp(7))
        background = rounded(0xFFFFF0F2.toInt(), 24)
    }

    private fun space(width: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(width), 1)
    }

    private fun controlButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setTextColor(0xFF786B66.toInt())
        background = rounded(0xFFF5F0EC.toInt(), 22)
        setPadding(dp(10), 0, dp(10), 0)
        setOnClickListener { action() }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val selector = CameraSelector.Builder().requireLensFacing(lens).build()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
                .build()
            try {
                provider.unbindAll()
                camera = provider.bindToLifecycle(this, selector, preview, imageCapture)
                zoom = 1f
                camera?.cameraControl?.setZoomRatio(zoom)
                updateZoomLabel()
            } catch (e: Exception) { toast("Kamera tidak dapat dibuka: ${e.localizedMessage}") }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val capture = imageCapture ?: return
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "LittleMoments_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/LittleMoments")
        }
        val options = ImageCapture.OutputFileOptions.Builder(contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build()
        capture.takePicture(options, ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(result: ImageCapture.OutputFileResults) = toast("Saved to Pictures/LittleMoments ♡")
            override fun onError(exception: ImageCaptureException) = toast("Gagal mengambil foto: ${exception.message}")
        })
    }

    private fun toggleFlash() {
        flashOn = !flashOn
        imageCapture?.flashMode = if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
        toast(if (flashOn) "Flash aktif ✧" else "Flash mati")
    }

    private fun switchCamera() {
        lens = if (lens == CameraSelector.LENS_FACING_BACK) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
        startCamera()
    }

    private fun setZoom(value: Float) {
        zoom = value
        camera?.cameraControl?.setZoomRatio(value)
        updateZoomLabel()
    }

    private fun updateZoomLabel() {
        findViewById<View>(android.R.id.content)?.let { root ->
            root.findViewWithTag<TextView>("zoom")?.text = "  ${"%.1f".format(zoom)}×  "
        }
    }

    private fun openGallery() {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try { startActivity(intent) } catch (_: Exception) { toast("Aplikasi galeri tidak ditemukan.") }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
