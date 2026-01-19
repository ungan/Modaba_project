package com.ssafy.smart_tag_game.scene.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class GameRoom(val id: String, val name: String, val playerCount: Int, val maxPlayers: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScene(
    onCreateRoom: () -> Unit,
    onRoomClick: (String) -> Unit
) {
    // Sample rooms
    val rooms = listOf(
        GameRoom("1", "즐거운 술래잡기", 3, 8),
        GameRoom("2", "초보만 오세요", 2, 4),
        GameRoom("3", "프로게이머 모임", 6, 8)
    )
    
    Scaffold(
        topBar = { TopAppBar(title = { Text("게임 로비") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateRoom) {
                Icon(Icons.Default.Add, "방 만들기")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rooms) { room ->
                RoomCard(room) { onRoomClick(room.id) }
            }
        }
    }
}

@Composable
private fun RoomCard(room: GameRoom, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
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
