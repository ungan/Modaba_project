package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GameMapScreen(onGameEnd: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        // Map placeholder
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Map, null, Modifier.size(64.dp))
                Text("GPS 맵 영역")
            }
        }

        // Top HUD
        Column(Modifier.padding(16.dp)) {
            Card {
                ListItem(
                    headlineContent = { Text("20:45") },
                    supportingContent = { Text("남은 시간") },
                    leadingContent = { Icon(Icons.Default.Schedule, null) }
                )
            }
            Spacer(Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                ListItem(
                    headlineContent = { Text("경찰 접근 중!") },
                    supportingContent = { Text("약 50m 이내") },
                    leadingContent = { Icon(Icons.Default.Warning, null) }
                )
            }
        }

        // Role badge
        Card(Modifier.align(Alignment.CenterStart).padding(16.dp)) {
            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🦹", style = MaterialTheme.typography.headlineMedium)
                Text("도둑", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Bottom controls
        Column(Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
            Card {
                ListItem(
                    headlineContent = { Text("팀 무전") },
                    trailingContent = { Badge { } }
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {}, Modifier.weight(1f)) { Text("팀원 위치") }
                Button(onClick = onGameEnd, Modifier.weight(1f)) { Text("NFC 태그") }
            }
        }
    }
}
