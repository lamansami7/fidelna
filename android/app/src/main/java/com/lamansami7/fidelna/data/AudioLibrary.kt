package com.lamansami7.fidelna.data

import com.lamansami7.fidelna.domain.AudioCategory
import com.lamansami7.fidelna.domain.AudioClip
import com.lamansami7.fidelna.domain.AudioLibraryStats
import com.lamansami7.fidelna.domain.ReviewStatus
import com.lamansami7.fidelna.domain.TigrinyaDialect

/**
 * The catalogue of every item that needs a native recording. No clip is marked approved and no
 * asset is bundled in this build. The catalogue is deliberately real: it drives the player,
 * contributor studio, review queue and future content packs.
 */
object AudioLibrary {

    private val clips: List<AudioClip> by lazy {
        val result = mutableListOf<AudioClip>()

        FidelContent.letters.forEach { letter ->
            result += AudioClip(
                id = "audio_fidel_${letter.id}",
                text = letter.base,
                transliteration = letter.transliterations.first(),
                english = "${letter.name} — first order of the ${letter.family} family",
                category = AudioCategory.FIDEL,
                intendedDialect = TigrinyaDialect.ERITREAN,
                reviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
                notes = "Awaiting a verified native speaker and reviewer.",
            )
            letter.forms.forEachIndexed { index, form ->
                result += AudioClip(
                    id = "audio_order_${letter.id}_${index + 1}",
                    text = form,
                    transliteration = letter.transliterations[index],
                    english = "${letter.name} — vowel order ${index + 1} (${letter.transliterations[index]})",
                    category = AudioCategory.VOWEL_ORDER,
                    intendedDialect = TigrinyaDialect.ERITREAN,
                    reviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
                )
            }
        }

        FidelContent.vocabulary.forEach { word ->
            val category = when (word.category) {
                com.lamansami7.fidelna.domain.VocabCategory.NUMBERS -> AudioCategory.NUMBERS
                com.lamansami7.fidelna.domain.VocabCategory.PHRASES,
                com.lamansami7.fidelna.domain.VocabCategory.GREETINGS -> AudioCategory.PHRASE
                else -> AudioCategory.WORD
            }
            result += AudioClip(
                id = "audio_word_${word.id}",
                text = word.tigrinya,
                transliteration = word.transliteration,
                english = word.english,
                category = category,
                intendedDialect = TigrinyaDialect.ERITREAN,
                reviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
                notes = word.note ?: "Awaiting native review.",
            )
        }

        FidelContent.readings.forEach { reading ->
            reading.paragraphs.forEachIndexed { index, sentence ->
                result += AudioClip(
                    id = "audio_sentence_${reading.id}_$index",
                    text = sentence.tigrinya,
                    transliteration = sentence.transliteration,
                    english = sentence.english,
                    category = AudioCategory.SENTENCE,
                    intendedDialect = TigrinyaDialect.ERITREAN,
                    reviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
                )
            }
        }

        ConversationContent.conversations.forEach { conversation ->
            conversation.turns.forEachIndexed { index, turn ->
                result += AudioClip(
                    id = "audio_conversation_${conversation.id}_$index",
                    text = turn.tigrinya,
                    transliteration = turn.transliteration,
                    english = turn.english,
                    category = AudioCategory.CONVERSATION,
                    intendedDialect = TigrinyaDialect.UNSPECIFIED,
                    reviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
                    notes = "${conversation.title} · ${turn.speaker} (${turn.role})",
                )
            }
        }

        result
    }

    val all: List<AudioClip> get() = clips

    val byId: Map<String, AudioClip> by lazy { clips.associateBy { it.id } }

    fun clip(id: String?): AudioClip? = byId[id]

    fun forText(text: String): AudioClip? = clips.firstOrNull { it.text == text }

    fun inCategory(category: AudioCategory?): List<AudioClip> =
        if (category == null) clips else clips.filter { it.category == category }

    fun search(query: String, category: AudioCategory? = null): List<AudioClip> {
        val base = inCategory(category)
        if (query.isBlank()) return base
        return base.filter {
            it.text.contains(query, ignoreCase = true) ||
                it.transliteration.contains(query, ignoreCase = true) ||
                it.english.contains(query, ignoreCase = true)
        }
    }

    fun stats(): AudioLibraryStats = AudioLibraryStats(
        total = clips.size,
        verifiedNative = clips.count { it.isVerifiedNative },
        pending = clips.count { !it.isVerifiedNative },
        bundled = clips.count { it.hasBundledAudio },
        downloadable = clips.count { it.hasRemoteAudio },
    )

    fun pendingForDialect(dialect: TigrinyaDialect): Int =
        clips.count { it.intendedDialect == dialect && !it.isVerifiedNative }

    fun approvedByDialect(dialect: TigrinyaDialect): List<AudioClip> =
        clips.filter { it.isVerifiedNative && it.speaker?.dialect == dialect }
}
