package com.example.taskmanger.core.routes

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taskmanger.R
import com.example.taskmanger.core.ui.SplashScreen
import com.example.taskmanger.features.auth.presentation.google.GoogleSignInManager
import com.example.taskmanger.features.auth.presentation.screens.LoginScreen
import com.example.taskmanger.features.auth.presentation.screens.RegisterScreen
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthEffect
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthViewModel
import com.example.taskmanger.features.departments.presentation.screens.DepartmentScreen
import com.example.taskmanger.features.departments.presentation.screens.DepartmentsScreen
import com.example.taskmanger.features.navigation.presentation.AppMainScreen
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.CancellationException

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel()
) {


    val navController = rememberNavController()
    val state by authViewModel.state.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val webClientId = stringResource(R.string.default_web_client_id)

    val googleSignInManager = remember {
        GoogleSignInManager()
    }
    var splashFinished by rememberSaveable {
        mutableStateOf(false)
    }

    var routed by rememberSaveable {
        mutableStateOf(false)
    }

    val isLoading = state.user is Resources.Loading

    // Handle one-time authentication effects.
    LaunchedEffect(authViewModel) {
        authViewModel.effects.collect { effect ->

            when (effect) {
                AuthEffect.LaunchGoogleSignIn -> {
                    try {
                        val activity = context.findActivity()
                            ?: throw IllegalStateException(
                                "Unable to find the current Activity"
                            )

                        val idToken = googleSignInManager.getIdToken(
                            activity = activity,
                            webClientId = webClientId
                        )

                        authViewModel.doAction(
                            AuthEvent.GoogleLoginWithToken(idToken)
                        )

                    } catch (exception: CancellationException) {
                        throw exception

                    } catch (exception: Exception) {
                        authViewModel.doAction(
                            AuthEvent.GoogleLoginFailed(
                                exception.message ?: "Google sign-in failed"
                            )
                        )
                    }
                }
            }
        }
    }

    // Initial splash routing.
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
        composable<AppRoutes.MangerDepartment>
        {
            DepartmentScreen(
                (state.user as? Resources.Success)?.data,

                ) {
                navController.popBackStack()
            }
        }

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
                },
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var currentContext = this

    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) {
            return currentContext
        }

        currentContext = currentContext.baseContext
    }

    return currentContext as? Activity
}