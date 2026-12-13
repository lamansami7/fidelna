package com.lamansami7.fidelna.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.VocabCategory
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.VocabWord
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.components.EmptyState
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.ScoreHero
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun FlashcardsScreen(
    state: AppState,
    onBack: () -> Unit,
    startDue: Boolean = false,
) {
    val extras = LocalFidelnaColors.current
    val repository = LocalRepository.current
    val speech = LocalSpeech.current
    val haptic = rememberHaptics()
    var category by remember { mutableStateOf<VocabCategory?>(null) }
    var dueOnly by remember { mutableStateOf(startDue) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var knownThisRound by remember { mutableIntStateOf(0) }
    var reviewThisRound by remember { mutableIntStateOf(0) }
    val today = ProgressMath.dayKey(System.currentTimeMillis())
    val dueWords = remember(state.flashKnown, state.flashReview, state.cardDueDays) {
        LearningPlanner.dueCardWords(state, today)
    }
    val deck = remember(category, round, started, dueOnly) {
        val base: List<VocabWord> = when {
            dueOnly -> dueWords
            category == null -> FidelContent.vocabulary
            else -> FidelContent.wordsIn(category!!)
        }
        val dueIds = dueWords.map { it.id }.toSet()
        base.sortedByDescending { word ->
            (if (word.id in dueIds) 100 else 0) +
                (if (word.id in state.flashReview) 10 else 0) +
                (if (word.id !in state.flashKnown) 1 else 0)
        }.take(12)
    }

    DetailScaffold(
        title = "Flashcards",
        subtitle = "Reveal, recall, review",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!started) {
                item {
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Your deck")
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    "${state.flashKnown.size} words known by heart",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    "${dueWords.size} due now · ${state.flashReview.size} to revisit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconBubble(Icons.Filled.Style, background = extras.goldSoft, size = 54, iconSize = 25)
                        }
                        Spacer(Modifier.height(14.dp))
                        ProgressTrack(
                            progress = state.flashKnown.size.toFloat() / FidelContent.vocabulary.size,
                            height = 7,
                        )
                        Spacer(Modifier.height(10.dp))
                        SyntheticAudioNote(compact = true)
                    }
                }
                item {
                    Text("Choose a deck", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(9.dp))
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DeckChip("Due now", selected = dueOnly, count = dueWords.size) { dueOnly = true }
                        DeckChip("All words", selected = category == null && !dueOnly, count = FidelContent.vocabulary.size) { category = null; dueOnly = false }
                        VocabCategory.entries.forEach { cat ->
                            DeckChip(cat.title, selected = category == cat && !dueOnly, count = FidelContent.wordsIn(cat).size) {
                                category = cat
                                dueOnly = false
                            }
                        }
                    }
                }
                item {
                    FidelnaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), border = false) {
                        Text(
                            "A round has up to 12 cards. Words you marked “again” come back first.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    PrimaryButton(
                        text = if (dueOnly) "Review ${deck.size} due cards" else "Review ${deck.size} cards",
                        modifier = Modifier.fillMaxWidth(),
                        enabled = deck.isNotEmpty(),
                        onClick = {
                            started = true
                            finished = false
                            index = 0
                            flipped = false
                            knownThisRound = 0
                            reviewThisRound = 0
                            round++
                            haptic(HapticFeedbackType.LongPress)
                        },
                    )
                }
            } else if (!finished) {
                val word = deck.getOrNull(index)
                if (word == null) {
                    item {
                        FidelnaCard {
                            EmptyState(
                                icon = Icons.Filled.Style,
                                title = if (dueOnly) "Nothing due" else "This deck is empty",
                                message = if (dueOnly)
                                    "All reviewed cards have been pushed to their next interval."
                                else "Choose another deck to keep practising.",
                                actionLabel = "Back to decks",
                                onAction = {
                                    started = false
                                    finished = false
                                    index = 0
                                    flipped = false
                                },
                            )
                        }
                    }
                } else {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Card ${index + 1} of ${deck.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                "$knownThisRound known",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        ProgressTrack(progress = index.toFloat() / deck.size, height = 6)
                    }
                    item {
                        FlipCard(
                            word = word,
                            flipped = flipped,
                            known = word.id in state.flashKnown,
                            onFlip = { flipped = !flipped },
                            onSpeak = { speech.speak(word.tigrinya) },
                        )
                    }
                    item {
                        if (!flipped) {
                            FidelnaCard {
                                Text(
                                    "Say the meaning out loud before you flip.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(10.dp))
                                SecondaryButton(
                                    text = "Reveal the answer",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { flipped = true },
                                )
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    onClick = {
                                        repository.recordFlashcard(word.id, known = false)
                                        reviewThisRound++
                                        advanced(deck, index, { index++ }, { finished = true }, { flipped = false })
                                        haptic(HapticFeedbackType.TextHandleMove)
                                    },
                                    shape = RoundedCornerShape(17.dp),
                                    color = extras.goldSoft,
                                    modifier = Modifier.weight(1f).height(54.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("Again", style = MaterialTheme.typography.labelLarge, color = extras.onGoldSoft)
                                    }
                                }
                                Surface(
                                    onClick = {
                                        repository.recordFlashcard(word.id, known = true)
                                        knownThisRound++
                                        advanced(deck, index, { index++ }, { finished = true }, { flipped = false })
                                        haptic(HapticFeedbackType.LongPress)
                                    },
                                    shape = RoundedCornerShape(17.dp),
                                    color = extras.sage,
                                    modifier = Modifier.weight(1.2f).height(54.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = extras.onSage, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Got it", style = MaterialTheme.typography.labelLarge, color = extras.onSage)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    ScoreHero(
                        correct = knownThisRound,
                        total = deck.size.coerceAtLeast(1),
                        title = "Round complete",
                        subtitle = "$knownThisRound known · $reviewThisRound to revisit",
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Change deck",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                started = false
                                finished = false
                                index = 0
                                flipped = false
                            },
                        )
                        PrimaryButton(
                            text = "Another round",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                index = 0
                                flipped = false
                                knownThisRound = 0
                                reviewThisRound = 0
                                finished = false
                                if (dueOnly && dueWords.isEmpty()) {
                                    started = false
                                } else {
                                    started = true
                                    round++
                                }
                            },
                        )
                    }
                }
                if (state.flashReview.isNotEmpty()) {
                    item {
                        FidelnaCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${state.flashReview.size} cards are queued for review",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "They will appear first in your next round.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun advanced(
    deck: List<VocabWord>,
    index: Int,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    resetFlip: () -> Unit,
) {
    resetFlip()
    if (index >= deck.lastIndex) onFinish() else onNext()
}

@Composable
private fun DeckChip(label: String, selected: Boolean, count: Int, onClick: () -> Unit) {
    val extras = LocalFidelnaColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) extras.forest else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) extras.forest else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            Modifier
                .heightIn(min = 44.dp)
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) extras.onForest else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(5.dp))
            Text(
                "$count",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FlipCard(
    word: VocabWord,
    flipped: Boolean,
    known: Boolean,
    onFlip: () -> Unit,
    onSpeak: () -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "flip",
    )
    val showingFront = rotation <= 90f
    Box(
        Modifier
            .fillMaxWidth()
            .height(340.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(30.dp))
            .background(
                if (showingFront) {
                    Brush.linearGradient(listOf(extras.heroTop, extras.heroBottom))
                } else {
                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, extras.sage.copy(alpha = 0.65f)))
                },
            )
            .clickable(onClick = onFlip),
    ) {
        if (showingFront) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        word.category.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.gold,
                        modifier = Modifier.weight(1f),
                    )
                    if (known) {
                        Text("KNOWN", style = MaterialTheme.typography.labelSmall, color = extras.gold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    word.tigrinya,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = com.lamansami7.fidelna.ui.theme.Ethiopic,
                        fontSize = 46.sp,
                        lineHeight = 62.sp,
                    ),
                    color = extras.onForest,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    word.transliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.onForest.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onSpeak,
                        shape = CircleShape,
                        color = extras.onForest.copy(alpha = 0.12f),
                    ) {
                        Icon(
                            Icons.Filled.VolumeUp,
                            contentDescription = "Hear word",
                            tint = extras.gold,
                            modifier = Modifier.padding(10.dp).size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tap the card to reveal",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.onForest.copy(alpha = 0.6f),
                    )
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.fillMaxWidth()) {
                    Text("MEANING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    word.english,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    word.transliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (word.note != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        word.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "How did that feel?",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
