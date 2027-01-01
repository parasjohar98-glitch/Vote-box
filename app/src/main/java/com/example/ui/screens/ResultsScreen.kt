package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CandidateBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.viewmodel.BallotOption
import com.example.viewmodel.ElectionSummary
import com.example.viewmodel.VoteBoxUiState
import java.util.Locale

@Composable
fun ResultsScreen(
    uiState: VoteBoxUiState,
    isDarkActive: Boolean,
    onResumeVoting: () -> Unit,
    onReturnToSetup: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenReset: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    BackHandler {
        onReturnToSetup()
    }

    val summary = uiState.summary
    val extra = VoteBoxTheme.extra

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            // Deep Slate Header
            Surface(
                color = extra.consoleHeaderBg,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onReturnToSetup,
                        modifier = Modifier.testTag("results_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Setup",
                            tint = extra.consoleHeaderText,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Election Results",
                            style = MaterialTheme.typography.titleLarge,
                            color = extra.consoleHeaderText,
                        )
                        Text(
                            text = uiState.config.electionTitle.ifBlank { "Untitled Election" },
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.consoleHeaderSubtext,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("results_theme_toggle_button"),
                    ) {
                        Icon(
                            imageVector = if (isDarkActive) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = extra.consoleHeaderText,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 780.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    OutcomeHeroCard(summary = summary)

                    // Quick KPI Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        KpiMetricCard(
                            label = "TOTAL VOTES",
                            value = summary.totalVotes.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        KpiMetricCard(
                            label = "OPTIONS",
                            value = summary.sortedOptions.size.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        val leadPct = if (summary.totalVotes > 0) {
                            String.format(
                                Locale.US,
                                "%.0f%%",
                                (summary.leadingVoteCount.toFloat() / summary.totalVotes.toFloat()) * 100f,
                            )
                        } else {
                            "—"
                        }
                        KpiMetricCard(
                            label = if (summary.isTie) "TIED SHARE" else "TOP SHARE",
                            value = leadPct,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Breakdown List with Animated Horizontal Progress Bars
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(22.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Vote Breakdown",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Sorted highest → lowest",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (summary.sortedOptions.isEmpty()) {
                                Text(
                                    text = "No candidates configured yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                summary.sortedOptions.forEachIndexed { idx, opt ->
                                    val isLeader = summary.totalVotes > 0 &&
                                        opt.voteCount == summary.leadingVoteCount
                                    ResultBarRow(
                                        rank = idx + 1,
                                        option = opt,
                                        totalVotes = summary.totalVotes,
                                        isLeader = isLeader,
                                        isTie = summary.isTie,
                                    )
                                }
                            }
                        }
                    }

                    // Three Primary Result Actions
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onResumeVoting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("results_resume_voting_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.resume_voting_cta),
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            FilledTonalButton(
                                onClick = onOpenExport,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .testTag("results_export_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.IosShare,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Copy / Export",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenReset,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .testTag("results_reset_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Reset / New",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutcomeHeroCard(summary: ElectionSummary) {
    val extra = VoteBoxTheme.extra

    when {
        summary.totalVotes == 0 -> {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(22.dp),
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HowToVote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "No Votes Cast Yet",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Resume voting to start collecting ballots on this kiosk.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        summary.isTie -> {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = extra.amberContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, extra.amberAccent.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(extra.amberAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Handshake,
                            contentDescription = null,
                            tint = extra.amberAccent,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ELECTION TIE",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.amberAccent,
                        )
                        Text(
                            text = summary.winners.joinToString(" & ") { it.name },
                            style = MaterialTheme.typography.headlineSmall,
                            color = extra.onAmberContainer,
                        )
                        Text(
                            text = "Tied at ${summary.leadingVoteCount} vote${if (summary.leadingVoteCount == 1) "" else "s"} each",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.onAmberContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        else -> {
            val winner = summary.winners.first()
            val runnerUp = summary.sortedOptions.getOrNull(1)?.voteCount ?: 0
            val margin = winner.voteCount - runnerUp
            val pct = (winner.voteCount.toFloat() / summary.totalVotes.toFloat()) * 100f

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(extra.recordedBgTop, extra.recordedBgBottom),
                        ),
                    )
                    .padding(22.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (winner.isNota) "LEADING OPTION (NOTA)" else "WINNER",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Text(
                            text = winner.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        val detailText = String.format(
                            Locale.US,
                            "%d votes (%.1f%%)  •  +%d lead",
                            winner.voteCount,
                            pct,
                            margin,
                        )
                        Text(
                            text = detailText,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(16.dp),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ResultBarRow(
    rank: Int,
    option: BallotOption,
    totalVotes: Int,
    isLeader: Boolean,
    isTie: Boolean,
) {
    val targetFraction = if (totalVotes > 0) {
        (option.voteCount.toFloat() / totalVotes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    var startAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(option.id, targetFraction) {
        startAnimation = true
    }

    val animatedFraction by animateFloatAsState(
        targetValue = if (startAnimation) targetFraction else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "result_bar_${option.id}",
    )

    val barColor = when {
        isLeader && isTie -> VoteBoxTheme.extra.amberAccent
        isLeader -> MaterialTheme.colorScheme.secondary
        option.isNota -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        else -> Color(option.colorHex)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "#$rank",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 26.dp),
            )

            CandidateBadge(
                symbol = option.symbol,
                colorHex = option.colorHex,
                photoUrl = option.photoUrl,
                contentDescription = option.name,
                size = 40.dp,
                isNota = option.isNota,
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = option.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isLeader) {
                        Surface(
                            color = if (isTie) {
                                VoteBoxTheme.extra.amberContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = if (isTie) "TIE" else "LEADING",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isTie) {
                                    VoteBoxTheme.extra.onAmberContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                if (option.subtitle.isNotBlank()) {
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = option.voteCount.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = String.format(Locale.US, "%.1f%%", targetFraction * 100f),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isLeader) {
                        if (isTie) VoteBoxTheme.extra.amberAccent else MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }

        // Animated Horizontal Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedFraction)
                    .height(14.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(barColor),
            )
        }
    }
}
