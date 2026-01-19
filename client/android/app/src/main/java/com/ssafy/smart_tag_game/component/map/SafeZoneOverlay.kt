package com.ssafy.smart_tag_game.component.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

@Composable
fun SafeZoneOverlay(
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    val color = if (isActive) 
        Color(0xFF4CAF50).copy(alpha = 0.3f) 
    else 
        Color.Gray.copy(alpha = 0.2f)
    
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color)
    )
}
