package com.ssafy.smart_tag_game.component.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isOutlined: Boolean = false
) {
    if (isOutlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().height(48.dp),
            enabled = enabled
        ) { Text(text) }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().height(48.dp),
            enabled = enabled
        ) { Text(text) }
    }
}
