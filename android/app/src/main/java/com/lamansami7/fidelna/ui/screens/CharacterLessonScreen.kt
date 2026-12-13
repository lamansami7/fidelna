package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.FidelLetter
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalEthiopicFont
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun CharacterLessonScreen(
    letterId: String,
    state: AppState,
    onBack: () -> Unit,
    onOpenCharacter: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val letter = FidelContent.letter(letterId)
    val repository = LocalRepository.current
    val speech = LocalSpeech.current
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current

    DetailScaffold(
        title = if (letter != null) "${letter.base}  ·  ${letter.name}" else "Character",
        subtitle = "Fidel character",
        onBack = onBack,
    ) { _ ->
        if (letter == null) {
            Column(Modifier.fillMaxSize().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("That character could not be found.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Back to the fidel", onBack)
            }
            return@DetailScaffold
        }

        val learned = letter.id in state.learnedCharacters
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(Brush.linearGradient(listOf(extras.heroTop, extras.heroBottom)))
                        .padding(24.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(108.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(extras.onForest.copy(alpha = 0.09f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                FidelText(
                                    letter.base,
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 74.sp, lineHeight = 86.sp),
                                    color = extras.gold,
                                )
                            }
                            Spacer(Modifier.width(18.dp))
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Character", color = extras.gold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    letter.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = extras.onForest,
                                )
                                Text(
                                    "Sound: ${letter.latin}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extras.onForest.copy(alpha = 0.72f),
                                )
                                Spacer(Modifier.height(10.dp))
                                if (learned) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extras.gold, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Learned", style = MaterialTheme.typography.labelMedium, color = extras.gold)
                                    }
                                } else {
                                    TagPill("New", background = extras.gold, foreground = extras.forest)
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Surface(
                            onClick = { speech.speak(letter.base) },
                            color = extras.onForest.copy(alpha = 0.11f),
                            shape = RoundedCornerShape(15.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = extras.gold, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(9.dp))
                                Text(
                                    "Hear this character",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extras.onForest,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    speech.languageLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.onForest.copy(alpha = 0.6f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            item {
                FidelnaCard {
                    SectionHeader("The seven orders", subtitle = "Tap any form to hear it")
                    Spacer(Modifier.height(14.dp))
                    letter.forms.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEachIndexed { cellIndex, form ->
                                val globalIndex = letter.forms.indexOf(form)
                                OrdersCell(
                                    form = form,
                                    label = letter.transliterations[globalIndex],
                                    modifier = Modifier.weight(1f),
                                    onClick = { speech.speak(form, slow = true) },
                                )
                            }
                            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        if (row != letter.forms.chunked(4).last()) Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "The first order introduces the consonant. The other six change the vowel while keeping the family shape.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                FidelnaCard {
                    Eyebrow("How it sounds")
                    Spacer(Modifier.height(7.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            letter.sound,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = { speech.speak(letter.forms[3], slow = true) },
                            shape = CircleShape,
                            color = extras.sage,
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Play",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp).size(20.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        letter.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    SyntheticAudioNote(compact = true)
                    if (!speech.ethiopicVoiceAvailable) {
                        Spacer(Modifier.height(8.dp))
                        QuotedNote("No Tigrinya voice was detected on this device. Audio uses the closest available voice; install an Ethiopic text-to-speech voice in Android settings for the best result.", icon = Icons.Filled.Headphones)
                    }
                }
            }

            if (letter.examples.isNotEmpty()) {
                item {
                    SectionHeader("In real words")
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        letter.examples.forEach { example ->
                            FidelnaCard(
                                padding = PaddingValues(14.dp),
                                onClick = { speech.speak(example.tigrinya) },
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FidelText(
                                        example.tigrinya,
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 25.sp, lineHeight = 32.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(example.transliteration, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(example.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play word", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!learned) {
                        PrimaryButton(
                            text = "Mark as learned",
                            icon = Icons.Filled.CheckCircle,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                haptic(HapticFeedbackType.LongPress)
                                repository.markCharacterLearned(letter.id)
                            },
                        )
                    } else {
                        FidelnaCard(containerColor = extras.sage, border = false, padding = PaddingValues(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(9.dp))
                                Text(
                                    "This character is part of your fidel.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Practise writing",
                            icon = Icons.Filled.Draw,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.writing(letter.id)) },
                        )
                    }
                    SecondaryButton(
                        text = "Test your recognition",
                        icon = Icons.Filled.Psychology,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(Destinations.RECOGNITION) },
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val previous = FidelContent.previousLetter(letter.id)
                    val next = FidelContent.nextLetter(letter.id)
                    Surface(
                        onClick = { onOpenCharacter(previous.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            FidelText(previous.base, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(6.dp))
                            Text(previous.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(
                        onClick = { onOpenCharacter(next.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.weight(1f))
                            Text(next.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            FidelText(next.base, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(7.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrdersCell(
    form: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier.height(70.dp),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            FidelText(
                form,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, lineHeight = 33.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.1.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
