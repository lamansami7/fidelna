package com.lamansami7.fidelna.data

import android.content.Context
import androidx.core.content.edit
import com.lamansami7.fidelna.domain.AchievementDef
import com.lamansami7.fidelna.domain.ActivityEvent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.DailyLog
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.Skill
import com.lamansami7.fidelna.domain.ThemeMode
import com.lamansami7.fidelna.domain.TigrinyaDialect
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

internal interface ProgressStore {
    fun read(): String?
    fun write(json: String)
}

internal class SharedPreferencesProgressStore(context: Context) : ProgressStore {
    private val prefs = context.getSharedPreferences("fidelna_progress", Context.MODE_PRIVATE)

    override fun read(): String? = prefs.getString("state_v1", null)

    override fun write(json: String) {
        prefs.edit { putString("state_v1", json) }
    }
}

/**
 * Single source of truth for learning progress. State is persisted as JSON through a small
 * storage abstraction so it survives process death and app restarts. The abstraction also makes
 * persistence behaviour testable without Android instrumentation.
 */
class FidelRepository internal constructor(
    private val store: ProgressStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {

    constructor(context: Context) : this(SharedPreferencesProgressStore(context))

    private val _state = MutableStateFlow(normalize(load()))
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _unlockedAchievements = MutableSharedFlow<AchievementDef>(extraBufferCapacity = 8)
    val unlockedAchievements: SharedFlow<AchievementDef> = _unlockedAchievements.asSharedFlow()

    init {
        val evaluated = evaluateAchievements(_state.value, announce = false)
        _state.value = evaluated
        persist(evaluated)
    }

    // ---------------------------------------------------------------------------------------------
    // Onboarding & settings
    // ---------------------------------------------------------------------------------------------

    fun completeOnboarding(name: String, dailyGoalMinutes: Int) {
        update {
            it.copy(
                onboardingComplete = true,
                name = name.trim().take(40),
                dailyGoalMinutes = dailyGoalMinutes.coerceIn(5, 60),
                startedDay = it.startedDay ?: today(),
                installDay = it.installDay.ifEmpty { today() },
            )
        }
    }

    fun setName(name: String) = update { it.copy(name = name.trim().take(40)) }

    fun setDailyGoal(minutes: Int) = update { it.copy(dailyGoalMinutes = minutes.coerceIn(5, 60)) }

    fun setTheme(mode: ThemeMode) = update { it.copy(themeMode = mode) }

    fun setTtsEnabled(enabled: Boolean) = update { it.copy(ttsEnabled = enabled) }

    fun setHapticsEnabled(enabled: Boolean) = update { it.copy(hapticsEnabled = enabled) }

    fun setDialectPreference(dialect: TigrinyaDialect) = update { it.copy(dialectPreference = dialect) }

    fun savePlacementLevel(level: Int) = update { it.copy(placementLevel = level.coerceIn(1, 5)) }

    /** Clears progress but keeps profile, preferences and onboarding state. */
    fun resetProgress() {
        val current = _state.value
        val fresh = current.copy(
            xp = 0,
            streak = 0,
            bestStreak = 0,
            lastStudyDay = null,
            totalMinutes = 0,
            learnedCharacters = emptySet(),
            learnedWords = emptySet(),
            completedReadings = emptySet(),
            writingPractices = emptySet(),
            quizBest = emptyMap(),
            quizAttempts = emptyMap(),
            flashKnown = emptySet(),
            flashReview = emptySet(),
            weeklyMinutes = emptyMap(),
            skillSessions = emptyMap(),
            listeningSessions = 0,
            pronunciationSessions = 0,
            challengesCompleted = 0,
            achievementsUnlocked = emptySet(),
            achievementDates = emptyMap(),
            daily = DailyLog(today()),
            recentActivity = emptyList(),
            completedCurriculum = emptySet(),
            completedConversations = emptySet(),
            placementLevel = null,
            cardBoxes = emptyMap(),
            cardDueDays = emptyMap(),
            downloadedAudio = emptySet(),
        )
        _state.value = fresh
        persist(fresh)
    }

    // ---------------------------------------------------------------------------------------------
    // Learning events
    // ---------------------------------------------------------------------------------------------

    fun markCharacterLearned(letterId: String) {
        if (letterId in _state.value.learnedCharacters) return
        val updated = recordStudy(Skill.FIDEL, minutes = 2, xp = 15) { state ->
            state.copy(
                learnedCharacters = state.learnedCharacters + letterId,
                daily = state.daily.copy(characters = state.daily.characters + letterId),
            )
        }
        addActivity(updated, "New character learned", "Added to your fidel collection", Skill.FIDEL)
    }

    fun markWordLearned(wordId: String, tigrinya: String) {
        if (wordId in _state.value.learnedWords) return
        val updated = recordStudy(Skill.VOCABULARY, minutes = 1, xp = 5) { state ->
            state.copy(learnedWords = state.learnedWords + wordId)
        }
        addActivity(updated, "Word saved", tigrinya, Skill.VOCABULARY)
    }

    fun completeReading(lessonId: String, title: String) {
        if (lessonId in _state.value.completedReadings) return
        val updated = recordStudy(Skill.READING, minutes = 5, xp = 25) { state ->
            state.copy(
                completedReadings = state.completedReadings + lessonId,
                daily = state.daily.copy(lessons = state.daily.lessons + 1),
            )
        }
        addActivity(updated, "Reading complete", title, Skill.READING)
    }

    fun completeCurriculumLesson(lessonId: String, title: String) {
        if (lessonId in _state.value.completedCurriculum) return
        val updated = recordStudy(Skill.CURRICULUM, minutes = 5, xp = 30) { state ->
            state.copy(
                completedCurriculum = state.completedCurriculum + lessonId,
                daily = state.daily.copy(lessons = state.daily.lessons + 1),
            )
        }
        addActivity(updated, "Lesson complete", title, Skill.CURRICULUM)
    }

    fun completeConversation(conversationId: String, title: String) {
        if (conversationId in _state.value.completedConversations) return
        val updated = recordStudy(Skill.CONVERSATION, minutes = 4, xp = 20) { state ->
            state.copy(completedConversations = state.completedConversations + conversationId)
        }
        addActivity(updated, "Conversation practised", title, Skill.CONVERSATION)
    }

    fun completeWriting(letterId: String) {
        val isNew = letterId !in _state.value.writingPractices
        val updated = recordStudy(Skill.WRITING, minutes = if (isNew) 3 else 1, xp = if (isNew) 10 else 2) { state ->
            state.copy(writingPractices = state.writingPractices + letterId)
        }
        if (isNew) addActivity(updated, "Writing practice", "Traced a fidel character", Skill.WRITING)
    }

    fun recordFlashcard(wordId: String, known: Boolean) {
        val currentBox = _state.value.cardBoxes[wordId] ?: 1
        val nextBox = ProgressMath.nextReviewBox(currentBox, known)
        val dueDay = ProgressMath.nextReviewDay(today(), nextBox)
        val updated = recordStudy(Skill.REVIEW, minutes = 0, xp = 2) { state ->
            state.copy(
                flashKnown = if (known) state.flashKnown + wordId else state.flashKnown - wordId,
                flashReview = if (known) state.flashReview - wordId else state.flashReview + wordId,
                cardBoxes = state.cardBoxes + (wordId to nextBox),
                cardDueDays = state.cardDueDays + (wordId to dueDay),
                daily = state.daily.copy(flashcards = state.daily.flashcards + 1),
            )
        }
        _state.value = updated
        persist(updated)
    }

    fun recordQuiz(quizId: String, title: String, correct: Int, total: Int) {
        if (total <= 0) return
        val percent = ((correct.toFloat() / total) * 100).roundToIntCompat()
        val xp = ProgressMath.xpForQuiz(correct, total)
        val updated = recordStudy(Skill.QUIZ, minutes = 4, xp = xp) { state ->
            state.copy(
                quizBest = state.quizBest + (quizId to maxOf(state.quizBest[quizId] ?: 0, percent)),
                quizAttempts = state.quizAttempts + (quizId to ((state.quizAttempts[quizId] ?: 0) + 1)),
                daily = state.daily.copy(quizzes = state.daily.quizzes + 1),
            )
        }
        addActivity(updated, "Quiz complete", "$title · $percent%", Skill.QUIZ)
    }

    fun recordListeningSession(title: String) {
        val updated = recordStudy(Skill.LISTENING, minutes = 2, xp = 10) { state ->
            state.copy(listeningSessions = state.listeningSessions + 1)
        }
        addActivity(updated, "Listening session", title, Skill.LISTENING)
    }

    fun recordPronunciationSession(title: String) {
        val updated = recordStudy(Skill.SPEAKING, minutes = 2, xp = 10) { state ->
            state.copy(pronunciationSessions = state.pronunciationSessions + 1)
        }
        addActivity(updated, "Pronunciation practice", title, Skill.SPEAKING)
    }

    fun claimDailyChallenge(): Boolean {
        val current = _state.value
        if (!FidelContent.dailyComplete(current) || current.daily.challengeClaimed) return false
        val updated = current.copy(
            xp = current.xp + ProgressMath.DAILY_CHALLENGE_XP,
            challengesCompleted = current.challengesCompleted + 1,
            daily = current.daily.copy(challengeClaimed = true, minutes = current.daily.minutes),
        )
        val evaluated = evaluateAchievements(updated, announce = true)
        addActivity(evaluated, "Daily challenge complete", "+${ProgressMath.DAILY_CHALLENGE_XP} XP earned", Skill.QUIZ)
        return true
    }

    // ---------------------------------------------------------------------------------------------
    // Internals
    // ---------------------------------------------------------------------------------------------

    private fun recordStudy(
        skill: Skill,
        minutes: Int,
        xp: Int,
        transform: (AppState) -> AppState,
    ): AppState {
        val current = normalize(_state.value)
        val today = today()
        val nextStreak = ProgressMath.nextStreak(current.streak, current.lastStudyDay, today)
        val transformed = transform(current)
        val studyMinutes = if (minutes > 0) {
            transformed.copy(
                totalMinutes = transformed.totalMinutes + minutes,
                weeklyMinutes = transformed.weeklyMinutes + (today to ((transformed.weeklyMinutes[today] ?: 0) + minutes)),
                daily = transformed.daily.copy(
                    dayKey = today,
                    minutes = transformed.daily.minutes + minutes,
                ),
                streak = nextStreak,
                lastStudyDay = today,
                bestStreak = maxOf(current.bestStreak, nextStreak),
                skillSessions = transformed.skillSessions + (skill.name to ((transformed.skillSessions[skill.name] ?: 0) + 1)),
                xp = transformed.xp + xp,
            )
        } else {
            transformed.copy(
                xp = transformed.xp + xp,
                lastStudyDay = today,
                skillSessions = transformed.skillSessions + (skill.name to ((transformed.skillSessions[skill.name] ?: 0) + 1)),
            )
        }
        val evaluated = evaluateAchievements(studyMinutes, announce = true)
        _state.value = evaluated
        persist(evaluated)
        return evaluated
    }

    private fun addActivity(state: AppState, title: String, detail: String, skill: Skill) {
        val event = ActivityEvent(
            dayKey = today(),
            title = title,
            detail = detail,
            skill = skill,
            timestamp = System.currentTimeMillis(),
        )
        val updated = state.copy(recentActivity = (listOf(event) + state.recentActivity).take(40))
        _state.value = updated
        persist(updated)
    }

    private fun evaluateAchievements(input: AppState, announce: Boolean): AppState {
        var working = input
        var guard = 0
        while (guard < 4) {
            guard++
            val newlyUnlocked = mutableListOf<AchievementDef>()
            var bonusXp = 0
            var unlocked = working.achievementsUnlocked
            var dates = working.achievementDates
            for (achievement in FidelContent.achievements) {
                if (achievement.id in unlocked) continue
                if (achievement.progress(working) >= achievement.target) {
                    unlocked = unlocked + achievement.id
                    dates = dates + (achievement.id to today())
                    bonusXp += achievement.xp
                    newlyUnlocked += achievement
                }
            }
            if (newlyUnlocked.isEmpty()) break
            working = working.copy(
                achievementsUnlocked = unlocked,
                achievementDates = dates,
                xp = working.xp + bonusXp,
            )
            if (announce) newlyUnlocked.forEach { _unlockedAchievements.tryEmit(it) }
        }
        return working
    }

    private fun update(transform: (AppState) -> AppState) {
        val updated = normalize(transform(_state.value))
        val evaluated = evaluateAchievements(updated, announce = true)
        _state.value = evaluated
        persist(evaluated)
    }

    private fun normalize(state: AppState): AppState {
        val today = today()
        var result = state
        if (result.installDay.isEmpty()) result = result.copy(installDay = today)
        if (result.startedDay == null) result = result.copy(startedDay = today)
        if (result.daily.dayKey != today) {
            result = result.copy(daily = DailyLog(today))
        }
        val effective = ProgressMath.effectiveStreak(result.streak, result.lastStudyDay, today)
        if (effective != result.streak) result = result.copy(streak = effective)
        val cutoff = ProgressMath.offsetDayKey(today, -30)
        val pruned = result.weeklyMinutes.filterKeys { it >= cutoff }
        if (pruned.size != result.weeklyMinutes.size) result = result.copy(weeklyMinutes = pruned)
        return result
    }

    private fun today(): String = ProgressMath.dayKey(clock())

    private fun persist(state: AppState) {
        store.write(state.toJson().toString())
    }

    private fun load(): AppState {
        val raw = store.read() ?: return AppState()
        return runCatching { JSONObject(raw).toAppState() }.getOrElse { AppState() }
    }
}

private fun Float.roundToIntCompat(): Int = kotlin.math.round(this).toInt()

// -------------------------------------------------------------------------------------------------
// Serialisation helpers
// -------------------------------------------------------------------------------------------------

internal fun AppState.toJson(): JSONObject = JSONObject().apply {
    put("onboardingComplete", onboardingComplete)
    put("name", name)
    put("dailyGoalMinutes", dailyGoalMinutes)
    put("themeMode", themeMode.name)
    put("ttsEnabled", ttsEnabled)
    put("hapticsEnabled", hapticsEnabled)
    put("startedDay", startedDay ?: "")
    put("installDay", installDay)
    put("xp", xp)
    put("streak", streak)
    put("bestStreak", bestStreak)
    put("lastStudyDay", lastStudyDay ?: "")
    put("totalMinutes", totalMinutes)
    put("learnedCharacters", learnedCharacters.toJsonArray())
    put("learnedWords", learnedWords.toJsonArray())
    put("completedReadings", completedReadings.toJsonArray())
    put("writingPractices", writingPractices.toJsonArray())
    put("quizBest", quizBest.toIntJsonObject())
    put("quizAttempts", quizAttempts.toIntJsonObject())
    put("flashKnown", flashKnown.toJsonArray())
    put("flashReview", flashReview.toJsonArray())
    put("weeklyMinutes", weeklyMinutes.toIntJsonObject())
    put("skillSessions", skillSessions.toIntJsonObject())
    put("listeningSessions", listeningSessions)
    put("pronunciationSessions", pronunciationSessions)
    put("challengesCompleted", challengesCompleted)
    put("achievementsUnlocked", achievementsUnlocked.toJsonArray())
    put("achievementDates", achievementDates.toStringJsonObject())
    put("daily", daily.toJson())
    put("recentActivity", JSONArray().apply {
        recentActivity.forEach { event ->
            put(JSONObject().apply {
                put("dayKey", event.dayKey)
                put("title", event.title)
                put("detail", event.detail)
                put("skill", event.skill.name)
                put("timestamp", event.timestamp)
            })
        }
    })
    put("dialectPreference", dialectPreference.name)
    put("completedCurriculum", completedCurriculum.toJsonArray())
    put("completedConversations", completedConversations.toJsonArray())
    put("placementLevel", placementLevel ?: -1)
    put("cardBoxes", cardBoxes.toIntJsonObject())
    put("cardDueDays", cardDueDays.toStringJsonObject())
    put("downloadedAudio", downloadedAudio.toJsonArray())
}

internal fun JSONObject.toAppState(): AppState {
    fun stringSet(key: String): Set<String> {
        val array = optJSONArray(key) ?: return emptySet()
        return (0 until array.length()).mapNotNull { array.optString(it, null) }.toSet()
    }

    fun intMap(key: String): Map<String, Int> {
        val obj = optJSONObject(key) ?: return emptyMap()
        val result = mutableMapOf<String, Int>()
        obj.keys().forEach { k -> result[k] = obj.optInt(k) }
        return result
    }

    fun stringMap(key: String): Map<String, String> {
        val obj = optJSONObject(key) ?: return emptyMap()
        val result = mutableMapOf<String, String>()
        obj.keys().forEach { k -> result[k] = obj.optString(k) }
        return result
    }

    val dailyJson = optJSONObject("daily")
    val activityArray = optJSONArray("recentActivity")
    val recent = mutableListOf<ActivityEvent>()
    if (activityArray != null) {
        for (i in 0 until activityArray.length()) {
            val item = activityArray.optJSONObject(i) ?: continue
            recent += ActivityEvent(
                dayKey = item.optString("dayKey"),
                title = item.optString("title"),
                detail = item.optString("detail"),
                skill = runCatching { Skill.valueOf(item.optString("skill")) }.getOrDefault(Skill.FIDEL),
                timestamp = item.optLong("timestamp"),
            )
        }
    }
    return AppState(
        onboardingComplete = optBoolean("onboardingComplete", false),
        name = optString("name", ""),
        dailyGoalMinutes = optInt("dailyGoalMinutes", 10).coerceIn(5, 60),
        themeMode = runCatching { ThemeMode.valueOf(optString("themeMode", "SYSTEM")) }.getOrDefault(ThemeMode.SYSTEM),
        ttsEnabled = optBoolean("ttsEnabled", true),
        hapticsEnabled = optBoolean("hapticsEnabled", true),
        startedDay = optString("startedDay", "").ifEmpty { null },
        installDay = optString("installDay", ""),
        xp = optInt("xp", 0),
        streak = optInt("streak", 0),
        bestStreak = optInt("bestStreak", 0),
        lastStudyDay = optString("lastStudyDay", "").ifEmpty { null },
        totalMinutes = optInt("totalMinutes", 0),
        learnedCharacters = stringSet("learnedCharacters"),
        learnedWords = stringSet("learnedWords"),
        completedReadings = stringSet("completedReadings"),
        writingPractices = stringSet("writingPractices"),
        quizBest = intMap("quizBest"),
        quizAttempts = intMap("quizAttempts"),
        flashKnown = stringSet("flashKnown"),
        flashReview = stringSet("flashReview"),
        weeklyMinutes = intMap("weeklyMinutes"),
        skillSessions = intMap("skillSessions"),
        listeningSessions = optInt("listeningSessions", 0),
        pronunciationSessions = optInt("pronunciationSessions", 0),
        challengesCompleted = optInt("challengesCompleted", 0),
        achievementsUnlocked = stringSet("achievementsUnlocked"),
        achievementDates = stringMap("achievementDates"),
        daily = if (dailyJson == null) DailyLog("")
        else DailyLog(
            dayKey = dailyJson.optString("dayKey", ""),
            minutes = dailyJson.optInt("minutes", 0),
            characters = dailyJson.optJSONArray("characters")?.let { array ->
                (0 until array.length()).mapNotNull { array.optString(it, null) }.toSet()
            } ?: emptySet(),
            quizzes = dailyJson.optInt("quizzes", 0),
            flashcards = dailyJson.optInt("flashcards", 0),
            lessons = dailyJson.optInt("lessons", 0),
            challengeClaimed = dailyJson.optBoolean("challengeClaimed", false),
        ),
        recentActivity = recent,
        dialectPreference = runCatching { TigrinyaDialect.valueOf(optString("dialectPreference", "ERITREAN")) }
            .getOrDefault(TigrinyaDialect.ERITREAN),
        completedCurriculum = stringSet("completedCurriculum"),
        completedConversations = stringSet("completedConversations"),
        placementLevel = optInt("placementLevel", -1).takeIf { it in 1..5 },
        cardBoxes = intMap("cardBoxes"),
        cardDueDays = stringMap("cardDueDays"),
        downloadedAudio = stringSet("downloadedAudio"),
    )
}

internal fun DailyLog.toJson(): JSONObject = JSONObject().apply {
    put("dayKey", dayKey)
    put("minutes", minutes)
    put("characters", characters.toJsonArray())
    put("quizzes", quizzes)
    put("flashcards", flashcards)
    put("lessons", lessons)
    put("challengeClaimed", challengeClaimed)
}

private fun Set<String>.toJsonArray(): JSONArray = JSONArray().apply { forEach { put(it) } }

private fun Map<String, Int>.toIntJsonObject(): JSONObject = JSONObject().apply {
    forEach { (key, value) -> put(key, value) }
}

private fun Map<String, String>.toStringJsonObject(): JSONObject = JSONObject().apply {
    forEach { (key, value) -> put(key, value) }
}
