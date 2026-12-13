package com.lamansami7.fidelna.data

import android.content.Context
import androidx.core.content.edit
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lamansami7.fidelna.domain.AudioSubmission
import com.lamansami7.fidelna.domain.ConsentScope
import com.lamansami7.fidelna.domain.ReviewStatus
import com.lamansami7.fidelna.domain.SpeakerProfile
import com.lamansami7.fidelna.domain.TigrinyaDialect
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ContributionState(
    val speaker: SpeakerProfile? = null,
    val submissions: List<AudioSubmission> = emptyList(),
)

/**
 * Local contributor workflow. A take is saved as PENDING_NATIVE_REVIEW and can never be
 * self-approved or published from the app. This is honest infrastructure for a future secure
 * review backend; it does not pretend a submission has been verified.
 */
class AudioContributionStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("fidelna_audio_contributions", Context.MODE_PRIVATE)

    var state by mutableStateOf(load())
        private set

    fun saveSpeaker(profile: SpeakerProfile) {
        update(state.copy(speaker = profile))
    }

    fun clearSpeaker() {
        update(state.copy(speaker = null))
    }

    fun addSubmission(submission: AudioSubmission) {
        update(state.copy(submissions = listOf(submission) + state.submissions))
    }

    fun removeSubmission(id: String): Boolean {
        val submission = state.submissions.firstOrNull { it.id == id } ?: return false
        val file = File(submission.filePath)
        val root = VoiceRecorderPaths.submissionRoot(appContext) + File.separator
        val canonical = runCatching { file.canonicalPath }.getOrNull()
        if (canonical != null && canonical.startsWith(root)) {
            file.delete()
        }
        update(state.copy(submissions = state.submissions.filterNot { it.id == id }))
        return true
    }

    fun clearAllSubmissions(): Int {
        var deleted = 0
        state.submissions.forEach { submission ->
            val file = File(submission.filePath)
            val root = VoiceRecorderPaths.submissionRoot(appContext) + File.separator
            val canonical = runCatching { file.canonicalPath }.getOrNull()
            if (canonical != null && canonical.startsWith(root) && file.delete()) deleted++
        }
        update(state.copy(submissions = emptyList()))
        return deleted
    }

    private fun update(newState: ContributionState) {
        state = newState
        prefs.edit { putString(KEY, encode(newState).toString()) }
    }

    private fun load(): ContributionState {
        val raw = prefs.getString(KEY, null) ?: return ContributionState()
        return runCatching { decode(JSONObject(raw)) }.getOrDefault(ContributionState())
    }

    private fun encode(value: ContributionState): JSONObject = JSONObject().apply {
        value.speaker?.let { speaker ->
            put("speaker", JSONObject().apply {
                put("id", speaker.id)
                put("displayName", speaker.displayName)
                put("anonymous", speaker.anonymous)
                put("dialect", speaker.dialect.name)
                put("region", speaker.region)
                put("consentVersion", speaker.consentVersion)
                put("consentScopes", JSONArray().apply { speaker.consentScopes.forEach { put(it.name) } })
                put("machineLearningConsent", speaker.machineLearningConsent)
                put("approvedAt", speaker.approvedAt ?: "")
            })
        }
        put("submissions", JSONArray().apply {
            value.submissions.forEach { submission ->
                put(JSONObject().apply {
                    put("id", submission.id)
                    put("text", submission.text)
                    put("transliteration", submission.transliteration)
                    put("dialect", submission.dialect.name)
                    put("speakerName", submission.speakerName)
                    put("anonymous", submission.anonymous)
                    put("consentVersion", submission.consentVersion)
                    put("consentScopes", JSONArray().apply { submission.consentScopes.forEach { put(it.name) } })
                    put("machineLearningConsent", submission.machineLearningConsent)
                    put("filePath", submission.filePath)
                    put("createdAt", submission.createdAt)
                    put("durationMs", submission.durationMs)
                    put("status", submission.status.name)
                    put("notes", submission.notes)
                })
            }
        })
    }

    private fun decode(json: JSONObject): ContributionState {
        val speakerJson = json.optJSONObject("speaker")
        val speaker = speakerJson?.let { item ->
            SpeakerProfile(
                id = item.optString("id"),
                displayName = item.optString("displayName"),
                anonymous = item.optBoolean("anonymous", true),
                dialect = runCatching { TigrinyaDialect.valueOf(item.optString("dialect")) }.getOrDefault(TigrinyaDialect.ERITREAN),
                region = item.optString("region"),
                consentVersion = item.optString("consentVersion"),
                consentScopes = decodeScopes(item.optJSONArray("consentScopes")),
                machineLearningConsent = item.optBoolean("machineLearningConsent", false),
                approvedAt = item.optString("approvedAt").ifBlank { null },
            )
        }
        val submissions = mutableListOf<AudioSubmission>()
        val array = json.optJSONArray("submissions")
        if (array != null) {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                submissions += AudioSubmission(
                    id = item.optString("id"),
                    text = item.optString("text"),
                    transliteration = item.optString("transliteration"),
                    dialect = runCatching { TigrinyaDialect.valueOf(item.optString("dialect")) }.getOrDefault(TigrinyaDialect.ERITREAN),
                    speakerName = item.optString("speakerName"),
                    anonymous = item.optBoolean("anonymous", true),
                    consentVersion = item.optString("consentVersion"),
                    consentScopes = decodeScopes(item.optJSONArray("consentScopes")),
                    machineLearningConsent = item.optBoolean("machineLearningConsent", false),
                    filePath = item.optString("filePath"),
                    createdAt = item.optLong("createdAt"),
                    durationMs = item.optLong("durationMs"),
                    status = runCatching { ReviewStatus.valueOf(item.optString("status")) }.getOrDefault(ReviewStatus.PENDING_NATIVE_REVIEW),
                    notes = item.optString("notes"),
                )
            }
        }
        return ContributionState(speaker, submissions)
    }

    private fun decodeScopes(array: JSONArray?): Set<ConsentScope> {
        if (array == null) return emptySet()
        return (0 until array.length()).mapNotNull { index ->
            runCatching { ConsentScope.valueOf(array.optString(index)) }.getOrNull()
        }.toSet()
    }

    companion object {
        private const val KEY = "contributions_v1"
        const val CONSENT_VERSION = "2026-12-12-v1"
    }
}

object VoiceRecorderPaths {
    fun submissionRoot(context: Context): String =
        runCatching { File(context.filesDir, "audio_submissions").canonicalPath }
            .getOrElse { File(context.filesDir, "audio_submissions").absolutePath }
}
