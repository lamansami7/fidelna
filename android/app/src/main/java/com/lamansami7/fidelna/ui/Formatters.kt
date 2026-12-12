package com.lamansami7.fidelna.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ProgressMath
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun rememberHaptics(): (HapticFeedbackType) -> Unit {
    val enabled = LocalHapticsEnabled.current
    val feedback = LocalHapticFeedback.current
    return remember(enabled, feedback) {
        { type -> if (enabled) feedback.performHapticFeedback(type) }
    }
}

fun formatMinutes(total: Int): String {
    if (total < 60) return "$total min"
    val hours = total / 60
    val minutes = total % 60
    return if (minutes == 0) "${hours}h" else "${hours}h ${minutes}m"
}

fun formatDay(dayKey: String?): String {
    if (dayKey.isNullOrBlank()) return "—"
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dayKey) ?: return dayKey
        SimpleDateFormat("d MMM yyyy", Locale.US).format(date)
    }.getOrDefault(dayKey)
}

fun firstName(name: String): String = name.trim().split(" ").firstOrNull().orEmpty().ifBlank { "friend" }

fun initials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    if (parts.isEmpty()) return "ፊ"
    return parts.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
}

fun greeting(state: AppState): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val base = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Selam"
    }
    return "$base, ${firstName(state.name)}"
}

fun minutesToday(state: AppState): Int = state.daily.minutes

fun nextLevelXp(state: AppState): Int = ProgressMath.XP_PER_LEVEL - state.xpIntoLevel

fun relativeActivity(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000} min ago"
        diff < 86_400_000 -> "${diff / 3_600_000} h ago"
        diff < 172_800_000 -> "Yesterday"
        else -> "${diff / 86_400_000} days ago"
    }
}

@Suppress("unused")
fun debugDayLabel(dayKey: String): String = formatDay(dayKey)
