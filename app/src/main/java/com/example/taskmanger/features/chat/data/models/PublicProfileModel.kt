package com.example.taskmanger.features.chat.data.models

import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity

data class PublicProfileModel(
    val uid: String = "",
    val name: String = ""
) {
    fun toEntity() = PublicProfileEntity(
        uid = uid,
        name = name
    )

    fun toMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "name" to name
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): PublicProfileModel {
            return PublicProfileModel(
                uid = map["uid"] as? String ?: "",
                name = map["name"] as? String ?: ""
            )
        }
    }
}