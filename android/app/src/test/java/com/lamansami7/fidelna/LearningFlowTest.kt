package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.DailyLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningFlowTest {

    private fun stateWith(daily: DailyLog = DailyLog("2026-06-01"), goal: Int = 10): AppState =
        AppState(daily = daily, dailyGoalMinutes = goal)

    @Test
    fun dailyChallengeRequiresAllFourTasks() {
        val incomplete = stateWith(
            DailyLog(
                dayKey = "2026-06-01",
                minutes = 9,
                characters = setOf("ha", "la"),
                quizzes = 1,
                flashcards = 5,
            ),
        )
        assertFalse(FidelContent.dailyComplete(incomplete))
        val complete = incomplete.copy(daily = incomplete.daily.copy(minutes = 10))
        assertTrue(FidelContent.dailyComplete(complete))
    }

    @Test
    fun dailyTaskTargetsFollowGoalForMinutesOnly() {
        val state = stateWith(goal = 20)
        val minutes = FidelContent.dailyTasks.first { it.id == "minutes" }
        val characters = FidelContent.dailyTasks.first { it.id == "characters" }
        assertEquals(20, FidelContent.dailyTarget(minutes, state))
        assertEquals(2, FidelContent.dailyTarget(characters, state))
    }

    @Test
    fun achievementsTrackRealCounters() {
        val alphabetTen = FidelContent.achievements.first { it.id == "alphabet_ten" }
        val state = AppState(learnedCharacters = FidelContent.letters.take(10).map { it.id }.toSet())
        assertEquals(10, alphabetTen.progress(state))
        assertTrue(alphabetTen.progress(state) >= alphabetTen.target)

        val streak = FidelContent.achievements.first { it.id == "streak_three" }
        assertEquals(3, streak.progress(AppState(bestStreak = 3)))

        val perfect = FidelContent.achievements.first { it.id == "perfect_quiz" }
        assertEquals(1, perfect.progress(AppState(quizBest = mapOf("fidel-sounds" to 100))))

        val reader = FidelContent.achievements.first { it.id == "reader" }
        val allReadings = AppState(completedReadings = FidelContent.readings.map { it.id }.toSet())
        assertEquals(FidelContent.readings.size, reader.progress(allReadings))
    }

    @Test
    fun nextReadingSkipsCompletedLessons() {
        val first = FidelContent.readings.first()
        val second = FidelContent.readings[1]
        val state = AppState(completedReadings = setOf(first.id))
        assertEquals(second, FidelContent.nextReading(state))
    }

    @Test
    fun levelAndGoalHelpersRespondToState() {
        val state = AppState(xp = 450, daily = DailyLog("2026-06-01", minutes = 5), dailyGoalMinutes = 10)
        assertEquals(2, state.level)
        assertEquals(0.5f, state.levelProgress, 0.001f)
        assertEquals(0.5f, state.goalProgress, 0.001f)
        assertFalse(state.goalMet)
        assertTrue(state.copy(daily = state.daily.copy(minutes = 10)).goalMet)
    }

    @Test
    fun allDailyTaskRoutesAreKnownDestinations() {
        val routes = setOf(
            "alphabet", "vocabulary", "reading", "writing", "listening", "pronunciation",
            "flashcards", "quiz", "recognition", "challenge", "learn", "progress", "achievements", "settings",
        )
        FidelContent.dailyTasks.forEach { task ->
            assertNotNull("Unknown route ${task.route}", routes.firstOrNull { it == task.route })
        }
    }
}
