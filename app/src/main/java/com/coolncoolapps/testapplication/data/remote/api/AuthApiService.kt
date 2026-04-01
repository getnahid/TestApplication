package com.coolncoolapps.testapplication.data.remote.api

import com.coolncoolapps.testapplication.data.remote.dto.SignInRequestDto
import com.coolncoolapps.testapplication.data.remote.dto.SignInResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/sign-in")
    suspend fun signIn(@Body request: SignInRequestDto): SignInResponseDto
}

