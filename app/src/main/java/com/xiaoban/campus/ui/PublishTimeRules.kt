package com.xiaoban.campus.ui

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

internal object PublishTimeRules {
    val format: DateTimeFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
        .withResolverStyle(java.time.format.ResolverStyle.STRICT)
    fun parse(value: String): LocalDateTime? = runCatching { LocalDateTime.parse(value, format) }.getOrNull()
    fun nextMinute(now: LocalDateTime): LocalDateTime = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
    fun period(value: String): Pair<LocalDateTime, LocalDateTime>? = runCatching {
        val start = requireNotNull(parse(value.take(16)))
        require(value.length == 22 && value[16] == '-')
        start to start.toLocalDate().atTime(LocalTime.parse(value.substring(17)))
    }.getOrNull()

    fun window(now: LocalDateTime, minimum: LocalDateTime? = null, maximum: LocalDateTime? = null,
               activityStart: Boolean = false): MinuteWindow? {
        var lower = maxOf(nextMinute(now).plusMinutes(if (activityStart) 1 else 0), minimum ?: nextMinute(now))
        if (lower.second != 0 || lower.nano != 0) lower = lower.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
        val cap = if (activityStart) LocalTime.of(23, 58) else LocalTime.of(23, 59)
        if (lower.toLocalTime() > cap) lower = lower.toLocalDate().plusDays(1).atStartOfDay()
        var upper = maximum?.truncatedTo(ChronoUnit.MINUTES) ?: LocalDateTime.of(9999, 12, 31, 23, 59)
        if (upper.toLocalTime() > cap) upper = upper.toLocalDate().atTime(cap)
        return if (lower <= upper) MinuteWindow(lower, upper, cap) else null
    }

    fun helpValid(cutoff: String, complete: String, returns: String, now: LocalDateTime): Boolean {
        val first = parse(cutoff) ?: return false
        val second = parse(complete) ?: return false
        val last = if (returns.isBlank()) null else parse(returns) ?: return false
        return first > now && second >= first && (last == null || last >= second)
    }
    fun activityValid(event: String, cutoff: String, now: LocalDateTime): Boolean {
        val (start, end) = period(event) ?: return false
        val deadline = parse(cutoff) ?: return false
        return deadline > now && deadline < start && start < end
    }
}

internal data class MinuteWindow(val minimum: LocalDateTime, val maximum: LocalDateTime,
                                 val dailyLatest: LocalTime = LocalTime.of(23, 59)) {
    fun clamp(value: LocalDateTime): LocalDateTime {
        val bounded = value.truncatedTo(ChronoUnit.MINUTES).coerceIn(minimum, maximum)
        return if (bounded.toLocalTime() > dailyLatest) bounded.toLocalDate().atTime(dailyLatest) else bounded
    }
    fun years() = minimum.year..maximum.year
    fun months(value: LocalDateTime) =
        (if (value.year == minimum.year) minimum.monthValue else 1)..
        (if (value.year == maximum.year) maximum.monthValue else 12)
    fun days(value: LocalDateTime) =
        (if (value.year == minimum.year && value.monthValue == minimum.monthValue) minimum.dayOfMonth else 1)..
        (if (value.year == maximum.year && value.monthValue == maximum.monthValue) maximum.dayOfMonth else value.toLocalDate().lengthOfMonth())
    fun hours(value: LocalDateTime) =
        (if (value.toLocalDate() == minimum.toLocalDate()) minimum.hour else 0)..
        (if (value.toLocalDate() == maximum.toLocalDate()) maximum.hour else dailyLatest.hour)
    fun minutes(value: LocalDateTime): IntRange {
        val lower = if (value.toLocalDate() == minimum.toLocalDate() && value.hour == minimum.hour) minimum.minute else 0
        val upper = minOf(if (value.toLocalDate() == maximum.toLocalDate() && value.hour == maximum.hour) maximum.minute else 59,
            if (value.hour == dailyLatest.hour) dailyLatest.minute else 59)
        return lower..upper
    }
}
