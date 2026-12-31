package io.github.mthanki.nimesha.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.mthanki.nimesha.engine.City
import io.github.mthanki.nimesha.engine.CityCatalog
import io.github.mthanki.nimesha.engine.ClockFormat
import io.github.mthanki.nimesha.engine.EkadashiTradition
import io.github.mthanki.nimesha.engine.HeroMode
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.MaasSystem
import io.github.mthanki.nimesha.engine.PanchangSettings
import io.github.mthanki.nimesha.engine.SamvatSystem
import io.github.mthanki.nimesha.engine.TimeScale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.nimeshaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nimesha_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val panchang: PanchangSettings = PanchangSettings(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val redNightMode: Boolean = false,
    val heroMode: HeroMode = HeroMode.MUHURTA
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val LANGUAGE = stringPreferencesKey("language")
        val TIME_SCALE = stringPreferencesKey("time_scale")
        val MAAS_SYSTEM = stringPreferencesKey("maas_system")
        val SAMVAT_SYSTEM = stringPreferencesKey("samvat_system")
        val EKADASHI_TRADITION = stringPreferencesKey("ekadashi_tradition")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val RED_NIGHT_MODE = booleanPreferencesKey("red_night_mode")
        val CLOCK_FORMAT = stringPreferencesKey("clock_format")
        val HERO_MODE = stringPreferencesKey("hero_mode")
    }

    val preferencesFlow: Flow<UserPreferences> = context.nimeshaDataStore.data.map { prefs ->
        UserPreferences(
            panchang = PanchangSettings(
                city = CityCatalog.byId(prefs[Keys.CITY_ID]),
                language = Language.fromCode(prefs[Keys.LANGUAGE]),
                timeScale = runCatching { TimeScale.valueOf(prefs[Keys.TIME_SCALE] ?: "") }
                    .getOrDefault(TimeScale.PURANIC),
                maasSystem = runCatching { MaasSystem.valueOf(prefs[Keys.MAAS_SYSTEM] ?: "") }
                    .getOrDefault(MaasSystem.AMANTA),
                samvatSystem = runCatching { SamvatSystem.valueOf(prefs[Keys.SAMVAT_SYSTEM] ?: "") }
                    .getOrDefault(SamvatSystem.KARTIKADI),
                ekadashiTradition = runCatching { EkadashiTradition.valueOf(prefs[Keys.EKADASHI_TRADITION] ?: "") }
                    .getOrDefault(EkadashiTradition.SMARTA),
                clockFormat = runCatching { ClockFormat.valueOf(prefs[Keys.CLOCK_FORMAT] ?: "") }
                    .getOrDefault(ClockFormat.HOUR_12)
            ),
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: "") }
                .getOrDefault(ThemeMode.DARK),
            redNightMode = prefs[Keys.RED_NIGHT_MODE] ?: false,
            heroMode = runCatching { HeroMode.valueOf(prefs[Keys.HERO_MODE] ?: "") }
                .getOrDefault(HeroMode.MUHURTA)
        )
    }

    suspend fun current(): UserPreferences = preferencesFlow.first()

    suspend fun setCity(city: City) {
        context.nimeshaDataStore.edit { it[Keys.CITY_ID] = city.id }
    }

    suspend fun setLanguage(language: Language) {
        context.nimeshaDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setTimeScale(scale: TimeScale) {
        context.nimeshaDataStore.edit { it[Keys.TIME_SCALE] = scale.name }
    }

    suspend fun setMaasSystem(system: MaasSystem) {
        context.nimeshaDataStore.edit { it[Keys.MAAS_SYSTEM] = system.name }
    }

    suspend fun setSamvatSystem(system: SamvatSystem) {
        context.nimeshaDataStore.edit { it[Keys.SAMVAT_SYSTEM] = system.name }
    }

    suspend fun setEkadashiTradition(tradition: EkadashiTradition) {
        context.nimeshaDataStore.edit { it[Keys.EKADASHI_TRADITION] = tradition.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nimeshaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setRedNightMode(enabled: Boolean) {
        context.nimeshaDataStore.edit { it[Keys.RED_NIGHT_MODE] = enabled }
    }

    suspend fun setClockFormat(format: ClockFormat) {
        context.nimeshaDataStore.edit { it[Keys.CLOCK_FORMAT] = format.name }
    }

    suspend fun setHeroMode(mode: HeroMode) {
        context.nimeshaDataStore.edit { it[Keys.HERO_MODE] = mode.name }
    }
}
