package com.lamansami7.fidelna.domain

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Pure progress rules. Kept free of Android types so they can be exercised by JVM unit tests.
 */
object ProgressMath {
    const val XP_PER_LEVEL = 300
    const val DAILY_CHALLENGE_XP = 60

    fun levelForXp(xp: Int): Int = (xp.coerceAtLeast(0) / XP_PER_LEVEL) + 1

    fun levelProgress(xp: Int): Float = (xp.coerceAtLeast(0) % XP_PER_LEVEL) / XP_PER_LEVEL.toFloat()

    fun xpForQuiz(correct: Int, total: Int): Int {
        if (total <= 0) return 0
        val base = 15
        val perCorrect = 5
        val perfectBonus = if (correct == total) 20 else 0
        return base + (correct.coerceIn(0, total) * perCorrect) + perfectBonus
    }

    fun dayKey(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun offsetDayKey(dayKey: String, offsetDays: Int, timeZone: TimeZone = TimeZone.getDefault()): String {
        val parts = dayKey.split("-")
        if (parts.size != 3) return dayKey
        val calendar = Calendar.getInstance(timeZone).apply {
            clear()
            set(parts[0].toIntOrNull() ?: 1970, (parts[1].toIntOrNull() ?: 1) - 1, parts[2].toIntOrNull() ?: 1)
            add(Calendar.DAY_OF_MONTH, offsetDays)
        }
        return dayKey(calendar.timeInMillis, timeZone)
    }

    /** A streak survives only if the last study day is today or yesterday. */
    fun effectiveStreak(streak: Int, lastStudyDay: String?, today: String, timeZone: TimeZone = TimeZone.getDefault()): Int {
        if (lastStudyDay == null) return 0
        return when (lastStudyDay) {
            today -> streak
            offsetDayKey(today, -1, timeZone) -> streak
            else -> 0
        }
    }

    fun nextStreak(current: Int, lastStudyDay: String?, today: String, timeZone: TimeZone = TimeZone.getDefault()): Int {
        if (lastStudyDay == null) return 1
        return when (lastStudyDay) {
            today -> current.coerceAtLeast(1)
            offsetDayKey(today, -1, timeZone) -> current + 1
            else -> 1
        }
    }

    fun weekDayKeys(today: String, timeZone: TimeZone = TimeZone.getDefault()): List<String> =
        (6 downTo 0).map { offsetDayKey(today, -it, timeZone) }

    fun shortWeekday(dayKey: String, timeZone: TimeZone = TimeZone.getDefault()): String {
        val parts = dayKey.split("-")
        if (parts.size != 3) return ""
        val calendar = Calendar.getInstance(timeZone).apply {
            clear()
            set(parts[0].toIntOrNull() ?: 1970, (parts[1].toIntOrNull() ?: 1) - 1, parts[2].toIntOrNull() ?: 1)
        }
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            else -> "S"
        }
    }

    fun goalPercent(minutes: Int, goal: Int): Int =
        if (goal <= 0) 0 else ((minutes.toFloat() / goal) * 100).toInt().coerceIn(0, 100)

    /** Lightweight Leitner scheduling: boxes 1..5 with widening review intervals. */
    fun nextReviewBox(currentBox: Int, recalled: Boolean): Int =
        if (!recalled) 1 else (currentBox.coerceIn(1, 5) + 1).coerceAtMost(5)

    fun reviewIntervalDays(box: Int): Int = when (box.coerceIn(1, 5)) {
        1 -> 1
        2 -> 3
        3 -> 7
        4 -> 14
        else -> 30
    }

    fun nextReviewDay(today: String, box: Int, timeZone: TimeZone = TimeZone.getDefault()): String =
        offsetDayKey(today, reviewIntervalDays(box), timeZone)

    fun isReviewDue(dueDay: String?, today: String): Boolean = dueDay == null || dueDay <= today

    fun placementLevel(correct: Int, total: Int): Int {
        if (total <= 0) return 1
        return when (((correct.toFloat() / total) * 10).toInt()) {
            in 0..2 -> 1
            in 3..4 -> 2
            in 5..6 -> 3
            in 7..8 -> 4
            else -> 5
        }
    }

    /** Completing a category of work contributes a small, predictable amount of study time. */
    fun minutesFor(skill: Skill, units: Int = 1): Int {
        val perUnit = when (skill) {
            Skill.FIDEL -> 2
            Skill.VOCABULARY -> 1
            Skill.READING -> 5
            Skill.WRITING -> 3
            Skill.LISTENING -> 2
            Skill.SPEAKING -> 2
            Skill.QUIZ -> 4
            Skill.CURRICULUM -> 5
            Skill.CONVERSATION -> 4
            Skill.REVIEW -> 2
        }
        return perUnit * units.coerceAtLeast(1)
    }
}
