package com.example.aigarticpainter

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class Segment(val points: List<Pair<Float, Float>>)

object ImageProcessor {
    // Sobel edge extraction, followed by horizontal run grouping.
    // The output is normalized to a 0..1 drawing area.
    fun toSegments(source: Bitmap, outW: Int, outH: Int): List<Segment> {
        val scale = min(outW.toFloat() / source.width, outH.toFloat() / source.height)
        val w = max(8, (source.width * scale).toInt())
        val h = max(8, (source.height * scale).toInt())
        val bmp = Bitmap.createScaledBitmap(source, w, h, true)
        val gray = IntArray(w * h)
        for (yy in 0 until h) for (xx in 0 until w) {
            val c = bmp.getPixel(xx, yy)
            gray[yy * w + xx] = (0.299 * ((c shr 16) and 255) + 0.587 * ((c shr 8) and 255) + 0.114 * (c and 255)).toInt()
        }
        val edge = BooleanArray(w * h)
        for (yy in 1 until h - 1) for (xx in 1 until w - 1) {
            val i = yy * w + xx
            val gx = -gray[i-w-1] + gray[i-w+1] - 2*gray[i-1] + 2*gray[i+1] - gray[i+w-1] + gray[i+w+1]
            val gy = -gray[i-w-1] - 2*gray[i-w] - gray[i-w+1] + gray[i+w-1] + 2*gray[i+w] + gray[i+w+1]
            edge[i] = abs(gx) + abs(gy) > 260
        }
        val result = ArrayList<Segment>()
        // Group adjacent edge pixels into strokes; keeps gestures manageable.
        for (yy in 1 until h - 1 step 2) {
            var xx = 1
            while (xx < w - 1) {
                if (!edge[yy*w+xx]) { xx++; continue }
                val start = xx
                while (xx < w - 1 && edge[yy*w+xx]) xx++
                if (xx - start >= 2) {
                    val pts = (start..xx).map { px -> Pair(px.toFloat() / w, yy.toFloat() / h) }
                    result.add(Segment(pts))
                }
            }
        }
        return result
    }
}
