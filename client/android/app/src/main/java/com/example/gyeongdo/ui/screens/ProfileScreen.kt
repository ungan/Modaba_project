package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    Scaffold(
        topBar = { TopAppBar(title = { Text("프로필") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card {
                    Column(Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👤", style = MaterialTheme.typography.displayMedium)
                        Text("플레이어123", style = MaterialTheme.typography.titleLarge)
                        Text("Lv. 15 • MMR 1,850", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("68%", style = MaterialTheme.typography.titleMedium)
                                Text("승률", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("142", style = MaterialTheme.typography.titleMedium)
                                Text("총 게임", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedCard(Modifier.weight(1f)) {
                        ListItem(
                            headlineContent = { Text("경찰") },
                            supportingContent = { Text("승률 72%") },
                            leadingContent = { Text("👮") }
                        )
                    }
                    OutlinedCard(Modifier.weight(1f)) {
                        ListItem(
                            headlineContent = { Text("도둑") },
                            supportingContent = { Text("승률 64%") },
                            leadingContent = { Text("🦹") }
                        )
                    }
                }
            }

            item {
                Text("최근 활동", style = MaterialTheme.typography.titleMedium)
            }
            
            item {
                OutlinedCard {
                    ListItem(
                        headlineContent = { Text("경찰 • 승리") },
                        supportingContent = { Text("2시간 전") },
                        trailingContent = { Text("+45", color = MaterialTheme.colorScheme.primary) }
                    )
                }
            }
        }
    }
}
