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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
            val ringScale = remember(option.id) { Animatable(0.65f) }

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

            val topColor = VoteBoxTheme.extra.recordedBgTop
            val bottomColor = VoteBoxTheme.extra.recordedBgBottom

            // Intercept all touch events underneath so double-voting is impossible during cooldown
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(colors = listOf(topColor, bottomColor)),
                    )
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
                Column(
                    modifier = Modifier.widthIn(max = 480.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .scale(ringScale.value)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(48.dp)) {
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
                                    color = topColor,
                                    style = Stroke(
                                        width = 8.dp.toPx(),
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
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(100.dp),
                    ) {
                        Text(
                            text = "Ballot cast anonymously for your selection",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.94f),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // 3-second countdown bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color.White),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Resetting for next voter in ${secondsLeft}s…",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
