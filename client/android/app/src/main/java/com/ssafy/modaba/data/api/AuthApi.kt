package com.ssafy.modaba.data.api

import com.ssafy.modaba.data.model.request.LoginRequest
import com.ssafy.modaba.data.model.request.SignupRequest
import com.ssafy.modaba.data.model.request.TokenReissueRequest
import com.ssafy.modaba.data.model.response.LoginResponse
import com.ssafy.modaba.data.model.response.TokenReissueResponse
import com.ssafy.modaba.data.model.response.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v0/auth/log-in")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("api/v0/auth")
    suspend fun signup(@Body request: SignupRequest): Response<Unit>
    
    @POST("api/v0/auth/reissue")
    suspend fun reissue(@Body request: TokenReissueRequest): Response<TokenReissueResponse>
    
    // 테스트용: 토큰이 필요한 API
    @GET("api/v0/user/me")
    suspend fun getMe(): Response<UserResponse>
}
