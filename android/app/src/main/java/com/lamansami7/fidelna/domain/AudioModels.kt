package com.lamansami7.fidelna.domain

enum class TigrinyaDialect(val displayName: String, val shortName: String, val note: String) {
    ERITREAN(
        "Eritrean Tigrinya",
        "Eritrea",
        "Default study variety. Asmara usage is common in books, media and education.",
    ),
    TIGRAY(
        "Tigray Tigrinya",
        "Tigray",
        "Shown only for content with an identified Tigray speaker and completed review.",
    ),
    UNSPECIFIED(
        "Unspecified / learning standard",
        "Standard",
        "Used when a form is widely understood or no verified dialect label exists.",
    ),
}

enum class ReviewStatus(val label: String) {
    PENDING_NATIVE_REVIEW("Pending native review"),
    APPROVED("Reviewer approved"),
    REJECTED("Rejected"),
    SYNTHETIC("Synthetic voice"),
    ;

    val isVerified: Boolean get() = this == APPROVED
    val isPublishedNative: Boolean get() = this == APPROVED
}

enum class AudioCategory(val label: String, val routeKey: String) {
    FIDEL("Fidel letters", "fidel"),
    VOWEL_ORDER("Seven vowel orders", "orders"),
    WORD("Words", "words"),
    PHRASE("Phrases", "phrases"),
    SENTENCE("Sentences", "sentences"),
    CONVERSATION("Conversations", "conversations"),
    NUMBERS("Numbers & dates", "numbers"),
    READING("Reading passages", "readings"),
}

enum class ConsentScope(val label: String) {
    RECORDING("Record my voice"),
    STORAGE("Store the recording for review"),
    DISTRIBUTION("Include approved audio in the app"),
    OFFLINE_DOWNLOAD("Allow offline download"),
}

data class SpeakerProfile(
    val id: String,
    val displayName: String,
    val anonymous: Boolean,
    val dialect: TigrinyaDialect,
    val region: String = "",
    val consentVersion: String,
    val consentScopes: Set<ConsentScope>,
    val machineLearningConsent: Boolean = false,
    val approvedAt: String? = null,
) {
    val canPublish: Boolean
        get() = ConsentScope.RECORDING in consentScopes &&
            ConsentScope.STORAGE in consentScopes &&
            ConsentScope.DISTRIBUTION in consentScopes
}

data class AudioClip(
    val id: String,
    val text: String,
    val transliteration: String,
    val english: String,
    val category: AudioCategory,
    val intendedDialect: TigrinyaDialect = TigrinyaDialect.ERITREAN,
    val speaker: SpeakerProfile? = null,
    val reviewStatus: ReviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
    val assetPath: String? = null,
    val remoteUrl: String? = null,
    val durationMs: Long = 0L,
    val version: Int = 1,
    val supersedes: String? = null,
    val notes: String = "",
) {
    val hasBundledAudio: Boolean get() = !assetPath.isNullOrBlank()
    val hasRemoteAudio: Boolean get() = !remoteUrl.isNullOrBlank()
    val isVerifiedNative: Boolean get() =
        reviewStatus == ReviewStatus.APPROVED &&
            speaker != null &&
            speaker.canPublish &&
            (hasBundledAudio || hasRemoteAudio)

    val dialectLabel: String
        get() = if (isVerifiedNative) speaker?.dialect?.displayName ?: intendedDialect.displayName
        else "Dialect not verified"

    val speakerLabel: String
        get() = when {
            speaker == null -> "No native recording"
            speaker.anonymous -> "Anonymous native speaker"
            else -> speaker.displayName
        }

    val playbackSourceLabel: String
        get() = when {
            isVerifiedNative && hasBundledAudio -> "Native recording · bundled offline"
            isVerifiedNative && hasRemoteAudio -> "Native recording · download required"
            else -> "Device TTS fallback · synthetic"
        }
}

data class AudioSubmission(
    val id: String,
    val text: String,
    val transliteration: String,
    val dialect: TigrinyaDialect,
    val speakerName: String,
    val anonymous: Boolean,
    val consentVersion: String,
    val consentScopes: Set<ConsentScope>,
    val machineLearningConsent: Boolean,
    val filePath: String,
    val createdAt: Long,
    val durationMs: Long = 0L,
    val status: ReviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
    val notes: String = "",
)

data class AudioLibraryStats(
    val total: Int,
    val verifiedNative: Int,
    val pending: Int,
    val bundled: Int,
    val downloadable: Int,
)

data class LessonSection(val heading: String, val body: String)

data class LessonExample(
    val tigrinya: String,
    val transliteration: String,
    val english: String,
    val audioClipId: String? = null,
)

data class PracticeTask(
    val prompt: String,
    val hint: String,
    val modelAnswer: String,
)

data class CurriculumLesson(
    val id: String,
    val level: CurriculumLevel,
    val title: String,
    val subtitle: String,
    val minutes: Int,
    val objectives: List<String>,
    val sections: List<LessonSection>,
    val examples: List<LessonExample>,
    val practice: PracticeTask,
    val questions: List<QuizQuestion>,
    val reviewPoints: List<String>,
    val dialectNote: String? = null,
    val reviewStatus: ReviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
)

enum class CurriculumLevel(val order: Int, val title: String, val subtitle: String, val goal: String) {
    ONE(1, "First sounds", "Absolute beginner", "Read your first fidel and greet someone."),
    TWO(2, "Everyday words", "Beginner", "Talk about people, food, numbers and simple needs."),
    THREE(3, "Simple sentences", "Elementary", "Build sentences with to be, possession and requests."),
    FOUR(4, "Grammar in motion", "Intermediate", "Negate, describe and read short connected text."),
    FIVE(5, "Natural Tigrinya", "Advanced", "Follow longer text and understand regional variation."),
}

data class ConversationTurn(
    val speaker: String,
    val role: String,
    val tigrinya: String,
    val transliteration: String,
    val english: String,
    val reviewStatus: ReviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
    val dialect: TigrinyaDialect = TigrinyaDialect.UNSPECIFIED,
    val audioClipId: String? = null,
)

data class ConversationPractice(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val replyText: String,
)

data class Conversation(
    val id: String,
    val title: String,
    val setting: String,
    val level: CurriculumLevel,
    val description: String,
    val turns: List<ConversationTurn>,
    val questions: List<QuizQuestion>,
    val practice: ConversationPractice,
    val reviewStatus: ReviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
)

data class PlacementQuestion(
    val level: CurriculumLevel,
    val question: QuizQuestion,
)

data class PlacementResult(
    val recommendedLevel: CurriculumLevel,
    val correct: Int,
    val total: Int,
) {
    val percent: Int get() = if (total == 0) 0 else (correct * 100) / total
}

enum class RecommendationKind { CURRICULUM, REVIEW, PRONUNCIATION, CONVERSATION, AUDIO }

data class StudyRecommendation(
    val id: String,
    val kind: RecommendationKind,
    val title: String,
    val detail: String,
    val cta: String,
    val route: String,
)
