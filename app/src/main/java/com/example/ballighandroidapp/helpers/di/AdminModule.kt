package com.example.ballighandroidapp.helpers.di

import com.example.ballighandroidapp.helpers.repository.AdminRepository.AdminRepository
import com.example.ballighandroidapp.helpers.repository.AdminRepository.AdminRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AdminModule {

    @Binds
    abstract fun bindAdminRepository(
        impl: AdminRepositoryImpl
    ): AdminRepository
}