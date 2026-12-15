package com.example.taskmanger.features.tasks.data.models

import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.google.firebase.Timestamp

data class TaskModel(
    val taskId: String = "",
    val title: String = "",
    val description: String = "",
    val assignedTo: String = "",
    val assignedBy: String = "",
    val departmentId: String = "",
    val status: String = "PENDING",
    val createdAt: Long = 0L,
    val dueDate: Long? = null
) {

    fun toEntity(): TaskEntity {
        return TaskEntity(
            taskId = taskId,
            title = title,
            description = description,
            assignedTo = assignedTo,
            assignedBy = assignedBy,
            departmentId = departmentId,
            status = runCatching {
                TaskStatus.valueOf(status)
            }.getOrDefault(TaskStatus.PENDING),
            createdAt = createdAt,
            dueDate = dueDate
        )
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "taskId" to taskId,
            "title" to title,
            "description" to description,
            "assignedTo" to assignedTo,
            "assignedBy" to assignedBy,
            "departmentId" to departmentId,
            "status" to status,
            "createdAt" to if (createdAt > 0) {
                Timestamp(createdAt / 1000, ((createdAt % 1000) * 1_000_000).toInt())
            } else {
                null
            },
            "dueDate" to dueDate?.let {
                Timestamp(it / 1000, ((it % 1000) * 1_000_000).toInt())
            }
        )
    }

    companion object {

        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): TaskModel {

            val createdAt = map["createdAt"] as? Timestamp
            val dueDate = map["dueDate"] as? Timestamp

            return TaskModel(
                taskId = documentId,
                title = map["title"] as? String ?: "",
                description = map["description"] as? String ?: "",
                assignedTo = map["assignedTo"] as? String ?: "",
                assignedBy = map["assignedBy"] as? String ?: "",
                departmentId = map["departmentId"] as? String ?: "",
                status = map["status"] as? String ?: "PENDING",
                createdAt = createdAt?.toDate()?.time ?: 0L,
                dueDate = dueDate?.toDate()?.time
            )
        }
    }
}
