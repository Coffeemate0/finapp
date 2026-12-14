package com.miko.myfinances

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

val EAST = 0xFF474C80.toInt()
val CREAM = 0xFFF8F7E2.toInt()
val AMBER = 0xFFF2B84B.toInt()
val CORAL = 0xFFF0745F.toInt()
const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

class Pal(d: Boolean) {
    val bg = if (d) 0xFF1B1D3A.toInt() else CREAM
    val card = if (d) 0xFF2A2E5A.toInt() else 0xFFFFFEF4.toInt()
    val text = if (d) CREAM else 0xFF2B2E52.toInt()
    val sub = if (d) 0xFFA9ADD6.toInt() else 0xFF6A6FA3.toInt()
    val track = if (d) 0xFF3A3F70.toInt() else 0xFFE9E7C6.toInt()
    val fill = if (d) CREAM else EAST
    val hero = EAST
}

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()
fun Context.round(color: Int, r: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(r).toFloat() }
fun Context.lp(w: Int, h: Int, l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0) =
    LinearLayout.LayoutParams(w, h).apply { setMargins(dp(l), dp(t), dp(r), dp(b)) }
fun tv(c: Context, t: String, size: Float, color: Int, bold: Boolean = false) = TextView(c).apply {
    text = t; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
}
fun bar(c: Context, frac: Float, fill: Int, track: Int): View {
    val l = LinearLayout(c); l.weightSum = 100f; l.background = c.round(track, 4)
    val f = View(c); f.background = c.round(fill, 4)
    l.addView(f, LinearLayout.LayoutParams(0, MATCH, frac.coerceIn(0f, 1f) * 100f))
    return l
}
