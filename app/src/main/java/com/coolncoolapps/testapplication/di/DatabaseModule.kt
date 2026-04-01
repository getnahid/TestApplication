package com.coolncoolapps.testapplication.di

import android.content.Context
import androidx.room.Room
import com.coolncoolapps.testapplication.data.local.dao.UserSessionDao
import com.coolncoolapps.testapplication.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DB_NAME = "app_database"

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        DB_NAME,
    ).fallbackToDestructiveMigration()
        .build()

    @Provides
    @Singleton
    fun provideUserSessionDao(db: AppDatabase): UserSessionDao = db.userSessionDao()
}

