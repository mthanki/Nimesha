package io.github.mthanki.nimesha.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.GuideTopic
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.components.EarthSplashOverlay
import io.github.mthanki.nimesha.ui.components.ExplainerTarget
import io.github.mthanki.nimesha.ui.components.TermExplainerSheet
import io.github.mthanki.nimesha.ui.screens.CalendarScreen
import io.github.mthanki.nimesha.ui.screens.DeskClockScreen
import io.github.mthanki.nimesha.ui.screens.GuideScreen
import io.github.mthanki.nimesha.ui.screens.NowScreen
import io.github.mthanki.nimesha.ui.screens.SettingsScreen
import io.github.mthanki.nimesha.ui.screens.TimelineScreen
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

@Composable
fun NimeshaRoot(viewModel: MainViewModel) {
    val prefs by viewModel.prefs.collectAsState()
    val snapshot by viewModel.snapshot.collectAsState()
    val deskClockOpen by viewModel.deskClockOpen.collectAsState()
    val splashFinished by viewModel.splashFinished.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val monthCache by viewModel.monthCache.collectAsState()

    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    var tab by remember { mutableIntStateOf(0) }
    var explainerTarget by remember { mutableStateOf<ExplainerTarget?>(null) }
    var highlightedGuideTopic by remember { mutableStateOf<GuideTopic?>(null) }
    var guideHubResetKey by remember { mutableIntStateOf(0) }
    var openCosmicKey by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (deskClockOpen) {
            DeskClockScreen(
                snapshot = snapshot,
                prefs = prefs,
                onToggleScale = viewModel::setTimeScale,
                onCycleHeroMode = viewModel::cycleHeroMode,
                onToggleRedNight = { viewModel.setRedNightMode(!prefs.redNightMode) },
                onClose = { viewModel.openDeskClock(false) }
            )
        } else {
            val navItems = listOf(
                VedicStrings.label("tab_now", lang) to Icons.Outlined.Schedule,
                VedicStrings.label("tab_timeline", lang) to Icons.Outlined.Timeline,
                VedicStrings.label("tab_calendar", lang) to Icons.Outlined.CalendarMonth,
                VedicStrings.label("tab_guide", lang) to Icons.AutoMirrored.Outlined.MenuBook,
                VedicStrings.label("tab_settings", lang) to Icons.Outlined.Settings
            )

            Scaffold(
                containerColor = p.background,
                bottomBar = {
                    CircularBottomBar(
                        items = navItems,
                        selectedIndex = tab,
                        onSelect = { idx ->
                            if (idx == 3 && tab == 3) {
                                guideHubResetKey++
                            }
                            tab = idx
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (tab) {
                        0 -> NowScreen(
                            snapshot = snapshot,
                            prefs = prefs,
                            onToggleScale = viewModel::setTimeScale,
                            onCycleHeroMode = viewModel::cycleHeroMode,
                            onCycleLanguage = viewModel::cycleLanguage,
                            onOpenCityPicker = { tab = 4 },
                            onOpenDeskClock = { viewModel.openDeskClock(true) },
                            onToggleRedNight = { viewModel.setRedNightMode(!prefs.redNightMode) },
                            onOpenCosmicGuide = {
                                highlightedGuideTopic = null
                                openCosmicKey++
                                tab = 3
                            },
                            onExplain = { explainerTarget = it }
                        )
                        1 -> TimelineScreen(
                            snapshot = snapshot,
                            prefs = prefs,
                            onExplain = { explainerTarget = it }
                        )
                        2 -> CalendarScreen(
                            selectedMonth = selectedMonth,
                            selectedDate = selectedDate,
                            monthCache = monthCache,
                            prefs = prefs,
                            onMonthChanged = viewModel::setSelectedMonth,
                            onJumpToday = viewModel::jumpToToday,
                            onSelectDate = viewModel::selectDate,
                            onExplain = { explainerTarget = it }
                        )
                        3 -> GuideScreen(
                            snapshot = snapshot,
                            prefs = prefs,
                            highlightedTopic = highlightedGuideTopic,
                            hubResetKey = guideHubResetKey,
                            openCosmicKey = openCosmicKey,
                            onClearHighlight = { highlightedGuideTopic = null },
                            onExplain = { explainerTarget = it }
                        )
                        else -> SettingsScreen(
                            prefs = prefs,
                            onSelectCity = viewModel::setCity,
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectScale = viewModel::setTimeScale,
                            onSelectMaas = viewModel::setMaasSystem,
                            onSelectSamvat = viewModel::setSamvatSystem,
                            onSelectEkadashi = viewModel::setEkadashiTradition,
                            onSelectClockFormat = viewModel::setClockFormat,
                            onSelectTheme = viewModel::setThemeMode,
                            onToggleRedNight = viewModel::setRedNightMode,
                            onRefreshWidgets = viewModel::refreshWidgetsNow,
                            onOpenGuide = {
                                highlightedGuideTopic = null
                                tab = 3
                            }
                        )
                    }
                }
            }
        }

        val currentTarget = explainerTarget
        if (currentTarget != null) {
            TermExplainerSheet(
                language = lang,
                target = currentTarget,
                onOpenInGuideTab = { topic, openCosmic ->
                    explainerTarget = null
                    if (openCosmic) {
                        highlightedGuideTopic = null
                        openCosmicKey++
                    } else {
                        highlightedGuideTopic = topic
                    }
                    tab = 3
                },
                onDismiss = { explainerTarget = null }
            )
        }

        if (!splashFinished) {
            EarthSplashOverlay(onFinished = viewModel::finishSplash)
        }
    }
}

/**
 * Clean 5-tab bottom bar featuring a true circular (`CircleShape`, 42 dp) selection
 * indicator centered behind the active icon with smooth scale & color animation,
 * circular ripple, >= 48 dp touch targets, and crisp 11 sp labels across EN/HI/GU/SA.
 */
@Composable
private fun CircularBottomBar(
    items: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = p.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEachIndexed { idx, (label, icon) ->
                val selected = idx == selectedIndex
                val indicatorScale by animateFloatAsState(
                    targetValue = if (selected) 1f else 0.72f,
                    animationSpec = tween(200),
                    label = "nav_circle_scale"
                )
                val indicatorColor by animateColorAsState(
                    targetValue = if (selected) p.accent.copy(alpha = 0.20f) else Color.Transparent,
                    animationSpec = tween(180),
                    label = "nav_circle_color"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) p.accent else p.textSecondary,
                    animationSpec = tween(180),
                    label = "nav_content_color"
                )
                val interaction = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { onSelect(idx) }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = ripple(bounded = true, color = p.accent),
                                onClick = { onSelect(idx) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .scale(indicatorScale)
                                .background(indicatorColor, CircleShape)
                        )
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        color = contentColor,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        softWrap = false,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
