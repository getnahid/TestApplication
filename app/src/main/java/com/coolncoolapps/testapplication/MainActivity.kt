package com.coolncoolapps.testapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.coolncoolapps.testapplication.ui.signin.SignInRoute
import com.coolncoolapps.testapplication.ui.theme.TestApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestApplicationTheme(dynamicColor = false) {
                SignInRoute(
                    onBackClick = {},
                    onSignInSuccess = {},
                    onNavigateToForgotPassword = {},
                    onNavigateToSignUp = {},
                    onLaunchGoogleSignIn = {},
                    onLaunchFacebookSignIn = {},
                )
            }
        }
    }
}

