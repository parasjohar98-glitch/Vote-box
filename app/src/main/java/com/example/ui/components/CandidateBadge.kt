package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.VoteBoxTheme
import com.example.ui.theme.auroraAccentForColor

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
    val accent = auroraAccentForColor(colorHex)
    val isDark = VoteBoxTheme.extra.isDark
    val bgColor = if (isDark) accent.start.copy(alpha = 0.22f) else accent.pastelBg
    val borderColor = if (isNota) {
        accent.start.copy(alpha = 0.35f)
    } else {
        accent.start.copy(alpha = 0.42f)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 1.5.dp, color = borderColor, shape = CircleShape),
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
                    .clip(CircleShape),
            )
        }
    }
}
