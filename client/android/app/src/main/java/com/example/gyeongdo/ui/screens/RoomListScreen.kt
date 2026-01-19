package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Room(val id: Int, val title: String, val mode: String, val players: String, val distance: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomListScreen(onCreateRoom: () -> Unit, onRoomClick: () -> Unit) {
    val rooms = listOf(
        Room(1, "강남역 경도 게임", "경도", "6/10", "0.8km"),
        Room(2, "홍대 집중 모임", "집중", "4/8", "2.5km"),
        Room(3, "신촌 초보 환영", "경도", "8/12", "1.2km")
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("게임 방 찾기") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateRoom,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("방 만들기") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    ListItem(
                        headlineContent = { Text("빠른 매칭") },
                        supportingContent = { Text("MMR 기반 자동 매칭") },
                        leadingContent = { Icon(Icons.Default.FlashOn, null) },
                        trailingContent = { FilledTonalButton(onClick = {}) { Text("시작") } }
                    )
                }
            }
            
            items(rooms) { room ->
                OutlinedCard(onClick = onRoomClick) {
                    ListItem(
                        headlineContent = { Text(room.title) },
                        supportingContent = { Text("${room.mode} • ${room.distance}") },
                        trailingContent = { Text(room.players) }
                    )
                }
            }
        }
    }
}
