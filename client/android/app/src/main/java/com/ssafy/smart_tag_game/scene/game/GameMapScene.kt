package com.ssafy.smart_tag_game.scene.game

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GameMapScene(onGameEnd: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🗺️", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(16.dp))
            Text("게임 맵", style = MaterialTheme.typography.headlineMedium)
            Text("GPS 기반 위치 추적 중...", style = MaterialTheme.typography.bodyMedium)
            
            Spacer(Modifier.height(32.dp))
            
            Button(onClick = onGameEnd) {
                Text("게임 종료")
            }
        }
    }
}
