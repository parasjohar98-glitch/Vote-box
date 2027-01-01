package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CandidateBadge
import com.example.ui.components.VoteRecordedOverlay
import com.example.ui.components.VoterIdGateView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.viewmodel.BallotOption
import com.example.viewmodel.VoteBoxUiState

@Composable
fun VotingScreen(
    uiState: VoteBoxUiState,
    onVoteTap: (BallotOption) -> Unit,
    onRequestAdminUnlock: () -> Unit,
    onToggleLiveTally: (Boolean) -> Unit,
    onVerifyVoterId: (String) -> Unit,
    onClearVoterIdError: () -> Unit,
    onChangeVerifiedVoterId: () -> Unit,
) {
    // Intercept hardware/gesture Back so voters cannot escape kiosk without Admin PIN
    BackHandler {
        onRequestAdminUnlock()
    }

    val haptic = LocalHapticFeedback.current
    val extra = VoteBoxTheme.extra

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                // High-Contrast Deep Slate EVM Console Header
                Surface(
                    color = extra.consoleHeaderBg,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HowToVote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.config.electionTitle.ifBlank { "Election Ballot" },
                                style = MaterialTheme.typography.titleLarge,
                                color = extra.consoleHeaderText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(extra.ledActive),
                                )
                                Text(
                                    text = if (uiState.config.showLiveTally) {
                                        "READY  •  ${uiState.summary.totalVotes} VOTE${if (uiState.summary.totalVotes == 1) "" else "S"} CAST"
                                    } else {
                                        "READY  •  TALLY HIDDEN"
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.consoleHeaderSubtext,
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleLiveTally(!uiState.config.showLiveTally) },
                            modifier = Modifier.testTag("kiosk_toggle_tally_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.config.showLiveTally) {
                                    Icons.Filled.Visibility
                                } else {
                                    Icons.Filled.VisibilityOff
                                },
                                contentDescription = stringResource(R.string.cd_toggle_tally),
                                tint = extra.consoleHeaderSubtext,
                            )
                        }

                        IconButton(
                            onClick = onRequestAdminUnlock,
                            modifier = Modifier.testTag("kiosk_admin_lock_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(R.string.cd_admin_lock),
                                tint = extra.consoleHeaderText,
                            )
                        }
                    }
                }

                // Show Voter ID Gate OR Ballot depending on verification setting
                if (uiState.isVoterIdGateVisible) {
                    VoterIdGateView(
                        hasAllowedList = uiState.config.allowedVoterIds.isNotEmpty(),
                        allowedCount = uiState.config.allowedVoterIds.size,
                        usedCount = uiState.config.usedVoterIds.size,
                        errorText = uiState.voterIdError,
                        shakeTrigger = uiState.voterIdShakeTrigger,
                        onVerify = onVerifyVoterId,
                        onClearError = onClearVoterIdError,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    // Instruction / Verified Voter Strip
                    Surface(
                        color = if (uiState.verifiedVoterId != null) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        if (uiState.verifiedVoterId != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Badge,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "ID VERIFIED: ${uiState.verifiedVoterId}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                TextButton(
                                    onClick = onChangeVerifiedVoterId,
                                    modifier = Modifier.testTag("change_voter_id_button"),
                                ) {
                                    Text(
                                        text = "Change",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Press the blue VOTE button beside your chosen candidate to cast your ballot.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                                    .widthIn(max = 860.dp),
                            )
                        }
                    }

                    // Tactile Digital EVM Ballot Rows
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        itemsIndexed(
                            items = uiState.ballotOptions,
                            key = { _, item -> item.id },
                        ) { index, option ->
                            val isLedLit = uiState.activeLedOptionId == option.id
                            EvmBallotRowCard(
                                serialNumber = index + 1,
                                option = option,
                                isLedLit = isLedLit,
                                enabled = uiState.recordedOption == null && uiState.pendingVoteOption == null,
                                onVoteClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onVoteTap(option)
                                },
                                modifier = Modifier.widthIn(max = 860.dp),
                            )
                        }

                        item {
                            Text(
                                text = "Anonymous local ballot • Stored safely on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 14.dp)
                                    .navigationBarsPadding(),
                            )
                        }
                    }
                }
            }
        }

        // Full-screen 3-second Vote Recorded overlay (blocks double-voting)
        VoteRecordedOverlay(
            option = uiState.recordedOption,
            progress = uiState.recordedCountdownProgress,
            secondsLeft = uiState.recordedSecondsLeft,
        )
    }
}

@Composable
private fun EvmBallotRowCard(
    serialNumber: Int,
    option: BallotOption,
    isLedLit: Boolean,
    enabled: Boolean,
    onVoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = VoteBoxTheme.extra
    val borderColor by animateColorAsState(
        targetValue = if (isLedLit) extra.ledActive else MaterialTheme.colorScheme.outlineVariant,
        label = "evm_row_border",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isLedLit) 4.dp else 1.dp,
        shadowElevation = if (isLedLit) 6.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isLedLit) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp),
            ),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useHorizontalLayout = maxWidth >= 460.dp
            if (useHorizontalLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SerialNumberChip(serialNumber = serialNumber)

                    CandidateBadge(
                        symbol = option.symbol,
                        colorHex = option.colorHex,
                        photoUrl = option.photoUrl,
                        contentDescription = option.name,
                        size = 56.dp,
                        isNota = option.isNota,
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (option.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EvmLedIndicator(isLedLit = isLedLit)
                        TactileVoteButton(
                            isLit = isLedLit,
                            enabled = enabled,
                            onClick = onVoteClick,
                            modifier = Modifier.testTag(
                                if (option.isNota) "vote_button_nota" else "vote_button_${option.id}",
                            ),
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SerialNumberChip(serialNumber = serialNumber)

                        CandidateBadge(
                            symbol = option.symbol,
                            colorHex = option.colorHex,
                            photoUrl = option.photoUrl,
                            contentDescription = option.name,
                            size = 54.dp,
                            isNota = option.isNota,
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (option.subtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            EvmLedIndicator(isLedLit = isLedLit)
                            Text(
                                text = if (isLedLit) "BALLOT SELECTED" else "PRESS TO VOTE",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLedLit) extra.ledActive else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        TactileVoteButton(
                            isLit = isLedLit,
                            enabled = enabled,
                            onClick = onVoteClick,
                            modifier = Modifier
                                .widthIn(min = 126.dp)
                                .testTag(
                                    if (option.isNota) "vote_button_nota" else "vote_button_${option.id}",
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SerialNumberChip(serialNumber: Int) {
    Box(
        modifier = Modifier
            .width(38.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = serialNumber.toString().padStart(2, '0'),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun EvmLedIndicator(isLedLit: Boolean) {
    val extra = VoteBoxTheme.extra
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        val ledColor by animateColorAsState(
            targetValue = if (isLedLit) extra.ledActive else extra.ledOff,
            label = "led_dot_color",
        )
        Box(
            modifier = Modifier
                .size(13.dp)
                .then(
                    if (isLedLit) {
                        Modifier.shadow(8.dp, CircleShape, ambientColor = extra.ledGlow, spotColor = extra.ledGlow)
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(ledColor),
        )
    }
}

@Composable
private fun TactileVoteButton(
    isLit: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = VoteBoxTheme.extra
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed || isLit) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "vote_btn_scale",
    )

    val faceTop = if (isLit) extra.ledActive else extra.voteButtonFace
    val rimColor = if (isLit) extra.recordedBgBottom else extra.voteButtonRim

    Box(
        modifier = modifier
            .widthIn(min = 120.dp)
            .height(64.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(rimColor)
            .padding(bottom = if (isPressed) 1.dp else 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        faceTop.copy(alpha = 0.98f),
                        faceTop,
                    ),
                ),
            )
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.30f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "VOTE",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            color = Color.White,
        )
    }
}
