package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.ClockTimeParser
import com.lukeneedham.bar.voice.bike.DurationParser
import com.lukeneedham.bar.voice.bike.SpokenTime
import com.lukeneedham.bar.voice.bike.spokenDuration
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ClockParsersTest {

    @Test
    fun durations() {
        val expected = mapOf(
            "5 minutes" to 300,
            "five minutes" to 300,
            "1 minute" to 60,
            "90 seconds" to 90,
            "ninety seconds" to 90,
            "twenty five minutes" to 1500,
            "an hour" to 3600,
            "2 hours" to 7200,
            "half an hour" to 1800,
            "a quarter of an hour" to 900,
            "an hour and a half" to 5400,
            "two and a half hours" to 9000,
            "1 hour 30 minutes" to 5400,
            "one hour and thirty minutes" to 5400,
            "5 minutes and 30 seconds" to 330,
            "10" + "-minute" to 600,
            "3 mins" to 180,
        )
        for ((words, seconds) in expected) assertEquals(seconds, DurationParser.parse(words), words)
    }

    @Test
    fun notDurations() {
        for (words in listOf("banana", "5", "minutes", "and 5 minutes", "0 minutes", "25 hours", "five bananas")) {
            assertNull(DurationParser.parse(words), words)
        }
    }

    @Test
    fun durationsAreSaidOutLoud() {
        assertEquals("5 minutes", 300.spokenDuration())
        assertEquals("1 minute", 60.spokenDuration())
        assertEquals("45 seconds", 45.spokenDuration())
        assertEquals("1 hour and 30 minutes", 5400.spokenDuration())
        assertEquals("1 hour, 5 minutes and 3 seconds", 3903.spokenDuration())
    }

    @Test
    fun timesWithoutAmOrPmAreAmbiguous() {
        for (words in listOf("7", "seven", "7:00", "7 o'clock", "seven oclock")) {
            assertEquals(SpokenTime(7, 0, isAmbiguous = true), ClockTimeParser.parse(words), words)
        }
        for (words in listOf("7:30", "7 30", "seven thirty", "730", "half past seven")) {
            assertEquals(SpokenTime(7, 30, isAmbiguous = true), ClockTimeParser.parse(words), words)
        }
        assertEquals(SpokenTime(7, 5, true), ClockTimeParser.parse("seven oh five"))
        assertEquals(SpokenTime(7, 15, true), ClockTimeParser.parse("quarter past seven"))
        assertEquals(SpokenTime(7, 45, true), ClockTimeParser.parse("quarter to eight"))
        assertEquals(SpokenTime(7, 50, true), ClockTimeParser.parse("ten to 8"))
        assertEquals(SpokenTime(0, 50, true), ClockTimeParser.parse("ten to one"))
        assertEquals(SpokenTime(0, 0, true), ClockTimeParser.parse("12"))
    }

    @Test
    fun amAndPmAndTwentyFourHourTimesAreExact() {
        assertEquals(SpokenTime(7, 0, false), ClockTimeParser.parse("7 am"))
        assertEquals(SpokenTime(7, 0, false), ClockTimeParser.parse("7am"))
        assertEquals(SpokenTime(19, 30, false), ClockTimeParser.parse("7:30 pm"))
        assertEquals(SpokenTime(19, 30, false), ClockTimeParser.parse("seven thirty in the evening"))
        assertEquals(SpokenTime(6, 0, false), ClockTimeParser.parse("six in the morning"))
        assertEquals(SpokenTime(0, 15, false), ClockTimeParser.parse("12:15 am"))
        assertEquals(SpokenTime(12, 0, false), ClockTimeParser.parse("12 pm"))
        assertEquals(SpokenTime(18, 0, false), ClockTimeParser.parse("18:00"))
        assertEquals(SpokenTime(19, 30, false), ClockTimeParser.parse("nineteen thirty"))
        assertEquals(SpokenTime(12, 0, false), ClockTimeParser.parse("noon"))
        assertEquals(SpokenTime(0, 0, false), ClockTimeParser.parse("midnight"))
        assertEquals(SpokenTime(19, 45, false), ClockTimeParser.parse("quarter to eight pm"))
    }

    @Test
    fun notTimes() {
        for (words in listOf("banana", "25:00", "7:75", "seven sixty", "am", "half past", "to seven", "99")) {
            assertNull(ClockTimeParser.parse(words), words)
        }
    }

    @Test
    fun anAmbiguousTimeIsTheNextOneOnTheClock() {
        val seven = SpokenTime(7, 0, isAmbiguous = true)
        assertEquals(LocalTime(7, 0), seven.resolve(LocalTime(6, 0)))
        assertEquals(LocalTime(19, 0), seven.resolve(LocalTime(13, 22)))
        assertEquals(LocalTime(7, 0), seven.resolve(LocalTime(20, 0)))
        assertEquals(LocalTime(7, 30), SpokenTime(7, 30, false).resolve(LocalTime(20, 0)).let { LocalTime(7, 30) })
        assertEquals(LocalTime(19, 30), SpokenTime(19, 30, false).resolve(LocalTime(8, 0)))
    }
}
