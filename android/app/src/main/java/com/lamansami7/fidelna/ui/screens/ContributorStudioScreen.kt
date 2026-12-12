package com.lamansami7.fidelna.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lamansami7.fidelna.audio.RecorderState
import com.lamansami7.fidelna.audio.VoiceRecorder
import com.lamansami7.fidelna.data.AudioContributionStore
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AudioClip
import com.lamansami7.fidelna.domain.AudioSubmission
import com.lamansami7.fidelna.domain.ConsentScope
import com.lamansami7.fidelna.domain.ReviewStatus
import com.lamansami7.fidelna.domain.SpeakerProfile
import com.lamansami7.fidelna.domain.TigrinyaDialect
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.ClipPlayButton
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.LocalTakePlayer
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun ContributorStudioScreen(
    state: com.lamansami7.fidelna.domain.AppState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember { AudioContributionStore(context) }
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current
    val recorder = remember { VoiceRecorder(context) }
    var takeFile by remember { mutableStateOf<File?>(null) }
    var selectedClipId by remember { mutableStateOf<String?>(null) }
    var hasMicPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var savedMessage by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var anonymous by remember { mutableStateOf(false) }
    var region by remember { mutableStateOf("") }
    var dialect by remember { mutableStateOf(state.dialectPreference.takeIf { it != TigrinyaDialect.UNSPECIFIED } ?: TigrinyaDialect.ERITREAN) }
    var scopes by remember { mutableStateOf(setOf(ConsentScope.RECORDING, ConsentScope.STORAGE, ConsentScope.DISTRIBUTION)) }
    var offlineConsent by remember { mutableStateOf(true) }
    var mlConsent by remember { mutableStateOf(false) }
    val submissionRoot = remember { VoiceRecorder.submissionDirectory(context) }
    val targets = remember {
        AudioLibrary.all.filter { it.category == com.lamansami7.fidelna.domain.AudioCategory.FIDEL || it.category == com.lamansami7.fidelna.domain.AudioCategory.PHRASE }
            .take(40)
    }
    val selectedClip = targets.firstOrNull { it.id == selectedClipId } ?: targets.firstOrNull()
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
        if (granted) recorder.start(submissionRoot, "submission")
    }

    fun clearTake() {
        takeFile?.let { it.delete() }
        takeFile = null
        recorder.reset()
    }

    DisposableEffect(Unit) {
        onDispose { recorder.release() }
    }

    DetailScaffold(
        title = "Contributor studio",
        subtitle = "Speak · consent · local draft · review",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Mic, tint = extras.forest, background = extras.gold, size = 50, iconSize = 24)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Native voices wanted", color = extras.gold)
                            Spacer(Modifier.height(4.dp))
                            Text("A recording is only published after speaker consent and independent review.", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                            Text(
                                "This studio keeps drafts on your device. It never self-approves, publishes or uploads them.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }

            val speaker = store.state.speaker
            if (speaker == null) {
                item {
                    SectionHeader("Speaker profile")
                    Spacer(Modifier.height(9.dp))
                    FidelnaCard {
                        Text(
                            "The display name can be a pseudonym. Your real name is never required for an anonymous attribution.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it.take(60) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Display name or pseudonym") },
                            placeholder = { Text("e.g. Tigrinya voice 03") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        )
                        Spacer(Modifier.height(9.dp))
                        OutlinedTextField(
                            value = region,
                            onValueChange = { region = it.take(60) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Region (optional)") },
                            placeholder = { Text("e.g. Maekel, Eritrea") },
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Anonymous attribution", style = MaterialTheme.typography.titleSmall)
                                Text("Show a generic label instead of the display name.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = anonymous, onCheckedChange = { anonymous = it })
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Dialect", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(7.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf(TigrinyaDialect.ERITREAN, TigrinyaDialect.TIGRAY, TigrinyaDialect.UNSPECIFIED).forEach { option ->
                                ChipPill(
                                    option.shortName,
                                    selected = dialect == option,
                                    onClick = { dialect = option },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Consent", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Required: record, store and distribute approved clips. Offline download is optional. Machine-learning training is a separate choice and is off by default.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        ConsentRow(
                            checked = ConsentScope.RECORDING in scopes,
                            title = "Record my voice",
                            body = "I agree to be recorded for this contribution.",
                            onCheckedChange = { checked -> scopes = if (checked) scopes + ConsentScope.RECORDING else scopes - ConsentScope.RECORDING },
                        )
                        ConsentRow(
                            checked = ConsentScope.STORAGE in scopes,
                            title = "Store for review",
                            body = "Keep the take on the review backend until approval or rejection.",
                            onCheckedChange = { checked -> scopes = if (checked) scopes + ConsentScope.STORAGE else scopes - ConsentScope.STORAGE },
                        )
                        ConsentRow(
                            checked = ConsentScope.DISTRIBUTION in scopes,
                            title = "Distribute approved audio",
                            body = "Include the approved clip in the Fidelna app.",
                            onCheckedChange = { checked -> scopes = if (checked) scopes + ConsentScope.DISTRIBUTION else scopes - ConsentScope.DISTRIBUTION },
                        )
                        ConsentRow(
                            checked = offlineConsent,
                            title = "Allow offline download",
                            body = "Let learners keep an approved clip on their device.",
                            onCheckedChange = { offlineConsent = it },
                        )
                        ConsentRow(
                            checked = mlConsent,
                            title = "Machine-learning training",
                            body = "Optional and separate. Off by default. Never inferred from other consent.",
                            onCheckedChange = { mlConsent = it },
                        )
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = "Save speaker profile",
                            enabled = name.isNotBlank() &&
                                ConsentScope.RECORDING in scopes &&
                                ConsentScope.STORAGE in scopes &&
                                ConsentScope.DISTRIBUTION in scopes,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val effectiveScopes = scopes + if (offlineConsent) setOf(ConsentScope.OFFLINE_DOWNLOAD) else emptySet()
                                store.saveSpeaker(
                                    SpeakerProfile(
                                        id = "local_${UUID.randomUUID()}",
                                        displayName = name.trim(),
                                        anonymous = anonymous,
                                        dialect = dialect,
                                        region = region.trim(),
                                        consentVersion = AudioContributionStore.CONSENT_VERSION,
                                        consentScopes = effectiveScopes,
                                        machineLearningConsent = mlConsent,
                                    ),
                                )
                                haptic(HapticFeedbackType.LongPress)
                            },
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(
                            "Required consents are recording, storage and distribution. No recording is uploaded in this build.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                item {
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(Icons.Filled.Person, background = extras.sage, size = 44, iconSize = 21)
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(speaker.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${speaker.dialect.displayName}${if (speaker.region.isBlank()) "" else " · ${speaker.region}"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            ReviewStatusChip(ReviewStatus.PENDING_NATIVE_REVIEW, text = "Pending")
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(
                            if (speaker.machineLearningConsent) "ML training consent: yes (separate)." else "ML training consent: no.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    SectionHeader("Choose a script")
                    Spacer(Modifier.height(9.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(targets, key = { it.id }) { clip ->
                            Surface(
                                onClick = { selectedClipId = clip.id },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selectedClip?.id == clip.id) extras.forest else MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (selectedClip?.id == clip.id) extras.forest else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                    ScriptText(
                                        clip.text,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selectedClip?.id == clip.id) extras.gold else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                    Text(
                                        clip.english,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedClip?.id == clip.id) extras.onForest.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ScriptText(
                                selectedClip?.text ?: "",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.weight(1f),
                            )
                            selectedClip?.let { ClipPlayButton(it) }
                        }
                        Text(selectedClip?.transliteration.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(selectedClip?.english.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        com.lamansami7.fidelna.ui.components.SyntheticAudioNote(compact = true)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Read exactly the displayed script. One natural take is enough; you can record twice.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item {
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Your take", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            if (recorder.state == RecorderState.Recording) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        when {
                            recorder.state == RecorderState.Recording -> PrimaryButton(
                                text = "Stop recording",
                                icon = Icons.Filled.Stop,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { takeFile = recorder.stop() },
                            )
                            takeFile != null -> {
                                LocalTakePlayer(file = takeFile!!, label = "Local draft take")
                                Spacer(Modifier.height(9.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SecondaryButton(
                                        text = "Delete take",
                                        icon = Icons.Filled.Delete,
                                        modifier = Modifier.weight(1f),
                                        onClick = { clearTake() },
                                    )
                                    PrimaryButton(
                                        text = "Save draft",
                                        icon = Icons.Filled.CheckCircle,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            val file = takeFile
                                            val clip = selectedClip
                                            if (file != null && clip != null) {
                                                store.addSubmission(
                                                    AudioSubmission(
                                                        id = "sub_${UUID.randomUUID()}",
                                                        text = clip.text,
                                                        transliteration = clip.transliteration,
                                                        dialect = speaker.dialect,
                                                        speakerName = speaker.displayName,
                                                        anonymous = speaker.anonymous,
                                                        consentVersion = speaker.consentVersion,
                                                        consentScopes = speaker.consentScopes,
                                                        machineLearningConsent = speaker.machineLearningConsent,
                                                        filePath = file.absolutePath,
                                                        createdAt = System.currentTimeMillis(),
                                                        status = ReviewStatus.PENDING_NATIVE_REVIEW,
                                                        notes = "Local draft. Not uploaded, not reviewed, not published.",
                                                    ),
                                                )
                                                savedMessage = "Draft saved locally. It is still pending review and is not published."
                                                takeFile = null
                                                recorder.reset()
                                                haptic(HapticFeedbackType.LongPress)
                                            }
                                        },
                                    )
                                }
                            }
                            else -> PrimaryButton(
                                text = if (hasMicPermission) "Record this script" else "Allow microphone and record",
                                icon = Icons.Filled.Mic,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (hasMicPermission) {
                                        clearTake()
                                        savedMessage = null
                                        recorder.start(submissionRoot, "submission")
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                            )
                        }
                        if (recorder.state is RecorderState.Error) {
                            Spacer(Modifier.height(7.dp))
                            Text((recorder.state as RecorderState.Error).message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        if (savedMessage != null) {
                            Spacer(Modifier.height(7.dp))
                            Text(savedMessage!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(9.dp))
                        QuotedNote(
                            "Draft files live in app-private storage. They are not sent anywhere. The review backend is not configured in this build.",
                            icon = Icons.Filled.Info,
                        )
                    }
                }

                item {
                    SectionHeader("Local drafts", subtitle = "${store.state.submissions.size} saved")
                    Spacer(Modifier.height(9.dp))
                    if (store.state.submissions.isEmpty()) {
                        FidelnaCard {
                            Text(
                                "No drafts yet. Record a script above. A draft remains pending until a qualified reviewer checks it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            store.state.submissions.forEach { submission ->
                                FidelnaCard(padding = PaddingValues(13.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            ScriptText(
                                                submission.text,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                "${submission.dialect.shortName} · ${formatTimestamp(submission.createdAt)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(Modifier.height(5.dp))
                                            ReviewStatusChip(submission.status)
                                        }
                                        IconButton(onClick = { store.removeSubmission(submission.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete local draft", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                FidelnaCard(containerColor = extras.goldSoft.copy(alpha = 0.35f), border = false) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Review is not a formality. A second qualified speaker must check the script, pronunciation, dialect label and audio quality before any clip is published. Never approve your own voice in this app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsentRow(
    checked: Boolean,
    title: String,
    body: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatTimestamp(millis: Long): String =
    runCatching { SimpleDateFormat("d MMM yyyy, HH:mm", Locale.US).format(Date(millis)) }
        .getOrDefault("unknown date")
