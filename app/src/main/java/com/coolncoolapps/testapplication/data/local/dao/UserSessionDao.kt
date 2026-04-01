package com.coolncoolapps.testapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.coolncoolapps.testapplication.data.local.entity.UserSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSessionDao {

    /**
     * Inserts or replaces the session row.
     * Using @Upsert (Room 2.5+) avoids the delete-then-insert behavior of
     * OnConflictStrategy.REPLACE which would break active Flow collectors.
     */
    @Upsert
    suspend fun upsertSession(session: UserSessionEntity)

    /** Emits the current session (or null) whenever the table changes. */
    @Query("SELECT * FROM user_session LIMIT 1")
    fun observeSession(): Flow<UserSessionEntity?>

    @Query("DELETE FROM user_session")
    suspend fun deleteSession()
}

