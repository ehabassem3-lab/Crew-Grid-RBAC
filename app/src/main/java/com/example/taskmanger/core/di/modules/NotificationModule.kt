package com.example.taskmanger.core.di.modules

import com.example.taskmanger.features.notifications.data.datasource.NotificationRemoteDataSource
import com.example.taskmanger.features.notifications.data.datasource.NotificationRemoteDataSourceImpl
import com.example.taskmanger.features.notifications.data.repository.NotificationRepositoryImpl
import com.example.taskmanger.features.notifications.domain.repository.NotificationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    abstract fun bindNotificationRemoteDataSource(
        implementation: NotificationRemoteDataSourceImpl
    ): NotificationRemoteDataSource

    @Binds
    abstract fun bindNotificationRepository(
        implementation: NotificationRepositoryImpl
    ): NotificationRepository
}