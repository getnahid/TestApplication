package com.coolncoolapps.testapplication.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.coolncoolapps.testapplication.data.local.dao.UserSessionDao
import com.coolncoolapps.testapplication.data.local.entity.UserSessionEntity

@Database(
    entities = [UserSessionEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userSessionDao(): UserSessionDao
}

