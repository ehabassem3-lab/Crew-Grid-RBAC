package com.example.taskmanger.features.auth.data.models

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = UserRole.EMPLOYEE.name,
    val departmentId: String? = null
) {

    fun toEntity(): UserEntity {
        return UserEntity(
            uid = uid,
            name = name,
            email = email,
            role = runCatching {
                UserRole.valueOf(role)
            }.getOrDefault(UserRole.EMPLOYEE),
            departmentId = departmentId
        )
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "uid" to uid,
            "name" to name,
            "email" to email,
            "role" to role,
            "departmentId" to departmentId
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): UserModel {
            return UserModel(
                uid = map["uid"] as? String ?: "",
                name = map["name"] as? String ?: "",
                email = map["email"] as? String ?: "",
                role = map["role"] as? String
                    ?: UserRole.EMPLOYEE.name,
                departmentId = map["departmentId"] as? String
            )
        }
    }
}
