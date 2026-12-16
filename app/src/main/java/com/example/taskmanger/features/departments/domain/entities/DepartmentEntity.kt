package com.example.taskmanger.features.departments.domain.entities


data class DepartmentEntity(
    val id: String,
    val name: String,
    val description: String = "",
    val managerId: String? = null,
    val createdAt: Long? = null
)