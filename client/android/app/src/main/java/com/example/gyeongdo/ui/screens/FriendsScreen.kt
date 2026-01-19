package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Friend(val name: String, val status: String, val isOnline: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen() {
    var query by remember { mutableStateOf("") }
    val friends = listOf(
        Friend("김민수", "게임 중", true),
        Friend("이영희", "대기 중", true),
        Friend("박철수", "오프라인", false)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("친구") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("친구 검색") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(friends) { friend ->
                OutlinedCard {
                    ListItem(
                        headlineContent = { Text(friend.name) },
                        supportingContent = { Text(friend.status) },
                        leadingContent = { Icon(Icons.Default.Person, null) },
                        trailingContent = {
                            if (friend.isOnline) Badge { Text("온라인") }
                        }
                    )
                }
            }
        }
    }
}
