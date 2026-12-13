package com.lamansami7.fidelna.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lamansami7.fidelna.data.FidelRepository
import com.lamansami7.fidelna.domain.AchievementDef
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.ui.components.AchievementMedallion
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.screens.AchievementsScreen
import com.lamansami7.fidelna.ui.screens.AudioDownloadsScreen
import com.lamansami7.fidelna.ui.screens.AudioLibraryScreen
import com.lamansami7.fidelna.ui.screens.ContributorStudioScreen
import com.lamansami7.fidelna.ui.screens.ConversationDetailScreen
import com.lamansami7.fidelna.ui.screens.ConversationsScreen
import com.lamansami7.fidelna.ui.screens.CurriculumLessonScreen
import com.lamansami7.fidelna.ui.screens.CurriculumPathScreen
import com.lamansami7.fidelna.ui.screens.DialectComparisonScreen
import com.lamansami7.fidelna.ui.screens.AlphabetScreen
import com.lamansami7.fidelna.ui.screens.CharacterLessonScreen
import com.lamansami7.fidelna.ui.screens.DailyChallengeScreen
import com.lamansami7.fidelna.ui.screens.FlashcardsScreen
import com.lamansami7.fidelna.ui.screens.HomeScreen
import com.lamansami7.fidelna.ui.screens.LearnScreen
import com.lamansami7.fidelna.ui.screens.ListeningScreen
import com.lamansami7.fidelna.ui.screens.OnboardingScreen
import com.lamansami7.fidelna.ui.screens.PlacementAssessmentScreen
import com.lamansami7.fidelna.ui.screens.PracticeScreen
import com.lamansami7.fidelna.ui.screens.ProfileScreen
import com.lamansami7.fidelna.ui.screens.ProgressScreen
import com.lamansami7.fidelna.ui.screens.PronunciationCoachScreen
import com.lamansami7.fidelna.ui.screens.PronunciationScreen
import com.lamansami7.fidelna.ui.screens.QuizHubScreen
import com.lamansami7.fidelna.ui.screens.QuizRunnerScreen
import com.lamansami7.fidelna.ui.screens.ReadingLessonScreen
import com.lamansami7.fidelna.ui.screens.ReadingListScreen
import com.lamansami7.fidelna.ui.screens.RecognitionScreen
import com.lamansami7.fidelna.ui.screens.ReviewScreen
import com.lamansami7.fidelna.ui.screens.SettingsScreen
import com.lamansami7.fidelna.ui.screens.SpeakHubScreen
import com.lamansami7.fidelna.ui.screens.VocabularyScreen
import com.lamansami7.fidelna.ui.screens.WritingScreen
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Destinations.HOME, "Home", Icons.Filled.Home),
    TabItem(Destinations.LEARN, "Learn", Icons.Filled.MenuBook),
    TabItem(Destinations.SPEAK, "Speak", Icons.Filled.Mic),
    TabItem(Destinations.PROGRESS, "Progress", Icons.Filled.Insights),
    TabItem(Destinations.PROFILE, "Profile", Icons.Filled.Person),
)

@Composable
fun FidelnaApp(
    state: AppState,
    repository: FidelRepository,
) {
    if (!state.onboardingComplete) {
        OnboardingScreen(onComplete = {})
        return
    }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != null && currentRoute in Destinations.tabRoutes
    val unlockedQueue = remember { mutableStateListOf<AchievementDef>() }

    LaunchedEffect(repository) {
        repository.unlockedAchievements.collect { achievement ->
            unlockedQueue.add(achievement)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(visible = showBottomBar) {
                FidelnaBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route -> navController.navigateTab(route) },
                )
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            NavHost(
                navController = navController,
                startDestination = Destinations.HOME,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(Destinations.HOME) {
                    HomeScreen(
                        state = state,
                        onNavigate = { navController.navigateSmart(it) },
                        onOpenCharacter = { navController.navigate(Destinations.character(it)) },
                        onOpenReading = { navController.navigate(Destinations.reading(it)) },
                    )
                }
                composable(Destinations.LEARN) {
                    LearnScreen(
                        state = state,
                        onNavigate = { navController.navigateSmart(it) },
                        onOpenReading = { navController.navigate(Destinations.reading(it)) },
                        onOpenCharacter = { navController.navigate(Destinations.character(it)) },
                    )
                }
                composable(Destinations.SPEAK) {
                    SpeakHubScreen(
                        state = state,
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.PRACTICE) {
                    PracticeScreen(
                        state = state,
                        onNavigate = { navController.navigateSmart(it) },
                        onOpenReading = { navController.navigate(Destinations.reading(it)) },
                    )
                }
                composable(Destinations.PROGRESS) {
                    ProgressScreen(state = state, onNavigate = { navController.navigateSmart(it) })
                }
                composable(Destinations.PROFILE) {
                    ProfileScreen(state = state, onNavigate = { navController.navigateSmart(it) })
                }
                composable(Destinations.ALPHABET) {
                    AlphabetScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenCharacter = { navController.navigate(Destinations.character(it)) },
                    )
                }
                composable(
                    route = Destinations.CHARACTER,
                    arguments = listOf(navArgument("letterId") { type = NavType.StringType }),
                ) { entry ->
                    val letterId = entry.arguments?.getString("letterId").orEmpty()
                    CharacterLessonScreen(
                        letterId = letterId,
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenCharacter = { id ->
                            navController.navigate(Destinations.character(id)) {
                                popUpTo(entry.destination.id) { inclusive = true }
                            }
                        },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.RECOGNITION) {
                    RecognitionScreen(
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.VOCABULARY) {
                    VocabularyScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                    )
                }
                composable(Destinations.READING) {
                    ReadingListScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenReading = { navController.navigate(Destinations.reading(it)) },
                    )
                }
                composable(
                    route = Destinations.READING_LESSON,
                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                ) { entry ->
                    val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                    ReadingLessonScreen(
                        lessonId = lessonId,
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenReading = { id ->
                            navController.navigate(Destinations.reading(id)) {
                                popUpTo(entry.destination.id) { inclusive = true }
                            }
                        },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(
                    route = Destinations.WRITING,
                    arguments = listOf(
                        navArgument("letterId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                ) { entry ->
                    WritingScreen(
                        initialLetterId = entry.arguments?.getString("letterId"),
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                    )
                }
                composable(Destinations.LISTENING) {
                    ListeningScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.PRONUNCIATION) {
                    PronunciationScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.FLASHCARDS) {
                    FlashcardsScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                    )
                }
                composable(Destinations.FLASHCARDS_DUE) {
                    FlashcardsScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        startDue = true,
                    )
                }
                composable(Destinations.QUIZZES) {
                    QuizHubScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onStartQuiz = { navController.navigate(Destinations.quiz(it)) },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(
                    route = Destinations.QUIZ_RUN,
                    arguments = listOf(navArgument("quizId") { type = NavType.StringType }),
                ) { entry ->
                    QuizRunnerScreen(
                        quizId = entry.arguments?.getString("quizId").orEmpty(),
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.AUDIO) {
                    AudioLibraryScreen(onBack = { navController.popBackStackOrHome() })
                }
                composable(Destinations.DOWNLOADS) {
                    AudioDownloadsScreen(
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(
                    route = Destinations.COACH,
                    arguments = listOf(
                        navArgument("text") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                ) { entry ->
                    PronunciationCoachScreen(
                        initialText = entry.arguments?.getString("text"),
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.STUDIO) {
                    ContributorStudioScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                    )
                }
                composable(Destinations.CONVERSATIONS) {
                    ConversationsScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenConversation = { navController.navigate(Destinations.conversation(it)) },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(
                    route = Destinations.CONVERSATION,
                    arguments = listOf(navArgument("conversationId") { type = NavType.StringType }),
                ) { entry ->
                    ConversationDetailScreen(
                        conversationId = entry.arguments?.getString("conversationId").orEmpty(),
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenConversation = { navController.navigate(Destinations.conversation(it)) },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.DIALECTS) {
                    DialectComparisonScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                    )
                }
                composable(Destinations.CURRICULUM) {
                    CurriculumPathScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenLesson = { navController.navigate(Destinations.curriculumLesson(it)) },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(
                    route = Destinations.CURRICULUM_LESSON,
                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                ) { entry ->
                    CurriculumLessonScreen(
                        lessonId = entry.arguments?.getString("lessonId").orEmpty(),
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onOpenLesson = { id ->
                            navController.navigate(Destinations.curriculumLesson(id)) {
                                popUpTo(entry.destination.id) { inclusive = true }
                            }
                        },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.PLACEMENT) {
                    PlacementAssessmentScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.REVIEW) {
                    ReviewScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.CHALLENGE) {
                    DailyChallengeScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
                composable(Destinations.ACHIEVEMENTS) {
                    AchievementsScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                    )
                }
                composable(Destinations.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStackOrHome() },
                        onNavigate = { route -> navController.navigateSmart(route) },
                    )
                }
            }
        }
    }

    val achievement = unlockedQueue.firstOrNull()
    if (achievement != null) {
        AchievementUnlockDialog(
            achievement = achievement,
            onDismiss = { unlockedQueue.removeAt(0) },
        )
    }
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.navigateSmart(route: String) {
    if (route in Destinations.tabRoutes) navigateTab(route)
    else navigate(route)
}

private fun NavHostController.popBackStackOrHome() {
    if (!popBackStack()) navigate(Destinations.HOME) {
        launchSingleTop = true
    }
}

@Composable
private fun FidelnaBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            val scale by animateFloatAsState(
                targetValue = if (selected) 1f else 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "tabScale",
            )
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab.route) },
                icon = {
                    Box(
                        Modifier
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (selected) extras.goldSoft else androidx.compose.ui.graphics.Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                label = {
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.1.sp,
                        ),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = extras.onGoldSoft,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun AchievementUnlockDialog(achievement: AchievementDef, onDismiss: () -> Unit) {
    val extras = LocalFidelnaColors.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AchievementMedallion(achievement.iconName, unlocked = true, size = 76)
            Spacer(Modifier.height(16.dp))
            Eyebrow("Achievement unlocked")
            Spacer(Modifier.height(7.dp))
            Text(
                achievement.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                achievement.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (achievement.xp > 0) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "+${achievement.xp} XP",
                    style = MaterialTheme.typography.titleMedium,
                    color = extras.gold,
                )
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = "Lovely",
                modifier = Modifier.fillMaxWidth(),
                onClick = onDismiss,
            )
        }
    }
}
