package com.ssafy.smart_tag_game.scene.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Friend(val id: String, val name: String, val isOnline: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendListScene() {
    val friends = listOf(
        Friend("1", "김철수", true),
        Friend("2", "이영희", false),
        Friend("3", "박민수", true)
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("친구 목록") },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.PersonAdd, "친구 추가")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(friends) { friend ->
                FriendCard(friend)
            }
        }
    }
}

@Composable
private fun FriendCard(friend: Friend) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Badge(
                    containerColor = if (friend.isOnline) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.outline
                ) { }
                Spacer(Modifier.width(12.dp))
                Text(friend.name, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                if (friend.isOnline) "온라인" else "오프라인",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
