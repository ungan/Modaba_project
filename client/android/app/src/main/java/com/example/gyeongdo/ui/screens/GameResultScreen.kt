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

@Composable
fun GameResultScreen(onViewReport: () -> Unit, onBackToHome: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(Modifier.height(32.dp))
            Text("🎉", style = MaterialTheme.typography.displayLarge)
            Text("승리!", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Text("도둑으로 플레이", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
        }

        item {
            Card {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+52", style = MaterialTheme.typography.titleLarge)
                        Text("MMR", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("18:32", style = MaterialTheme.typography.titleLarge)
                        Text("생존시간", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("2.5km", style = MaterialTheme.typography.titleLarge)
                        Text("이동거리", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        item {
            Text("👮 경찰", style = MaterialTheme.typography.titleMedium)
            OutlinedCard(Modifier.padding(vertical = 4.dp)) {
                ListItem(headlineContent = { Text("김철수") }, trailingContent = { Text("+450") })
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text("🦹 도둑 (승리)", style = MaterialTheme.typography.titleMedium)
            OutlinedCard(Modifier.padding(vertical = 4.dp)) {
                ListItem(headlineContent = { Text("정수진") }, trailingContent = { Text("+380") })
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onViewReport, Modifier.fillMaxWidth()) { Text("AI 리포트 보기") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBackToHome, Modifier.fillMaxWidth()) { Text("홈으로") }
        }
    }
}
