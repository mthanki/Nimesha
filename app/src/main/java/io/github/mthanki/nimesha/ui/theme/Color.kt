package io.github.mthanki.nimesha.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class NimeshaPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val gold: Color,
    val vermilion: Color,
    val auspicious: Color,
    val caution: Color,
    val neutral: Color,
    val isDark: Boolean,
    val isRedNight: Boolean
)

val DarkNimeshaPalette = NimeshaPalette(
    background = Color(0xFF12100E),
    surface = Color(0xFF1B1612),
    surfaceElevated = Color(0xFF241D17),
    border = Color(0xFF3A2D21),
    textPrimary = Color(0xFFF6EDE0),
    textSecondary = Color(0xFFC4B19C),
    accent = Color(0xFFF29A49),
    gold = Color(0xFFE7B85A),
    vermilion = Color(0xFFE06452),
    auspicious = Color(0xFF72B87A),
    caution = Color(0xFFE57463),
    neutral = Color(0xFF9EA6B2),
    isDark = true,
    isRedNight = false
)

val LightNimeshaPalette = NimeshaPalette(
    background = Color(0xFFFAF4EA),
    surface = Color(0xFFFFFCF6),
    surfaceElevated = Color(0xFFF2E8D8),
    border = Color(0xFFDCC9AE),
    textPrimary = Color(0xFF241A12),
    textSecondary = Color(0xFF6B5642),
    accent = Color(0xFFC65D14),
    gold = Color(0xFF9C6912),
    vermilion = Color(0xFFB33829),
    auspicious = Color(0xFF2E7338),
    caution = Color(0xFFB53B2B),
    neutral = Color(0xFF5D6570),
    isDark = false,
    isRedNight = false
)

val RedNightNimeshaPalette = NimeshaPalette(
    background = Color(0xFF060101),
    surface = Color(0xFF110303),
    surfaceElevated = Color(0xFF190505),
    border = Color(0xFF3D0D0A),
    textPrimary = Color(0xFFD94A3E),
    textSecondary = Color(0xFF9E3028),
    accent = Color(0xFFE34B3E),
    gold = Color(0xFFB93A30),
    vermilion = Color(0xFFE34B3E),
    auspicious = Color(0xFFC44238),
    caution = Color(0xFFE34B3E),
    neutral = Color(0xFF8C2A24),
    isDark = true,
    isRedNight = true
)
