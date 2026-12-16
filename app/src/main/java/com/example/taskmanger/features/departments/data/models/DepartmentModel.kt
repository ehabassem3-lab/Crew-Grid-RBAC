package com.example.taskmanger.features.departments.data.models

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.google.firebase.Timestamp

data class DepartmentModel(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val managerId: String? = null,
    val createdAt: Long? = null
) {

    fun toEntity(): DepartmentEntity {
        return DepartmentEntity(
            id = id,
            name = name,
            description = description,
            managerId = managerId,
            createdAt = createdAt
        )
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "name" to name,
            "description" to description,
            "managerId" to managerId,
            "createdAt" to createdAt?.let {
                Timestamp(it / 1000, ((it % 1000) * 1_000_000).toInt())
            }
        )
    }

    companion object {
        fun fromMap(
            id: String,
            map: Map<String, Any?>
        ): DepartmentModel {

            val timestamp = map["createdAt"] as? Timestamp

            return DepartmentModel(
                id = id,
                name = map["name"] as? String ?: "",
                description = map["description"] as? String ?: "",
                managerId = map["managerId"] as? String,
                createdAt = timestamp?.toDate()?.time
                    ?: (map["createdAt"] as? Long)
            )
        }
    }
}