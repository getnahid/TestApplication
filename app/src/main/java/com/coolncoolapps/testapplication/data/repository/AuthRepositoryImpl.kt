package com.coolncoolapps.testapplication.data.repository

import com.coolncoolapps.testapplication.data.local.dao.UserSessionDao
import com.coolncoolapps.testapplication.data.mapper.toDomain
import com.coolncoolapps.testapplication.data.mapper.toEntity
import com.coolncoolapps.testapplication.data.remote.api.AuthApiService
import com.coolncoolapps.testapplication.data.remote.dto.SignInRequestDto
import com.coolncoolapps.testapplication.domain.model.User
import com.coolncoolapps.testapplication.domain.repository.AuthRepository
import com.coolncoolapps.testapplication.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Single source of truth for auth data.
 *
 * Strategy:
 *  1. Call the remote API.
 *  2. On success → persist to Room → return domain [User].
 *  3. On any network / HTTP error → wrap in [Result.Error] so callers
 *     never see raw exceptions.
 */
class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService,
    private val sessionDao: UserSessionDao,
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<User> =
        try {
            val response = apiService.signIn(SignInRequestDto(email, password))
            val user = response.toDomain()
            sessionDao.upsertSession(user.toEntity())
            Result.Success(user)
        } catch (e: retrofit2.HttpException) {
            Result.Error(message = parseHttpError(e), cause = e)
        } catch (e: java.io.IOException) {
            Result.Error(message = "No internet connection. Please try again.", cause = e)
        } catch (e: Exception) {
            Result.Error(message = "Something went wrong. Please try again.", cause = e)
        }

    override fun getSession(): Flow<User?> =
        sessionDao.observeSession().map { it?.toDomain() }

    override suspend fun signOut() = sessionDao.deleteSession()

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun parseHttpError(e: retrofit2.HttpException): String = when (e.code()) {
        401 -> "Incorrect email or password."
        403 -> "Your account has been suspended."
        404 -> "Account not found."
        422 -> "Invalid credentials format."
        500 -> "Server error. Please try again later."
        else -> "Unexpected error (${e.code()}). Please try again."
    }
}

