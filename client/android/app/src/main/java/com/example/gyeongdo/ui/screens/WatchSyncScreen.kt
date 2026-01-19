package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchSyncScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("워치 연결") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("⌚", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(24.dp))
            Text("스마트워치를 찾고 있습니다...", style = MaterialTheme.typography.titleMedium)
            Text("워치에서 경도 앱을 실행해주세요", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
            Spacer(Modifier.height(32.dp))
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("연결 방법", style = MaterialTheme.typography.titleSmall)
                    Text("1. 스마트워치에서 경도 앱 실행")
                    Text("2. 워치에서 '연결 대기' 버튼 탭")
                    Text("3. 블루투스 활성화 확인")
                }
            }
        }
    }
}
