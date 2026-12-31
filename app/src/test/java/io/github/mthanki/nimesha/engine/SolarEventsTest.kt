package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

class SolarEventsTest {

    private fun assertWithinMinutes(
        label: String,
        actual: java.time.Instant,
        city: City,
        date: LocalDate,
        expectedHour: Int,
        expectedMin: Int,
        toleranceMinutes: Long = 3L
    ) {
        val expected = ZonedDateTime.of(date, LocalTime.of(expectedHour, expectedMin), city.zoneId).toInstant()
        val diffMin = kotlin.math.abs(Duration.between(expected, actual).toMinutes())
        val actualLocal = actual.atZone(city.zoneId).toLocalTime()
        assertTrue(
            "$label expected ~$expectedHour:%02d got $actualLocal (diff=${diffMin}m)".format(expectedMin),
            diffMin <= toleranceMinutes
        )
    }

    @Test
    fun ahmedabadDec31_2026SunriseSunset() {
        val city = CityCatalog.byId("ahmedabad")
        val date = LocalDate.of(2026, 12, 31)
        val s = SolarEvents.compute(date, city.latitude, city.longitude, city.zoneId)
        assertWithinMinutes("Ahmedabad sunrise", s.sunrise, city, date, 7, 20)
        assertWithinMinutes("Ahmedabad sunset", s.sunset, city, date, 18, 4)
    }

    @Test
    fun mumbaiJune21_2026SunriseSunset() {
        val city = CityCatalog.byId("mumbai")
        val date = LocalDate.of(2026, 6, 21)
        val s = SolarEvents.compute(date, city.latitude, city.longitude, city.zoneId)
        assertWithinMinutes("Mumbai solstice sunrise", s.sunrise, city, date, 6, 1)
        assertWithinMinutes("Mumbai solstice sunset", s.sunset, city, date, 19, 19)
    }

    @Test
    fun delhiMarch21_2026EquinoxSunriseSunset() {
        val city = CityCatalog.byId("delhi")
        val date = LocalDate.of(2026, 3, 21)
        val s = SolarEvents.compute(date, city.latitude, city.longitude, city.zoneId)
        assertWithinMinutes("Delhi equinox sunrise", s.sunrise, city, date, 6, 24)
        assertWithinMinutes("Delhi equinox sunset", s.sunset, city, date, 18, 33)
    }

    @Test
    fun varanasiDec31_2026SunriseSunset() {
        val city = CityCatalog.byId("varanasi")
        val date = LocalDate.of(2026, 12, 31)
        val s = SolarEvents.compute(date, city.latitude, city.longitude, city.zoneId)
        assertWithinMinutes("Varanasi sunrise", s.sunrise, city, date, 6, 43)
        assertWithinMinutes("Varanasi sunset", s.sunset, city, date, 17, 18)
    }

    @Test
    fun londonJune21_2026SunriseSunsetBST() {
        val city = CityCatalog.byId("london")
        val date = LocalDate.of(2026, 6, 21)
        val s = SolarEvents.compute(date, city.latitude, city.longitude, city.zoneId)
        assertWithinMinutes("London BST sunrise", s.sunrise, city, date, 4, 43)
        assertWithinMinutes("London BST sunset", s.sunset, city, date, 21, 21)
    }
}
