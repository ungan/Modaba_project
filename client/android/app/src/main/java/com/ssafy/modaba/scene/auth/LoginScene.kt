package com.ssafy.modaba.scene.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ssafy.modaba.data.model.request.LoginRequest
import com.ssafy.modaba.data.NetworkModule
import kotlinx.coroutines.launch

@Composable
fun LoginScene(onLoginSuccess: () -> Unit, onSignupClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showPw by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎯", style = MaterialTheme.typography.displayLarge)
        Text("Modaba", style = MaterialTheme.typography.headlineLarge)
        Text("모여서 다함께 바깥활동", style = MaterialTheme.typography.bodyMedium)
        
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = email, onValueChange = { email = it; error = null },
            label = { Text("이메일") },
            leadingIcon = { Icon(Icons.Default.Email, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !loading
        )
        
        Spacer(Modifier.height(8.dp))
        
        OutlinedTextField(
            value = password, onValueChange = { password = it; error = null },
            label = { Text("비밀번호") },
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { showPw = !showPw }) {
                    Icon(if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !loading
        )
        
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        
        Spacer(Modifier.height(16.dp))
        
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) { error = "입력값을 확인하세요"; return@Button }
                scope.launch {
                    loading = true
                    try {
                        val res = NetworkModule.authApi.login(LoginRequest(email, password))
                        if (res.isSuccessful && res.body() != null) {
                            val body = res.body()!!
                            // ✅ 토큰 저장
                            NetworkModule.getTokenManager().saveTokens(
                                body.accessToken,
                                body.refreshToken,
                                body.nickname
                            )
                            onLoginSuccess()
                        } else {
                            error = "로그인 실패"
                        }
                    } catch (e: Exception) { error = "네트워크 오류" }
                    loading = false
                }
            },
            Modifier.fillMaxWidth(), enabled = !loading
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("로그인")
        }
        
        Spacer(Modifier.height(8.dp))
        
        OutlinedButton(onClick = onSignupClick, Modifier.fillMaxWidth(), enabled = !loading) {
            Text("회원가입")
        }
    }
}
