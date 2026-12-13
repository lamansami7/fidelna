package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.toAppState
import com.lamansami7.fidelna.data.toJson
import com.lamansami7.fidelna.domain.ActivityEvent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.DailyLog
import com.lamansami7.fidelna.domain.Skill
import com.lamansami7.fidelna.domain.ThemeMode
import com.lamansami7.fidelna.domain.TigrinyaDialect
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class StateCodecTest {

    @Test
    fun fullStateRoundTripsThroughJson() {
        val state = AppState(
            onboardingComplete = true,
            name = "Samson",
            dailyGoalMinutes = 15,
            themeMode = ThemeMode.DARK,
            ttsEnabled = false,
            hapticsEnabled = false,
            startedDay = "2026-01-02",
            installDay = "2026-01-01",
            xp = 1234,
            streak = 4,
            bestStreak = 9,
            lastStudyDay = "2026-06-10",
            totalMinutes = 321,
            learnedCharacters = setOf("ha", "la", "hha"),
            learnedWords = setOf("g_selam", "p_ade"),
            completedReadings = setOf("reading_first_sentences"),
            writingPractices = setOf("ha", "ma"),
            quizBest = mapOf("fidel-sounds" to 90, "numbers" to 100),
            quizAttempts = mapOf("fidel-sounds" to 2, "numbers" to 1),
            flashKnown = setOf("g_selam"),
            flashReview = setOf("p_ade"),
            weeklyMinutes = mapOf("2026-06-09" to 12, "2026-06-10" to 15),
            skillSessions = mapOf(Skill.FIDEL.name to 4, Skill.QUIZ.name to 2),
            listeningSessions = 3,
            pronunciationSessions = 2,
            challengesCompleted = 5,
            achievementsUnlocked = setOf("first_steps", "alphabet_ten"),
            achievementDates = mapOf("first_steps" to "2026-06-01", "alphabet_ten" to "2026-06-08"),
            daily = DailyLog(
                dayKey = "2026-06-10",
                minutes = 15,
                characters = setOf("ha", "la"),
                quizzes = 1,
                flashcards = 5,
                lessons = 1,
                challengeClaimed = true,
            ),
            recentActivity = listOf(
                ActivityEvent(
                    dayKey = "2026-06-10",
                    title = "Quiz complete",
                    detail = "Fidel sounds · 90%",
                    skill = Skill.QUIZ,
                    timestamp = 1_780_000_000_000L,
                ),
            ),
            dialectPreference = TigrinyaDialect.TIGRAY,
            completedCurriculum = setOf("curriculum_l1_fidel"),
            completedConversations = setOf("conversation_first_meeting"),
            placementLevel = 3,
            cardBoxes = mapOf("g_selam" to 3, "p_ade" to 1),
            cardDueDays = mapOf("g_selam" to "2026-06-17", "p_ade" to "2026-06-11"),
            downloadedAudio = setOf("audio_fidel_ha"),
        )

        val restored = JSONObject(state.toJson().toString()).toAppState()
        assertEquals(state, restored)
    }

    @Test
    fun defaultStateRoundTrips() {
        val restored = JSONObject(AppState().toJson().toString()).toAppState()
        assertEquals(AppState(), restored)
    }
}
