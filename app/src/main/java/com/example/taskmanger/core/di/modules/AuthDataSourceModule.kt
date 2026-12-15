package com.example.taskmanger.core.di.modules

import com.example.taskmanger.features.auth.data.datasource.AuthRemoteDataSource
import com.example.taskmanger.features.auth.data.datasource.AuthRemoteDataSourceImpl
import com.example.taskmanger.features.auth.data.datasource.UserRemoteDataSource
import com.example.taskmanger.features.auth.data.datasource.UserRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataSourceModule {

    @Binds
    @Singleton
    abstract fun bindAuthRemoteDataSource(
        implementation: AuthRemoteDataSourceImpl
    ): AuthRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindUserRemoteDataSource(
        implementation: UserRemoteDataSourceImpl
    ): UserRemoteDataSource
}
