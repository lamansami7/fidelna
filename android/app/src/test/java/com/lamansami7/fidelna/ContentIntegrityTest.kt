package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.VocabCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentIntegrityTest {

    @Test
    fun fidelHas32BaseLettersAndSevenOrdersEach() {
        assertEquals(32, FidelContent.letters.size)
        FidelContent.letters.forEach { letter ->
            assertEquals("${letter.id} should have seven forms", 7, letter.forms.size)
            assertEquals("${letter.id} base should be first form", letter.forms.first(), letter.base)
            assertEquals(7, letter.transliterations.size)
            assertTrue("${letter.id} name should not be blank", letter.name.isNotBlank())
            assertTrue("${letter.id} sound should not be blank", letter.sound.isNotBlank())
            assertTrue("${letter.id} description should not be blank", letter.description.isNotBlank())
        }
        assertEquals(32, FidelContent.letters.map { it.id }.distinct().size)
    }

    @Test
    fun everyFidelFormIsUnique() {
        val forms = FidelContent.letters.flatMap { it.forms }
        assertEquals(32 * 7, forms.size)
        assertEquals("Every fidel character should be unique", forms.size, forms.distinct().size)
    }

    @Test
    fun letterLookupsAndNavigationWork() {
        val first = FidelContent.letters.first()
        assertNotNull(FidelContent.letter(first.id))
        assertEquals(FidelContent.letters[1], FidelContent.nextLetter(first.id))
        assertEquals(FidelContent.letters.last(), FidelContent.previousLetter(first.id))
        assertEquals(FidelContent.letters.first(), FidelContent.nextLetter(FidelContent.letters.last().id))
    }

    @Test
    fun vocabularyIsWellFormedAndComplete() {
        val words = FidelContent.vocabulary
        assertTrue(words.size >= 70)
        assertEquals(words.size, words.map { it.id }.distinct().size)
        VocabCategory.entries.forEach { category ->
            assertTrue("${category.name} should have words", FidelContent.wordsIn(category).isNotEmpty())
        }
        words.forEach { word ->
            assertTrue(word.id.isNotBlank())
            assertTrue("${word.id} tigrinya missing", word.tigrinya.isNotBlank())
            assertTrue("${word.id} transliteration missing", word.transliteration.isNotBlank())
            assertTrue("${word.id} english missing", word.english.isNotBlank())
            assertTrue("${word.id} should use Ethiopic script", word.tigrinya.any { it.code in 0x1200..0x137F })
        }
    }

    @Test
    fun readingLessonsAreWellFormed() {
        assertTrue(FidelContent.readings.size >= 5)
        assertEquals(FidelContent.readings.size, FidelContent.readings.map { it.id }.distinct().size)
        FidelContent.readings.forEach { lesson ->
            assertTrue(lesson.title.isNotBlank())
            assertTrue(lesson.paragraphs.isNotEmpty())
            assertTrue(lesson.questions.isNotEmpty())
            lesson.paragraphs.forEach { sentence ->
                assertTrue(sentence.tigrinya.any { it.code in 0x1200..0x137F })
                assertTrue(sentence.english.isNotBlank())
            }
            lesson.questions.forEach { question ->
                assertTrue("Options for '${question.prompt}'", question.options.size >= 3)
                assertTrue(
                    "Correct answer out of range for '${question.prompt}'",
                    question.correctIndex in question.options.indices,
                )
                assertTrue(question.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun quizzesAreAnswerable() {
        assertTrue(FidelContent.quizzes.size >= 6)
        val allIds = mutableSetOf<String>()
        FidelContent.quizzes.forEach { quiz ->
            assertTrue("${quiz.id} should have questions", quiz.questions.size >= 5)
            quiz.questions.forEach { question ->
                assertTrue("Duplicate question id ${question.id}", allIds.add(question.id))
                assertTrue("${question.id} needs options", question.options.size >= 3)
                assertTrue(
                    "Correct index out of bounds for ${question.id}",
                    question.correctIndex in question.options.indices,
                )
                assertTrue("${question.id} needs an explanation", question.explanation.isNotBlank())
                assertEquals("${question.id} options should not contain blanks", 0, question.options.count { it.isBlank() })
            }
        }
        assertTrue(FidelContent.recognitionQuiz.questions.size >= 8)
    }

    @Test
    fun dailyTasksAndAchievementsAreWellFormed() {
        assertEquals(4, FidelContent.dailyTasks.size)
        assertEquals(4, FidelContent.dailyTasks.map { it.id }.distinct().size)
        assertTrue(FidelContent.achievements.size >= 10)
        assertEquals(FidelContent.achievements.size, FidelContent.achievements.map { it.id }.distinct().size)
        FidelContent.achievements.forEach { achievement ->
            assertTrue(achievement.title.isNotBlank())
            assertTrue(achievement.description.isNotBlank())
            assertTrue(achievement.target > 0)
            assertTrue(achievement.progress(com.lamansami7.fidelna.domain.AppState()) >= 0)
        }
    }

    @Test
    fun contentIdsReferencedByNavigationExist() {
        assertNotNull(FidelContent.reading("reading_first_sentences"))
        assertNotNull(FidelContent.quiz("fidel-sounds"))
        assertNotNull(FidelContent.wordById["g_selam"])
        FidelContent.letters.forEach { assertNotNull(FidelContent.letter(it.id)) }
    }
}
