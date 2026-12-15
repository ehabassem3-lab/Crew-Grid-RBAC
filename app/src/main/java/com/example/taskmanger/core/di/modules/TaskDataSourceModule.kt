package com.example.taskmanger.core.di.modules

import com.example.taskmanger.features.tasks.data.datasource.TaskRemoteDataSource
import com.example.taskmanger.features.tasks.data.datasource.TaskRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TaskDataSourceModule {

    @Binds
    @Singleton
    abstract fun bindTaskRemoteDataSource(
        implementation: TaskRemoteDataSourceImpl
    ): TaskRemoteDataSource
}