package com.example.myapplication.feature.auth.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.myapplication.feature.auth.presentation.login.LoginRoute
import com.example.myapplication.feature.auth.presentation.register.RegisterRoute

const val AUTH_GRAPH_ROUTE = "auth_graph"
const val LOGIN_ROUTE = "login"
const val REGISTER_ROUTE = "register"

fun NavController.navigateToAuth(navOptions: NavOptions? = null) {
    navigate(AUTH_GRAPH_ROUTE, navOptions)
}

fun NavController.navigateToLogin(navOptions: NavOptions? = null) {
    navigate(LOGIN_ROUTE, navOptions)
}

fun NavController.navigateToRegister(navOptions: NavOptions? = null) {
    navigate(REGISTER_ROUTE, navOptions)
}

fun NavGraphBuilder.authGraph(
    onLoginSuccess: () -> Unit,
    navController: NavController,
) {
    navigation(
        startDestination = LOGIN_ROUTE,
        route = AUTH_GRAPH_ROUTE,
    ) {
        composable(route = LOGIN_ROUTE) {
            LoginRoute(
                onLoginSuccess = onLoginSuccess,
                onNavigateToRegister = { navController.navigateToRegister() },
            )
        }

        composable(route = REGISTER_ROUTE) {
            RegisterRoute(
                onRegisterSuccess = onLoginSuccess,
                onNavigateToLogin = { navController.popBackStack() },
            )
        }
    }
}
