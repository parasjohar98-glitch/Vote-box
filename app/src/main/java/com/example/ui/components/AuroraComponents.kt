package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraEmeraldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme

@Composable
fun AuroraBrandPillBadge(
    modifier: Modifier = Modifier,
    text: String = "VoteBox",
) {
    val extra = VoteBoxTheme.extra
    Row(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(100.dp),
                ambientColor = extra.brandGradientStart.copy(alpha = 0.35f),
                spotColor = extra.brandGradientStart.copy(alpha = 0.35f),
            )
            .clip(RoundedCornerShape(100.dp))
            .background(extra.brandBrush)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.HowToVote,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 0.2.sp,
        )
    }
}

@Composable
fun AuroraVotesProgressPill(
    totalVotes: Int,
    maxVoters: Int,
    modifier: Modifier = Modifier,
    showDot: Boolean = true,
    prefix: String = "Votes",
) {
    val extra = VoteBoxTheme.extra
    val label = if (maxVoters > 0) {
        "$prefix: $totalVotes / $maxVoters"
    } else {
        "$prefix: $totalVotes"
    }
    val reached = maxVoters > 0 && totalVotes >= maxVoters

    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (reached) extra.amberContainer else MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier.border(
            width = 1.dp,
            color = if (reached) {
                extra.amberAccent.copy(alpha = 0.4f)
            } else {
                AuroraEmerald.copy(alpha = 0.35f)
            },
            shape = RoundedCornerShape(100.dp),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showDot) {
                AuroraPulsingDot(
                    color = if (reached) extra.amberAccent else AuroraEmerald,
                    size = 8.dp,
                )
            }
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (reached) {
                    extra.onAmberContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
            )
        }
    }
}

@Composable
fun AuroraPulsingDot(
    color: Color = AuroraEmerald,
    size: Dp = 10.dp,
    active: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "aurora_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (active) 1.85f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_scale",
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = if (active) 0.55f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_alpha",
    )

    Box(
        modifier = Modifier.size(size * 1.9f),
        contentAlignment = Alignment.Center,
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .size(size)
                    .scale(pulseScale)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(color),
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
fun AuroraGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = VoteBoxTheme.extra.brandBrush,
    shadowColor: Color = VoteBoxTheme.extra.brandGradientStart.copy(alpha = 0.34f),
    enabled: Boolean = true,
    height: Dp = 56.dp,
    cornerRadius: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "aurora_btn_scale",
    )
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBrush = if (enabled) {
        brush
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.colorScheme.outlineVariant,
            ),
        )
    }

    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = if (isPressed) 3.dp else 10.dp,
                        shape = shape,
                        ambientColor = shadowColor,
                        spotColor = shadowColor,
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(effectiveBrush)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

@Composable
fun AuroraTactileVotePill(
    isLit: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed || isLit) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "vote_pill_scale",
    )
    val extra = VoteBoxTheme.extra

    Box(
        modifier = modifier
            .height(58.dp)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 3.dp else 10.dp,
                shape = RoundedCornerShape(100.dp),
                ambientColor = extra.voteButtonShadow,
                spotColor = extra.voteButtonShadow,
            )
            .clip(RoundedCornerShape(100.dp))
            .background(
                if (isLit) {
                    Brush.horizontalGradient(listOf(AuroraEmeraldDeep, extra.recordedGradientEnd))
                } else {
                    extra.voteBrush
                },
            )
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(100.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AuroraPulsingDot(
                color = if (isLit) Color.White else extra.ledGlow,
                size = 9.dp,
                active = enabled,
            )
            Text(
                text = if (isLit) "CAST!" else "VOTE",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
                color = Color.White,
            )
        }
    }
}
