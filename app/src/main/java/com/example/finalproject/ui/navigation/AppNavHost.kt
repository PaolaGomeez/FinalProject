package com.example.finalproject.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.finalproject.ui.screens.home.HomeScreen
import com.example.finalproject.ui.screens.plandetail.PlanDetailScreen
import com.example.finalproject.ui.screens.planform.PlanFormScreen
import com.example.finalproject.ui.screens.questionform.QuestionFormScreen
import com.example.finalproject.ui.screens.quiz.QuizScreen
import com.example.finalproject.ui.screens.results.ResultsScreen

// The app's navigation map: which screen is shown for each route and how screens connect.
// Screens never see the NavController; they only receive lambdas.
// Back actions are wrapped in dropUnlessResumed, so a fast double tap can't pop past Home
// (the second tap is ignored while the screen is already leaving).
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Home) {

        composable<Home> {
            HomeScreen(
                onNewPlanClick = { navController.navigate(PlanForm()) },
                onPlanClick = { planId -> navController.navigate(PlanDetail(planId)) }
            )
        }

        composable<PlanForm> { backStackEntry ->
            val route = backStackEntry.toRoute<PlanForm>()
            PlanFormScreen(
                planId = route.planId,
                onSaved = dropUnlessResumed { navController.popBackStack() },
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }

        composable<PlanDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<PlanDetail>()
            PlanDetailScreen(
                planId = route.planId,
                onEditPlanClick = { planId -> navController.navigate(PlanForm(planId)) },
                onAddQuestionClick = { topicId -> navController.navigate(QuestionForm(topicId)) },
                onEditQuestionClick = { topicId, questionId ->
                    navController.navigate(QuestionForm(topicId, questionId))
                },
                onStartQuizClick = { topicId -> navController.navigate(Quiz(topicId)) },
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }

        composable<QuestionForm> { backStackEntry ->
            val route = backStackEntry.toRoute<QuestionForm>()
            QuestionFormScreen(
                topicId = route.topicId,
                questionId = route.questionId,
                onSaved = dropUnlessResumed { navController.popBackStack() },
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }

        composable<Quiz> { backStackEntry ->
            val route = backStackEntry.toRoute<Quiz>()
            QuizScreen(
                topicId = route.topicId,
                onFinished = { attemptId ->
                    // Remove Quiz from the stack: Back on Results must not reopen a finished quiz.
                    navController.navigate(Results(attemptId)) {
                        popUpTo<Quiz> { inclusive = true }
                    }
                },
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }

        composable<Results> { backStackEntry ->
            val route = backStackEntry.toRoute<Results>()
            ResultsScreen(
                attemptId = route.attemptId,
                // Go back to the screens already in the stack instead of opening new copies.
                onBackToPlanClick = dropUnlessResumed {
                    navController.popBackStack<PlanDetail>(inclusive = false)
                },
                onHomeClick = dropUnlessResumed {
                    navController.popBackStack<Home>(inclusive = false)
                }
            )
        }
    }
}
