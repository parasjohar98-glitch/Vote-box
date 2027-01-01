package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AuroraEmeraldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.viewmodel.BallotOption

@Composable
fun VoteRecordedOverlay(
    option: BallotOption?,
    progress: Float,
    secondsLeft: Int,
) {
    AnimatedVisibility(
        visible = option != null,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        if (option != null) {
            val checkProgress = remember(option.id) { Animatable(0f) }
            val ringScale = remember(option.id) { Animatable(0.58f) }

            LaunchedEffect(option.id) {
                ringScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            LaunchedEffect(option.id) {
                checkProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }

            // Intercept all touch events underneath to prevent double-voting during cooldown
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoteBoxTheme.extra.recordedBrush)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 32.dp)
                    .testTag("vote_recorded_overlay"),
                contentAlignment = Alignment.Center,
            ) {
                // Soft joyful decorative radial glow rings
                Box(
                    modifier = Modifier
                        .size(340.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f)),
                )
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f)),
                )

                Column(
                    modifier = Modifier.widthIn(max = 460.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(134.dp)
                            .scale(ringScale.value)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .shadow(18.dp, CircleShape, ambientColor = Color.White, spotColor = Color.White)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(50.dp)) {
                                val p = Path().apply {
                                    moveTo(size.width * 0.16f, size.height * 0.52f)
                                    val midX = size.width * 0.40f
                                    val midY = size.height * 0.75f
                                    val endX = size.width * 0.85f
                                    val endY = size.height * 0.25f

                                    val t = checkProgress.value
                                    if (t <= 0.4f) {
                                        val lt = t / 0.4f
                                        lineTo(
                                            size.width * 0.16f + (midX - size.width * 0.16f) * lt,
                                            size.height * 0.52f + (midY - size.height * 0.52f) * lt,
                                        )
                                    } else {
                                        lineTo(midX, midY)
                                        val lt = ((t - 0.4f) / 0.6f).coerceIn(0f, 1f)
                                        lineTo(
                                            midX + (endX - midX) * lt,
                                            midY + (endY - midY) * lt,
                                        )
                                    }
                                }
                                drawPath(
                                    path = p,
                                    color = AuroraEmeraldDeep,
                                    style = Stroke(
                                        width = 8.5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                    ),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "Vote Recorded ✓",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(100.dp),
                    ) {
                        Text(
                            text = "Thank you! Your ballot is safely counted.",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(42.dp))

                    // Sleek glowing 3-second countdown bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.24f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                                .height(12.dp)
                                .shadow(10.dp, RoundedCornerShape(100.dp), ambientColor = Color.White, spotColor = Color.White)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color.White),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Ready for next voter in ${secondsLeft}s…",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
