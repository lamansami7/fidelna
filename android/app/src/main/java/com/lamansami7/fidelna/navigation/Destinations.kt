package com.lamansami7.fidelna.navigation

import android.net.Uri

object Destinations {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val LEARN = "learn"
    const val SPEAK = "speak"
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
    const val FLASHCARDS_DUE = "flashcards-due"
    const val QUIZZES = "quiz"
    const val QUIZ_RUN = "quiz/{quizId}"
    const val CHALLENGE = "challenge"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"

    const val AUDIO = "audio"
    const val DOWNLOADS = "downloads"
    const val COACH = "coach?text={text}"
    const val STUDIO = "studio"
    const val CONVERSATIONS = "conversations"
    const val CONVERSATION = "conversation/{conversationId}"
    const val DIALECTS = "dialects"
    const val CURRICULUM = "curriculum"
    const val CURRICULUM_LESSON = "curriculum/{lessonId}"
    const val PLACEMENT = "placement"
    const val REVIEW = "review"

    fun character(id: String) = "character/$id"
    fun reading(id: String) = "reading/$id"
    fun quiz(id: String) = "quiz/$id"
    fun writing(letterId: String? = null) = if (letterId.isNullOrBlank()) "writing" else "writing?letter=$letterId"
    fun coach(text: String? = null) = if (text.isNullOrBlank()) "coach" else "coach?text=${Uri.encode(text)}"
    fun curriculumLesson(id: String) = "curriculum/$id"
    fun conversation(id: String) = "conversation/$id"

    val tabRoutes = setOf(HOME, LEARN, SPEAK, PROGRESS, PROFILE)
}
