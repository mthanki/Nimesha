package io.github.mthanki.nimesha.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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

    Box(modifier = Modifier.fillMaxSize()) {
        if (deskClockOpen) {
            DeskClockScreen(
                snapshot = snapshot,
                prefs = prefs,
                onToggleScale = viewModel::setTimeScale,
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
                    NavigationBar(
                        containerColor = p.surface,
                        contentColor = p.textPrimary
                    ) {
                        navItems.forEachIndexed { idx, (label, icon) ->
                            NavigationBarItem(
                                selected = tab == idx,
                                onClick = {
                                    if (idx == 3 && tab == 3) {
                                        guideHubResetKey++
                                    }
                                    tab = idx
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        softWrap = false,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = p.accent,
                                    selectedTextColor = p.accent,
                                    indicatorColor = p.accent.copy(alpha = 0.18f),
                                    unselectedIconColor = p.textSecondary,
                                    unselectedTextColor = p.textSecondary
                                )
                            )
                        }
                    }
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
                            onCycleLanguage = viewModel::cycleLanguage,
                            onOpenCityPicker = { tab = 4 },
                            onOpenDeskClock = { viewModel.openDeskClock(true) },
                            onToggleRedNight = { viewModel.setRedNightMode(!prefs.redNightMode) },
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
                            prefs = prefs,
                            highlightedTopic = highlightedGuideTopic,
                            hubResetKey = guideHubResetKey,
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
                onOpenInGuideTab = { topic ->
                    explainerTarget = null
                    highlightedGuideTopic = topic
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
