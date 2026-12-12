package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.data.PlacementContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.domain.ProgressMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningPlannerTest {

    private val today = "2026-06-10"

    @Test
    fun dueCardsRespectScheduleAndReviewedState() {
        val state = AppState(
            flashKnown = setOf("g_selam", "f_may"),
            flashReview = setOf("p_ade"),
            cardDueDays = mapOf(
                "g_selam" to "2026-06-11",
                "f_may" to "2026-06-09",
            ),
        )
        val due = LearningPlanner.dueCardWords(state, today).map { it.id }.toSet()
        assertTrue("f_may should be due", "f_may" in due)
        assertFalse("g_selam should not be due yet", "g_selam" in due)
        assertTrue("review words with no due date are due", "p_ade" in due)
        assertEquals(due.size, LearningPlanner.dueCount(state, today))
    }

    @Test
    fun reviewQuizIsAnswerableAndGroundedInState() {
        val state = AppState(
            flashReview = setOf("g_selam", "p_ade", "f_may"),
            learnedCharacters = setOf("ha", "la"),
        )
        val quiz = LearningPlanner.reviewQuiz(state, today)
        assertEquals("review", quiz.id)
        assertTrue(quiz.questions.size >= 5)
        assertEquals(quiz.questions.size, quiz.questions.map { it.id }.distinct().size)
        quiz.questions.forEach { question ->
            assertTrue(question.correctIndex in question.options.indices)
            assertTrue(question.options.size >= 3)
        }
    }

    @Test
    fun recommendationsAreUsefulAndHaveRoutes() {
        val state = AppState(onboardingComplete = true)
        val recommendations = LearningPlanner.recommendations(state, today)
        assertTrue(recommendations.isNotEmpty())
        recommendations.forEach {
            assertTrue(it.title.isNotBlank())
            assertTrue(it.route.isNotBlank())
            assertTrue(it.cta.isNotBlank())
        }
        assertTrue(recommendations.any { it.route == "placement" })
    }

    @Test
    fun nextLessonStartsAtPlacementLevelWhenNoLessonsAreComplete() {
        CurriculumLevel.entries.forEach { level ->
            val state = AppState(
                placementLevel = level.order,
                completedCurriculum = emptySet(),
            )
            val expected = CurriculumContent.lessonsFor(level).first()
            assertEquals(
                "Placement level ${level.order} should start at its first lesson",
                expected,
                LearningPlanner.nextCurriculumLesson(state),
            )
        }
    }

    @Test
    fun nextLessonPreservesCompletedProgressAndSkipsLowerLevels() {
        val levelThree = CurriculumContent.lessonsFor(CurriculumLevel.THREE)
        val completedLower = setOf(
            CurriculumContent.lessonsFor(CurriculumLevel.ONE).first().id,
            CurriculumContent.lessonsFor(CurriculumLevel.TWO).first().id,
        )
        val state = AppState(
            placementLevel = 3,
            completedCurriculum = completedLower,
        )
        assertEquals(levelThree.first(), LearningPlanner.nextCurriculumLesson(state))

        val afterFirstLevelThree = state.copy(
            completedCurriculum = completedLower + levelThree.first().id,
        )
        assertEquals(levelThree[1], LearningPlanner.nextCurriculumLesson(afterFirstLevelThree))
    }

    @Test
    fun placementRecommendationRoutePointsAtThePlacementLevelLesson() {
        val state = AppState(placementLevel = 3, completedCurriculum = emptySet())
        val recommendation = LearningPlanner.recommendations(state, today)
            .first { it.id.startsWith("rec_lesson_") }
        assertEquals(
            "curriculum/${CurriculumContent.lessonsFor(CurriculumLevel.THREE).first().id}",
            recommendation.route,
        )
    }

    @Test
    fun placementMapsScoreToLevel() {
        assertEquals(1, PlacementContent.result(0, 12).recommendedLevel.order)
        assertEquals(5, PlacementContent.result(12, 12).recommendedLevel.order)
        assertEquals(3, PlacementContent.result(6, 12).recommendedLevel.order)
        assertTrue(PlacementContent.questions.size >= 10)
        PlacementContent.questions.forEach { question ->
            assertTrue(question.question.correctIndex in question.question.options.indices)
        }
    }

    @Test
    fun reviewSchedulingWidensIntervals() {
        assertEquals(2, ProgressMath.nextReviewBox(1, true))
        assertEquals(5, ProgressMath.nextReviewBox(5, true))
        assertEquals(1, ProgressMath.nextReviewBox(4, false))
        assertEquals(1, ProgressMath.reviewIntervalDays(1))
        assertEquals(3, ProgressMath.reviewIntervalDays(2))
        assertEquals(7, ProgressMath.reviewIntervalDays(3))
        assertEquals(14, ProgressMath.reviewIntervalDays(4))
        assertEquals(30, ProgressMath.reviewIntervalDays(5))
        assertTrue(ProgressMath.isReviewDue("2026-06-09", today))
        assertFalse(ProgressMath.isReviewDue("2026-06-11", today))
        assertEquals(CurriculumLevel.entries.size, 5)
    }
}
