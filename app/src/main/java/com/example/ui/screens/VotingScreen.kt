package com.example.ui.screens

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.ui.components.AuroraBrandPillBadge
import com.example.ui.components.AuroraGradientButton
import com.example.ui.components.AuroraTactileVotePill
import com.example.ui.components.AuroraVotesProgressPill
import com.example.ui.components.CandidateBadge
import com.example.ui.components.VoteRecordedOverlay
import com.example.ui.components.VoterIdGateView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.ui.theme.auroraAccentForColor
import com.example.viewmodel.BallotOption
import com.example.viewmodel.VoteBoxUiState

@Composable
fun VotingScreen(
    uiState: VoteBoxUiState,
    onVoteTap: (BallotOption) -> Unit,
    onRequestAdminUnlock: (fromBackButton: Boolean) -> Unit,
    onToggleLiveTally: (Boolean) -> Unit,
    onVerifyVoterId: (String) -> Unit,
    onClearVoterIdError: () -> Unit,
    onChangeVerifiedVoterId: () -> Unit,
) {
    // Kiosk lock is ONLY active when voting is underway and limit has not been reached
    val isKioskLockActive = uiState.activeMode == com.example.data.AppMode.VOTING &&
        !uiState.isMaxVotersReached &&
        !uiState.showAdminUnlockedMenu &&
        uiState.pinGatePurpose == null

    // Prevent back-navigation loops: intercept Back only while kiosk voting is actively locked
    BackHandler(enabled = isKioskLockActive) {
        onRequestAdminUnlock(true)
    }

    // Keep screen awake & enter immersive sticky fullscreen safely with no-op fallbacks
    val view = LocalView.current
    DisposableEffect(view, isKioskLockActive) {
        val window = runCatching { (view.context as? ComponentActivity)?.window }.getOrNull()
        val controller = runCatching {
            window?.let { WindowCompat.getInsetsController(it, view) }
        }.getOrNull()

        if (isKioskLockActive) {
            runCatching { window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            runCatching {
                controller?.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller?.hide(WindowInsetsCompat.Type.systemBars())
            }
        } else {
            runCatching { controller?.show(WindowInsetsCompat.Type.systemBars()) }
            runCatching { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        }

        onDispose {
            runCatching { controller?.show(WindowInsetsCompat.Type.systemBars()) }
            runCatching { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        }
    }

    val haptic = LocalHapticFeedback.current
    val extra = VoteBoxTheme.extra

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.backgroundBrush),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Light, Cheerful Fresh Aurora Top Header Bar
            Surface(
                color = extra.headerSurface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            AuroraBrandPillBadge()
                            if (uiState.config.showLiveTally) {
                                AuroraVotesProgressPill(
                                    totalVotes = uiState.summary.totalVotes,
                                    maxVoters = uiState.config.effectiveMaxVoters,
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            IconButton(
                                onClick = { onRequestAdminUnlock(false) },
                                modifier = Modifier.testTag("kiosk_admin_lock_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = stringResource(R.string.cd_admin_lock),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = uiState.config.electionTitle.ifBlank { "Election Ballot" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 10.dp),
                    )
                }
            }
            HorizontalDivider(color = extra.cardBorder)

            when {
                uiState.showCompletionFreeze -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .fillMaxWidth()
                                .border(1.dp, extra.cardBorder, RoundedCornerShape(24.dp)),
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(extra.amberContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = extra.amberAccent,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Voting Complete — Limit Reached",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = extra.amberContainer,
                                    shape = RoundedCornerShape(100.dp),
                                ) {
                                    Text(
                                        text = "${uiState.summary.totalVotes} / ${uiState.config.effectiveMaxVoters} Votes Cast",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = extra.onAmberContainer,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "The ballot box is securely frozen and no further votes can be recorded. Enter your Admin PIN to review results or reset the kiosk.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(22.dp))
                                AuroraGradientButton(
                                    onClick = { onRequestAdminUnlock(false) },
                                    brush = extra.brandBrush,
                                    height = 56.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("completion_unlock_admin_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = "Unlock Admin Controls (PIN)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                uiState.isVoterIdGateVisible -> {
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
                }

                else -> {
                    // Verified Voter Chip Strip or Gentle Instruction
                    if (uiState.verifiedVoterId != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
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
                        }
                    } else {
                        Text(
                            text = "Tap the green VOTE button beside your choice to cast your ballot.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                                .widthIn(max = 860.dp),
                        )
                    }

                    // Fresh Aurora Candidate Ballot Cards
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        itemsIndexed(
                            items = uiState.ballotOptions,
                            key = { _, item -> item.id },
                        ) { index, option ->
                            val isLedLit = uiState.activeLedOptionId == option.id
                            AuroraBallotCard(
                                serialNumber = index + 1,
                                option = option,
                                fallbackColorIndex = index,
                                isLedLit = isLedLit,
                                enabled = !uiState.isLockedScreen &&
                                    uiState.recordedOption == null &&
                                    uiState.pendingVoteOption == null,
                                onVoteClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onVoteTap(option)
                                },
                                modifier = Modifier.widthIn(max = 860.dp),
                            )
                        }

                        item {
                            Text(
                                text = "Anonymous local ballot • Stored securely on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 6.dp, bottom = 18.dp)
                                    .navigationBarsPadding(),
                            )
                        }
                    }
                }
            }
        }

        VoteRecordedOverlay(
            option = uiState.recordedOption,
            progress = uiState.recordedCountdownProgress,
            secondsLeft = uiState.recordedSecondsLeft,
        )
    }
}

@Composable
private fun AuroraBallotCard(
    serialNumber: Int,
    option: BallotOption,
    fallbackColorIndex: Int,
    isLedLit: Boolean,
    enabled: Boolean,
    onVoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = VoteBoxTheme.extra
    val accent = auroraAccentForColor(option.colorHex, fallbackColorIndex)
    val borderColor by animateColorAsState(
        targetValue = if (isLedLit) extra.voteGradientStart else extra.cardBorder,
        label = "aurora_ballot_border",
    )
    val cardShape = RoundedCornerShape(20.dp)

    // BoxWithConstraints must wrap Row(IntrinsicSize.Min) — never sit inside it!
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val useHorizontal = maxWidth >= 440.dp
        Surface(
            shape = cardShape,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isLedLit) 14.dp else 6.dp,
                    shape = cardShape,
                    ambientColor = if (isLedLit) extra.voteButtonShadow else accent.start.copy(alpha = 0.14f),
                    spotColor = if (isLedLit) extra.voteButtonShadow else accent.start.copy(alpha = 0.16f),
                )
                .border(
                    width = if (isLedLit) 2.dp else 1.dp,
                    color = borderColor,
                    shape = cardShape,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                // Colorful Left Accent Stripe
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(colors = listOf(accent.start, accent.end)),
                        ),
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (useHorizontal) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        PastelSerialPill(
                            serialNumber = serialNumber,
                            tint = accent.start,
                            bg = if (extra.isDark) accent.start.copy(alpha = 0.18f) else accent.pastelBg,
                        )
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
                        AuroraTactileVotePill(
                            isLit = isLedLit,
                            enabled = enabled,
                            onClick = onVoteClick,
                            modifier = Modifier.testTag(
                                if (option.isNota) "vote_button_nota" else "vote_button_${option.id}",
                            ),
                        )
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
                            CandidateBadge(
                                symbol = option.symbol,
                                colorHex = option.colorHex,
                                photoUrl = option.photoUrl,
                                contentDescription = option.name,
                                size = 56.dp,
                                isNota = option.isNota,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    PastelSerialPill(
                                        serialNumber = serialNumber,
                                        tint = accent.start,
                                        bg = if (extra.isDark) accent.start.copy(alpha = 0.20f) else accent.pastelBg,
                                        compact = true,
                                    )
                                    Text(
                                        text = option.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (option.subtitle.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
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

                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.7f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (isLedLit) "Selection locked ✓" else "Tap to select",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = if (isLedLit) extra.voteGradientEnd else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            AuroraTactileVotePill(
                                isLit = isLedLit,
                                enabled = enabled,
                                onClick = onVoteClick,
                                modifier = Modifier
                                    .widthIn(min = 136.dp)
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
    }
}

@Composable
private fun PastelSerialPill(
    serialNumber: Int,
    tint: Color,
    bg: Color,
    compact: Boolean = false,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bg)
            .padding(
                horizontal = if (compact) 8.dp else 11.dp,
                vertical = if (compact) 3.dp else 6.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "#${serialNumber.toString().padStart(2, '0')}",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = if (compact) 11.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
        )
    }
}
