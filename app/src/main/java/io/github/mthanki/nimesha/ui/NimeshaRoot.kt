package io.github.mthanki.nimesha.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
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
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.components.EarthSplashOverlay
import io.github.mthanki.nimesha.ui.components.ExplainerTarget
import io.github.mthanki.nimesha.ui.components.GuideBottomSheet
import io.github.mthanki.nimesha.ui.screens.CalendarScreen
import io.github.mthanki.nimesha.ui.screens.DeskClockScreen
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
    val month by viewModel.selectedMonth.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val summaries by viewModel.monthSummaries.collectAsState()
    val monthLoading by viewModel.monthLoading.collectAsState()

    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    var tab by remember { mutableIntStateOf(0) }
    var explainerTarget by remember { mutableStateOf<ExplainerTarget?>(null) }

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
                                onClick = { tab = idx },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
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
                            onOpenCityPicker = { tab = 3 },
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
                            month = month,
                            selectedDate = selectedDate,
                            summaries = summaries,
                            loading = monthLoading,
                            prefs = prefs,
                            onShiftMonth = viewModel::shiftMonth,
                            onJumpToday = viewModel::jumpToToday,
                            onSelectDate = viewModel::selectDate,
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
                            onOpenGuide = { explainerTarget = ExplainerTarget.FullGuide }
                        )
                    }
                }
            }
        }

        val currentTarget = explainerTarget
        if (currentTarget != null) {
            GuideBottomSheet(
                language = lang,
                target = currentTarget,
                onNavigateTarget = { explainerTarget = it },
                onDismiss = { explainerTarget = null }
            )
        }

        // Cold-launch rotating Earth cosmic splash (~1.5s, tap anywhere to skip, NO tagline!)
        if (!splashFinished) {
            EarthSplashOverlay(onFinished = viewModel::finishSplash)
        }
    }
}
