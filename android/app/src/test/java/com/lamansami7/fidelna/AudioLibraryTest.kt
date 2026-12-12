package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.domain.AudioCategory
import com.lamansami7.fidelna.domain.AudioClip
import com.lamansami7.fidelna.domain.ConsentScope
import com.lamansami7.fidelna.domain.ReviewStatus
import com.lamansami7.fidelna.domain.SpeakerProfile
import com.lamansami7.fidelna.domain.TigrinyaDialect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioLibraryTest {

    @Test
    fun catalogueCoversTheWholeLearningSurface() {
        val clips = AudioLibrary.all
        assertTrue("Expected a full catalogue", clips.size > 300)
        assertEquals(clips.size, clips.map { it.id }.distinct().size)
        assertEquals(32, clips.count { it.category == AudioCategory.FIDEL })
        assertEquals(224, clips.count { it.category == AudioCategory.VOWEL_ORDER })
        assertTrue(clips.any { it.category == AudioCategory.WORD })
        assertTrue(clips.any { it.category == AudioCategory.PHRASE })
        assertTrue(clips.any { it.category == AudioCategory.SENTENCE })
        assertTrue(clips.any { it.category == AudioCategory.CONVERSATION })
        assertTrue(clips.any { it.category == AudioCategory.NUMBERS })
    }

    @Test
    fun noClipPretendsToBeVerifiedNative() {
        val stats = AudioLibrary.stats()
        assertEquals(0, stats.verifiedNative)
        assertEquals(stats.total, stats.pending)
        assertEquals(0, stats.bundled)
        assertEquals(0, stats.downloadable)
        AudioLibrary.all.forEach { clip ->
            assertFalse(clip.isVerifiedNative)
            assertEquals(ReviewStatus.PENDING_NATIVE_REVIEW, clip.reviewStatus)
            assertNull(clip.speaker)
            assertEquals("Dialect not verified", clip.dialectLabel)
            assertTrue(clip.playbackSourceLabel.contains("synthetic", ignoreCase = true))
        }
    }

    @Test
    fun verifiedNativeRequiresSpeakerConsentAndAudio() {
        val speaker = SpeakerProfile(
            id = "spk",
            displayName = "Anonymous",
            anonymous = true,
            dialect = TigrinyaDialect.ERITREAN,
            consentVersion = "v1",
            consentScopes = setOf(ConsentScope.RECORDING, ConsentScope.STORAGE, ConsentScope.DISTRIBUTION),
        )
        val noAudio = AudioClip(
            id = "x",
            text = "ሰላም",
            transliteration = "selam",
            english = "hello",
            category = AudioCategory.PHRASE,
            speaker = speaker,
            reviewStatus = ReviewStatus.APPROVED,
        )
        assertFalse(noAudio.isVerifiedNative)

        val withAudio = noAudio.copy(assetPath = "audio/phrases/selam.m4a")
        assertTrue(withAudio.isVerifiedNative)

        val noConsent = withAudio.copy(speaker = speaker.copy(consentScopes = setOf(ConsentScope.RECORDING)))
        assertFalse(noConsent.isVerifiedNative)
    }

    @Test
    fun searchAndLookupWork() {
        assertNotNull(AudioLibrary.forText("ሰላም"))
        val result = AudioLibrary.search("selam")
        assertTrue(result.isNotEmpty())
        assertTrue(AudioLibrary.search("hello", AudioCategory.PHRASE).isNotEmpty())
        assertNotNull(AudioLibrary.clip("audio_fidel_ha"))
    }

    @Test
    fun approvedDialectCountsStartAtZero() {
        assertEquals(0, AudioLibrary.approvedByDialect(TigrinyaDialect.ERITREAN).size)
        assertEquals(0, AudioLibrary.approvedByDialect(TigrinyaDialect.TIGRAY).size)
        assertTrue(AudioLibrary.pendingForDialect(TigrinyaDialect.ERITREAN) > 0)
    }
}
