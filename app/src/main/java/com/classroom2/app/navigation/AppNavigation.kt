package com.classroom2.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.classroom2.app.ui.screens.home.HomeScreen
import com.classroom2.app.ui.screens.attendance.QrGeneratorScreen
import com.classroom2.app.ui.screens.attendance.QrScannerScreen
import com.classroom2.app.ui.screens.quiz.QuizScreen
import com.classroom2.app.ui.screens.quiz.QuizResultsScreen
import com.classroom2.app.ui.screens.picker.StudentPickerScreen
import com.classroom2.app.ui.screens.ai.AiAssistantScreen
import com.classroom2.app.ui.screens.leaderboard.LeaderboardScreen

/**
 * Centralized route definitions for type-safe navigation.
 */
object Routes {
    const val HOME = "home"
    const val QR_GENERATOR = "qr_generator"
    const val QR_SCANNER = "qr_scanner"
    const val QUIZ = "quiz"
    const val QUIZ_RESULTS = "quiz_results"
    const val STUDENT_PICKER = "student_picker"
    const val AI_ASSISTANT = "ai_assistant"
    const val LEADERBOARD = "leaderboard"
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(animationSpec = tween(250))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(250)
            ) + fadeOut(animationSpec = tween(200))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(animationSpec = tween(250))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(250)
            ) + fadeOut(animationSpec = tween(200))
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(navController = navController)
        }
        composable(Routes.QR_GENERATOR) {
            QrGeneratorScreen(navController = navController)
        }
        composable(Routes.QR_SCANNER) {
            QrScannerScreen(navController = navController)
        }
        composable(Routes.QUIZ) {
            QuizScreen(navController = navController)
        }
        composable(Routes.QUIZ_RESULTS) {
            QuizResultsScreen(navController = navController)
        }
        composable(Routes.STUDENT_PICKER) {
            StudentPickerScreen(navController = navController)
        }
        composable(Routes.AI_ASSISTANT) {
            AiAssistantScreen(navController = navController)
        }
        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(navController = navController)
        }
    }
}
