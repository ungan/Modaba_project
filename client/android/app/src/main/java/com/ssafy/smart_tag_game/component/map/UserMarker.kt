package com.ssafy.smart_tag_game.component.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun UserMarker(
    nickname: String,
    isPolice: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (isPolice) Color(0xFF1976D2) else Color(0xFFE53935)
    
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nickname.take(1),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
