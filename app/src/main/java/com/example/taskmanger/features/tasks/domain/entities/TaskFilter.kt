package com.example.taskmanger.features.tasks.domain.entities

/**
 * Filters for the task list.
 *
 * A task is "under review" when someone still has to approve it: either its completion
 * request is waiting for the manager, or it is waiting for the Director. Such a task is
 * excluded from Pending and In progress, so every task lands in exactly one of
 * Pending, In progress, Under review or Completed.
 */
enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    IN_PROGRESS("In progress"),
    UNDER_REVIEW("Under review"),
    COMPLETED("Completed");

    fun matches(task: TaskEntity): Boolean = when (this) {
        ALL -> true
        PENDING -> task.status == TaskStatus.PENDING && !task.isUnderReview()
        IN_PROGRESS -> task.status == TaskStatus.IN_PROGRESS && !task.isUnderReview()
        UNDER_REVIEW -> task.isUnderReview()
        COMPLETED -> task.status == TaskStatus.COMPLETED
    }
}

fun TaskEntity.isUnderReview(): Boolean =
    completionRequestStatus == CompletionRequestStatus.PENDING ||
            directorApprovalStatus == DirectorApprovalStatus.PENDING

/**
 * For managers: whose tasks to show.
 * A task is "from the Director" when it is assigned to this manager by someone else.
 * Everything else in the department list is a team task (created by the manager for an employee).
 */
enum class TaskScope(val label: String) {

    TEAM("My team"),
    FROM_DIRECTOR("From Director");

    fun matches(task: TaskEntity, managerId: String): Boolean {
        val fromDirector = task.assignedTo == managerId && task.assignedBy != managerId
        return when (this) {
            TEAM -> !fromDirector
            FROM_DIRECTOR -> fromDirector
        }
    }
}
