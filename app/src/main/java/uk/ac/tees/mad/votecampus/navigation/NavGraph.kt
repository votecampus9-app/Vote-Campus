package uk.ac.tees.mad.votecampus.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import uk.ac.tees.mad.votecampus.screens.AuthScreen
import uk.ac.tees.mad.votecampus.screens.HomeScreen
import uk.ac.tees.mad.votecampus.screens.ManagePollsScreen
import uk.ac.tees.mad.votecampus.screens.ResultsScreen
import uk.ac.tees.mad.votecampus.screens.SettingsScreen
import uk.ac.tees.mad.votecampus.screens.SplashScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(Screen.Auth.route) {
            AuthScreen(navController = navController)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(
            route = Screen.Results.route,
            arguments = listOf(navArgument("pollId") { type = NavType.StringType })
        ) { entry ->
            ResultsScreen(
                navController = navController,
                pollId = entry.arguments?.getString("pollId") ?: ""
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.ManagePolls.route) {
            ManagePollsScreen(navController = navController)
        }
    }
}
