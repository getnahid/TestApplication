package com.coolncoolapps.testapplication.domain.repository

import com.coolncoolapps.testapplication.domain.model.User
import com.coolncoolapps.testapplication.domain.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer contract for authentication.
 * The domain layer never depends on implementation details (Retrofit, Room, …).
 * Concrete implementations live in the data layer and are injected via Hilt.
 */
interface AuthRepository {

    /**
     * Authenticates the user with email + password against the remote API.
     * Persists the session locally on success.
     *
     * @return [Result.Success] with the authenticated [User], or [Result.Error].
     */
    suspend fun signIn(email: String, password: String): Result<User>

    /**
     * Emits the currently cached session from the local database.
     * Emits `null` when no session exists.
     */
    fun getSession(): Flow<User?>

    /** Clears the locally stored session. */
    suspend fun signOut()
}

