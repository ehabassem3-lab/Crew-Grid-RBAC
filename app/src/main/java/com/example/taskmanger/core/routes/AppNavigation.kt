package com.example.taskmanger.core.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taskmanger.core.ui.SplashScreen
import com.example.taskmanger.features.auth.presentation.screens.LoginScreen
import com.example.taskmanger.features.auth.presentation.screens.RegisterScreen
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthViewModel
import com.example.taskmanger.features.navigation.presentation.AppMainScreen
import com.example.taskmanger.features.utilities.Resources

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel()
) {

    val navController = rememberNavController()
    val state by authViewModel.state.collectAsStateWithLifecycle()

    var splashFinished by rememberSaveable {
        mutableStateOf(false)
    }

    var routed by rememberSaveable {
        mutableStateOf(false)
    }

    val isLoading = state.user is Resources.Loading

    LaunchedEffect(splashFinished, isLoading) {

        if (splashFinished && !isLoading && !routed) {

            routed = true

            val destination = if (
                (state.user as? Resources.Success)?.data != null
            ) {
                AppRoutes.Home
            } else {
                AppRoutes.Login
            }

            navController.navigate(destination) {
                popUpTo<AppRoutes.Splash> {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    // React to login and logout.
    LaunchedEffect(state.user) {

        if (!routed) return@LaunchedEffect

        when (val result = state.user) {

            is Resources.Success -> {

                val destination = if (result.data != null) {
                    AppRoutes.Home
                } else {
                    AppRoutes.Login
                }

                navController.navigate(destination) {
                    popUpTo(navController.graph.id) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            }

            is Resources.Loading,
            is Resources.Error,
            is Resources.Idle -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Splash,
        modifier = modifier
    ) {

        composable<AppRoutes.Splash> {
            SplashScreen(
                onFinished = {
                    splashFinished = true
                }
            )
        }

        composable<AppRoutes.Login> {
            LoginScreen(
                state = state,
                onAction = authViewModel::doAction,
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.Register)
                }
            )
        }

        composable<AppRoutes.Register> {
            RegisterScreen(
                state = state,
                onAction = authViewModel::doAction,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable<AppRoutes.Home> {
            AppMainScreen(
                state = state,
                onLogout = {
                    authViewModel.doAction(AuthEvent.Logout)
                }
            )
        }
    }
}
