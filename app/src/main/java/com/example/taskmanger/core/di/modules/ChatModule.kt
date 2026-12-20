package com.example.taskmanger.core.di.modules

import com.example.taskmanger.features.chat.data.datasource.ChatRemoteDataSource
import com.example.taskmanger.features.chat.data.datasource.ChatRemoteDataSourceImpl
import com.example.taskmanger.features.chat.data.repository.ChatRepositoryImpl
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChatModule {

    // =========================================
    // DATA SOURCE
    // =========================================

    @Provides
    @Singleton
    fun provideChatRemoteDataSource(
        firestore: FirebaseFirestore
    ): ChatRemoteDataSource {
        return ChatRemoteDataSourceImpl(firestore)
    }

    // =========================================
    // REPOSITORY
    // =========================================

    @Provides
    @Singleton
    fun provideChatRepository(
        remoteDataSource: ChatRemoteDataSource
    ): ChatRepository {
        return ChatRepositoryImpl(remoteDataSource)
    }
}