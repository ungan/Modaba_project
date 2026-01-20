package com.ssafy.modaba.scene.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ssafy.modaba.data.NetworkModule
import kotlinx.coroutines.launch

data class GameRoom(val id: String, val name: String, val playerCount: Int, val maxPlayers: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScene(onCreateRoom: () -> Unit, onRoomClick: (String) -> Unit) {
    val rooms = listOf(
        GameRoom("1", "즐거운 모임", 3, 8),
        GameRoom("2", "초보만 오세요", 2, 4)
    )
    
    var testResult by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("게임 로비") },
                actions = {
                    // JWT 테스트 버튼
                    IconButton(
                        onClick = {
                            scope.launch {
                                loading = true
                                try {
                                    val res = NetworkModule.authApi.getMe()
                                    testResult = if (res.isSuccessful) {
                                        "✅ ${res.body()?.message}"
                                    } else {
                                        "❌ 실패: ${res.code()}"
                                    }
                                } catch (e: Exception) {
                                    testResult = "❌ 오류: ${e.message}"
                                }
                                loading = false
                            }
                        },
                        enabled = !loading
                    ) {
                        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Default.Refresh, "JWT 테스트")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateRoom) {
                Icon(Icons.Default.Add, "방 만들기")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // 테스트 결과 표시
            testResult?.let {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (it.startsWith("✅")) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rooms) { room ->
                    RoomCard(room) { onRoomClick(room.id) }
                }
            }
        }
    }
}

@Composable
private fun RoomCard(room: GameRoom, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(room.name, style = MaterialTheme.typography.titleMedium)
                Text("${room.playerCount}/${room.maxPlayers}명", style = MaterialTheme.typography.bodySmall)
            }
            FilledTonalButton(onClick = onClick) { Text("참가") }
        }
    }
}
