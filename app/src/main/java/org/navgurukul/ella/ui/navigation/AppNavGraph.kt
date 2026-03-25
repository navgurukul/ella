package org.navgurukul.ella.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.navgurukul.ella.ConversationViewModel
import org.navgurukul.ella.ui.ConversationScreen
import org.navgurukul.ella.ui.NameScreen
import org.navgurukul.ella.ui.PlacementConversationScreen
import org.navgurukul.ella.ui.PlacementResultScreen
import org.navgurukul.ella.ui.PlacementViewModel
import org.navgurukul.ella.ui.StartScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object Routes {
    const val START = "start"
    const val NAME = "name"
    const val PLACEMENT = "placement/{userName}"
    const val PLACEMENT_RESULT = "placement_result"
    // Kept for debug/testing; not in main user flow
    const val CONVERSATION = "conversation/{userName}"

    fun placement(userName: String) =
        "placement/${URLEncoder.encode(userName, StandardCharsets.UTF_8.name())}"

    fun conversation(userName: String) =
        "conversation/${URLEncoder.encode(userName, StandardCharsets.UTF_8.name())}"
}

@Composable
fun AppNavGraph(
    conversationViewModel: ConversationViewModel,
    onRequestPermission: () -> Unit,
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.START) {

        composable(Routes.START) {
            StartScreen(
                onStartClick = { navController.navigate(Routes.NAME) }
            )
        }

        composable(Routes.NAME) {
            NameScreen(
                onProceed = { userName ->
                    navController.navigate(Routes.placement(userName)) {
                        popUpTo(Routes.NAME) { inclusive = true }
                    }
                },
                onRequestPermission = onRequestPermission,
            )
        }

        composable(
            route = Routes.PLACEMENT,
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) { backStackEntry ->
            val placementViewModel: PlacementViewModel = viewModel(backStackEntry)
            val userName = URLDecoder.decode(
                backStackEntry.arguments?.getString("userName") ?: "",
                StandardCharsets.UTF_8.name()
            )
            PlacementConversationScreen(
                viewModel = placementViewModel,
                userName = userName,
                onAssessmentComplete = {
                    navController.navigate(Routes.PLACEMENT_RESULT)
                },
                onRequestPermission = onRequestPermission,
            )
        }

        composable(Routes.PLACEMENT_RESULT) { backStackEntry ->
            // Share the PlacementViewModel from the placement back-stack entry
            val placementEntry = navController.getBackStackEntry(
                Routes.PLACEMENT
            )
            val placementViewModel: PlacementViewModel = viewModel(placementEntry)
            PlacementResultScreen(
                viewModel = placementViewModel,
                onStartLearning = {
                    // TODO: navigate to topic conversation screen
                    navController.popBackStack(Routes.START, inclusive = false)
                },
            )
        }

        // Debug/testing route — not in main user flow
        composable(
            route = Routes.CONVERSATION,
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) {
            ConversationScreen(
                viewModel = conversationViewModel,
                onRequestPermission = onRequestPermission,
            )
        }
    }
}
