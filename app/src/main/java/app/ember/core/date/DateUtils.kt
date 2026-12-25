package app.ember.core.date

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    private val dayMonthYearFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
    private val monthUpperFormatter = DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)

    fun todayEpochDay(zone: ZoneId = ZoneId.systemDefault()): Long =
        LocalDate.now(zone).toEpochDay()

    fun currentYearMonth(zone: ZoneId = ZoneId.systemDefault()): YearMonth =
        YearMonth.now(zone)

    fun greetingForHour(hour: Int = LocalTime.now().hour): String = when (hour) {
        in 4..11 -> "GOOD MORNING"
        in 12..16 -> "GOOD AFTERNOON"
        in 17..21 -> "GOOD EVENING"
        else -> "GOOD NIGHT"
    }

    fun millisToLocalDate(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun epochDayToMillis(epochDay: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val nowTime = LocalTime.now(zone)
        return LocalDate.ofEpochDay(epochDay)
            .atTime(nowTime)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    fun epochDayAtStartOfDayMillis(epochDay: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
        LocalDate.ofEpochDay(epochDay).atStartOfDay(zone).toInstant().toEpochMilli()

    fun monthRangeMillis(yearMonth: YearMonth, zone: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val start = yearMonth.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endExclusive = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to endExclusive
    }

    fun formatDayHeader(
        date: LocalDate,
        today: LocalDate = LocalDate.now()
    ): String = when (date) {
        today -> "TODAY"
        today.minusDays(1) -> "YESTERDAY"
        else -> if (date.year == today.year) {
            date.format(dayMonthFormatter).uppercase(Locale.ENGLISH)
        } else {
            date.format(dayMonthYearFormatter).uppercase(Locale.ENGLISH)
        }
    }

    fun formatTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalTime().format(timeFormatter)

    fun formatShortDate(epochDay: Long, todayEpochDay: Long = todayEpochDay()): String {
        val date = LocalDate.ofEpochDay(epochDay)
        val today = LocalDate.ofEpochDay(todayEpochDay)
        return if (date.year == today.year) {
            date.format(dayMonthFormatter)
        } else {
            date.format(dayMonthYearFormatter)
        }
    }

    fun formatFullDateTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)
        return "${dt.format(dayMonthYearFormatter)} · ${dt.format(timeFormatter)}"
    }

    fun formatMonthYear(yearMonth: YearMonth): String =
        yearMonth.format(monthYearFormatter)

    fun formatMonthUpper(yearMonth: YearMonth): String =
        yearMonth.format(monthUpperFormatter).uppercase(Locale.ENGLISH)
}
