package com.xiaoban.campus.ui

import java.time.LocalDateTime
import org.junit.Assert.*
import org.junit.Test

class PublishTimeRulesTest {
    private fun at(text: String) = LocalDateTime.parse(text)
    private val now = at("2026-11-15T18:44:30")

    @Test fun pastMinutesAreExcludedAndDependentMinimumIsInclusive() {
        val range = PublishTimeRules.window(now)!!
        assertEquals(at("2026-11-15T18:45"), range.minimum)
        assertEquals(18..23, range.hours(range.minimum))
        assertEquals(45..59, range.minutes(range.minimum))
        val next = PublishTimeRules.window(now, at("2026-11-17T09:20"))!!
        assertEquals(17..30, next.days(next.minimum))
        assertEquals(9..23, next.hours(next.minimum))
        assertEquals(20..59, next.minutes(next.minimum))
    }
    @Test fun cutoffMaximumFiltersEveryWheelIncludingMidnight() {
        val range = PublishTimeRules.window(now, maximum = at("2026-11-16T00:00"))!!
        val last = range.maximum
        assertEquals(2026..2026, range.years())
        assertEquals(11..11, range.months(last))
        assertEquals(15..16, range.days(last))
        assertEquals(0..0, range.hours(last))
        assertEquals(0..0, range.minutes(last))
        assertNull(PublishTimeRules.window(now, maximum = at("2026-11-15T18:44")))
    }
    @Test fun activityReservesCutoffAndEndMinutesAtDayBoundary() {
        val range = PublishTimeRules.window(at("2026-11-15T23:57:05"), activityStart = true)!!
        assertEquals(at("2026-11-16T00:00"), range.minimum)
        assertEquals(0..58, range.minutes(at("2026-11-16T23:00")))
        val earlier = PublishTimeRules.window(at("2026-11-15T23:56"), activityStart = true)!!
        assertEquals(at("2026-11-15T23:58"), earlier.minimum)
        assertEquals(58..58, earlier.minutes(earlier.minimum))
    }
    @Test fun activityOrderingIsStrictAndDoesNotCrossDay() {
        assertTrue(PublishTimeRules.activityValid("2026-11-15 19:00-21:00", "2026-11-15 18:59", now))
        assertFalse(PublishTimeRules.activityValid("2026-11-15 19:00-19:00", "2026-11-15 18:59", now))
        assertFalse(PublishTimeRules.activityValid("2026-11-15 23:00-01:00", "2026-11-15 18:59", now))
        assertFalse(PublishTimeRules.activityValid("2026-11-15 19:00-21:00", "2026-11-15 19:00", now))
        assertFalse(PublishTimeRules.activityValid("2026-11-15 19:00-21:00", "2026-11-15 18:44", now))
    }
    @Test fun helpAllowsEqualTimesAndOptionalReturnButRejectsInversion() {
        assertTrue(PublishTimeRules.helpValid("2026-11-15 19:00", "2026-11-15 19:00", "2026-11-15 19:00", now))
        assertTrue(PublishTimeRules.helpValid("2026-11-15 19:00", "2026-11-15 20:00", "", now))
        assertFalse(PublishTimeRules.helpValid("2026-11-15 19:00", "2026-11-15 18:59", "", now))
        assertFalse(PublishTimeRules.helpValid("2026-11-15 19:00", "2026-11-15 20:00", "2026-11-15 19:59", now))
        assertFalse(PublishTimeRules.helpValid("2026-11-15 18:44", "2026-11-15 20:00", "", now))
    }
    @Test fun leapDaysAndInvalidInputAreHandledStrictly() {
        val range = PublishTimeRules.window(now)!!
        assertEquals(1..29, range.days(at("2028-02-10T12:00")))
        assertEquals(1..28, range.days(at("2027-02-10T12:00")))
        assertNull(PublishTimeRules.parse("2026-02-29 12:00"))
        assertNull(PublishTimeRules.period(""))
    }
    @Test fun boundsAdvanceAfterTimePassesAndRoundSecondsSafely() {
        val earlier = PublishTimeRules.window(now)!!
        val later = PublishTimeRules.window(now.plusMinutes(1))!!
        assertEquals(at("2026-11-15T18:46"), later.clamp(earlier.minimum))
        assertEquals(at("2026-11-16T00:00"), PublishTimeRules.window(at("2026-11-15T23:59:59"))!!.minimum)
        assertEquals(at("2026-11-15T20:01"), PublishTimeRules.window(now, at("2026-11-15T20:00:01"))!!.minimum)
    }
    @Test fun exposedCombinationsAlwaysStayWithinBounds() {
        val range = PublishTimeRules.window(now, maximum = at("2026-11-17T09:23"))!!
        for (day in range.days(range.minimum)) {
            val date = range.minimum.withDayOfMonth(day)
            for (hour in range.hours(date)) {
                val time = date.withHour(hour)
                for (minute in range.minutes(time)) {
                    val offered = time.withMinute(minute)
                    assertTrue(offered >= range.minimum && offered <= range.maximum)
                }
            }
        }
    }
}
