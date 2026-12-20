package com.example.taskmanger.features.chat.domain.entities

data class TypingEntity(
    val userId: String = "",
    val isTyping: Boolean = false,
    val updatedAt: Long = 0L
)