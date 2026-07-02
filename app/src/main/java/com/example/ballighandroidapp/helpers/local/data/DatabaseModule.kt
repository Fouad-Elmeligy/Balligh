package com.example.ballighandroidapp.di

import android.content.Context
import com.example.ballighandroidapp.data.local.data.dao.BallighDatabase
import com.example.ballighandroidapp.helpers.local.data.dao.ActionLogDao
import com.example.ballighandroidapp.helpers.local.data.dao.NotificationDao
import com.example.ballighandroidapp.helpers.local.data.dao.ReportDao
import com.example.ballighandroidapp.helpers.local.data.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BallighDatabase {
        return BallighDatabase.getDatabase(context)
    }

    @Provides
    fun provideUserDao(database: BallighDatabase): UserDao {
        return database.userDao()
    }

    // 💡 السطور دي هي اللي هتحل الإيرور وتخلي Hilt يشوف الـ ReportDao
    @Provides
    fun provideReportDao(database: BallighDatabase): ReportDao {
        return database.reportDao()
    }

    // 💡 السطور دي هي اللي هتحل الإيرور وتخلي Hilt يشوف الـ NotificationDao
    @Provides
    fun provideNotificationDao(database: BallighDatabase): NotificationDao {
        return database.notificationDao()
    }

    @Provides
    fun provideActionLogDao(database: BallighDatabase): ActionLogDao {
        return database.actionsLogDao()
    }
}