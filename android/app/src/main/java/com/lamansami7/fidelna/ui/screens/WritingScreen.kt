package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.FidelLetter
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun WritingScreen(
    initialLetterId: String?,
    state: AppState,
    onBack: () -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    val starting = FidelContent.letter(initialLetterId)
        ?: FidelContent.letters.firstOrNull { it.id !in state.writingPractices }
        ?: FidelContent.letters.first()
    var selectedId by remember { mutableStateOf(starting.id) }
    val selected = FidelContent.letter(selectedId) ?: starting
    var showGuide by remember(selectedId) { mutableStateOf(true) }
    var completedFlash by remember(selectedId) { mutableStateOf(false) }

    DetailScaffold(
        title = "Writing practice",
        subtitle = "Trace, compare, repeat",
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
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Draw, background = extras.sage, size = 48, iconSize = 22)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Steady hand")
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "${state.writingPractices.size} characters practised",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                "Trace slowly. The shape matters more than the speed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader("Choose a character")
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FidelContent.letters, key = { it.id }) { letter ->
                        val isSelected = letter.id == selectedId
                        val practised = letter.id in state.writingPractices
                        Surface(
                            onClick = {
                                selectedId = letter.id
                                showGuide = true
                                completedFlash = false
                            },
                            shape = RoundedCornerShape(15.dp),
                            color = if (isSelected) extras.forest else MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) extras.forest else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.size(58.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FidelText(
                                    letter.base,
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                                    color = if (isSelected) extras.gold else MaterialTheme.colorScheme.onSurface,
                                )
                                if (practised) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = if (isSelected) extras.gold else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                FidelnaCard(padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(extras.goldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            FidelText(selected.base, style = MaterialTheme.typography.headlineMedium, color = extras.onGoldSoft)
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(selected.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "All forms: ${selected.forms.joinToString(" ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        TagPill(if (selectedId in state.writingPractices) "Practised" else "New")
                    }
                    Spacer(Modifier.height(14.dp))
                    DrawingCanvas(
                        letter = selected,
                        showGuide = showGuide,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showGuide = !showGuide }) {
                            Icon(
                                if (showGuide) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (showGuide) "Hide guide" else "Show guide",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            if (showGuide) "Guide visible" else "Guide hidden",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        TextHint("Use one finger")
                    }
                }
            }

            item {
                if (completedFlash) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = extras.gold)
                                Spacer(Modifier.width(9.dp))
                                Column {
                                    Text("Practice recorded", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                                    Text("Try the next character while the shape is fresh.", style = MaterialTheme.typography.bodySmall, color = extras.onForest.copy(alpha = 0.7f))
                                }
                            }
                        }
                        PrimaryButton(
                            text = "Next character",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val next = FidelContent.nextLetter(selectedId)
                                selectedId = next.id
                                completedFlash = false
                                showGuide = true
                            },
                        )
                    }
                } else {
                    PrimaryButton(
                        text = "I practised this character",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            haptic(HapticFeedbackType.LongPress)
                            repository.completeWriting(selectedId)
                            completedFlash = true
                        },
                    )
                }
            }

            item {
                QuotedNote(
                    "There is no single official stroke order for every fidel shape. Focus on proportions, the direction of each line, and the seven shared forms of the character.",
                    icon = Icons.Filled.Draw,
                )
            }
        }
    }
}

@Composable
private fun DrawingCanvas(letter: FidelLetter, showGuide: Boolean) {
    val extras = LocalFidelnaColors.current
    val strokes = remember(letter.id) { mutableStateListOf<List<Offset>>() }
    var revision by remember(letter.id) { mutableIntStateOf(0) }
    val strokeColor = MaterialTheme.colorScheme.primary
    val guideColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
            drawRect(
                color = gridColor,
                topLeft = Offset(size.width * 0.06f, size.height * 0.06f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.88f, size.height * 0.88f),
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawLine(
                color = gridColor,
                start = Offset(size.width * 0.06f, size.height * 0.5f),
                end = Offset(size.width * 0.94f, size.height * 0.5f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dash,
            )
            drawLine(
                color = gridColor,
                start = Offset(size.width * 0.5f, size.height * 0.06f),
                end = Offset(size.width * 0.5f, size.height * 0.94f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dash,
            )
        }
        if (showGuide) {
            FidelText(
                letter.base,
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 154.sp, lineHeight = 190.sp),
                color = guideColor.copy(alpha = 0.13f),
            )
        }
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(letter.id) {
                    // Consume the gesture from the first touch so the page scroll cannot
                    // steal a vertical stroke from the canvas.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        strokes.add(listOf(down.position))
                        revision++
                        var pointer = down
                        while (pointer.pressed) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.pressed) {
                                change.consume()
                                strokes[strokes.lastIndex] = strokes.last() + change.position
                                revision++
                            }
                            pointer = change
                        }
                    }
                },
        ) {
            // Reading the revision counter makes the canvas redraw as the finger moves.
            revision
            strokes.forEach { points ->
                if (points.size < 2) {
                    val point = points.firstOrNull() ?: return@forEach
                    drawCircle(strokeColor, radius = 5.dp.toPx(), center = point)
                } else {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(
                            width = 9.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
        Row(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Surface(
                onClick = {
                    if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
                    revision++
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                Icon(
                    Icons.Filled.Undo,
                    contentDescription = "Undo stroke",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp).size(20.dp),
                )
            }
            Surface(
                onClick = {
                    strokes.clear()
                    revision++
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                Icon(
                    Icons.Filled.DeleteSweep,
                    contentDescription = "Clear canvas",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp).size(20.dp),
                )
            }
        }
        if (strokes.isEmpty()) {
            Text(
                "Draw here",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun TextHint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
