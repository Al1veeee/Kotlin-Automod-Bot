package org.example.application.time

import java.time.Duration
import java.util.regex.Pattern

object DurationFormatter {
    private val durationPattern = Pattern.compile("""^(\d+)([smhd])$""", Pattern.CASE_INSENSITIVE)

    fun parse(value: String): Duration? {
        val matcher = durationPattern.matcher(value.trim())
        if (!matcher.matches()) return null
        val amount = matcher.group(1).toLong()
        return when (matcher.group(2).lowercase()) {
            "s" -> Duration.ofSeconds(amount)
            "m" -> Duration.ofMinutes(amount)
            "h" -> Duration.ofHours(amount)
            "d" -> Duration.ofDays(amount)
            else -> null
        }
    }

    fun format(duration: Duration): String {
        val days = duration.toDays()
        val hours = duration.minusDays(days).toHours()
        val minutes = duration.minusDays(days).minusHours(hours).toMinutes()
        val seconds = duration.minusDays(days).minusHours(hours).minusMinutes(minutes).seconds
        return listOfNotNull(
            days.takeIf { it > 0 }?.let { "${it}d" },
            hours.takeIf { it > 0 }?.let { "${it}h" },
            minutes.takeIf { it > 0 }?.let { "${it}m" },
            seconds.takeIf { it > 0 || duration.isZero }?.let { "${it}s" },
        ).joinToString(" ")
    }
}
