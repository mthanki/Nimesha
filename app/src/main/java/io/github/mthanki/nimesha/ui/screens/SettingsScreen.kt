package io.github.mthanki.nimesha.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.ThemeMode
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.City
import io.github.mthanki.nimesha.engine.CityCatalog
import io.github.mthanki.nimesha.engine.ClockFormat
import io.github.mthanki.nimesha.engine.EkadashiTradition
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.MaasSystem
import io.github.mthanki.nimesha.engine.SamvatSystem
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.components.NimeshaCard
import io.github.mthanki.nimesha.ui.components.PillChip
import io.github.mthanki.nimesha.ui.components.SectionHeader
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import io.github.mthanki.nimesha.widget.WidgetScheduler

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onSelectCity: (City) -> Unit,
    onSelectLanguage: (Language) -> Unit,
    onSelectScale: (TimeScale) -> Unit,
    onSelectMaas: (MaasSystem) -> Unit,
    onSelectSamvat: (SamvatSystem) -> Unit,
    onSelectEkadashi: (EkadashiTradition) -> Unit,
    onSelectClockFormat: (ClockFormat) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleRedNight: (Boolean) -> Unit,
    onRefreshWidgets: () -> Unit,
    onOpenGuide: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val context = LocalContext.current
    val lang = prefs.panchang.language
    var query by remember { mutableStateOf("") }
    var showCityList by remember { mutableStateOf(false) }
    val filteredCities = remember(query) { CityCatalog.search(query) }
    val exactGranted = remember { WidgetScheduler.canScheduleExact(context) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = VedicStrings.label("tab_settings", lang),
                color = p.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "100% offline · zero permissions · pure Kotlin math",
                color = p.textSecondary,
                fontSize = 11.5.sp
            )
        }

        // Offline City Picker
        item {
            NimeshaCard {
                SectionHeader(title = "City (Offline Catalog)", trailing = "No GPS needed")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prefs.panchang.city.name,
                            color = p.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${prefs.panchang.city.region} · ${prefs.panchang.city.timeZoneId}",
                            color = p.textSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "%.4f° N, %.4f° E".format(prefs.panchang.city.latitude, prefs.panchang.city.longitude),
                            color = p.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                    PillChip(
                        text = if (showCityList) "Close" else "Change",
                        selected = showCityList,
                        onClick = { showCityList = !showCityList }
                    )
                }

                if (showCityList) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text("Search city or region...", fontSize = 12.5.sp) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = p.accent,
                            unfocusedBorderColor = p.border,
                            focusedTextColor = p.textPrimary,
                            unfocusedTextColor = p.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        items(filteredCities, key = { it.id }) { city ->
                            val selected = city.id == prefs.panchang.city.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectCity(city)
                                        showCityList = false
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = city.name,
                                        color = if (selected) p.accent else p.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = "${city.region} · ${city.timeZoneId}",
                                        color = p.textSecondary,
                                        fontSize = 10.5.sp
                                    )
                                }
                                if (selected) {
                                    Text("Active", color = p.accent, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            HorizontalDivider(color = p.border.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        // Language & Clock Scale
        item {
            NimeshaCard {
                SectionHeader(title = "Language & Clock Scale")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Language.entries.forEach { l ->
                        val chipLabel = when (l) {
                            Language.EN -> "EN · English"
                            Language.HI -> "हिं · हिन्दी"
                            Language.GU -> "गुज · ગુજરાતી"
                            Language.SA -> "सं · संस्कृतम्"
                        }
                        PillChip(
                            text = chipLabel,
                            selected = prefs.panchang.language == l,
                            onClick = { onSelectLanguage(l) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillChip(
                        text = "Puranic (Nimesha)",
                        selected = prefs.panchang.timeScale == TimeScale.PURANIC,
                        onClick = { onSelectScale(TimeScale.PURANIC) }
                    )
                    PillChip(
                        text = "Siddhantic (Ghati)",
                        selected = prefs.panchang.timeScale == TimeScale.SIDDHANTIC,
                        onClick = { onSelectScale(TimeScale.SIDDHANTIC) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(VedicStrings.label("time_format", lang), color = p.textSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(
                        text = VedicStrings.label("time_12h", lang),
                        selected = prefs.panchang.clockFormat == ClockFormat.HOUR_12,
                        onClick = { onSelectClockFormat(ClockFormat.HOUR_12) }
                    )
                    PillChip(
                        text = VedicStrings.label("time_24h", lang),
                        selected = prefs.panchang.clockFormat == ClockFormat.HOUR_24,
                        onClick = { onSelectClockFormat(ClockFormat.HOUR_24) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                PillChip(
                    text = "${VedicStrings.label("guide", lang)} · ${VedicStrings.label("guide_subtitle", lang)}",
                    selected = false,
                    onClick = onOpenGuide
                )
            }
        }

        // Calendar Traditions
        item {
            NimeshaCard {
                SectionHeader(title = "Calendar Traditions")
                Text("Maas System", color = p.textSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(
                        text = "Amanta (Default)",
                        selected = prefs.panchang.maasSystem == MaasSystem.AMANTA,
                        onClick = { onSelectMaas(MaasSystem.AMANTA) }
                    )
                    PillChip(
                        text = "Purnimanta",
                        selected = prefs.panchang.maasSystem == MaasSystem.PURNIMANTA,
                        onClick = { onSelectMaas(MaasSystem.PURNIMANTA) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Vikram Samvat", color = p.textSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(
                        text = "Kartikadi (Gujarati)",
                        selected = prefs.panchang.samvatSystem == SamvatSystem.KARTIKADI,
                        onClick = { onSelectSamvat(SamvatSystem.KARTIKADI) }
                    )
                    PillChip(
                        text = "Chaitradi",
                        selected = prefs.panchang.samvatSystem == SamvatSystem.CHAITRADI,
                        onClick = { onSelectSamvat(SamvatSystem.CHAITRADI) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Ekadashi Tradition", color = p.textSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(
                        text = "Smarta",
                        selected = prefs.panchang.ekadashiTradition == EkadashiTradition.SMARTA,
                        onClick = { onSelectEkadashi(EkadashiTradition.SMARTA) }
                    )
                    PillChip(
                        text = "Vaishnava",
                        selected = prefs.panchang.ekadashiTradition == EkadashiTradition.VAISHNAVA,
                        onClick = { onSelectEkadashi(EkadashiTradition.VAISHNAVA) }
                    )
                }
            }
        }

        // Theme & Red Night
        item {
            NimeshaCard {
                SectionHeader(title = "Appearance")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip("Dark", selected = prefs.themeMode == ThemeMode.DARK, onClick = { onSelectTheme(ThemeMode.DARK) })
                    PillChip("Light", selected = prefs.themeMode == ThemeMode.LIGHT, onClick = { onSelectTheme(ThemeMode.LIGHT) })
                    PillChip("System", selected = prefs.themeMode == ThemeMode.SYSTEM, onClick = { onSelectTheme(ThemeMode.SYSTEM) })
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Red Night Mode", color = p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("Ultra-low glare red-on-black for nighttime viewing.", color = p.textSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = prefs.redNightMode,
                        onCheckedChange = onToggleRedNight,
                        colors = SwitchDefaults.colors(checkedThumbColor = p.accent, checkedTrackColor = p.accent.copy(alpha = 0.35f))
                    )
                }
            }
        }

        // Widgets & Exact Alarm Status
        item {
            NimeshaCard {
                SectionHeader(title = "Home-Screen Widgets")
                Text(
                    text = VedicStrings.label("widget_note_body", lang),
                    color = p.textSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillChip("Refresh widgets now", selected = true, onClick = onRefreshWidgets)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactGranted) {
                        PillChip(
                            text = "Allow exact alarms",
                            selected = false,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                                }
                            }
                        )
                    }
                }
            }
        }

        // Privacy & License
        item {
            NimeshaCard {
                SectionHeader(title = "Privacy & License")
                Text(
                    text = "MIT License · Nimesha v0.1.0\n" +
                        "• Pure Kotlin astronomy (Jean Meeus Ch. 25/47 + Lahiri/Chitrapaksha ayanamsha + NOAA sunrise/sunset). No AGPL ephemeris.\n" +
                        "• Zero INTERNET, storage, or location permissions.\n" +
                        "• Zero analytics, Play Services, or closed SDKs.\n" +
                        "• Vector graphics & Compose Canvas only.",
                    color = p.textSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp
                )
            }
        }
    }
}
