package com.example.aigarticpainter

import androidx.activity.ComponentActivity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private var bitmap: Bitmap? = null
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private lateinit var startButton: Button
    private val pickImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.openInputStream(uri)?.use { stream ->
                    bitmap = BitmapFactory.decodeStream(stream)
                    preview.setImageBitmap(bitmap)
                    status.text = "Đã chọn ảnh. Hãy mở Gartic Phone và căn vùng canvas."
                    startButton.isEnabled = true
                }
            } catch (e: Exception) { status.text = "Không đọc được ảnh: ${e.message}" }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        val title = TextView(this).apply { text = "AI Gartic Painter"; textSize = 25f; gravity = Gravity.CENTER; setPadding(0,0,0,16) }
        preview = ImageView(this).apply { adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER; minimumHeight = 260 }
        status = TextView(this).apply { text = "1. Chọn ảnh  2. Bật quyền Trợ năng  3. Mở Gartic Phone"; textSize = 14f; setPadding(0,12,0,12) }
        val pick = Button(this).apply { text = "Chọn ảnh"; setOnClickListener { pickImage.launch(arrayOf("image/*")) } }
        val access = Button(this).apply {
            text = "Bật quyền vẽ trên màn hình"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val boundsTitle = TextView(this).apply { text = "Vùng canvas trên màn hình (tọa độ pixel)"; textSize = 16f; setPadding(0,12,0,6) }
        val x = edit("X bắt đầu", "80")
        val y = edit("Y bắt đầu", "300")
        val w = edit("Chiều rộng", "900")
        val h = edit("Chiều cao", "900")
        val fields = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(x,y,w,h).forEach { fields.addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
        startButton = Button(this).apply {
            text = "BẮT ĐẦU VẼ TRÊN MÀN HÌNH"
            isEnabled = false
            setOnClickListener { begin(x.text.toString(), y.text.toString(), w.text.toString(), h.text.toString()) }
        }
        val stop = Button(this).apply { text = "Dừng"; setOnClickListener { DrawingAccessibilityService.stopDrawing(); status.text = "Đã gửi yêu cầu dừng." } }
        root.addView(title); root.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(pick); root.addView(access); root.addView(boundsTitle); root.addView(fields)
        root.addView(startButton); root.addView(stop); root.addView(status)
        setContentView(root)
    }

    private fun edit(hintText: String, value: String): EditText = EditText(this).apply {
        hint = hintText; setText(value); textSize = 12f; inputType = android.text.InputType.TYPE_CLASS_NUMBER
    }

    private fun begin(xs: String, ys: String, ws: String, hs: String) {
        val image = bitmap ?: return
        val rect = try { intArrayOf(xs.toInt(), ys.toInt(), ws.toInt(), hs.toInt()) } catch (_: Exception) {
            status.text = "Tọa độ không hợp lệ."; return
        }
        if (rect[2] < 100 || rect[3] < 100) { status.text = "Kích thước canvas quá nhỏ."; return }
        status.text = "Đang phân tích ảnh..."
        startButton.isEnabled = false
        thread {
            try {
                val segments = ImageProcessor.toSegments(image, 180, 180)
                runOnUiThread {
                    val service = DrawingAccessibilityService.instance
                    if (service == null) {
                        status.text = "Chưa bật Trợ năng. Hãy bật dịch vụ rồi quay lại."
                        startButton.isEnabled = true
                    } else {
                        status.text = "Đang vẽ ${segments.size} nét. Không chạm màn hình trong lúc vẽ."
                        service.draw(segments, rect[0], rect[1], rect[2], rect[3]) {
                            runOnUiThread { status.text = "Hoàn tất!"; startButton.isEnabled = true }
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Lỗi xử lý ảnh: ${e.message}"; startButton.isEnabled = true }
            }
        }
    }
}
