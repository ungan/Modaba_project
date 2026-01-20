package com.ssafy.modaba.scene.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ssafy.modaba.component.CustomButton
import com.ssafy.modaba.data.NetworkModule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScene(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var nickname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val res = NetworkModule.authApi.getMe()
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                nickname = body.nickname
                email = body.email
                message = body.message
            } else {
                error = "프로필 정보를 불러오지 못했습니다."
            }
        } catch (e: Exception) {
            error = "네트워크 오류가 발생했습니다: ${e.message}"
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("프로필") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (loading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileRow("닉네임", nickname.ifBlank { "-" })
                        ProfileRow("이메일", email.ifBlank { "-" })
                        if (message.isNotBlank()) {
                            ProfileRow("메시지", message)
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                CustomButton(
                    text = "로그아웃",
                    onClick = onLogout,
                    isOutlined = true
                )
            }
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
