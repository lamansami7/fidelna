package com.lamansami7.fidelna.data

import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.Quiz
import com.lamansami7.fidelna.domain.QuizQuestion
import com.lamansami7.fidelna.domain.RecommendationKind
import com.lamansami7.fidelna.domain.StudyRecommendation
import com.lamansami7.fidelna.domain.VocabWord

/**
 * Small, explainable learning engine. Recommendations are derived from actual state (due cards,
 * quiz weakness, incomplete lessons and daily challenge) rather than XP alone.
 */
object LearningPlanner {

    fun dueCardWords(state: AppState, today: String): List<VocabWord> {
        val reviewed = state.flashKnown + state.flashReview
        return FidelContent.vocabulary
            .filter { it.id in reviewed }
            .filter { word ->
                val due = state.cardDueDays[word.id]
                due == null || due <= today
            }
    }

    fun weakQuizzes(state: AppState): List<Quiz> = FidelContent.quizzes
        .filter { (state.quizAttempts[it.id] ?: 0) > 0 }
        .filter { (state.quizBest[it.id] ?: 0) < 70 }
        .sortedBy { state.quizBest[it.id] ?: 0 }

    /**
     * Start the path at the learner's placement level while preserving completed progress.
     * Lower-level lessons that were skipped by a higher placement are only offered after the
     * at-or-above-level path is complete.
     */
    fun nextCurriculumLesson(state: AppState) = nextLessonForPlacement(
        completed = state.completedCurriculum,
        placementLevel = state.placementLevel,
    )

    fun nextLessonForPlacement(
        completed: Set<String>,
        placementLevel: Int?,
    ): com.lamansami7.fidelna.domain.CurriculumLesson? {
        val startLevel = (placementLevel ?: 1).coerceIn(1, 5)
        val atOrAbove = CurriculumContent.lessons.firstOrNull {
            it.level.order >= startLevel && it.id !in completed
        }
        return atOrAbove ?: CurriculumContent.lessons.firstOrNull { it.id !in completed }
    }

    fun currentLevel(state: AppState): CurriculumLevel {
        val recommended = state.placementLevel ?: 1
        val next = nextCurriculumLesson(state)
        return when {
            next != null -> next.level
            else -> CurriculumLevel.entries.firstOrNull { it.order == recommended } ?: CurriculumLevel.FIVE
        }
    }

    fun recommendations(state: AppState, today: String): List<StudyRecommendation> {
        val result = mutableListOf<StudyRecommendation>()
        val due = dueCardWords(state, today)
        val nextLesson = nextCurriculumLesson(state)

        if (due.isNotEmpty()) {
            result += StudyRecommendation(
                id = "rec_review",
                kind = RecommendationKind.REVIEW,
                title = "Review ${due.size} due ${if (due.size == 1) "card" else "cards"}",
                detail = "Spaced repetition picked these words because their next review is due.",
                cta = "Review now",
                route = "review",
            )
        }
        if (state.placementLevel == null && state.completedCurriculum.isEmpty()) {
            result += StudyRecommendation(
                id = "rec_placement",
                kind = RecommendationKind.CURRICULUM,
                title = "Find your starting level",
                detail = "A 12-question check suggests where to begin. You can override it.",
                cta = "Take placement",
                route = "placement",
            )
        }
        if (nextLesson != null) {
            result += StudyRecommendation(
                id = "rec_lesson_${nextLesson.id}",
                kind = RecommendationKind.CURRICULUM,
                title = nextLesson.title,
                detail = "Level ${nextLesson.level.order} · ${nextLesson.subtitle}",
                cta = "Continue lesson",
                route = "curriculum/${nextLesson.id}",
            )
        }
        val weak = weakQuizzes(state).firstOrNull()
        if (weak != null) {
            result += StudyRecommendation(
                id = "rec_weak_${weak.id}",
                kind = RecommendationKind.REVIEW,
                title = "Revisit ${weak.title}",
                detail = "Best score ${state.quizBest[weak.id] ?: 0}% — a focused retry will help.",
                cta = "Retry quiz",
                route = "quiz/${weak.id}",
            )
        }
        val nextConversation = ConversationContent.nextConversation(state.completedConversations)
        if (nextConversation != null && (state.completedCurriculum.size >= 2 || state.placementLevel != null)) {
            result += StudyRecommendation(
                id = "rec_conversation_${nextConversation.id}",
                kind = RecommendationKind.CONVERSATION,
                title = nextConversation.title,
                detail = "Role-play a real situation: ${nextConversation.setting}",
                cta = "Open dialogue",
                route = "conversation/${nextConversation.id}",
            )
        }
        if (state.pronunciationSessions < 3) {
            result += StudyRecommendation(
                id = "rec_pronunciation",
                kind = RecommendationKind.PRONUNCIATION,
                title = "Record a short phrase",
                detail = "Listen, record yourself, compare and repeat. No accuracy score is invented.",
                cta = "Open coach",
                route = "coach",
            )
        }
        if (result.isEmpty()) {
            result += StudyRecommendation(
                id = "rec_audio",
                kind = RecommendationKind.AUDIO,
                title = "Explore the audio library",
                detail = "Hear what is available and see which recordings await native review.",
                cta = "Open library",
                route = "audio",
            )
        }
        return result.take(4)
    }

    fun reviewQuiz(state: AppState, today: String): Quiz {
        val due = dueCardWords(state, today).ifEmpty {
            FidelContent.vocabulary.filter { it.id in state.flashReview || it.id !in state.flashKnown }.take(10)
        }
        val questions = mutableListOf<QuizQuestion>()
        val used = mutableSetOf<String>()
        val pool = FidelContent.vocabulary.filter { it.category != com.lamansami7.fidelna.domain.VocabCategory.PHRASES }
        due.take(10).forEachIndexed { index, word ->
            val distractors = pool.filter { it.id != word.id }
                .map { it.english }
                .filter { it != word.english }
                .distinct()
                .take(3)
            val options = distractors.toMutableList().also {
                it.add(index % (it.size + 1).coerceAtLeast(1), word.english)
            }
            val id = "review_vocab_${word.id}"
            used += id
            questions += QuizQuestion(
                id = id,
                prompt = "What does this word mean?",
                tigrinya = word.tigrinya,
                options = options,
                correctIndex = options.indexOf(word.english),
                explanation = "${word.tigrinya} (${word.transliteration}) = “${word.english}”.",
            )
        }
        if (questions.size < 10) {
            val letterPool = FidelContent.letters.filter { it.id !in state.learnedCharacters }
            letterPool.take(10 - questions.size).forEach { letter ->
                val id = "review_fidel_${letter.id}"
                if (used.add(id)) {
                    val others = FidelContent.letters.filter { it.id != letter.id }.take(3)
                    val options = (others.map { it.transliterations.first() } + letter.transliterations.first()).distinct()
                    questions += QuizQuestion(
                        id = id,
                        prompt = "Which sound does this character represent?",
                        tigrinya = letter.base,
                        options = options,
                        correctIndex = options.indexOf(letter.transliterations.first()),
                        explanation = "${letter.base} begins the ${letter.name} family.",
                    )
                }
            }
        }
        while (questions.size < 5) {
            val word = FidelContent.vocabulary[questions.size % FidelContent.vocabulary.size]
            val id = "review_fill_${word.id}_${questions.size}"
            val options = (FidelContent.vocabulary.filter { it.id != word.id }.take(3).map { it.english } + word.english).distinct()
            questions += QuizQuestion(
                id = id,
                prompt = "What does this word mean?",
                tigrinya = word.tigrinya,
                options = options,
                correctIndex = options.indexOf(word.english),
                explanation = "${word.tigrinya} = ${word.english}.",
            )
        }
        return Quiz(
            id = "review",
            title = "Smart review",
            subtitle = "Mixed review chosen from due cards and unfinished fidel.",
            category = "Review",
            minutes = 5,
            accent = 0xFFE9F0E9,
            questions = questions.take(10),
        )
    }

    fun dueCount(state: AppState, today: String): Int = dueCardWords(state, today).size

    fun levelSummary(state: AppState): String {
        val next = nextCurriculumLesson(state) ?: return "Curriculum complete"
        return "Level ${next.level.order} · ${next.level.title}"
    }

    fun reviewScheduleLabel(dueDay: String?, today: String): String = when {
        dueDay == null -> "Due now"
        dueDay <= today -> "Due now"
        else -> "Due $dueDay"
    }

    @Suppress("unused")
    fun progressPercentForLevel(state: AppState, level: CurriculumLevel): Float =
        ProgressMath.goalPercent(
            (CurriculumContent.levelProgress(level, state.completedCurriculum) * 100).toInt(),
            100,
        ) / 100f
}
