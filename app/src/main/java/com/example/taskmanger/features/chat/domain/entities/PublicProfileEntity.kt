package com.example.taskmanger.features.chat.domain.entities

data class PublicProfileEntity(
    val uid: String = "",
    val name: String = ""
) {
    fun copyWith(
        uid: String = this.uid,
        name: String = this.name
    ) = PublicProfileEntity(
        uid = uid,
        name = name
    )
}