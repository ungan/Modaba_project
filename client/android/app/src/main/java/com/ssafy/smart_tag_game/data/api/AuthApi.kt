package com.ssafy.smart_tag_game.data.api

import com.ssafy.smart_tag_game.data.model.request.LoginRequest
import com.ssafy.smart_tag_game.data.model.request.SignupRequest
import com.ssafy.smart_tag_game.data.model.response.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v0/auth/log-in")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("api/v0/auth/sign-up")
    suspend fun signup(@Body request: SignupRequest): Response<Unit>
}
