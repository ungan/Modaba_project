package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun MeetingReportScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 리포트") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("종합 점수", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("A+", style = MaterialTheme.typography.displayMedium)
                        Text("훌륭한 게임이었습니다!")
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(Modifier.weight(1f)) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Timer, null)
                            Text("18:32")
                            Text("생존", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Card(Modifier.weight(1f)) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.DirectionsRun, null)
                            Text("2.5km")
                            Text("이동", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            item { Text("상세 분석", style = MaterialTheme.typography.titleMedium) }

            item {
                OutlinedCard {
                    ListItem(
                        headlineContent = { Text("이동 패턴 분석") },
                        supportingContent = { Text("경찰들의 추격을 잘 피했습니다.") },
                        leadingContent = { Icon(Icons.Default.TrendingUp, null) }
                    )
                }
            }
            
            item {
                OutlinedCard {
                    ListItem(
                        headlineContent = { Text("팀워크 분석") },
                        supportingContent = { Text("팀원과의 위치 공유가 좋았습니다.") },
                        leadingContent = { Icon(Icons.Default.Groups, null) }
                    )
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    ListItem(
                        headlineContent = { Text("🏆 MVP 선정!") },
                        supportingContent = { Text("뛰어난 생존 능력을 보여주셨습니다.") }
                    )
                }
            }
        }
    }
}
