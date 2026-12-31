package io.github.mthanki.nimesha.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DeskClockScreen(
    snapshot: PanchangSnapshot,
    prefs: UserPreferences,
    onToggleScale: (TimeScale) -> Unit,
    onToggleRedNight: () -> Unit,
    onClose: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val scale = prefs.panchang.timeScale
    val context = LocalContext.current
    val activity = context as? Activity

    BackHandler(onBack = onClose)

    DisposableEffect(Unit) {
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = activity?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            activity?.requestedOrientation = prevOrientation
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    var driftTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            driftTick++
            delay(1000L)
        }
    }
    val dx = (sin(driftTick / 18.0) * 14.0).roundToInt()
    val dy = (sin(driftTick / 29.0) * 8.0).roundToInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(dx, dy) },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val digits = if (scale == TimeScale.PURANIC) {
                snapshot.puranicTime.displayFormatted
            } else {
                snapshot.siddhanticTime.displayFormatted
            }
            Text(
                text = digits,
                color = p.textPrimary,
                fontSize = 68.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp,
                maxLines = 1
            )
            val units = if (scale == TimeScale.PURANIC) {
                "${VedicStrings.label("muhurta", lang)} : ${VedicStrings.label("kala", lang)} : ${VedicStrings.label("kashtha", lang)} : ${VedicStrings.label("nimesha", lang)}"
            } else {
                "${VedicStrings.label("ghati", lang)} : ${VedicStrings.label("pala", lang)} : ${VedicStrings.label("vipala", lang)}"
            }
            Text(
                text = units,
                color = p.accent,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            val maas = VedicStrings.maas(snapshot.displayMaasIndex(prefs.panchang.maasSystem), snapshot.isAdhikMaas, lang)
            val tithi = VedicStrings.tithiShort(snapshot.tithi, lang)
            val muh = VedicStrings.muhurta(snapshot.currentMuhurta.nameIndex, lang)
            val chog = VedicStrings.choghadiya(snapshot.currentChoghadiya.nameIndex, lang)
            Text(
                text = "$maas · $tithi · $muh · $chog",
                color = p.textSecondary,
                fontSize = 14.sp,
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    onToggleScale(if (scale == TimeScale.PURANIC) TimeScale.SIDDHANTIC else TimeScale.PURANIC)
                },
                border = BorderStroke(1.dp, p.border)
            ) {
                Text(
                    text = if (scale == TimeScale.PURANIC) VedicStrings.label("switch_ghati", lang) else VedicStrings.label("switch_nimesha", lang),
                    color = p.textSecondary
                )
            }
            FilledTonalButton(
                onClick = onToggleRedNight,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (prefs.redNightMode) p.accent.copy(alpha = 0.24f) else p.surfaceElevated,
                    contentColor = if (prefs.redNightMode) p.accent else p.textSecondary
                )
            ) {
                Text(VedicStrings.label("night_mode", lang))
            }
            FilledTonalButton(
                onClick = onClose,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = p.accent.copy(alpha = 0.22f),
                    contentColor = p.accent
                )
            ) {
                Text(VedicStrings.label("exit", lang), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
