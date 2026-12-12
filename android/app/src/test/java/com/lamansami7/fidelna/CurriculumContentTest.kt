package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.domain.ReviewStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumContentTest {

    @Test
    fun levelsOneToFiveExistAndAllHaveLessons() {
        assertEquals(5, CurriculumLevel.entries.size)
        CurriculumLevel.entries.forEach { level ->
            assertTrue("Level ${level.order} needs lessons", CurriculumContent.lessonsFor(level).isNotEmpty())
        }
        assertTrue(CurriculumContent.lessons.size >= 10)
    }

    @Test
    fun lessonIdsAndQuestionIdsAreUnique() {
        val ids = CurriculumContent.lessons.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        val questionIds = CurriculumContent.lessons.flatMap { lesson -> lesson.questions.map { it.id } }
        assertEquals(questionIds.size, questionIds.distinct().size)
    }

    @Test
    fun everyLessonHasObjectivesExamplesPracticeAndValidQuiz() {
        CurriculumContent.lessons.forEach { lesson ->
            assertTrue(lesson.title.isNotBlank())
            assertTrue(lesson.objectives.isNotEmpty())
            assertTrue(lesson.sections.isNotEmpty())
            assertTrue(lesson.examples.isNotEmpty())
            assertTrue(lesson.questions.size >= 2)
            assertTrue(lesson.practice.prompt.isNotBlank())
            assertTrue(lesson.practice.modelAnswer.isNotBlank())
            assertTrue(lesson.reviewPoints.isNotEmpty())
            assertEquals(ReviewStatus.PENDING_NATIVE_REVIEW, lesson.reviewStatus)
            lesson.questions.forEach { question ->
                assertTrue(question.options.size >= 3)
                assertTrue(question.correctIndex in question.options.indices)
                assertTrue(question.explanation.isNotBlank())
            }
            lesson.examples.forEach { example ->
                assertTrue("${lesson.id} example should use Ethiopic script", example.tigrinya.any { it.code in 0x1200..0x137F })
                assertFalse(example.english.isBlank())
            }
        }
    }

    @Test
    fun levelProgressTracksCompletedLessons() {
        val level = CurriculumLevel.ONE
        val lessons = CurriculumContent.lessonsFor(level)
        assertEquals(0f, CurriculumContent.levelProgress(level, emptySet()), 0.001f)
        assertEquals(
            1f,
            CurriculumContent.levelProgress(level, lessons.map { it.id }.toSet()),
            0.001f,
        )
    }

    @Test
    fun nextLessonSkipsCompletedLessons() {
        val first = CurriculumContent.lessons.first()
        assertEquals(CurriculumContent.lessons[1], CurriculumContent.nextLesson(setOf(first.id)))
    }
}
