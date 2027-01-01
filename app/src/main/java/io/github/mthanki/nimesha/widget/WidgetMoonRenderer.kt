package io.github.mthanki.nimesha.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import io.github.mthanki.nimesha.engine.LunarPhase
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/**
 * Renders the live astronomical Chandra (Moon) orb into an in-memory ARGB_8888 Bitmap
 * for the serene 2x2 Nimesha Muhurta widget — sharing the exact [LunarPhase] math and
 * soft feathered radial maria washes as [io.github.mthanki.nimesha.ui.components.ChandraMoonOrb].
 * Zero raster files under res/.
 */
object WidgetMoonRenderer {
    private const val SIZE_PX = 216

    private val LIT_PRIMARY = Color.parseColor("#F5EFE2")
    private val LIT_SHADOW = Color.parseColor("#C7BFA9")
    private val NIGHT_BASE = Color.parseColor("#2A221A")
    private val NIGHT_DEEP = Color.parseColor("#14100C")
    private val MARIA_DARK = Color.argb(32, 20, 16, 12)
    private val HALO_MID = Color.argb(46, 245, 239, 226)
    private val HALO_SOFT = Color.argb(14, 245, 239, 226)
    private val RIM_COLOR = Color.argb(66, 245, 239, 226)

    fun render(elongationDeg: Double): Bitmap {
        val phase = LunarPhase.fromElongation(elongationDeg)
        val bmp = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val cx = SIZE_PX * 0.5f
        val cy = SIZE_PX * 0.5f
        val r = SIZE_PX * 0.37f
        val outerRect = RectF(cx - r, cy - r, cx + r, cy + r)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Soft ambient lunar halo
        val haloStrength = (0.45f + 0.55f * phase.illumination.toFloat()).coerceIn(0.45f, 1f)
        val haloR = r * 1.32f
        paint.shader = RadialGradient(
            cx, cy, haloR,
            intArrayOf(
                Color.argb((Color.alpha(HALO_MID) * haloStrength).toInt(), 245, 239, 226),
                Color.argb((Color.alpha(HALO_SOFT) * haloStrength).toInt(), 245, 239, 226),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, haloR, paint)
        paint.shader = null

        val orbClip = Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }
        val elong = phase.elongationDeg
        val drawFull = elong in 179.4..180.6
        val drawLit = !(elong <= 0.6 || elong >= 359.4)

        val litPath = Path()
        if (drawLit && !drawFull) {
            val rad = elong * PI / 180.0
            val cosE = cos(rad)
            val termRx = (r * abs(cosE)).toFloat()
            litPath.moveTo(cx, cy - r)
            litPath.arcTo(outerRect, -90f, if (phase.isWaxing) 180f else -180f, false)
            if (termRx < 0.7f) {
                litPath.lineTo(cx, cy - r)
            } else {
                val termRect = RectF(cx - termRx, cy - r, cx + termRx, cy + r)
                val sweep = if (phase.isWaxing) {
                    if (cosE > 0.0) -180f else 180f
                } else {
                    if (cosE < 0.0) -180f else 180f
                }
                litPath.arcTo(termRect, 90f, sweep, false)
            }
            litPath.close()
        }

        // 2. Clipped orb body + true astronomical lit disc + feathered maria washes
        canvas.save()
        canvas.clipPath(orbClip)

        paint.shader = RadialGradient(
            cx - r * 0.16f, cy - r * 0.16f, r * 1.25f,
            NIGHT_BASE, NIGHT_DEEP, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, paint)

        if (drawLit) {
            paint.shader = RadialGradient(
                cx, cy - r * 0.08f, r * 1.18f,
                LIT_PRIMARY, LIT_SHADOW, Shader.TileMode.CLAMP
            )
            if (drawFull) {
                canvas.drawCircle(cx, cy, r, paint)
            } else {
                canvas.drawPath(litPath, paint)
                canvas.clipPath(litPath)
            }

            // Whisper-soft feathered maria washes strictly inside lit region
            drawFeatheredMare(canvas, paint, cx - r * 0.24f, cy - r * 0.20f, r * 0.44f)
            drawFeatheredMare(canvas, paint, cx + r * 0.26f, cy - r * 0.08f, r * 0.36f)
            drawFeatheredMare(canvas, paint, cx - r * 0.06f, cy + r * 0.26f, r * 0.34f)
        }
        canvas.restore()

        // 3. Hairline ivory earthshine rim
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = if (drawLit) RIM_COLOR else Color.argb(86, 245, 239, 226)
        canvas.drawCircle(cx, cy, r, paint)

        return bmp
    }

    private fun drawFeatheredMare(canvas: Canvas, paint: Paint, mx: Float, my: Float, mr: Float) {
        paint.shader = RadialGradient(
            mx, my, mr, MARIA_DARK, Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(mx, my, mr, paint)
    }
}
