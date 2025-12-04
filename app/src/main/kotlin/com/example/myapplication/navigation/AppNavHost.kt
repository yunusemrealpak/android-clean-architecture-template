package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.example.myapplication.feature.auth.presentation.navigation.AUTH_GRAPH_ROUTE
import com.example.myapplication.feature.auth.presentation.navigation.authGraph
import com.example.myapplication.feature.home.presentation.navigation.HOME_ROUTE
import com.example.myapplication.feature.home.presentation.navigation.homeScreen
import com.example.myapplication.feature.home.presentation.navigation.navigateToHome

/**
 * Main navigation host for the application.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = AUTH_GRAPH_ROUTE,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        // Auth Flow
        authGraph(
            onLoginSuccess = {
                navController.navigateToHome(
                    navOptions {
                        popUpTo(AUTH_GRAPH_ROUTE) {
                            inclusive = true
                        }
                    }
                )
            },
            navController = navController,
        )

        // Home Screen
        homeScreen(
            onNavigateToProfile = {
                // Navigate to profile
            },
            onNavigateToSettings = {
                // Navigate to settings
            },
        )
    }
}
