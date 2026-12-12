package com.lamansami7.fidelna

import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.Skill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ProgressMathTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun millisUtc(year: Int, month: Int, day: Int, hour: Int = 12): Long {
        val calendar = Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hour, 0, 0)
        }
        return calendar.timeInMillis
    }

    @Test
    fun levelsAdvanceEveryThreeHundredXp() {
        assertEquals(1, ProgressMath.levelForXp(0))
        assertEquals(1, ProgressMath.levelForXp(299))
        assertEquals(2, ProgressMath.levelForXp(300))
        assertEquals(2, ProgressMath.levelForXp(599))
        assertEquals(3, ProgressMath.levelForXp(600))
        assertEquals(0f, ProgressMath.levelProgress(0))
        assertEquals(0.5f, ProgressMath.levelProgress(150), 0.001f)
    }

    @Test
    fun quizXpRewardsAccuracyAndPerfectScores() {
        assertEquals(15, ProgressMath.xpForQuiz(0, 10))
        assertEquals(85, ProgressMath.xpForQuiz(10, 10))
        assertEquals(45, ProgressMath.xpForQuiz(6, 10))
        assertEquals(0, ProgressMath.xpForQuiz(0, 0))
    }

    @Test
    fun dayKeysAndOffsetsAreStable() {
        val newYear = millisUtc(2026, 1, 1, 23)
        assertEquals("2026-01-01", ProgressMath.dayKey(newYear, utc))
        assertEquals("2025-12-31", ProgressMath.offsetDayKey("2026-01-01", -1, utc))
        assertEquals("2026-01-08", ProgressMath.offsetDayKey("2026-01-01", 7, utc))
        assertEquals("2026-02-01", ProgressMath.offsetDayKey("2026-01-31", 1, utc))
    }

    @Test
    fun streakContinuesYesterdayAndToday() {
        assertEquals(1, ProgressMath.nextStreak(0, null, "2026-05-10", utc))
        assertEquals(4, ProgressMath.nextStreak(3, "2026-05-09", "2026-05-10", utc))
        assertEquals(3, ProgressMath.nextStreak(3, "2026-05-10", "2026-05-10", utc))
        assertEquals(1, ProgressMath.nextStreak(3, "2026-05-07", "2026-05-10", utc))
        assertEquals(3, ProgressMath.effectiveStreak(3, "2026-05-10", "2026-05-10", utc))
        assertEquals(3, ProgressMath.effectiveStreak(3, "2026-05-09", "2026-05-10", utc))
        assertEquals(0, ProgressMath.effectiveStreak(3, "2026-05-08", "2026-05-10", utc))
        assertEquals(0, ProgressMath.effectiveStreak(3, null, "2026-05-10", utc))
    }

    @Test
    fun weekKeysAreSevenConsecutiveDaysEndingToday() {
        val keys = ProgressMath.weekDayKeys("2026-03-10", utc)
        assertEquals(7, keys.size)
        assertEquals("2026-03-04", keys.first())
        assertEquals("2026-03-10", keys.last())
        assertEquals(7, keys.distinct().size)
    }

    @Test
    fun goalPercentIsClamped() {
        assertEquals(0, ProgressMath.goalPercent(0, 10))
        assertEquals(50, ProgressMath.goalPercent(5, 10))
        assertEquals(100, ProgressMath.goalPercent(20, 10))
        assertEquals(0, ProgressMath.goalPercent(5, 0))
    }

    @Test
    fun studyMinutesScaleBySkill() {
        assertTrue(ProgressMath.minutesFor(Skill.READING) > ProgressMath.minutesFor(Skill.VOCABULARY))
        assertEquals(ProgressMath.minutesFor(Skill.FIDEL), ProgressMath.minutesFor(Skill.FIDEL, 3) / 3)
        assertTrue(ProgressMath.minutesFor(Skill.QUIZ, 2) > ProgressMath.minutesFor(Skill.QUIZ))
    }
}
