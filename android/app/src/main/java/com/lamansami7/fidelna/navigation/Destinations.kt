package com.lamansami7.fidelna.navigation

object Destinations {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val LEARN = "learn"
    const val PRACTICE = "practice"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"

    const val ALPHABET = "alphabet"
    const val CHARACTER = "character/{letterId}"
    const val RECOGNITION = "recognition"
    const val VOCABULARY = "vocabulary"
    const val READING = "reading"
    const val READING_LESSON = "reading/{lessonId}"
    const val WRITING = "writing?letter={letterId}"
    const val LISTENING = "listening"
    const val PRONUNCIATION = "pronunciation"
    const val FLASHCARDS = "flashcards"
    const val QUIZZES = "quiz"
    const val QUIZ_RUN = "quiz/{quizId}"
    const val CHALLENGE = "challenge"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"

    fun character(id: String) = "character/$id"
    fun reading(id: String) = "reading/$id"
    fun quiz(id: String) = "quiz/$id"
    fun writing(letterId: String? = null) = if (letterId.isNullOrBlank()) "writing" else "writing?letter=$letterId"

    val tabRoutes = setOf(HOME, LEARN, PRACTICE, PROGRESS, PROFILE)
}
