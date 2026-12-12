package com.lamansami7.fidelna.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun AnswerOption(
    letter: String,
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    revealed: Boolean = false,
    isCorrect: Boolean = false,
    isSelected: Boolean = false,
) {
    val extras = LocalFidelnaColors.current
    val container by animateColorAsState(
        when {
            revealed && isCorrect -> extras.sage
            revealed && isSelected -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surface
        },
        label = "optionBg",
    )
    val borderColor = when {
        revealed && isCorrect -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        revealed && isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(17.dp),
        color = container,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .background(
                        if (revealed && isCorrect) MaterialTheme.colorScheme.primary
                        else if (revealed && isSelected) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (revealed && (isCorrect || isSelected)) {
                    Icon(
                        if (isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                        contentDescription = null,
                        tint = if (isCorrect) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(letter, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(12.dp))
            ScriptText(
                text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AnswerFeedback(
    correct: Boolean,
    explanation: String,
    modifier: Modifier = Modifier,
) {
    val extras = LocalFidelnaColors.current
    Column(
        modifier
            .fillMaxWidth()
            .background(
                if (correct) extras.sage.copy(alpha = 0.7f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                RoundedCornerShape(17.dp),
            )
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (correct) Icons.Filled.CheckCircle else Icons.Filled.Close,
                contentDescription = null,
                tint = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                if (correct) "That's right" else "Not quite",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(6.dp))
        ScriptText(
            explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ScoreHero(
    correct: Int,
    total: Int,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showXp: Boolean = true,
) {
    val extras = LocalFidelnaColors.current
    val percent = if (total == 0) 0 else ((correct.toFloat() / total) * 100).toInt()
    HeroGradient(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Eyebrow(title ?: "Session complete", color = extras.gold)
                Spacer(Modifier.height(7.dp))
                Text(
                    when {
                        percent >= 90 -> "Outstanding."
                        percent >= 70 -> "Strong work."
                        percent >= 50 -> "Good progress."
                        else -> "Every attempt counts."
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = extras.onForest,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    subtitle ?: "$correct of $total correct",
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.onForest.copy(alpha = 0.7f),
                )
            }
            ProgressRing(
                progress = if (total == 0) 0f else correct.toFloat() / total,
                size = 96,
                stroke = 8,
                color = extras.gold,
                trackColor = extras.onForest.copy(alpha = 0.15f),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$percent%", style = MaterialTheme.typography.headlineSmall, color = extras.onForest)
                    Text("score", style = MaterialTheme.typography.labelSmall, color = extras.onForest.copy(alpha = 0.65f))
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (if (showXp) {
                listOf(
                    "Correct" to "$correct",
                    "Missed" to "${total - correct}",
                    "XP" to "+${com.lamansami7.fidelna.domain.ProgressMath.xpForQuiz(correct, total)}",
                )
            } else {
                listOf(
                    "Correct" to "$correct",
                    "Missed" to "${total - correct}",
                    "Score" to "${if (total == 0) 0 else (correct * 100) / total}%",
                )
            }).forEach { (label, value) ->
                Column(
                    Modifier
                        .weight(1f)
                        .background(extras.onForest.copy(alpha = 0.09f), RoundedCornerShape(13.dp))
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(value, style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                    Text(label, style = MaterialTheme.typography.labelSmall, color = extras.onForest.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun QuizProgressHeader(
    index: Int,
    total: Int,
    score: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Question ${index + 1} of $total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "$score correct",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(7.dp))
        ProgressTrack(progress = if (total == 0) 0f else index.toFloat() / total, height = 6)
    }
}
