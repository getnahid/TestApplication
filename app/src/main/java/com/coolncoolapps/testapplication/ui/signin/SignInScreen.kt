package com.coolncoolapps.testapplication.ui.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.coolncoolapps.testapplication.R
import com.coolncoolapps.testapplication.ui.theme.FacebookBlue
import com.coolncoolapps.testapplication.ui.theme.SignInBackground
import com.coolncoolapps.testapplication.ui.theme.SignInDivider
import com.coolncoolapps.testapplication.ui.theme.SignInFieldBackground
import com.coolncoolapps.testapplication.ui.theme.SignInHint
import com.coolncoolapps.testapplication.ui.theme.SignInPrimary
import com.coolncoolapps.testapplication.ui.theme.SignInTextSecondary
import com.coolncoolapps.testapplication.ui.theme.TestApplicationTheme

// ─────────────────────────────────────────────────────────────────────────────
// Route — wires ViewModel ↔ stateless screen, handles one-time effects
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SignInRoute(
    onBackClick: () -> Unit = {},
    onSignInSuccess: () -> Unit = {},
    onNavigateToForgotPassword: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    onLaunchGoogleSignIn: () -> Unit = {},
    onLaunchFacebookSignIn: () -> Unit = {},
    viewModel: SignInViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Consume one-time effects exactly once – LaunchedEffect key = Unit so the
    // collection runs for the entire lifetime of this composable.
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SignInEffect.NavigateBack -> onBackClick()
                SignInEffect.NavigateToHome -> onSignInSuccess()
                SignInEffect.NavigateToForgotPassword -> onNavigateToForgotPassword()
                SignInEffect.NavigateToSignUp -> onNavigateToSignUp()
                SignInEffect.LaunchGoogleSignIn -> onLaunchGoogleSignIn()
                SignInEffect.LaunchFacebookSignIn -> onLaunchFacebookSignIn()
                is SignInEffect.ShowError -> { /* TODO: show snackbar */ }
            }
        }
    }

    SignInScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Stateless screen — only knows about State and Intent, zero ViewModel coupling
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SignInScreen(
    state: SignInState,
    onIntent: (SignInIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SignInBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // ── Top bar ───────────────────────────────────────────────────────────
        SignInTopBar(onBackClick = { onIntent(SignInIntent.BackClicked) })

        Spacer(modifier = Modifier.height(32.dp))

        // ── Email field ───────────────────────────────────────────────────────
        SignInTextField(
            value = state.email,
            onValueChange = { onIntent(SignInIntent.EmailChanged(it)) },
            placeholder = "Enter your email",
            leadingIcon = Icons.Default.Email,
            leadingIconContentDescription = "Email icon",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
            errorMessage = state.emailError,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Password field ────────────────────────────────────────────────────
        SignInTextField(
            value = state.password,
            onValueChange = { onIntent(SignInIntent.PasswordChanged(it)) },
            placeholder = "Enter your password",
            leadingIcon = Icons.Default.Lock,
            leadingIconContentDescription = "Password icon",
            visualTransformation = if (state.isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { onIntent(SignInIntent.TogglePasswordVisibility) }) {
                    Icon(
                        painter = painterResource(
                            if (state.isPasswordVisible) R.drawable.ic_visibility
                            else R.drawable.ic_visibility_off
                        ),
                        contentDescription = if (state.isPasswordVisible) "Hide password" else "Show password",
                        tint = SignInHint,
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onIntent(SignInIntent.SignInClicked)
                },
            ),
            errorMessage = state.passwordError,
        )

        // ── Forgot password ───────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "Forgot password?",
                color = SignInPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable { onIntent(SignInIntent.ForgotPasswordClicked) }
                    .padding(vertical = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Sign In button ────────────────────────────────────────────────────
        Button(
            onClick = { onIntent(SignInIntent.SignInClicked) },
            enabled = !state.isLoading,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = SignInPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Text(
                    text = "Sign In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Sign up link ──────────────────────────────────────────────────────
        SignUpPrompt(onSignUpClick = { onIntent(SignInIntent.SignUpClicked) })

        Spacer(modifier = Modifier.height(32.dp))

        // ── OR divider ────────────────────────────────────────────────────────
        OrDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // ── Social sign-in buttons ────────────────────────────────────────────
        SocialSignInButton(
            text = "Sign in with Google",
            iconPainter = painterResource(R.drawable.ic_google),
            iconContentDescription = "Google logo",
            onClick = { onIntent(SignInIntent.GoogleSignInClicked) },
        )

        Spacer(modifier = Modifier.height(16.dp))

        SocialSignInButton(
            text = "Sign in with Facebook",
            iconContent = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(FacebookBlue),
                ) {
                    Text(
                        text = "f",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                }
            },
            onClick = { onIntent(SignInIntent.FacebookSignInClicked) },
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Private sub-components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SignInTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Navigate back",
                tint = Color.Black,
            )
        }
        Text(
            text = "Sign In",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun SignInTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    leadingIconContentDescription: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    errorMessage: String? = null,
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder, color = SignInHint) },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = leadingIconContentDescription,
                    tint = SignInHint,
                )
            },
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
            isError = errorMessage != null,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SignInFieldBackground,
                unfocusedContainerColor = SignInFieldBackground,
                focusedBorderColor = SignInPrimary,
                unfocusedBorderColor = Color.Transparent,
                errorBorderColor = Color(0xFFE53935),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color(0xFFE53935),
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
        }
    }
}

@Composable
private fun SignUpPrompt(
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val annotated = buildAnnotatedString {
        append("Don't have an account?  ")
        withStyle(SpanStyle(color = SignInPrimary, fontWeight = FontWeight.Bold)) {
            append("Sign up")
        }
    }
    Text(
        text = annotated,
        fontSize = 14.sp,
        color = SignInTextSecondary,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSignUpClick),
    )
}

@Composable
private fun OrDivider(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = SignInDivider)
        Text(
            text = "  OR  ",
            color = SignInDivider,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = SignInDivider)
    }
}

@Composable
private fun SocialSignInButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable (() -> Unit)? = null,
    iconPainter: Painter? = null,
    iconContentDescription: String = "",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, SignInDivider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
    ) {
        when {
            iconContent != null -> iconContent()
            iconPainter != null -> Icon(
                painter = iconPainter,
                contentDescription = iconContentDescription,
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Previews — pass fake state directly, no ViewModel needed
// ─────────────────────────────────────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignInScreenPreview() {
    TestApplicationTheme(dynamicColor = false) {
        SignInScreen(
            state = SignInState(),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInScreenErrorPreview() {
    TestApplicationTheme(dynamicColor = false) {
        SignInScreen(
            state = SignInState(
                email = "bad-email",
                password = "123",
                emailError = "Enter a valid email address",
                passwordError = "Password must be at least 6 characters",
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInScreenLoadingPreview() {
    TestApplicationTheme(dynamicColor = false) {
        SignInScreen(
            state = SignInState(isLoading = true),
            onIntent = {},
        )
    }
}
