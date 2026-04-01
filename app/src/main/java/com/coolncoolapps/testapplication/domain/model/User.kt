package com.coolncoolapps.testapplication.domain.model

/**
 * Pure domain model — no framework dependencies, no annotations.
 * This is the object the rest of the app works with.
 */
data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val authToken: String,
)

