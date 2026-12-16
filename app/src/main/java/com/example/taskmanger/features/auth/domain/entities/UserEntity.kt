package com.example.taskmanger.features.auth.domain.entities

data class UserEntity(
    val uid: String,
    val name: String,
    val email: String,
    val role: UserRole = UserRole.EMPLOYEE,
    val departmentId: String? = null
) {
    val isDirector: Boolean
        get() = role == UserRole.DIRECTOR
}
