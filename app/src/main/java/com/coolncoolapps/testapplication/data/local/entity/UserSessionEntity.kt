package com.coolncoolapps.testapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persists the active user session in Room.
 * Only ever one row — an upsert overwrites the previous session.
 */
@Entity(tableName = "user_session")
data class UserSessionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "email") val email: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "auth_token") val authToken: String,
)

