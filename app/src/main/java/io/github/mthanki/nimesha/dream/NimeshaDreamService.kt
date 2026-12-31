package io.github.mthanki.nimesha.dream

import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import io.github.mthanki.nimesha.NimeshaApp
import io.github.mthanki.nimesha.engine.PanchangEngine
import io.github.mthanki.nimesha.engine.PanchangSettings
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicStrings
import kotlinx.coroutines.runBlocking
import java.time.Instant
import kotlin.math.sin

/**
 * Landscape-oriented DreamService (Android Screen Saver) displaying the live
 * Vishnu Purana 1.3 (Muhurta : Kala : Kashtha : Nimesha) or Siddhantic
 * (Ghati : Pala : Vipala) clock with subtle burn-in drift and Red Night Mode.
 */
class NimeshaDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private var settings = PanchangSettings()
    private var redNightMode = false
    private var container: LinearLayout? = null
    private var clockView: TextView? = null
    private var subView: TextView? = null
    private var tithiView: TextView? = null
    private var tickCount = 0L

    private val ticker = object : Runnable {
        override fun run() {
            updateDisplay()
            handler.postDelayed(this, 60L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        isScreenBright = false

        val app = applicationContext as? NimeshaApp
        if (app != null) {
            runCatching {
                val prefs = runBlocking { app.preferencesRepository.current() }
                settings = prefs.panchang
                redNightMode = prefs.redNightMode
            }
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(if (redNightMode) Color.parseColor("#080101") else Color.parseColor("#0B0908"))
            setOnClickListener {
                redNightMode = !redNightMode
                setBackgroundColor(if (redNightMode) Color.parseColor("#080101") else Color.parseColor("#0B0908"))
                applyColors()
            }
        }

        val stack = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 24, 36, 24)
        }

        val clock = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 62f)
            typeface = Typeface.create("monospace", Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.04f
        }
        val sub = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 14)
        }
        val tithi = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            gravity = Gravity.CENTER
        }

        stack.addView(clock)
        stack.addView(sub)
        stack.addView(tithi)

        val lp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )
        root.addView(stack, lp)
        setContentView(root)

        container = stack
        clockView = clock
        subView = sub
        tithiView = tithi
        applyColors()
    }

    private fun applyColors() {
        val primary = if (redNightMode) Color.parseColor("#D6453A") else Color.parseColor("#F5ECE0")
        val accent = if (redNightMode) Color.parseColor("#9C2B22") else Color.parseColor("#F29A49")
        val muted = if (redNightMode) Color.parseColor("#7A2520") else Color.parseColor("#BFA88F")
        clockView?.setTextColor(primary)
        subView?.setTextColor(accent)
        tithiView?.setTextColor(muted)
    }

    private fun updateDisplay() {
        val snap = PanchangEngine.compute(Instant.now(), settings)
        val lang = settings.language
        if (settings.timeScale == TimeScale.PURANIC) {
            clockView?.text = snap.puranicTime.displayFormatted
            subView?.text = "${VedicStrings.label("muhurta", lang)} : ${VedicStrings.label("kala", lang)} : ${VedicStrings.label("kashtha", lang)} : ${VedicStrings.label("nimesha", lang)}"
        } else {
            clockView?.text = snap.siddhanticTime.displayFormatted
            subView?.text = "${VedicStrings.label("ghati", lang)} : ${VedicStrings.label("pala", lang)} : ${VedicStrings.label("vipala", lang)}"
        }
        val maas = VedicStrings.maas(snap.displayMaasIndex(settings.maasSystem), snap.isAdhikMaas, lang)
        val tithi = VedicStrings.tithiShort(snap.tithi, lang)
        val muhurta = VedicStrings.muhurta(snap.currentMuhurta.nameIndex, lang)
        tithiView?.text = "$maas · $tithi · $muhurta  (tap for Red Night)"

        // Subtle periodic burn-in drift (±14 px X, ±10 px Y)
        tickCount++
        val phase = tickCount / 220.0
        container?.translationX = (sin(phase) * 14.0).toFloat()
        container?.translationY = (sin(phase * 0.618) * 10.0).toFloat()
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.post(ticker)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(ticker)
        super.onDreamingStopped()
    }
}
