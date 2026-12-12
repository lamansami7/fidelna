package com.lamansami7.fidelna.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.R
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalEthiopicFont
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var goal by remember { mutableIntStateOf(10) }
    val keyboard = LocalSoftwareKeyboardController.current

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        extras.goldSoft.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            ),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .systemBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(extras.forest),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("ፊ", style = MaterialTheme.typography.titleLarge.copy(fontFamily = LocalEthiopicFont.current), color = extras.gold)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "FIDELNA",
                    style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 2.5.sp, fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.weight(1f))
                if (pagerState.currentPage < 2) {
                    Text(
                        "Skip",
                        modifier = Modifier
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(2) }
                            }
                            .heightIn(min = 44.dp)
                            .padding(10.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                when (page) {
                    0 -> WelcomePage()
                    1 -> MethodPage()
                    else -> SetupPage(
                        name = name,
                        onNameChange = { name = it.take(40) },
                        goal = goal,
                        onGoalChange = { goal = it },
                    )
                }
            }

            Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    repeat(3) { index ->
                        val color by animateColorAsState(
                            if (index == pagerState.currentPage) extras.gold else MaterialTheme.colorScheme.outlineVariant,
                            label = "dot",
                        )
                        Box(
                            Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (index == pagerState.currentPage) 9.dp else 7.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = if (pagerState.currentPage == 2) "Start learning" else "Continue",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        haptic(HapticFeedbackType.LongPress)
                        if (pagerState.currentPage == 2) {
                            keyboard?.hide()
                            repository.completeOnboarding(name, goal)
                            onComplete()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (pagerState.currentPage == 2) "You can change these later in Settings." else "Tigrinya · ትግርኛ",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    val extras = LocalFidelnaColors.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Eyebrow("Your journey starts here")
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "A beautiful way to learn Tigrinya.",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "One letter, one word, one small win at a time.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(26.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(34.dp))
                .background(Brush.linearGradient(listOf(extras.heroTop, extras.heroBottom)))
                .padding(24.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "ሰላም",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = LocalEthiopicFont.current, fontSize = 54.sp, lineHeight = 66.sp),
                        color = extras.gold,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "ፊደል",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = LocalEthiopicFont.current),
                        color = extras.onForest.copy(alpha = 0.7f),
                    )
                }
                Text("selam", style = MaterialTheme.typography.labelLarge, color = extras.onForest)
                Text("hello · peace", style = MaterialTheme.typography.bodySmall, color = extras.onForest.copy(alpha = 0.65f))
                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("ሀ", "ለ", "ሐ", "መ").forEachIndexed { index, glyph ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(extras.onForest.copy(alpha = if (index == 0) 0.14f else 0.07f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            FidelText(
                                glyph,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (index == 0) extras.gold else extras.onForest.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniFact("32", "fidel letters", Modifier.weight(1f))
            MiniFact("7", "vowel orders", Modifier.weight(1f))
            MiniFact("∞", "small wins", Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun MiniFact(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MethodPage() {
    val extras = LocalFidelnaColors.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Eyebrow("Learn by doing")
        Spacer(Modifier.height(10.dp))
        Text(
            "Small lessons. Real progress.",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Fidelna mixes reading, listening, writing and memory practice so every session feels different.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        FeatureRow(Icons.Filled.TextFields, "Meet the fidel", "Each character and its seven vowel orders, explained in plain language.")
        FeatureRow(Icons.Filled.AutoStories, "Read from day one", "Short, careful sentences with word-by-word glosses.")
        FeatureRow(Icons.Filled.Headphones, "Train your ear", "Listen, replay and choose the meaning you hear.")
        FeatureRow(Icons.Filled.Mic, "Find your voice", "Slow playback and syllable-by-syllable speaking practice.")
        FeatureRow(Icons.Filled.Style, "Make it stick", "Flashcards and quizzes that remember where you left off.")
        Spacer(Modifier.height(8.dp))
        QuotedNote(
            "Learning a script takes repetition, not talent. Five focused minutes today is enough. The app saves your progress on this device.",
            icon = Icons.Filled.LocalFireDepartment,
        )
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, body: String) {
    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LocalFidelnaColors.current.sage),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SetupPage(
    name: String,
    onNameChange: (String) -> Unit,
    goal: Int,
    onGoalChange: (Int) -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Eyebrow("Make it yours")
        Spacer(Modifier.height(10.dp))
        Text(
            "Ready when you are.",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Tell us what to call you and pick a daily goal. You can change both later.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(26.dp))
        Text("Your name", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Optional") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { keyboard?.hide() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
        Spacer(Modifier.height(26.dp))
        Text("Daily goal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        Text(
            "A little every day beats a lot once a week.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 15, 20).forEach { minutes ->
                ChipPill(
                    text = "$minutes min",
                    selected = goal == minutes,
                    onClick = { onGoalChange(minutes) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Your default learning direction is Eritrean Tigrinya. You can choose Tigray or “unspecified” later in Settings. No synthetic voice is ever labelled native.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Icons.Filled.Translate to "Everyday words",
                Icons.Filled.LocalFireDepartment to "Streaks",
            ).forEach { (icon, label) ->
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        QuotedNote("Your progress is stored only on this device. No account, no ads, no noise.")
        Spacer(Modifier.height(12.dp))
    }
}

