package com.garticpainter.ai
import android.graphics.Bitmap
import kotlin.math.*
data class SketchStroke(val points:List<Pair<Float,Float>>)
object SketchEngine {
 fun createStrokes(source:Bitmap,quality:Int):List<SketchStroke>{
  val maxSide=if(quality==0)420 else if(quality==1)620 else 820
  val scale=min(1f,maxSide.toFloat()/max(source.width,source.height))
  val w=max(80,(source.width*scale).toInt()); val h=max(80,(source.height*scale).toInt())
  val bmp=Bitmap.createScaledBitmap(source,w,h,true); val px=IntArray(w*h); bmp.getPixels(px,0,w,0,0,w,h)
  val gray=IntArray(w*h){i->val c=px[i]; ((((c shr 16)and 255)*299+((c shr 8)and 255)*587+(c and 255)*114)/1000)}
  val mag=IntArray(w*h)
  for(y in 1 until h-1) for(x in 1 until w-1){
   val i=y*w+x
   val gx=-gray[i-w-1]+gray[i-w+1]-2*gray[i-1]+2*gray[i+1]-gray[i+w-1]+gray[i+w+1]
   val gy=-gray[i-w-1]-2*gray[i-w]-gray[i-w+1]+gray[i+w-1]+2*gray[i+w]+gray[i+w+1]
   mag[i]=hypot(gx.toDouble(),gy.toDouble()).toInt()
  }
  val threshold=if(quality==0)100 else if(quality==1)82 else 68
  val edge=BooleanArray(w*h){mag[it]>threshold}; val seen=BooleanArray(w*h); val queue=IntArray(w*h)
  val result=ArrayList<SketchStroke>()
  for(start in 0 until w*h){
   if(!edge[start]||seen[start])continue
   var head=0;var tail=0;queue[tail++]=start;seen[start]=true
   val comp=ArrayList<Int>()
   while(head<tail && comp.size<40000){
    val p=queue[head++];comp.add(p);val x=p%w;val y=p/w
    for(dy in -1..1)for(dx in -1..1){
     if(dx==0&&dy==0)continue
     val nx=x+dx;val ny=y+dy
     if(nx !in 1 until w-1||ny !in 1 until h-1)continue
     val ni=ny*w+nx
     if(edge[ni]&&!seen[ni]){seen[ni]=true;queue[tail++]=ni}
    }
   }
   if(comp.size<5)continue
   val remaining=comp.toHashSet()
   var current=comp.minOrNull() ?: continue
   var ordered=ArrayList<Int>()
   while(remaining.isNotEmpty()&&ordered.size<2500){
    ordered.add(current);remaining.remove(current);val x=current%w;val y=current/w
    var next=-1;var best=5
    for(dy in -2..2)for(dx in -2..2){val ni=(y+dy)*w+x+dx;if(ni in remaining){val d=dx*dx+dy*dy;if(d<best){best=d;next=ni}}}
    if(next<0){
     if(ordered.size>=5)addStroke(ordered,w,h,result)
     ordered=ArrayList()
     current=remaining.minByOrNull{abs(it%w-x)+abs(it/w-y)} ?: break
    }else current=next
   }
   if(ordered.size>=5)addStroke(ordered,w,h,result)
  }
  return result.sortedByDescending{it.points.size}.take(1800)
 }
 private fun addStroke(ids:List<Int>,w:Int,h:Int,out:MutableList<SketchStroke>){
  if(ids.size<5)return
  val raw=ids.map{(it%w).toFloat()/(w-1) to (it/w).toFloat()/(h-1)}
  val smooth=ArrayList<Pair<Float,Float>>()
  for(i in 0 until raw.size-1){
   val p0=raw[max(0,i-1)];val p1=raw[i];val p2=raw[i+1];val p3=raw[min(raw.size-1,i+2)]
   for(step in 0..2){
    val t=step/2f;val t2=t*t;val t3=t2*t
    val x=.5f*(2*p1.first+(-p0.first+p2.first)*t+(2*p0.first-5*p1.first+4*p2.first-p3.first)*t2+(-p0.first+3*p1.first-3*p2.first+p3.first)*t3)
    val y=.5f*(2*p1.second+(-p0.second+p2.second)*t+(2*p0.second-5*p1.second+4*p2.second-p3.second)*t2+(-p0.second+3*p1.second-3*p2.second+p3.second)*t3)
    smooth.add(x.coerceIn(0f,1f) to y.coerceIn(0f,1f))
   }
  }
  if(smooth.size>=2)out.add(SketchStroke(smooth))
 }
}
