package com.example.gyeongdo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoomScreen(onBack: () -> Unit, onCreateComplete: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var playerCount by remember { mutableFloatStateOf(8f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("방 만들기") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("방 제목") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("게임 모드")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("경도 모드") })
                FilterChip(selected = false, onClick = {}, label = { Text("집중 모드") })
            }

            Text("최대 인원: ${playerCount.toInt()}명")
            Slider(value = playerCount, onValueChange = { playerCount = it }, valueRange = 4f..16f, steps = 11)

            Spacer(Modifier.weight(1f))
            Button(onClick = onCreateComplete, modifier = Modifier.fillMaxWidth()) {
                Text("방 만들기")
            }
        }
    }
}
