package com.ssafy.modaba.data.api

import com.ssafy.modaba.data.TokenManager
import com.ssafy.modaba.data.model.request.LoginRequest
import com.ssafy.modaba.data.model.request.SignupRequest
import com.ssafy.modaba.data.model.request.TokenReissueRequest
import com.ssafy.modaba.data.model.response.LoginResponse
import com.ssafy.modaba.data.model.response.TokenReissueResponse
import com.ssafy.modaba.data.model.response.UserResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.util.concurrent.ConcurrentHashMap

class MockAuthApi(
    private val tokenManager: TokenManager
) : AuthApi {
    private data class MockUser(
        val password: String,
        val nickname: String
    )

    private val users = ConcurrentHashMap<String, MockUser>().apply {
        put(TEST_EMAIL, MockUser(TEST_PASSWORD, TEST_NICKNAME))
    }

    override suspend fun login(request: LoginRequest): Response<LoginResponse> {
        val user = users[request.email] ?: return errorResponse(401, "Invalid credentials")
        if (user.password != request.password) return errorResponse(401, "Invalid credentials")
        val accessToken = buildToken("access", request.email)
        val refreshToken = buildToken("refresh", request.email)
        return Response.success(LoginResponse(refreshToken, accessToken, user.nickname))
    }

    override suspend fun signup(request: SignupRequest): Response<Unit> {
        if (request.email.isBlank() || request.password.isBlank() || request.nickname.isBlank()) {
            return errorResponse(400, "Missing fields")
        }
        if (users.containsKey(request.email)) {
            return errorResponse(409, "Already exists")
        }
        users[request.email] = MockUser(request.password, request.nickname)
        return Response.success(201, Unit)
    }

    override suspend fun reissue(request: TokenReissueRequest): Response<TokenReissueResponse> {
        val email = parseToken(request.refreshToken, "refresh") ?: return errorResponse(401, "Invalid token")
        if (!users.containsKey(email)) return errorResponse(401, "Invalid token")
        val newAccessToken = buildToken("access", email)
        val newRefreshToken = buildToken("refresh", email)
        return Response.success(TokenReissueResponse(newAccessToken, newRefreshToken))
    }

    override suspend fun getMe(): Response<UserResponse> {
        val email = parseToken(tokenManager.getAccessToken(), "access")
            ?: return errorResponse(401, "Unauthorized")
        val nickname = users[email]?.nickname
            ?: tokenManager.getNickname().orEmpty().ifBlank { "MockUser" }
        return Response.success(UserResponse(email, nickname, "Mock API user"))
    }

    private fun buildToken(type: String, email: String): String {
        val timestamp = System.currentTimeMillis()
        return "mock:$type:$email:$timestamp"
    }

    private fun parseToken(token: String?, expectedType: String): String? {
        if (token.isNullOrBlank()) return null
        val parts = token.split(':')
        if (parts.size < 4) return null
        if (parts[0] != "mock" || parts[1] != expectedType) return null
        return parts[2]
    }

    private fun <T> errorResponse(code: Int, message: String): Response<T> {
        val body = """{"message":"$message"}"""
            .toResponseBody("application/json".toMediaType())
        return Response.error(code, body)
    }

    private companion object {
        const val TEST_EMAIL = "test@test.com"
        const val TEST_PASSWORD = "test1234"
        const val TEST_NICKNAME = "MockUser"
    }
}
