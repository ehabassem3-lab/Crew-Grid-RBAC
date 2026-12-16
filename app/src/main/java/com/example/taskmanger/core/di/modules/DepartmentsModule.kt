package com.example.taskmanger.core.di.modules

import com.example.taskmanger.features.departments.data.datasource.DepartmentRemoteDataSource
import com.example.taskmanger.features.departments.data.datasource.DepartmentRemoteDataSourceImpl
import com.example.taskmanger.features.departments.data.repositories.DepartmentRepositoryImpl
import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DepartmentModule {

    @Binds
    @Singleton
    abstract fun bindDepartmentRemoteDataSource(
        implementation: DepartmentRemoteDataSourceImpl
    ): DepartmentRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindDepartmentRepository(
        implementation: DepartmentRepositoryImpl
    ): DepartmentRepository
}