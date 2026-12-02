package de.babyjumpscare.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.babyjumpscare.app.ui.home.HomeScreen
import de.babyjumpscare.app.ui.navigation.Routes

@Composable
fun BabyjumpscareApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeScreen()
        }
    }
}
