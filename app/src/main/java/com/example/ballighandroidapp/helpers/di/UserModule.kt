package com.example.ballighandroidapp.helpers.di

import com.example.ballighandroidapp.helpers.local.data.repository.UserRepository
import com.example.ballighandroidapp.helpers.local.data.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UserModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository
}