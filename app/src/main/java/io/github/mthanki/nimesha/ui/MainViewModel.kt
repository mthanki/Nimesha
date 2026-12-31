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

    private val _monthCache = MutableStateFlow<Map<YearMonth, List<CalendarDaySummary>>>(emptyMap())
    val monthCache: StateFlow<Map<YearMonth, List<CalendarDaySummary>>> = _monthCache.asStateFlow()

    private var cacheSettingsKey = ""
    private val loadingMonths = mutableSetOf<YearMonth>()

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

        // Keep snapshot & month cache aligned whenever preferences change
        viewModelScope.launch {
            var lastCacheKey = ""
            prefs.collect { p ->
                val newCacheKey = "${p.panchang.city.id}_${p.panchang.maasSystem}_${p.panchang.ekadashiTradition}"
                if (newCacheKey != lastCacheKey) {
                    lastCacheKey = newCacheKey
                    cacheSettingsKey = newCacheKey
                    loadingMonths.clear()
                    _monthCache.value = emptyMap()
                    ensureMonthAndNeighborsLoaded(_selectedMonth.value, p)
                }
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

    fun setSelectedMonth(month: YearMonth) {
        if (_selectedMonth.value != month) {
            _selectedMonth.value = month
            val today = LocalDate.now(prefs.value.panchang.city.zoneId)
            if (YearMonth.from(_selectedDate.value) != month) {
                _selectedDate.value = if (YearMonth.from(today) == month) today else month.atDay(1)
            }
        }
        ensureMonthAndNeighborsLoaded(month, prefs.value)
    }

    fun jumpToToday() {
        val today = LocalDate.now(prefs.value.panchang.city.zoneId)
        val ym = YearMonth.from(today)
        _selectedMonth.value = ym
        _selectedDate.value = today
        ensureMonthAndNeighborsLoaded(ym, prefs.value)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun ensureMonthAndNeighborsLoaded(center: YearMonth, userPrefs: UserPreferences = prefs.value) {
        val reqKey = "${userPrefs.panchang.city.id}_${userPrefs.panchang.maasSystem}_${userPrefs.panchang.ekadashiTradition}"
        val targets = listOf(center, center.minusMonths(1), center.plusMonths(1))
        for (ym in targets) {
            if (ym.year !in 1900..2100) continue
            if (_monthCache.value.containsKey(ym) || loadingMonths.contains(ym)) continue
            loadingMonths.add(ym)
            viewModelScope.launch {
                val list = withContext(Dispatchers.Default) {
                    PanchangEngine.buildMonthSummaries(ym, userPrefs.panchang)
                }
                if (cacheSettingsKey == reqKey) {
                    val updated = LinkedHashMap(_monthCache.value)
                    updated[ym] = list
                    // Bound cache size gently (max 36 months) so memory stays tiny
                    while (updated.size > 36) {
                        val oldest = updated.keys.firstOrNull { it != center } ?: break
                        updated.remove(oldest)
                    }
                    _monthCache.value = updated
                }
                loadingMonths.remove(ym)
            }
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
