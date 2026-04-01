package com.coolncoolapps.testapplication.ui.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coolncoolapps.testapplication.domain.usecase.SignInUseCase
import com.coolncoolapps.testapplication.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// MVI Contract
// ─────────────────────────────────────────────────────────────────────────────

/** Every action the user can perform on the Sign In screen. */
sealed interface SignInIntent {
    data class EmailChanged(val value: String) : SignInIntent
    data class PasswordChanged(val value: String) : SignInIntent
    data object TogglePasswordVisibility : SignInIntent
    data object SignInClicked : SignInIntent
    data object BackClicked : SignInIntent
    data object ForgotPasswordClicked : SignInIntent
    data object SignUpClicked : SignInIntent
    data object GoogleSignInClicked : SignInIntent
    data object FacebookSignInClicked : SignInIntent
}

/** Immutable snapshot of everything the UI needs to render. */
data class SignInState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
)

/** One-time side-effects that must NOT survive recomposition (navigation, toasts, …). */
sealed interface SignInEffect {
    data object NavigateBack : SignInEffect
    data object NavigateToHome : SignInEffect
    data object NavigateToForgotPassword : SignInEffect
    data object NavigateToSignUp : SignInEffect
    data object LaunchGoogleSignIn : SignInEffect
    data object LaunchFacebookSignIn : SignInEffect
    data class ShowError(val message: String) : SignInEffect
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    /**
     * Buffered channel — effects are never dropped if the UI isn't collecting yet.
     * Each effect is consumed exactly once.
     */
    private val _effect = Channel<SignInEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    // ── Public API ────────────────────────────────────────────────────────────

    fun onIntent(intent: SignInIntent) {
        when (intent) {
            is SignInIntent.EmailChanged -> reduceEmailChanged(intent.value)
            is SignInIntent.PasswordChanged -> reducePasswordChanged(intent.value)
            is SignInIntent.TogglePasswordVisibility -> reduceTogglePassword()
            is SignInIntent.SignInClicked -> handleSignIn()
            is SignInIntent.BackClicked -> sendEffect(SignInEffect.NavigateBack)
            is SignInIntent.ForgotPasswordClicked -> sendEffect(SignInEffect.NavigateToForgotPassword)
            is SignInIntent.SignUpClicked -> sendEffect(SignInEffect.NavigateToSignUp)
            is SignInIntent.GoogleSignInClicked -> sendEffect(SignInEffect.LaunchGoogleSignIn)
            is SignInIntent.FacebookSignInClicked -> sendEffect(SignInEffect.LaunchFacebookSignIn)
        }
    }

    // ── Reducers (pure state transitions — no side effects) ───────────────────

    private fun reduceEmailChanged(value: String) {
        _state.update { it.copy(email = value, emailError = null) }
    }

    private fun reducePasswordChanged(value: String) {
        _state.update { it.copy(password = value, passwordError = null) }
    }

    private fun reduceTogglePassword() {
        _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    // ── Side-effecting handler ────────────────────────────────────────────────

    private fun handleSignIn() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, emailError = null, passwordError = null) }

            when (val result = signInUseCase(_state.value.email, _state.value.password)) {
                is Result.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    sendEffect(SignInEffect.NavigateToHome)
                }
                is Result.Error -> {
                    _state.update { it.copy(isLoading = false) }
                    // Map validation errors back to field-level errors, everything
                    // else surfaces as a snackbar-style error effect.
                    when {
                        result.message.contains("email", ignoreCase = true) ->
                            _state.update { it.copy(emailError = result.message) }
                        result.message.contains("password", ignoreCase = true) ->
                            _state.update { it.copy(passwordError = result.message) }
                        else -> sendEffect(SignInEffect.ShowError(result.message))
                    }
                }
            }
        }
    }

    private fun sendEffect(effect: SignInEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
