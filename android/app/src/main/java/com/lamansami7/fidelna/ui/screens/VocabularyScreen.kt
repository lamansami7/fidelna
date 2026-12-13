package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.VocabCategory
import com.lamansami7.fidelna.domain.VocabWord
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<VocabCategory?>(null) }
    var selectedWord by remember { mutableStateOf<VocabWord?>(null) }
    val extras = LocalFidelnaColors.current
    val repository = LocalRepository.current
    val speech = LocalSpeech.current
    val haptic = rememberHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtered = FidelContent.vocabulary.filter { word ->
        val matchesCategory = category == null || word.category == category
        val matchesQuery = query.isBlank() ||
            word.tigrinya.contains(query) ||
            word.transliteration.contains(query, ignoreCase = true) ||
            word.english.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    DetailScaffold(
        title = "Vocabulary",
        subtitle = "Everyday Tigrinya, one word at a time",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Your word bank")
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "${state.learnedWords.size} words learned",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "Of ${FidelContent.vocabulary.size} carefully chosen words and phrases.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(extras.goldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, tint = extras.forest)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressTrack(
                        progress = state.learnedWords.size.toFloat() / FidelContent.vocabulary.size,
                        height = 7,
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search words or meanings") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }

            item {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChipPill("All", selected = category == null, onClick = { category = null })
                    VocabCategory.entries.forEach { cat ->
                        ChipPill(cat.title, selected = category == cat, onClick = { category = cat })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 46.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        IconBubble(Icons.Filled.Search, size = 60, iconSize = 26)
                        Spacer(Modifier.height(14.dp))
                        Text("No words found", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try a different spelling, or choose All categories.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (category == null && query.isBlank()) {
                VocabCategory.entries.forEach { cat ->
                    val words = filtered.filter { it.category == cat }
                    if (words.isNotEmpty()) {
                        item(key = "header_${cat.name}") {
                            SectionHeader(cat.title, subtitle = cat.subtitle)
                        }
                        items(words, key = { it.id }) { word ->
                            WordRow(
                                word = word,
                                learned = word.id in state.learnedWords,
                                onOpen = { selectedWord = word },
                                onPlay = { speech.speak(word.tigrinya) },
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { word ->
                    WordRow(
                        word = word,
                        learned = word.id in state.learnedWords,
                        onOpen = { selectedWord = word },
                        onPlay = { speech.speak(word.tigrinya) },
                    )
                }
            }

            item {
                QuotedNote(
                    "Many Tigrinya phrases change with the gender of the person you are speaking to. Where it matters, the translation says “to a man” or “to a woman”.",
                    icon = Icons.Filled.Translate,
                )
            }
        }
    }

    selectedWord?.let { word ->
        ModalBottomSheet(
            onDismissRequest = { selectedWord = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            val learned = word.id in state.learnedWords
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TagPill(word.category.title)
                    Spacer(Modifier.weight(1f))
                    if (learned) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Learned", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                FidelText(word.tigrinya, style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, lineHeight = 50.sp))
                Spacer(Modifier.height(6.dp))
                Text(word.transliteration, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(word.english, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                if (word.note != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(word.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (word.example != null) {
                    Spacer(Modifier.height(14.dp))
                    FidelnaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), border = false) {
                        Eyebrow("Example")
                        Spacer(Modifier.height(6.dp))
                        FidelText(word.example.tigrinya, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${word.example.transliteration} · ${word.example.english}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { speech.speak(word.tigrinya) },
                        shape = RoundedCornerShape(16.dp),
                        color = extras.sage,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            Modifier.padding(vertical = 15.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Listen", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    if (!learned) {
                        PrimaryButton(
                            text = "Mark learned",
                            modifier = Modifier.weight(1.3f),
                            onClick = {
                                haptic(HapticFeedbackType.LongPress)
                                repository.markWordLearned(word.id, word.tigrinya)
                            },
                        )
                    } else {
                        Surface(
                            onClick = { selectedWord = null },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1.3f).height(54.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Done", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Played with: ${speech.languageLabel} · synthetic device voice; no verified native clip attached.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WordRow(
    word: VocabWord,
    learned: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
) {
    val extras = LocalFidelnaColors.current
    FidelnaCard(onClick = onOpen, padding = PaddingValues(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (learned) extras.sage else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
            ) {
                FidelText(
                    word.tigrinya.take(1),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                    color = if (learned) extras.onSage else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FidelText(
                        word.tigrinya,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (learned) {
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Learned", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    }
                }
                Text(word.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(word.english, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onPlay) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Play ${word.english}",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
