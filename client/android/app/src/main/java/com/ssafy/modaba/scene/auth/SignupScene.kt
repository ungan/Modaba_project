package com.ssafy.modaba.scene.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ssafy.modaba.data.model.request.SignupRequest
import com.ssafy.modaba.data.NetworkModule
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScene(onSignupSuccess: () -> Unit, onBackClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showPw by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("회원가입") },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = email, onValueChange = { email = it; error = null },
                label = { Text("이메일") }, leadingIcon = { Icon(Icons.Default.Email, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !loading
            )
            Spacer(Modifier.height(8.dp))
            
            OutlinedTextField(
                value = nickname, onValueChange = { nickname = it; error = null },
                label = { Text("닉네임") }, leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !loading
            )
            Spacer(Modifier.height(8.dp))
            
            OutlinedTextField(
                value = password, onValueChange = { password = it; error = null },
                label = { Text("비밀번호") }, leadingIcon = { Icon(Icons.Default.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { showPw = !showPw }) {
                        Icon(if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                    }
                },
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !loading
            )
            Spacer(Modifier.height(8.dp))
            
            OutlinedTextField(
                value = confirmPw, onValueChange = { confirmPw = it; error = null },
                label = { Text("비밀번호 확인") }, leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !loading,
                isError = confirmPw.isNotEmpty() && password != confirmPw
            )
            
            error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            
            Spacer(Modifier.height(24.dp))
            
            Button(
                onClick = {
                    when {
                        email.isBlank() || nickname.isBlank() || password.isBlank() -> error = "모든 필드를 입력하세요"
                        password != confirmPw -> error = "비밀번호 불일치"
                        password.length < 4 -> error = "비밀번호 4자 이상"
                        else -> scope.launch {
                            loading = true
                            try {
                                val res = NetworkModule.authApi.signup(SignupRequest(email, password, nickname))
                                if (res.isSuccessful) onSignupSuccess() else error = "가입 실패 (${res.code()})"
                            } catch (e: Exception) { error = "네트워크 오류" }
                            loading = false
                        }
                    }
                },
                Modifier.fillMaxWidth(), enabled = !loading
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("회원가입")
            }
        }
    }
}
