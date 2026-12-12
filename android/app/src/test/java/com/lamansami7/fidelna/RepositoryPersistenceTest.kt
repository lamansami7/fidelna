package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.FidelRepository
import com.lamansami7.fidelna.data.ProgressStore
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.TigrinyaDialect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryPersistenceTest {

    private class InMemoryStore : ProgressStore {
        var value: String? = null
        override fun read(): String? = value
        override fun write(json: String) {
            value = json
        }
    }

    @Test
    fun progressSurvivesRepositoryRecreation() {
        val store = InMemoryStore()
        var now = 1_780_000_000_000L

        val first = FidelRepository(store) { now }
        first.completeOnboarding("Samson", 15)
        first.markCharacterLearned("ha")
        first.markWordLearned("g_selam", "ሰላም")
        first.completeReading("reading_first_sentences", "First sentences")
        first.recordQuiz("numbers", "Count on it", 8, 10)
        first.recordFlashcard("g_selam", known = true)
        first.recordListeningSession("Everyday words")
        first.completeCurriculumLesson("curriculum_l1_fidel", "The fidel and its seven orders")
        first.completeConversation("conversation_first_meeting", "First meeting")
        first.savePlacementLevel(2)
        first.setDialectPreference(TigrinyaDialect.TIGRAY)

        val before = first.state.value
        assertEquals(15, before.dailyGoalMinutes)
        assertEquals("Samson", before.name)
        assertTrue(before.xp > 0)

        // A new repository instance is what happens after the app process restarts.
        val second = FidelRepository(store) { now }
        val restored = second.state.value

        assertTrue(restored.onboardingComplete)
        assertEquals("Samson", restored.name)
        assertEquals(15, restored.dailyGoalMinutes)
        assertEquals(setOf("ha"), restored.learnedCharacters)
        assertEquals(setOf("g_selam"), restored.learnedWords)
        assertEquals(setOf("reading_first_sentences"), restored.completedReadings)
        assertEquals(80, restored.quizBest["numbers"])
        assertEquals(1, restored.quizAttempts["numbers"])
        assertEquals(setOf("g_selam"), restored.flashKnown)
        assertEquals(1, restored.listeningSessions)
        assertEquals(setOf("curriculum_l1_fidel"), restored.completedCurriculum)
        assertEquals(setOf("conversation_first_meeting"), restored.completedConversations)
        assertEquals(2, restored.placementLevel)
        assertEquals(TigrinyaDialect.TIGRAY, restored.dialectPreference)
        assertTrue(restored.cardBoxes.containsKey("g_selam"))
        assertTrue(restored.cardDueDays.containsKey("g_selam"))
        assertEquals(before.xp, restored.xp)
        assertEquals(before.daily.dayKey, restored.daily.dayKey)
        assertEquals(before.streak, restored.streak)
        assertTrue("first_steps should unlock and persist", "first_steps" in restored.achievementsUnlocked)
        assertTrue(restored.totalMinutes > 0)
    }

    @Test
    fun newDayResetsDailyTasksButKeepsLearnedProgress() {
        val store = InMemoryStore()
        var now = 1_780_000_000_000L
        val repo = FidelRepository(store) { now }
        repo.completeOnboarding("Learner", 10)
        repo.markCharacterLearned("ha")
        repo.markCharacterLearned("la")
        repo.recordQuiz("numbers", "Count on it", 10, 10)
        val firstDay = repo.state.value.daily.dayKey
        val streakBefore = repo.state.value.streak
        assertEquals(2, repo.state.value.daily.characters.size)
        assertTrue(repo.state.value.daily.quizzes >= 1)

        now += 86_400_000L
        val nextDayRepo = FidelRepository(store) { now }
        val nextDay = nextDayRepo.state.value

        assertEquals(ProgressMath.offsetDayKey(firstDay, 1), nextDay.daily.dayKey)
        assertEquals(0, nextDay.daily.minutes)
        assertEquals(0, nextDay.daily.quizzes)
        assertTrue(nextDay.daily.characters.isEmpty())
        assertFalse(nextDay.daily.challengeClaimed)
        assertEquals(streakBefore, nextDay.streak)
        assertEquals(setOf("ha", "la"), nextDay.learnedCharacters)
    }

    @Test
    fun malformedStoredDataFallsBackToFreshState() {
        val store = InMemoryStore().apply { value = "{not valid json" }
        val repo = FidelRepository(store) { 1_780_000_000_000L }
        assertFalse(repo.state.value.onboardingComplete)
        assertEquals(10, repo.state.value.dailyGoalMinutes)
    }
}
