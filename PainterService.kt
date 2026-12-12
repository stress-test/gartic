package com.garticpainter.ai
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import android.content.Intent
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.os.Build
class PainterService:AccessibilityService(){
 private val handler=Handler(Looper.getMainLooper());private var index=0;private var running=false
 private var sw=0;private var sh=0
 override fun onServiceConnected(){super.onServiceConnected();val d=resources.displayMetrics;sw=d.widthPixels;sh=d.heightPixels;showControls()}
 override fun onAccessibilityEvent(event:AccessibilityEvent?){}
 override fun onInterrupt(){stopDrawing()}
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{if(intent?.action==START)startDrawing();if(intent?.action==STOP)stopDrawing();return START_STICKY}
 private fun showControls(){
  val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager;val channel="painter_controls"
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(NotificationChannel(channel,"Painter controls",NotificationManager.IMPORTANCE_LOW))
  val start=PendingIntent.getService(this,1,Intent(this,PainterService::class.java).setAction(START),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val stop=PendingIntent.getService(this,2,Intent(this,PainterService::class.java).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val b=if(Build.VERSION.SDK_INT>=26)Notification.Builder(this,channel)else Notification.Builder(this)
  b.setContentTitle("AI Gartic Painter").setContentText("Bắt đầu/dừng vẽ trên canvas").setSmallIcon(android.R.drawable.ic_menu_edit)
   .addAction(Notification.Action.Builder(null,"BẮT ĐẦU",start).build()).addAction(Notification.Action.Builder(null,"DỪNG",stop).build())
  nm.notify(77,b.build())
 }
 private fun startDrawing(){if(running||pendingStrokes.isEmpty()){Toast.makeText(this,"Chưa có nét vẽ hoặc đang vẽ",Toast.LENGTH_SHORT).show();return};running=true;index=0;drawNext()}
 private fun drawNext(){
  if(!running)return
  if(index>=pendingStrokes.size){running=false;Toast.makeText(this,"Đã vẽ xong!",Toast.LENGTH_LONG).show();return}
  val b=canvasBounds;val l=b[0]/100f*sw;val t=b[1]/100f*sh;val r=b[2]/100f*sw;val bot=b[3]/100f*sh
  val stroke=pendingStrokes[index++];val path=Path()
  stroke.points.forEachIndexed{i,p->val x=l+p.first*(r-l);val y=t+p.second*(bot-t);if(i==0)path.moveTo(x,y)else path.lineTo(x,y)}
  val duration=(stroke.points.size*13L).coerceIn(90L,900L)
  val gesture=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,duration)).build()
  val ok=dispatchGesture(gesture,object:GestureResultCallback(){
   override fun onCompleted(g:GestureDescription?){handler.postDelayed({drawNext()},strokeDelay)}
   override fun onCancelled(g:GestureDescription?){running=false;Toast.makeText(this@PainterService,"Thao tác vẽ bị hủy",Toast.LENGTH_LONG).show()}
  },handler)
  if(!ok){running=false;Toast.makeText(this,"Không gửi được thao tác vẽ",Toast.LENGTH_SHORT).show()}
 }
 private fun stopDrawing(){running=false;handler.removeCallbacksAndMessages(null)}
 companion object{
  const val START="com.garticpainter.ai.START";const val STOP="com.garticpainter.ai.STOP"
  @Volatile var pendingStrokes:List<SketchStroke> = emptyList()
  @Volatile var canvasBounds:List<Float> = listOf(5f,18f,95f,78f)
  @Volatile var strokeDelay=7L
 }
}
