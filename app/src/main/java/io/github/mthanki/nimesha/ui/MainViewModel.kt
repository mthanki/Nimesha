package io.github.mthanki.nimesha.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.mthanki.nimesha.NimeshaApp
import io.github.mthanki.nimesha.data.ThemeMode
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.CalendarDaySummary
import io.github.mthanki.nimesha.engine.City
import io.github.mthanki.nimesha.engine.ClockFormat
import io.github.mthanki.nimesha.engine.EkadashiTradition
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.MaasSystem
import io.github.mthanki.nimesha.engine.PanchangEngine
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.SamvatSystem
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.widget.WidgetRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NimeshaApp
    private val repo = app.preferencesRepository

    val prefs: StateFlow<UserPreferences> = repo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    private val _snapshot = MutableStateFlow(PanchangEngine.compute(Instant.now(), UserPreferences().panchang))
    val snapshot: StateFlow<PanchangSnapshot> = _snapshot.asStateFlow()

    private val _deskClockOpen = MutableStateFlow(false)
    val deskClockOpen: StateFlow<Boolean> = _deskClockOpen.asStateFlow()

    private val _splashFinished = MutableStateFlow(false)
    val splashFinished: StateFlow<Boolean> = _splashFinished.asStateFlow()

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _monthSummaries = MutableStateFlow<List<CalendarDaySummary>>(emptyList())
    val monthSummaries: StateFlow<List<CalendarDaySummary>> = _monthSummaries.asStateFlow()

    private val _monthLoading = MutableStateFlow(false)
    val monthLoading: StateFlow<Boolean> = _monthLoading.asStateFlow()

    init {
        // High-frequency foreground clock tick (~45 ms) so the ~213 ms Nimesha blink runs smoothly.
        // Pauses gracefully if ViewModel is cleared. Zero background cost!
        viewModelScope.launch {
            while (isActive) {
                val settings = prefs.value.panchang
                val now = Instant.now()
                // Full Panchang recompute every ~1 s (or when city/settings change), fast clock math every frame.
                _snapshot.value = withContext(Dispatchers.Default) {
                    computeOrAdvance(_snapshot.value, now, settings)
                }
                delay(45L)
            }
        }

        // Refresh month summaries whenever month or relevant preferences change
        viewModelScope.launch {
            var lastKey = ""
            prefs.collect { p ->
                val month = _selectedMonth.value
                val key = "${month}_${p.panchang.city.id}_${p.panchang.maasSystem}_${p.panchang.ekadashiTradition}"
                if (key != lastKey) {
                    lastKey = key
                    recomputeMonth(month, p)
                }
                // Keep snapshot aligned immediately after setting change
                _snapshot.value = withContext(Dispatchers.Default) {
                    PanchangEngine.compute(Instant.now(), p.panchang)
                }
            }
        }
    }

    private fun computeOrAdvance(
        current: PanchangSnapshot,
        now: Instant,
        settings: io.github.mthanki.nimesha.engine.PanchangSettings
    ): PanchangSnapshot {
        val sameCity = current.city.id == settings.city.id
        val insideAhoratra = !now.isBefore(current.ahoratraSunrise) && now.isBefore(current.nextSunrise)
        val sameBoundary = now.isBefore(current.nextWidgetBoundary) &&
            (now.toEpochMilli() - current.moment.toEpochMilli()) < 5_000L

        return if (sameCity && insideAhoratra && sameBoundary) {
            // Fast path: update only live Nimesha/Ghati counters with zero trig overhead!
            val puranic = io.github.mthanki.nimesha.engine.VedicTime.toPuranic(
                now, current.ahoratraSunrise, current.nextSunrise
            )
            val siddhantic = io.github.mthanki.nimesha.engine.VedicTime.toSiddhantic(
                now, current.ahoratraSunrise, current.nextSunrise
            )
            current.copy(
                moment = now,
                puranicTime = puranic,
                siddhanticTime = siddhantic,
                isDaytime = !now.isBefore(current.ahoratraSunrise) && now.isBefore(current.ahoratraSunset)
            )
        } else {
            PanchangEngine.compute(now, settings)
        }
    }

    fun openDeskClock(open: Boolean) {
        _deskClockOpen.value = open
    }

    fun finishSplash() {
        _splashFinished.value = true
    }

    fun shiftMonth(delta: Long) {
        val next = _selectedMonth.value.plusMonths(delta)
        _selectedMonth.value = next
        _selectedDate.value = next.atDay(1)
        recomputeMonth(next, prefs.value)
    }

    fun jumpToToday() {
        val today = LocalDate.now(prefs.value.panchang.city.zoneId)
        val ym = YearMonth.from(today)
        _selectedMonth.value = ym
        _selectedDate.value = today
        recomputeMonth(ym, prefs.value)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    private fun recomputeMonth(month: YearMonth, userPrefs: UserPreferences) {
        viewModelScope.launch {
            _monthLoading.value = true
            val list = withContext(Dispatchers.Default) {
                PanchangEngine.buildMonthSummaries(month, userPrefs.panchang)
            }
            _monthSummaries.value = list
            _monthLoading.value = false
        }
    }

    fun setCity(city: City) = updateAndRefreshWidgets { repo.setCity(city) }
    fun setLanguage(lang: Language) = updateAndRefreshWidgets { repo.setLanguage(lang) }
    fun cycleLanguage() {
        val entries = Language.entries
        val next = entries[(prefs.value.panchang.language.ordinal + 1) % entries.size]
        setLanguage(next)
    }

    fun setTimeScale(scale: TimeScale) = updateAndRefreshWidgets { repo.setTimeScale(scale) }
    fun setMaasSystem(system: MaasSystem) = updateAndRefreshWidgets { repo.setMaasSystem(system) }
    fun setSamvatSystem(system: SamvatSystem) = updateAndRefreshWidgets { repo.setSamvatSystem(system) }
    fun setEkadashiTradition(tradition: EkadashiTradition) = updateAndRefreshWidgets { repo.setEkadashiTradition(tradition) }
    fun setClockFormat(format: ClockFormat) = updateAndRefreshWidgets { repo.setClockFormat(format) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repo.setThemeMode(mode) }
    fun setRedNightMode(enabled: Boolean) = viewModelScope.launch { repo.setRedNightMode(enabled) }

    fun refreshWidgetsNow() {
        viewModelScope.launch(Dispatchers.IO) {
            WidgetRenderer.updateAllWidgets(app)
        }
    }

    private fun updateAndRefreshWidgets(block: suspend () -> Unit) {
        viewModelScope.launch {
            block()
            withContext(Dispatchers.IO) {
                WidgetRenderer.updateAllWidgets(app)
            }
        }
    }
}
