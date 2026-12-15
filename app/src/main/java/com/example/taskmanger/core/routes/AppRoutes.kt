package com.example.taskmanger.core.routes

import kotlinx.serialization.Serializable

@Serializable
sealed class AppRoutes {
    @Serializable
    data object Splash : AppRoutes()

    @Serializable
    data object Login : AppRoutes()

    @Serializable
    data object Register : AppRoutes()

    @Serializable
    data object Home : AppRoutes()
}
