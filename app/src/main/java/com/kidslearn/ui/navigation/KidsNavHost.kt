package com.kidslearn.ui.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kidslearn.domain.model.Category
import com.kidslearn.ui.home.HomeDestination
import com.kidslearn.ui.home.HomeScreen
import com.kidslearn.ui.learn.LearnScreen
import com.kidslearn.ui.learn.LearnViewModel
import com.kidslearn.ui.parent.ParentZoneScreen
import com.kidslearn.ui.quiz.QuizScreen
import com.kidslearn.ui.timeup.TimeUpScreen
import com.kidslearn.ui.tracing.TracingScreen

object Routes {
    const val HOME = "home"
    const val LEARN = "learn/{${LearnViewModel.ARG_CATEGORY}}"
    const val QUIZ = "quiz"
    const val TRACING = "tracing"
    const val PARENT = "parent"

    fun learn(category: Category) = "learn/${category.name}"
}

@Composable
fun KidsApp(
    timeUp: Boolean,
    onTimeUp: () -> Unit,
    onExitApp: () -> Unit
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    LaunchedEffect(timeUp) { if (timeUp) onTimeUp() }

    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            enterTransition = {
                fadeIn(tween(250)) + scaleIn(
                    initialScale = 0.85f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                )
            },
            exitTransition = { fadeOut(tween(200)) + scaleOut(targetScale = 1.08f, animationSpec = tween(200)) },
            popEnterTransition = { fadeIn(tween(250)) + scaleIn(initialScale = 1.08f, animationSpec = tween(250)) },
            popExitTransition = { fadeOut(tween(200)) + scaleOut(targetScale = 0.85f, animationSpec = tween(200)) }
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigate = { destination ->
                        val target = when (destination) {
                            is HomeDestination.Learn -> Routes.learn(destination.category)
                            HomeDestination.Quiz -> Routes.QUIZ
                            HomeDestination.Tracing -> Routes.TRACING
                        }
                        nav.navigate(target) { launchSingleTop = true }
                    },
                    onParentZone = { nav.navigate(Routes.PARENT) { launchSingleTop = true } },
                    onExitApp = onExitApp
                )
            }
            composable(
                route = Routes.LEARN,
                arguments = listOf(navArgument(LearnViewModel.ARG_CATEGORY) { type = NavType.StringType })
            ) {
                LearnScreen(onHome = { nav.popBackStack(Routes.HOME, inclusive = false) })
            }
            composable(Routes.QUIZ) {
                QuizScreen(onHome = { nav.popBackStack(Routes.HOME, inclusive = false) })
            }
            composable(Routes.TRACING) {
                TracingScreen(onHome = { nav.popBackStack(Routes.HOME, inclusive = false) })
            }
            composable(Routes.PARENT) {
                ParentZoneScreen(onBack = { nav.popBackStack(Routes.HOME, inclusive = false) })
            }
        }

        if (timeUp && route != Routes.PARENT) {
            TimeUpScreen(onParentUnlocked = { nav.navigate(Routes.PARENT) { launchSingleTop = true } })
        }
    }
}
