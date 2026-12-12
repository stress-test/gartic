package com.garticpainter.ai
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.graphics.BitmapFactory
import android.view.Gravity
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
 private var imageUri: Uri? = null
 private lateinit var status: TextView
 private lateinit var detail: SeekBar
 private lateinit var speed: SeekBar
 private lateinit var fields: List<EditText>
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); buildUi() }
 private fun buildUi() {
  val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,28,24,28); setBackgroundColor(Color.rgb(12,16,27)) }
  val scroll=ScrollView(this); scroll.addView(root); setContentView(scroll)
  fun label(s:String, size:Float=15f, color:Int=Color.WHITE)=TextView(this).apply { text=s; textSize=size; setTextColor(color); setPadding(0,8,0,8) }
  fun button(s:String, action:()->Unit)=Button(this).apply { text=s; isAllCaps=false; setOnClickListener { action() } }
  root.addView(label("AI GARTIC PAINTER",25f))
  root.addView(label("V2 • Natural hand-drawn mode • High detail",13f,Color.LTGRAY))
  root.addView(button("CHỌN ẢNH") { val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type="image/*"; addCategory(Intent.CATEGORY_OPENABLE) }; startActivityForResult(i,101) })
  status=label("Chưa chọn ảnh",13f,Color.rgb(150,220,255)); root.addView(status)
  root.addView(label("VÙNG CANVAS (% toàn màn hình)"))
  root.addView(label("Trái / Trên / Phải / Dưới. Cần chỉnh khớp vùng vẽ Gartic Phone.",12f,Color.LTGRAY))
  val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  fields=listOf("5","18","95","78").mapIndexed { idx,v ->
   val col=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(4,0,4,0) }
   col.addView(label(listOf("Trái","Trên","Phải","Dưới")[idx],11f,Color.LTGRAY))
   val e=EditText(this).apply { setText(v); setTextColor(Color.WHITE); setSingleLine(); setBackgroundColor(Color.rgb(35,43,60)); setPadding(8,4,8,4) }
   col.addView(e); row.addView(col,LinearLayout.LayoutParams(0,-2,1f)); e
  }
  root.addView(row)
  root.addView(label("ĐỘ CHI TIẾT"))
  detail=SeekBar(this).apply { max=2; progress=2 }; root.addView(detail)
  root.addView(label("TỐC ĐỘ NÉT (chậm hơn thường tự nhiên hơn)",13f,Color.LTGRAY))
  speed=SeekBar(this).apply { max=2; progress=1 }; root.addView(speed)
  root.addView(button("MỞ CÀI ĐẶT TRỢ NĂNG") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
  root.addView(label("Bật dịch vụ AI Gartic Painter trong mục Trợ năng."))
  root.addView(button("TẠO NÉT VẼ") { prepare() })
  root.addView(button("MỞ GARTIC PHONE") { startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://garticphone.com/"))) })
  root.addView(label("Cách dùng: chọn ảnh → bật Trợ năng → tạo nét → mở Gartic Phone và vào màn hình vẽ → kéo thanh thông báo, nhấn BẮT ĐẦU. Có thể nhấn DỪNG bất cứ lúc nào.",12f,Color.LTGRAY))
 }
 @Deprecated("Legacy picker callback")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) { super.onActivityResult(requestCode,resultCode,data); if(requestCode==101 && resultCode==RESULT_OK) { imageUri=data?.data; imageUri?.let { try { contentResolver.takePersistableUriPermission(it,Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_:Exception) {}; status.text="Đã chọn ảnh: ${it.lastPathSegment ?: "image"}" } } }
 private fun prepare() {
  val uri=imageUri ?: run { Toast.makeText(this,"Hãy chọn ảnh trước",Toast.LENGTH_SHORT).show(); return }
  try {
   val bitmap=contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) } ?: throw Exception("Không đọc được ảnh")
   val b=fields.map { it.text.toString().toFloatOrNull() ?: -1f }
   if(b.any { it !in 0f..100f } || b[0]>=b[2] || b[1]>=b[3]) throw Exception("Vùng canvas không hợp lệ")
   val strokes=SketchEngine.createStrokes(bitmap,2-detail.progress)
   PainterService.pendingStrokes=strokes; PainterService.canvasBounds=b
   PainterService.strokeDelay=when(speed.progress){0->14L;1->7L;else->2L}
   status.text="Đã tạo ${strokes.size} nét. Mở Gartic Phone để bắt đầu."
   Toast.makeText(this,"Đã tạo nét vẽ. Chuyển sang Gartic Phone.",Toast.LENGTH_LONG).show()
  } catch(e:Exception) { Toast.makeText(this,"Lỗi: ${e.message}",Toast.LENGTH_LONG).show() }
 }
}
