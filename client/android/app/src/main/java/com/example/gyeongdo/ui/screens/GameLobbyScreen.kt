package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class LobbyPlayer(val name: String, val isReady: Boolean, val isHost: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameLobbyScreen(onBack: () -> Unit, onGameStart: () -> Unit) {
    val police = listOf(LobbyPlayer("김철수", true, true), LobbyPlayer("이영희", true, false))
    val thieves = listOf(LobbyPlayer("정수진", true, false), LobbyPlayer("최준혁", false, false))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("게임 대기실") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                ListItem(
                    headlineContent = { Text("강남역 경도 게임") },
                    supportingContent = { Text("강남역 1km • 20분") }
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("👮 경찰 (${police.size})", style = MaterialTheme.typography.titleMedium)
            police.forEach { player ->
                OutlinedCard(Modifier.padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(player.name) },
                        trailingContent = { if (player.isReady) Badge { Text("준비") } }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("🦹 도둑 (${thieves.size})", style = MaterialTheme.typography.titleMedium)
            thieves.forEach { player ->
                OutlinedCard(Modifier.padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(player.name) },
                        trailingContent = { if (player.isReady) Badge { Text("준비") } }
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = {}, Modifier.weight(1f)) { Text("준비") }
                Button(onClick = onGameStart, Modifier.weight(1f)) { Text("시작") }
            }
        }
    }
}
