package com.lamansami7.fidelna.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.domain.AudioClip
import com.lamansami7.fidelna.domain.ReviewStatus
import com.lamansami7.fidelna.domain.TigrinyaDialect
import com.lamansami7.fidelna.ui.LocalAudioPlayer
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors
import java.io.File

@Composable
fun ReviewStatusChip(
    status: ReviewStatus,
    modifier: Modifier = Modifier,
    text: String? = null,
) {
    val extras = LocalFidelnaColors.current
    val (background, foreground) = when (status) {
        ReviewStatus.APPROVED -> extras.sage to extras.onSage
        ReviewStatus.PENDING_NATIVE_REVIEW -> extras.goldSoft to extras.onGoldSoft
        ReviewStatus.SYNTHETIC -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        ReviewStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (status == ReviewStatus.APPROVED) Icons.Filled.CheckCircle else Icons.Filled.GraphicEq,
            contentDescription = null,
            tint = foreground,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text ?: status.label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
            color = foreground,
            maxLines = 1,
        )
    }
}

@Composable
fun DialectChip(dialect: TigrinyaDialect, verified: Boolean, modifier: Modifier = Modifier) {
    val extras = LocalFidelnaColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (verified) dialect.displayName else "Dialect not verified",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
fun SyntheticAudioNote(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val extras = LocalFidelnaColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.VolumeUp,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "No verified native recording attached. Playback uses the device voice and is labelled synthetic — never native.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (compact) 2 else Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AudioPlayerCard(
    clip: AudioClip,
    modifier: Modifier = Modifier,
    showText: Boolean = true,
) {
    val player = LocalAudioPlayer.current
    val extras = LocalFidelnaColors.current
    val active = player.currentClipId == clip.id
    val playing = active && player.isPlaying
    val slow = active && player.isSlow

    FidelnaCard(modifier = modifier, border = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(extras.sage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    clip.speakerLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    clip.playbackSourceLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ReviewStatusChip(clip.reviewStatus)
        }
        if (showText) {
            Spacer(Modifier.height(14.dp))
            ScriptText(
                clip.text,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                clip.transliteration,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                clip.english,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(12.dp))
        if (active && !player.isSynthetic && player.durationMs > 0) {
            ProgressTrack(progress = player.progress, height = 5)
            Spacer(Modifier.height(4.dp))
            Text(
                "${player.positionMs / 1000}s / ${player.durationMs / 1000}s",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { player.toggle(clip) },
                shape = CircleShape,
                color = if (playing) extras.forest else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = if (playing) extras.onForest else MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            SmallAudioTool(
                icon = Icons.Filled.Replay,
                label = "Replay",
                enabled = active,
                onClick = { player.replay() },
            )
            Spacer(Modifier.width(8.dp))
            SmallAudioTool(
                icon = Icons.Filled.SlowMotionVideo,
                label = if (slow) "Normal" else "Slow",
                enabled = true,
                onClick = { player.setSlowMode(!slow) },
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (clip.isVerifiedNative) "Native" else "Synthetic",
                style = MaterialTheme.typography.labelSmall,
                color = if (clip.isVerifiedNative) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (active && player.error != null) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    player.error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        if (!clip.isVerifiedNative) {
            Spacer(Modifier.height(10.dp))
            SyntheticAudioNote(compact = true)
        }
    }
}

@Composable
private fun SmallAudioTool(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.heightIn(min = 40.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            )
        }
    }
}

@Composable
fun ClipPlayButton(
    clip: AudioClip,
    modifier: Modifier = Modifier,
) {
    val player = LocalAudioPlayer.current
    val playing = player.currentClipId == clip.id && player.isPlaying
    Surface(
        onClick = { player.toggle(clip) },
        shape = CircleShape,
        color = if (playing) LocalFidelnaColors.current.forest else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = modifier.size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (playing) "Pause audio" else "Play audio",
                tint = if (playing) LocalFidelnaColors.current.onForest else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
fun LocalTakePlayer(
    file: File,
    modifier: Modifier = Modifier,
    label: String = "Your recording",
) {
    val player = LocalAudioPlayer.current
    val id = "local:${file.absolutePath}"
    val active = player.currentClipId == id
    val playing = active && player.isPlaying
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = {
                    when {
                        active && playing -> player.pause()
                        active && !player.isSynthetic -> player.resume()
                        else -> player.playLocalFile(file, label)
                    }
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playing) "Pause your recording" else "Play your recording",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (active) player.sourceLabel else "Local take · never uploaded automatically",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { player.replay() }, enabled = active) {
                Icon(Icons.Filled.Replay, contentDescription = "Replay your take", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (active && player.durationMs > 0) {
            Spacer(Modifier.height(7.dp))
            ProgressTrack(progress = player.progress, height = 5)
            Spacer(Modifier.height(3.dp))
            Text(
                "${player.positionMs / 1000}s / ${player.durationMs / 1000}s",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (active && player.error != null) {
            Spacer(Modifier.height(5.dp))
            Text(player.error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun SpeakTtsButton(
    text: String,
    modifier: Modifier = Modifier,
    slow: Boolean = false,
    label: String = "Device voice",
) {
    val speech = LocalSpeech.current
    val speaking = speech.isSpeaking && speech.speakingText == text
    Surface(
        onClick = {
            if (speaking) speech.stop() else speech.speak(text, slow)
        },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.VolumeUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
