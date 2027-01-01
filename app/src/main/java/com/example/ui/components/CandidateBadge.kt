package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun CandidateBadge(
    symbol: String,
    colorHex: Long,
    photoUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    isNota: Boolean = false,
) {
    val badgeColor = Color(colorHex)
    val cornerRadius = size * 0.28f
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                color = if (isNota) badgeColor.copy(alpha = 0.16f) else badgeColor.copy(alpha = 0.14f),
            )
            .border(
                width = 1.5.dp,
                color = badgeColor.copy(alpha = if (isNota) 0.45f else 0.55f),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val emojiFontSize = (size.value * 0.46f).sp
        Text(
            text = symbol.ifBlank { "⭐" },
            fontSize = emojiFontSize,
        )

        if (photoUrl.isNotBlank() && !isNota) {
            AsyncImage(
                model = photoUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
            )
        }
    }
}
