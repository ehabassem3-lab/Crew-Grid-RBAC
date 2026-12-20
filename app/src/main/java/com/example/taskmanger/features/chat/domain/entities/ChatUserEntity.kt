package com.example.taskmanger.features.chat.domain.entities

data class ChatUserEntity(
    val uid: String = "",
    val name: String = "",
    val role: String = "",
    val profileImageUrl: String? = null
) {
    fun copyWith(
        uid: String = this.uid,
        name: String = this.name,
        role: String = this.role,
        profileImageUrl: String? = this.profileImageUrl
    ) = ChatUserEntity(
        uid = uid,
        name = name,
        role = role,
        profileImageUrl = profileImageUrl
    )
}
