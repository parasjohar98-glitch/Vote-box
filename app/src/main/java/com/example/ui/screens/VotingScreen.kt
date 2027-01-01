package com.example.ui.screens

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.data.AppMode
import com.example.ui.components.AuroraGradientButton
import com.example.ui.components.AuroraPulsingDot
import com.example.ui.components.AuroraVotesProgressPill
import com.example.ui.components.CandidateBadge
import com.example.ui.components.VoteRecordedOverlay
import com.example.ui.components.VoterIdGateView
import com.example.ui.theme.AuroraEmeraldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.ui.theme.auroraAccentForColor
import com.example.viewmodel.BallotOption
import com.example.viewmodel.VoteBoxUiState
import kotlin.math.ceil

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
    val isKioskLockActive = uiState.activeMode == AppMode.VOTING &&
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
    val hasVoterLimit = uiState.config.effectiveMaxVoters > 0

    // Strict non-scrolling viewport with overscroll/drag gesture suppression (taps still pass to buttons)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(extra.backgroundBrush)
            .pointerInput(isKioskLockActive) {
                if (!isKioskLockActive) return@pointerInput
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        val anyPressed = event.changes.any { it.pressed }
                        // Swallow move/drag deltas so no swipe/scroll/rubber-band can propagate
                        event.changes.forEach { change ->
                            if (change.position != change.previousPosition) {
                                change.consume()
                            }
                        }
                        if (!anyPressed) break
                    }
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Focus-only top bar: Election title pill + live vote counter (when limit enabled) + tiny PIN lock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = extra.headerSurface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .border(1.dp, extra.cardBorder, RoundedCornerShape(100.dp))
                            .testTag("voting_election_title_pill"),
                    ) {
                        Text(
                            text = uiState.config.electionTitle.ifBlank { "Election Ballot" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }

                    if (hasVoterLimit) {
                        AuroraVotesProgressPill(
                            totalVotes = uiState.summary.totalVotes,
                            maxVoters = uiState.config.effectiveMaxVoters,
                            prefix = "Votes",
                            modifier = Modifier.testTag("voting_limit_counter_pill"),
                        )
                    }
                }

                // Discreet 4-digit Admin PIN lock button (accessible 48.dp touch target, tiny visual icon)
                IconButton(
                    onClick = { onRequestAdminUnlock(false) },
                    modifier = Modifier.testTag("kiosk_admin_lock_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(extra.headerSurface.copy(alpha = 0.85f))
                            .border(1.dp, extra.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.cd_admin_lock),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            when {
                uiState.showCompletionFreeze -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(20.dp),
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
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(extra.amberContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = extra.amberAccent,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Voting Complete — Limit Reached 🔒",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(100.dp),
                                ) {
                                    Text(
                                        text = "Final Vote Recorded ✓",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = extra.amberContainer,
                                    shape = RoundedCornerShape(100.dp),
                                ) {
                                    Text(
                                        text = "Votes Cast: ${uiState.summary.totalVotes} / ${uiState.config.effectiveMaxVoters}",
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
                                Spacer(modifier = Modifier.height(20.dp))
                                AuroraGradientButton(
                                    onClick = { onRequestAdminUnlock(false) },
                                    brush = extra.brandBrush,
                                    height = 54.dp,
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
                    // Slim inline chip only when Voter ID verification is actively enabled for this voter
                    if (uiState.verifiedVoterId != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(100.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Badge,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "ID: ${uiState.verifiedVoterId}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            TextButton(
                                onClick = onChangeVerifiedVoterId,
                                modifier = Modifier.testTag("change_voter_id_button"),
                            ) {
                                Text(
                                    text = "Change ID",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    // Smart non-scrolling ballot area: auto-fits all candidates cleanly on one screen
                    val options = uiState.ballotOptions
                    val buttonsEnabled = !uiState.isLockedScreen &&
                        uiState.recordedOption == null &&
                        uiState.pendingVoteOption == null

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("voting_focus_grid_container"),
                    ) {
                        val count = options.size
                        if (count > 0) {
                            val spacing = when {
                                count >= 13 -> 8.dp
                                count >= 7 -> 10.dp
                                else -> 12.dp
                            }
                            val maxAllowedCols = when {
                                maxWidth >= 820.dp -> 4
                                maxWidth >= 560.dp -> 3
                                maxWidth >= 320.dp -> 2
                                else -> 1
                            }

                            val rows1 = count
                            val singleColCellH = (maxHeight - spacing * (rows1 - 1)) / rows1.coerceAtLeast(1)
                            val columns = when {
                                count == 1 -> 1
                                maxWidth >= 700.dp -> {
                                    var c = 2
                                    while (c < maxAllowedCols && c < count) {
                                        val r = ceil(count.toFloat() / c).toInt()
                                        val h = (maxHeight - spacing * (r - 1)) / r.coerceAtLeast(1)
                                        if (h >= 104.dp) break
                                        c++
                                    }
                                    c
                                }
                                maxHeight < 420.dp && count >= 3 -> {
                                    if (count >= 5 && maxAllowedCols >= 3) 3 else 2.coerceAtMost(maxAllowedCols)
                                }
                                singleColCellH < 82.dp -> {
                                    var c = 2.coerceAtMost(maxAllowedCols)
                                    while (c < maxAllowedCols && c < count) {
                                        val r = ceil(count.toFloat() / c).toInt()
                                        val h = (maxHeight - spacing * (r - 1)) / r.coerceAtLeast(1)
                                        if (h >= 96.dp) break
                                        c++
                                    }
                                    c
                                }
                                else -> 1
                            }.coerceIn(1, count)

                            val rows = ceil(count.toFloat() / columns).toInt()
                            val cellHeight = (maxHeight - spacing * (rows - 1)) / rows.coerceAtLeast(1)
                            val cellWidth = (maxWidth - spacing * (columns - 1)) / columns.coerceAtLeast(1)
                            val chunked = options.chunked(columns)

                            // Cap row height when there are only a few candidates so cards stay well-proportioned
                            val capHeight = when {
                                columns == 1 && count <= 4 -> 136.dp
                                columns >= 2 && rows <= 2 -> 188.dp
                                else -> null
                            }
                            val shouldCenter = capHeight != null && cellHeight > capHeight

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = if (shouldCenter) {
                                    Arrangement.spacedBy(spacing, Alignment.CenterVertically)
                                } else {
                                    Arrangement.spacedBy(spacing)
                                },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                chunked.forEachIndexed { rowIndex, rowOptions ->
                                    val rowModifier = if (shouldCenter && capHeight != null) {
                                        Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 860.dp)
                                            .height(capHeight)
                                    } else {
                                        Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .widthIn(max = 860.dp)
                                    }

                                    Row(
                                        modifier = rowModifier,
                                        horizontalArrangement = Arrangement.spacedBy(spacing),
                                    ) {
                                        rowOptions.forEachIndexed { colIndex, option ->
                                            val globalIndex = rowIndex * columns + colIndex
                                            val isLedLit = uiState.activeLedOptionId == option.id
                                            FocusBallotCard(
                                                serialNumber = globalIndex + 1,
                                                option = option,
                                                fallbackColorIndex = globalIndex,
                                                cellWidth = cellWidth,
                                                cellHeight = if (shouldCenter && capHeight != null) capHeight else cellHeight,
                                                isLedLit = isLedLit,
                                                enabled = buttonsEnabled,
                                                onVoteClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onVoteTap(option)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight(),
                                            )
                                        }
                                        // Keep trailing incomplete row cards aligned evenly in multi-column mode
                                        repeat(columns - rowOptions.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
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
private fun FocusBallotCard(
    serialNumber: Int,
    option: BallotOption,
    fallbackColorIndex: Int,
    cellWidth: Dp,
    cellHeight: Dp,
    isLedLit: Boolean,
    enabled: Boolean,
    onVoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = VoteBoxTheme.extra
    val accent = auroraAccentForColor(option.colorHex, fallbackColorIndex)
    val borderColor by animateColorAsState(
        targetValue = if (isLedLit) extra.voteGradientStart else extra.cardBorder,
        label = "focus_ballot_border",
    )
    val isHorizontal = cellWidth >= 300.dp
    val isCompact = cellHeight < 96.dp
    val cardShape = RoundedCornerShape(if (isCompact) 14.dp else 18.dp)

    Surface(
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .shadow(
                elevation = if (isLedLit) 10.dp else 4.dp,
                shape = cardShape,
                ambientColor = if (isLedLit) extra.voteButtonShadow else accent.start.copy(alpha = 0.12f),
                spotColor = if (isLedLit) extra.voteButtonShadow else accent.start.copy(alpha = 0.14f),
            )
            .border(
                width = if (isLedLit) 2.dp else 1.dp,
                color = borderColor,
                shape = cardShape,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Colorful left accent stripe
            Box(
                modifier = Modifier
                    .width(if (isCompact) 4.dp else 6.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(colors = listOf(accent.start, accent.end)),
                    ),
            )

            if (isHorizontal) {
                val badgeSize = if (isCompact) 40.dp else 52.dp
                val hPad = if (isCompact) 10.dp else 14.dp
                val gap = if (isCompact) 8.dp else 12.dp
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = hPad, vertical = if (isCompact) 6.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    if (!isCompact) {
                        FocusSerialPill(
                            serialNumber = serialNumber,
                            tint = accent.start,
                            bg = if (extra.isDark) accent.start.copy(alpha = 0.2f) else accent.pastelBg,
                        )
                    }
                    CandidateBadge(
                        symbol = option.symbol,
                        colorHex = option.colorHex,
                        photoUrl = option.photoUrl,
                        contentDescription = option.name,
                        size = badgeSize,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = option.name,
                            style = if (isCompact) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = if (isCompact) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (option.subtitle.isNotBlank() && cellHeight >= 76.dp) {
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    FocusVoteButton(
                        isLit = isLedLit,
                        enabled = enabled,
                        compact = isCompact,
                        fullWidth = false,
                        onClick = onVoteClick,
                        modifier = Modifier.testTag("vote_button_${option.id}"),
                    )
                }
            } else {
                // Multi-column compact grid card
                val showSubtitle = option.subtitle.isNotBlank() && cellHeight >= 132.dp
                val badgeSize = if (cellHeight < 108.dp) 30.dp else 40.dp
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = if (cellHeight < 108.dp) 6.dp else 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CandidateBadge(
                            symbol = option.symbol,
                            colorHex = option.colorHex,
                            photoUrl = option.photoUrl,
                            contentDescription = option.name,
                            size = badgeSize,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.name,
                                style = if (cellHeight < 116.dp) {
                                    MaterialTheme.typography.labelLarge
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = if (cellHeight < 116.dp) 1 else 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (showSubtitle) {
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    FocusVoteButton(
                        isLit = isLedLit,
                        enabled = enabled,
                        compact = true,
                        fullWidth = true,
                        onClick = onVoteClick,
                        modifier = Modifier.testTag("vote_button_${option.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusVoteButton(
    isLit: Boolean,
    enabled: Boolean,
    compact: Boolean,
    fullWidth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed || isLit) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "focus_vote_scale",
    )
    val extra = VoteBoxTheme.extra
    val btnHeight = if (compact) 48.dp else 54.dp

    Box(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .height(btnHeight)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 2.dp else 6.dp,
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
                width = 1.dp,
                color = Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(100.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = if (compact) 14.dp else 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AuroraPulsingDot(
                color = if (isLit) Color.White else extra.ledGlow,
                size = if (compact) 7.dp else 8.dp,
                active = enabled,
            )
            Text(
                text = if (isLit) "CAST!" else "VOTE",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if (compact) 13.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun FocusSerialPill(
    serialNumber: Int,
    tint: Color,
    bg: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "#${serialNumber.toString().padStart(2, '0')}",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
        )
    }
}
