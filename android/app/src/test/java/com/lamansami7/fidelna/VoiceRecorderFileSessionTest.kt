package com.lamansami7.fidelna

import com.lamansami7.fidelna.audio.RecordingFileSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Regression coverage for the saved-draft deletion bug: stopping a take transfers ownership to
 * the caller, so later lifecycle release must never delete the saved audio file.
 */
class VoiceRecorderFileSessionTest {

    @Test
    fun completedTakeSurvivesReleaseAndLaterCancel() {
        val file = File.createTempFile("fidelna_take", ".m4a").apply { writeText("audio") }
        val session = RecordingFileSession()

        session.begin(file)
        assertEquals(file, session.completeStop())
        assertNull(session.activeFile)

        // Screen disposal / recorder release.
        assertNull(session.releaseWithoutDelete())
        assertTrue("Saved draft file must still exist after release", file.exists())

        // A later cancel with no active recording must not delete the saved draft either.
        assertNull(session.cancel())
        assertTrue("Saved draft file must survive an inactive cancel", file.exists())

        file.delete()
    }

    @Test
    fun explicitCancelDeletesOnlyTheActiveTemporaryFile() {
        val file = File.createTempFile("fidelna_active_take", ".m4a").apply { writeText("audio") }
        val session = RecordingFileSession()
        session.begin(file)

        assertEquals(file, session.cancel())
        assertNull(session.activeFile)
        assertFalse("An active temp take is deleted on explicit cancel", file.exists())
    }

    @Test
    fun releaseWithoutDeleteDetachesAnActiveFile() {
        val file = File.createTempFile("fidelna_release_take", ".m4a").apply { writeText("audio") }
        val session = RecordingFileSession()
        session.begin(file)

        assertEquals(file, session.releaseWithoutDelete())
        assertNull(session.activeFile)
        assertTrue("Release is lifecycle cleanup, not explicit deletion", file.exists())
        file.delete()
    }
}
