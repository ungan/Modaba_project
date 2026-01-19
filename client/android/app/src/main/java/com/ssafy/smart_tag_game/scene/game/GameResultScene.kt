package com.ssafy.smart_tag_game.scene.game

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GameResultScene(
    onViewReport: () -> Unit,
    onBackToHome: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🏆", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(16.dp))
            Text("게임 결과", style = MaterialTheme.typography.headlineLarge)
            
            Spacer(Modifier.height(32.dp))
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ResultRow("게임 시간", "15분 32초")
                    ResultRow("잡은 횟수", "3회")
                    ResultRow("이동 거리", "2.5km")
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            Button(onClick = onViewReport, modifier = Modifier.fillMaxWidth()) {
                Text("상세 리포트 보기")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) {
                Text("홈으로 돌아가기")
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
