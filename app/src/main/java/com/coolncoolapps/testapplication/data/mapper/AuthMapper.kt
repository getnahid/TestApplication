package com.coolncoolapps.testapplication.data.mapper

import com.coolncoolapps.testapplication.data.local.entity.UserSessionEntity
import com.coolncoolapps.testapplication.data.remote.dto.SignInResponseDto
import com.coolncoolapps.testapplication.domain.model.User

// ── Remote DTO → Domain ───────────────────────────────────────────────────────

fun SignInResponseDto.toDomain(): User = User(
    id = id,
    email = email,
    displayName = displayName,
    authToken = token,
)

// ── Domain → Local Entity ─────────────────────────────────────────────────────

fun User.toEntity(): UserSessionEntity = UserSessionEntity(
    id = id,
    email = email,
    displayName = displayName,
    authToken = authToken,
)

// ── Local Entity → Domain ─────────────────────────────────────────────────────

fun UserSessionEntity.toDomain(): User = User(
    id = id,
    email = email,
    displayName = displayName,
    authToken = authToken,
)

