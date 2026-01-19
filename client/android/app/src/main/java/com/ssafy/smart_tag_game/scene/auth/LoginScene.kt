package com.ssafy.smart_tag_game.scene.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ssafy.smart_tag_game.data.model.request.LoginRequest
import com.ssafy.smart_tag_game.data.api.AuthApi
import com.ssafy.smart_tag_game.data.NetworkModule
import kotlinx.coroutines.launch

@Composable
fun LoginScene(
    onLoginSuccess: () -> Unit,
    onSignupClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header
        Text("🎯", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(8.dp))
        Text("스마트 태그", style = MaterialTheme.typography.headlineLarge)
        Text("GPS 기반 술래잡기 게임", style = MaterialTheme.typography.bodyMedium)
        
        Spacer(Modifier.height(32.dp))

        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            label = { Text("이메일") },
            leadingIcon = { Icon(Icons.Default.Email, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isLoading,
            isError = errorMessage != null
        )
        
        Spacer(Modifier.height(8.dp))
        
        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            label = { Text("비밀번호") },
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        null
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isLoading,
            isError = errorMessage != null
        )
        
        // Error Message
        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Login Button
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "이메일과 비밀번호를 입력해주세요"
                    return@Button
                }
                scope.launch {
                    isLoading = true
                    try {
                        val response = NetworkModule.authApi.login(LoginRequest(email, password))
                        if (response.isSuccessful) onLoginSuccess()
                        else errorMessage = "로그인 실패 (${response.code()})"
                    } catch (e: Exception) {
                        errorMessage = "네트워크 오류"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(if (isLoading) "로그인 중..." else "로그인")
        }
        
        Spacer(Modifier.height(12.dp))
        
        // Signup Button
        OutlinedButton(
            onClick = onSignupClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("회원가입")
        }
        
        Spacer(Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(Modifier.height(24.dp))

        // Social Login Buttons
        OutlinedButton(onClick = {}, Modifier.fillMaxWidth(), enabled = !isLoading) {
            Text("Google로 계속하기")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = {}, Modifier.fillMaxWidth(), enabled = !isLoading) {
            Text("Kakao로 계속하기")
        }
    }
}
