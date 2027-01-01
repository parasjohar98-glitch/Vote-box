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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AuroraBrandPillBadge
import com.example.ui.components.AuroraGradientButton
import com.example.ui.components.AuroraVotesProgressPill
import com.example.ui.components.CandidateBadge
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.ui.theme.auroraAccentForColor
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.backgroundBrush),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Light Cheerful Top Header Bar
            Surface(
                color = extra.headerSurface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onReturnToSetup,
                            modifier = Modifier.testTag("results_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Setup",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            AuroraBrandPillBadge(text = "Results")
                            AuroraVotesProgressPill(
                                totalVotes = summary.totalVotes,
                                maxVoters = uiState.config.effectiveMaxVoters,
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("results_theme_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (isDarkActive) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = stringResource(R.string.cd_toggle_theme),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Text(
                        text = uiState.config.electionTitle.ifBlank { "Untitled Election" },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    )
                }
            }
            HorizontalDivider(color = extra.cardBorder)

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
                            value = if (uiState.config.effectiveMaxVoters > 0) {
                                "${summary.totalVotes}/${uiState.config.effectiveMaxVoters}"
                            } else {
                                summary.totalVotes.toString()
                            },
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        KpiMetricCard(
                            label = "OPTIONS",
                            value = summary.sortedOptions.size.toString(),
                            accentColor = extra.recordedGradientStart,
                            modifier = Modifier.weight(1f),
                        )
                        val leadPct = if (summary.totalVotes > 0) {
                            val pct = ((summary.leadingVoteCount.toFloat() / summary.totalVotes.toFloat()) * 100f)
                                .takeIf { it.isFinite() } ?: 0f
                            String.format(Locale.US, "%.0f%%", pct)
                        } else {
                            "—"
                        }
                        KpiMetricCard(
                            label = if (summary.isTie) "TIED SHARE" else "TOP SHARE",
                            value = leadPct,
                            accentColor = AuroraAmber,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Breakdown Card with Colorful Gradient Progress Bars
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(22.dp),
                                ambientColor = extra.softShadowTint,
                                spotColor = extra.softShadowTint,
                            )
                            .border(
                                width = 1.dp,
                                color = extra.cardBorder,
                                shape = RoundedCornerShape(22.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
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
                                    text = if (uiState.config.effectiveMaxVoters > 0) {
                                        "${summary.totalVotes} / ${uiState.config.effectiveMaxVoters} votes recorded"
                                    } else {
                                        "${summary.totalVotes} vote${if (summary.totalVotes == 1) "" else "s"} recorded"
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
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

                    // Primary Result Actions
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AuroraGradientButton(
                            onClick = onResumeVoting,
                            brush = extra.brandBrush,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("results_resume_voting_button"),
                            height = 58.dp,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (uiState.isMaxVotersReached) {
                                    "Back to Locked Kiosk"
                                } else {
                                    stringResource(R.string.resume_voting_cta)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            FilledTonalButton(
                                onClick = onOpenExport,
                                shape = RoundedCornerShape(16.dp),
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
                                shape = RoundedCornerShape(16.dp),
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
                    .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = extra.softShadowTint)
                    .border(1.dp, extra.cardBorder, RoundedCornerShape(22.dp)),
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
                            text = "Resume voting to start collecting ballots on this device.",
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
                    .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = AuroraAmber.copy(alpha = 0.25f))
                    .border(1.5.dp, AuroraAmber.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(AuroraAmber.copy(alpha = 0.22f)),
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
                            fontFamily = JetBrainsMonoFontFamily,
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

            // Celebratory Golden Trophy / Crown Winner Banner (#F59E0B)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = AuroraAmber.copy(alpha = 0.42f),
                        spotColor = AuroraAmber.copy(alpha = 0.42f),
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(extra.winnerGoldBrush)
                    .padding(22.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Winner trophy",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(100.dp),
                        ) {
                            Text(
                                text = "WINNER",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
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
                            color = Color.White.copy(alpha = 0.95f),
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
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val extra = VoteBoxTheme.extra
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = extra.softShadowTint)
            .border(1.dp, extra.cardBorder, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 22.dp, height = 4.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(accentColor),
            )
            Spacer(modifier = Modifier.height(2.dp))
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
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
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
        (option.voteCount.coerceAtLeast(0).toFloat() / totalVotes.toFloat())
            .takeIf { it.isFinite() }
            ?.coerceIn(0f, 1f) ?: 0f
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

    val accent = auroraAccentForColor(option.colorHex, rank - 1)
    val barBrush = when {
        isLeader && !isTie -> VoteBoxTheme.extra.winnerGoldBrush
        else -> Brush.horizontalGradient(colors = listOf(accent.start, accent.end))
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "#$rank",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = if (isLeader) VoteBoxTheme.extra.amberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 26.dp),
            )

            CandidateBadge(
                symbol = option.symbol,
                colorHex = option.colorHex,
                photoUrl = option.photoUrl,
                contentDescription = option.name,
                size = 44.dp,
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
                            color = VoteBoxTheme.extra.amberContainer,
                            shape = RoundedCornerShape(100.dp),
                        ) {
                            Text(
                                text = if (isTie) "TIE" else "LEADING",
                                style = MaterialTheme.typography.labelSmall,
                                color = VoteBoxTheme.extra.onAmberContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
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
                    color = if (isLeader) VoteBoxTheme.extra.amberAccent else accent.start,
                )
            }
        }

        // Colorful Animated Gradient Horizontal Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedFraction)
                    .height(14.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(barBrush),
            )
        }
    }
}
