package com.coolncoolapps.testapplication.domain.usecase

import com.coolncoolapps.testapplication.domain.model.User
import com.coolncoolapps.testapplication.domain.repository.AuthRepository
import com.coolncoolapps.testapplication.domain.util.Result
import javax.inject.Inject

/**
 * Single-responsibility use case: validates credentials then delegates to the
 * repository.  Business rules (validation) live here, not in the ViewModel or
 * the repository.
 *
 * Marked with [javax.inject.Inject] so Hilt can provide it without a manual
 * binding (constructor injection).
 */
class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    /**
     * Executes the sign-in flow.
     *
     * @param email    Raw email string entered by the user.
     * @param password Raw password string entered by the user.
     * @return [Result.Success] carrying a [User], or [Result.Error] with a
     *         human-readable message.
     */
    suspend operator fun invoke(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()

        if (trimmedEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            return Result.Error("Enter a valid email address")
        }
        if (password.length < 6) {
            return Result.Error("Password must be at least 6 characters")
        }

        return authRepository.signIn(trimmedEmail, password)
    }
}

