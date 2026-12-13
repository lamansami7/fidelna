package com.lamansami7.fidelna.domain

import androidx.compose.ui.graphics.vector.ImageVector

/** The Ge'ez script has seven vowel orders. This enum keeps their labels in one place. */
enum class FidelOrder(val label: String, val transliteration: String) {
    FIRST("1", "ä"),
    SECOND("2", "u"),
    THIRD("3", "i"),
    FOURTH("4", "a"),
    FIFTH("5", "e"),
    SIXTH("6", "ə"),
    SEVENTH("7", "o");

    companion object {
        val all = entries
    }
}

data class FidelLetter(
    val id: String,
    val base: String,
    val forms: List<String>,
    val transliterations: List<String>,
    val family: String,
    val name: String,
    val latin: String,
    val sound: String,
    val description: String,
    val examples: List<WordExample> = emptyList(),
) {
    val orderCount: Int get() = forms.size
}

data class WordExample(val tigrinya: String, val transliteration: String, val english: String)

enum class VocabCategory(val title: String, val subtitle: String) {
    GREETINGS("Greetings", "Say hello with confidence"),
    PEOPLE("People", "Family and the people around you"),
    NUMBERS("Numbers", "Count from one to ten"),
    FOOD("Food & Drink", "Everyday kitchen words"),
    PLACES("Places", "Find your way around town"),
    TIME("Time", "Days, hours and moments"),
    NATURE("Nature", "The world outside"),
    THINGS("Things", "Objects and words you need"),
    ACTIONS("Actions", "Useful everyday verbs"),
    PHRASES("Useful phrases", "Ready-to-use sentences"),
}

data class VocabWord(
    val id: String,
    val tigrinya: String,
    val transliteration: String,
    val english: String,
    val category: VocabCategory,
    val note: String? = null,
    val example: WordExample? = null,
)

data class ReadingSentence(
    val tigrinya: String,
    val transliteration: String,
    val english: String,
    val words: List<WordGloss> = emptyList(),
)

data class WordGloss(val tigrinya: String, val english: String)

data class ReadingQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class ReadingLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val minutes: Int,
    val paragraphs: List<ReadingSentence>,
    val questions: List<ReadingQuestion>,
    val accent: Long = 0xFFE9F0E9,
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val tigrinya: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class Quiz(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val minutes: Int,
    val questions: List<QuizQuestion>,
    val accent: Long = 0xFFF4EBD7,
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val iconName: String,
    val xp: Int = 0,
    val progress: (AppState) -> Int,
)

data class DailyTaskDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val route: String,
)

data class DailyLog(
    val dayKey: String,
    val minutes: Int = 0,
    val characters: Set<String> = emptySet(),
    val quizzes: Int = 0,
    val flashcards: Int = 0,
    val lessons: Int = 0,
    val challengeClaimed: Boolean = false,
)

enum class Skill(val label: String) {
    FIDEL("Fidel"),
    VOCABULARY("Vocabulary"),
    READING("Reading"),
    WRITING("Writing"),
    LISTENING("Listening"),
    SPEAKING("Speaking"),
    QUIZ("Quizzes"),
    CURRICULUM("Lessons"),
    CONVERSATION("Conversations"),
    REVIEW("Review"),
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class ActivityEvent(
    val dayKey: String,
    val title: String,
    val detail: String,
    val skill: Skill,
    val timestamp: Long,
)

data class AppState(
    val onboardingComplete: Boolean = false,
    val name: String = "",
    val dailyGoalMinutes: Int = 10,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val ttsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val startedDay: String? = null,
    val xp: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastStudyDay: String? = null,
    val totalMinutes: Int = 0,
    val learnedCharacters: Set<String> = emptySet(),
    val learnedWords: Set<String> = emptySet(),
    val completedReadings: Set<String> = emptySet(),
    val writingPractices: Set<String> = emptySet(),
    val quizBest: Map<String, Int> = emptyMap(),
    val quizAttempts: Map<String, Int> = emptyMap(),
    val flashKnown: Set<String> = emptySet(),
    val flashReview: Set<String> = emptySet(),
    val weeklyMinutes: Map<String, Int> = emptyMap(),
    val skillSessions: Map<String, Int> = emptyMap(),
    val listeningSessions: Int = 0,
    val pronunciationSessions: Int = 0,
    val challengesCompleted: Int = 0,
    val achievementsUnlocked: Set<String> = emptySet(),
    val achievementDates: Map<String, String> = emptyMap(),
    val daily: DailyLog = DailyLog(dayKey = ""),
    val recentActivity: List<ActivityEvent> = emptyList(),
    val installDay: String = "",
    val dialectPreference: TigrinyaDialect = TigrinyaDialect.ERITREAN,
    val completedCurriculum: Set<String> = emptySet(),
    val completedConversations: Set<String> = emptySet(),
    val placementLevel: Int? = null,
    val cardBoxes: Map<String, Int> = emptyMap(),
    val cardDueDays: Map<String, String> = emptyMap(),
    val downloadedAudio: Set<String> = emptySet(),
) {
    val level: Int get() = ProgressMath.levelForXp(xp)
    val levelProgress: Float get() = ProgressMath.levelProgress(xp)
    val xpIntoLevel: Int get() = xp % ProgressMath.XP_PER_LEVEL
    val goalProgress: Float get() = (daily.minutes.toFloat() / dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
    val goalMet: Boolean get() = daily.minutes >= dailyGoalMinutes
}
