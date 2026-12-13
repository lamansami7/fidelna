package com.lamansami7.fidelna

import com.lamansami7.fidelna.data.ConversationContent
import com.lamansami7.fidelna.domain.ReviewStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationContentTest {

    @Test
    fun conversationsAreWellFormed() {
        assertTrue(ConversationContent.conversations.size >= 5)
        assertEquals(
            ConversationContent.conversations.size,
            ConversationContent.conversations.map { it.id }.distinct().size,
        )
        ConversationContent.conversations.forEach { conversation ->
            assertTrue(conversation.title.isNotBlank())
            assertTrue(conversation.setting.isNotBlank())
            assertTrue(conversation.turns.size >= 5)
            assertTrue(conversation.questions.size >= 2)
            assertEquals(ReviewStatus.PENDING_NATIVE_REVIEW, conversation.reviewStatus)
            conversation.turns.forEach { turn ->
                assertTrue(turn.tigrinya.any { it.code in 0x1200..0x137F })
                assertTrue(turn.transliteration.isNotBlank())
                assertTrue(turn.english.isNotBlank())
                assertTrue(turn.role.isNotBlank())
            }
            conversation.questions.forEach { question ->
                assertTrue(question.correctIndex in question.options.indices)
                assertTrue(question.explanation.isNotBlank())
            }
            val practice = conversation.practice
            assertTrue(practice.options.size >= 3)
            assertTrue(practice.correctIndex in practice.options.indices)
            assertTrue(practice.replyText.isNotBlank())
        }
    }

    @Test
    fun noConversationClaimsAnApprovedDialectRecording() {
        ConversationContent.conversations.forEach { conversation ->
            assertFalse(conversation.reviewStatus.isVerified)
            conversation.turns.forEach { turn ->
                assertFalse(turn.reviewStatus.isVerified)
                assertTrue(turn.audioClipId == null)
            }
        }
    }

    @Test
    fun nextConversationSkipsCompleted() {
        val first = ConversationContent.conversations.first()
        assertEquals(ConversationContent.conversations[1], ConversationContent.nextConversation(setOf(first.id)))
    }
}
