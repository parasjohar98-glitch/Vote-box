package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CandidateEntity
import com.example.data.ElectionConfig
import com.example.ui.components.AuroraBrandPillBadge
import com.example.ui.components.AuroraGradientButton
import com.example.ui.components.AuroraVotesProgressPill
import com.example.ui.components.CandidateBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.ui.theme.auroraAccentForColor
import com.example.viewmodel.VoteBoxUiState

@Composable
fun SetupScreen(
    uiState: VoteBoxUiState,
    isDarkActive: Boolean,
    onTitleChange: (String) -> Unit,
    onSavePin: (String) -> Boolean,
    onSoundToggle: (Boolean) -> Unit,
    onConfirmToggle: (Boolean) -> Unit,
    onLiveTallyToggle: (Boolean) -> Unit,
    onVoterIdToggle: (Boolean) -> Unit,
    onAllowedVoterIdsChange: (String) -> Unit,
    onMaxVotersEnabledToggle: (Boolean) -> Unit,
    onMaxVotersChange: (Int) -> Unit,
    onClearUsedVoterIds: () -> Unit,
    onTestSound: () -> Unit,
    onToggleTheme: () -> Unit,
    onAddCandidate: () -> Unit,
    onEditCandidate: (CandidateEntity) -> Unit,
    onDeleteCandidate: (CandidateEntity) -> Unit,
    onMoveCandidateUp: (Int) -> Unit,
    onMoveCandidateDown: (Int) -> Unit,
    onLoadSampleSlate: () -> Unit,
    onStartVoting: () -> Unit,
    onOpenResults: () -> Unit,
) {
    var pinDraft by remember(uiState.config.adminPin) { mutableStateOf(uiState.config.adminPin) }
    var pinVisible by remember { mutableStateOf(false) }
    var titleDraft by remember(uiState.config.electionTitle) { mutableStateOf(uiState.config.electionTitle) }
    var allowedIdsDraft by remember(uiState.config.allowedVoterIdsRaw) {
        mutableStateOf(uiState.config.allowedVoterIdsRaw)
    }
    var maxVotersDraft by remember(uiState.config.maxVoters) {
        mutableStateOf(if (uiState.config.maxVoters > 0) uiState.config.maxVoters.toString() else "")
    }
    val extra = VoteBoxTheme.extra

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.backgroundBrush),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Cheerful Light Frosted Header Bar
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            AuroraBrandPillBadge()
                            AuroraVotesProgressPill(
                                totalVotes = uiState.summary.totalVotes,
                                maxVoters = uiState.config.effectiveMaxVoters,
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("setup_theme_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (isDarkActive) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = stringResource(R.string.cd_toggle_theme),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Electronic Voting Setup • ${uiState.candidates.size} option${if (uiState.candidates.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 10.dp),
                    )
                }
            }
            HorizontalDivider(color = extra.cardBorder)

            // Main Scrollable Workspace
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                ) {
                    val isWide = maxWidth >= 760.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1120.dp)
                                .align(Alignment.Center)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                ElectionDetailsCard(
                                    title = titleDraft,
                                    onTitleChange = { updated ->
                                        titleDraft = updated
                                        onTitleChange(updated)
                                    },
                                    pinDraft = pinDraft,
                                    pinVisible = pinVisible,
                                    savedPin = uiState.config.adminPin,
                                    onPinDraftChange = { input ->
                                        val digits = input.filter { it.isDigit() }.take(4)
                                        pinDraft = digits
                                        if (digits.length == 4 && digits != uiState.config.adminPin) {
                                            onSavePin(digits)
                                        }
                                    },
                                    onTogglePinVisible = { pinVisible = !pinVisible },
                                    maxVotersEnabled = uiState.config.maxVotersEnabled,
                                    onMaxVotersEnabledToggle = onMaxVotersEnabledToggle,
                                    maxVotersDraft = maxVotersDraft,
                                    totalVotesCast = uiState.summary.totalVotes,
                                    onMaxVotersDraftChange = { input ->
                                        val digits = input.filter { it.isDigit() }
                                        val parsed = digits.toIntOrNull()
                                        if (digits.isEmpty() || parsed != null) {
                                            maxVotersDraft = digits
                                            onMaxVotersChange(parsed ?: 0)
                                        }
                                    },
                                )
                                BallotSettingsCard(
                                    soundEnabled = uiState.config.soundEnabled,
                                    confirmBeforeVote = uiState.config.confirmBeforeVote,
                                    showLiveTally = uiState.config.showLiveTally,
                                    voterIdEnabled = uiState.config.voterIdVerificationEnabled,
                                    allowedVoterIdsRaw = allowedIdsDraft,
                                    allowedCount = uiState.config.allowedVoterIds.size,
                                    usedVoterIdsCount = uiState.config.usedVoterIds.size,
                                    onSoundToggle = onSoundToggle,
                                    onConfirmToggle = onConfirmToggle,
                                    onLiveTallyToggle = onLiveTallyToggle,
                                    onVoterIdToggle = onVoterIdToggle,
                                    onAllowedVoterIdsChange = { updated ->
                                        allowedIdsDraft = updated
                                        onAllowedVoterIdsChange(updated)
                                    },
                                    onClearUsedVoterIds = onClearUsedVoterIds,
                                    onTestSound = onTestSound,
                                )
                            }

                            CandidateManagerCard(
                                candidates = uiState.candidates,
                                onAddCandidate = onAddCandidate,
                                onEditCandidate = onEditCandidate,
                                onDeleteCandidate = onDeleteCandidate,
                                onMoveUp = onMoveCandidateUp,
                                onMoveDown = onMoveCandidateDown,
                                onLoadSampleSlate = onLoadSampleSlate,
                                modifier = Modifier.weight(1.15f),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .align(Alignment.Center)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ElectionDetailsCard(
                                title = titleDraft,
                                onTitleChange = { updated ->
                                    titleDraft = updated
                                    onTitleChange(updated)
                                },
                                pinDraft = pinDraft,
                                pinVisible = pinVisible,
                                savedPin = uiState.config.adminPin,
                                onPinDraftChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(4)
                                    pinDraft = digits
                                    if (digits.length == 4 && digits != uiState.config.adminPin) {
                                        onSavePin(digits)
                                    }
                                },
                                onTogglePinVisible = { pinVisible = !pinVisible },
                                maxVotersEnabled = uiState.config.maxVotersEnabled,
                                onMaxVotersEnabledToggle = onMaxVotersEnabledToggle,
                                maxVotersDraft = maxVotersDraft,
                                totalVotesCast = uiState.summary.totalVotes,
                                onMaxVotersDraftChange = { input ->
                                    val digits = input.filter { it.isDigit() }
                                    val parsed = digits.toIntOrNull()
                                    if (digits.isEmpty() || parsed != null) {
                                        maxVotersDraft = digits
                                        onMaxVotersChange(parsed ?: 0)
                                    }
                                },
                            )

                            CandidateManagerCard(
                                candidates = uiState.candidates,
                                onAddCandidate = onAddCandidate,
                                onEditCandidate = onEditCandidate,
                                onDeleteCandidate = onDeleteCandidate,
                                onMoveUp = onMoveCandidateUp,
                                onMoveDown = onMoveCandidateDown,
                                onLoadSampleSlate = onLoadSampleSlate,
                            )

                            BallotSettingsCard(
                                soundEnabled = uiState.config.soundEnabled,
                                confirmBeforeVote = uiState.config.confirmBeforeVote,
                                showLiveTally = uiState.config.showLiveTally,
                                voterIdEnabled = uiState.config.voterIdVerificationEnabled,
                                allowedVoterIdsRaw = allowedIdsDraft,
                                allowedCount = uiState.config.allowedVoterIds.size,
                                usedVoterIdsCount = uiState.config.usedVoterIds.size,
                                onSoundToggle = onSoundToggle,
                                onConfirmToggle = onConfirmToggle,
                                onLiveTallyToggle = onLiveTallyToggle,
                                onVoterIdToggle = onVoterIdToggle,
                                onAllowedVoterIdsChange = { updated ->
                                    allowedIdsDraft = updated
                                    onAllowedVoterIdsChange(updated)
                                },
                                onClearUsedVoterIds = onClearUsedVoterIds,
                                onTestSound = onTestSound,
                            )
                        }
                    }
                }
            }

            // Frosted Sticky Bottom Action Bar
            SetupBottomActionBar(
                canStartVoting = uiState.canStartVoting,
                hasTitle = uiState.config.electionTitle.isNotBlank(),
                candidateCount = uiState.candidates.size,
                hasValidPin = ElectionConfig.isValidPin(uiState.config.adminPin),
                hasValidMaxVoters = uiState.hasValidMaxVoters,
                totalVotes = uiState.summary.totalVotes,
                onStartVoting = onStartVoting,
                onOpenResults = onOpenResults,
            )
        }
    }
}

@Composable
private fun ElectionDetailsCard(
    title: String,
    onTitleChange: (String) -> Unit,
    pinDraft: String,
    pinVisible: Boolean,
    savedPin: String,
    onPinDraftChange: (String) -> Unit,
    onTogglePinVisible: () -> Unit,
    maxVotersEnabled: Boolean,
    onMaxVotersEnabledToggle: (Boolean) -> Unit,
    maxVotersDraft: String,
    totalVotesCast: Int,
    onMaxVotersDraftChange: (String) -> Unit,
) {
    val extra = VoteBoxTheme.extra
    SectionCard(title = "Election Details", subtitle = "Title, admin security PIN, and voter cap") {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Election / Poll Title") },
            placeholder = { Text("Student Council President 2027") },
            singleLine = true,
            isError = title.isBlank(),
            supportingText = {
                if (title.isBlank()) {
                    Text("Election title is required to start voting.")
                }
            },
            colors = auroraTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("election_title_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = pinDraft,
            onValueChange = onPinDraftChange,
            label = { Text("4-Digit Admin PIN") },
            placeholder = { Text("1234") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Pin, contentDescription = null)
            },
            trailingIcon = {
                IconButton(
                    onClick = onTogglePinVisible,
                    modifier = Modifier.testTag("pin_visibility_toggle"),
                ) {
                    Icon(
                        imageVector = if (pinVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (pinVisible) "Hide PIN" else "Show PIN",
                    )
                }
            },
            visualTransformation = if (pinVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            isError = pinDraft.isNotEmpty() && pinDraft.length < 4,
            supportingText = {
                Text(
                    if (pinDraft.length < 4) {
                        "Enter 4 digits to update (active PIN: $savedPin)"
                    } else {
                        "Required to unlock kiosk, view results, or reset votes"
                    },
                )
            },
            colors = auroraTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_pin_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = extra.cardBorder)

        val parsedLimit = maxVotersDraft.toIntOrNull() ?: 0
        val limitInvalid = maxVotersEnabled && parsedLimit <= 0
        val limitBelowCast = maxVotersEnabled && parsedLimit > 0 && parsedLimit < totalVotesCast

        SettingSwitchRow(
            title = "Enable Voter Limit / Deadline",
            description = "Automatically freeze voting when the exact vote target is reached",
            checked = maxVotersEnabled,
            onCheckedChange = onMaxVotersEnabledToggle,
            testTag = "switch_max_voters_enabled",
        )

        // Live Summary Pill for Voter Limit state
        Surface(
            color = when {
                !maxVotersEnabled -> MaterialTheme.colorScheme.surfaceVariant
                limitBelowCast || limitInvalid -> extra.amberContainer
                else -> MaterialTheme.colorScheme.secondaryContainer
            },
            shape = RoundedCornerShape(100.dp),
            modifier = Modifier
                .padding(bottom = 8.dp)
                .testTag("setup_voter_limit_summary_pill"),
        ) {
            Text(
                text = when {
                    !maxVotersEnabled -> "Unlimited voters"
                    limitInvalid -> "Limit: Not set yet"
                    else -> "Limit: $parsedLimit voter${if (parsedLimit == 1) "" else "s"}"
                },
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = when {
                    !maxVotersEnabled -> MaterialTheme.colorScheme.onSurfaceVariant
                    limitBelowCast || limitInvalid -> extra.onAmberContainer
                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        AnimatedVisibility(visible = maxVotersEnabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = maxVotersDraft,
                    onValueChange = onMaxVotersDraftChange,
                    label = { Text("Custom Voter Limit (minimum 1)") },
                    placeholder = { Text("Type any whole number, e.g., 15") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Groups, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = limitInvalid,
                    supportingText = {
                        Text(
                            if (limitInvalid) {
                                "Enter any positive whole number (minimum 1)"
                            } else {
                                "Voting freezes automatically at $parsedLimit vote${if (parsedLimit == 1) "" else "s"}."
                            },
                        )
                    },
                    colors = auroraTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("max_voters_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(5, 10, 25, 50, 100).forEach { preset ->
                        val isSelected = parsedLimit == preset
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(100.dp),
                            onClick = { onMaxVotersDraftChange(preset.toString()) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        extra.cardBorder
                                    },
                                    shape = RoundedCornerShape(100.dp),
                                )
                                .testTag("max_voters_preset_$preset"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$preset",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
                }

                if (limitBelowCast) {
                    Surface(
                        color = extra.amberContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = extra.amberAccent.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .testTag("max_voters_below_cast_warning"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = extra.amberAccent,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "$totalVotesCast votes are already cast, which is above your limit of $parsedLimit. Voting will stay locked until you raise the limit or reset votes.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = extra.onAmberContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun auroraTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
)

@Composable
private fun BallotSettingsCard(
    soundEnabled: Boolean,
    confirmBeforeVote: Boolean,
    showLiveTally: Boolean,
    voterIdEnabled: Boolean,
    allowedVoterIdsRaw: String,
    allowedCount: Int,
    usedVoterIdsCount: Int,
    onSoundToggle: (Boolean) -> Unit,
    onConfirmToggle: (Boolean) -> Unit,
    onLiveTallyToggle: (Boolean) -> Unit,
    onVoterIdToggle: (Boolean) -> Unit,
    onAllowedVoterIdsChange: (String) -> Unit,
    onClearUsedVoterIds: () -> Unit,
    onTestSound: () -> Unit,
) {
    val extra = VoteBoxTheme.extra
    SectionCard(title = "Kiosk & Ballot Rules", subtitle = "Audio beep, voter ID check, and safety toggles") {
        SettingSwitchRow(
            title = "Sound Effects (Indian EVM Beep)",
            description = "Play a crisp continuous ~1100 Hz piezo tone (0.9s) when voted",
            checked = soundEnabled,
            onCheckedChange = onSoundToggle,
            testTag = "switch_sound_enabled",
        )

        FilledTonalButton(
            onClick = onTestSound,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            modifier = Modifier
                .padding(top = 6.dp, bottom = 12.dp)
                .height(56.dp)
                .testTag("test_sound_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(text = stringResource(R.string.test_sound_button), fontWeight = FontWeight.Bold)
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .border(1.dp, extra.cardBorder, RoundedCornerShape(12.dp))
                .testTag("volume_lockdown_info_note"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Volume and media keys are blocked inside Voting Mode. Note: full lockdown of physical side volume buttons is enforced by the Android OS / kiosk wrapper (e.g., Screen Pinning or MDM).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        HorizontalDivider(color = extra.cardBorder)

        SettingSwitchRow(
            title = "Enable Voter ID Verification",
            description = "Show a Voter ID gate before each ballot to prevent double voting",
            checked = voterIdEnabled,
            onCheckedChange = onVoterIdToggle,
            testTag = "switch_voter_id_enabled",
        )

        AnimatedVisibility(visible = voterIdEnabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = allowedVoterIdsRaw,
                    onValueChange = onAllowedVoterIdsChange,
                    label = { Text("Allowed Voter IDs / Roll Nos (Optional)") },
                    placeholder = { Text("e.g., 101, 102, 103 or one per line") },
                    supportingText = {
                        Text(
                            if (allowedCount > 0) {
                                "Restricted mode: only these $allowedCount IDs can vote once each."
                            } else {
                                "Open mode: leave blank to accept any ID once and block duplicates."
                            },
                        )
                    },
                    minLines = 2,
                    maxLines = 5,
                    colors = auroraTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("allowed_voter_ids_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(100.dp),
                    ) {
                        Text(
                            text = "$usedVoterIdsCount ID${if (usedVoterIdsCount == 1) "" else "s"} VOTED",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    if (usedVoterIdsCount > 0) {
                        OutlinedButton(
                            onClick = onClearUsedVoterIds,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clear_used_voter_ids_button"),
                        ) {
                            Text("Clear Log", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = extra.cardBorder)

        SettingSwitchRow(
            title = "Confirm Vote Popup",
            description = "Ask voters to confirm their selection before locking it in",
            checked = confirmBeforeVote,
            onCheckedChange = onConfirmToggle,
            testTag = "switch_confirm_vote",
        )

        HorizontalDivider(color = extra.cardBorder)

        SettingSwitchRow(
            title = "Show Live Vote Count",
            description = "Display live progress pill in the voting header",
            checked = showLiveTally,
            onCheckedChange = onLiveTallyToggle,
            testTag = "switch_live_tally",
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun CandidateManagerCard(
    candidates: List<CandidateEntity>,
    onAddCandidate: () -> Unit,
    onEditCandidate: (CandidateEntity) -> Unit,
    onDeleteCandidate: (CandidateEntity) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onLoadSampleSlate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = VoteBoxTheme.extra
    SectionCard(
        title = "Candidates & Options",
        subtitle = "Minimum 2 candidates required to start voting",
        modifier = modifier,
        headerAction = {
            AuroraGradientButton(
                onClick = onAddCandidate,
                brush = extra.brandBrush,
                height = 50.dp,
                cornerRadius = 100.dp,
                modifier = Modifier.testTag("add_candidate_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text("Add", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
    ) {
        if (candidates.size < 2) {
            Surface(
                color = extra.amberContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = extra.amberAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (candidates.isEmpty()) {
                            "Add at least 2 candidates to unlock the Voting Kiosk."
                        } else {
                            "Add ${2 - candidates.size} more candidate to start voting."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = extra.onAmberContainer,
                    )
                }
            }
        }

        if (candidates.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extra.cardBorder, RoundedCornerShape(18.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HowToVote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No candidates added yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add your own candidates or load a colorful sample slate to preview the ballot.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onAddCandidate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("empty_add_candidate_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onLoadSampleSlate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("load_sample_slate_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Sample Slate", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                candidates.forEachIndexed { index, candidate ->
                    SetupCandidateRow(
                        serialNumber = index + 1,
                        candidate = candidate,
                        canMoveUp = index > 0,
                        canMoveDown = index < candidates.lastIndex,
                        onMoveUp = { onMoveUp(index) },
                        onMoveDown = { onMoveDown(index) },
                        onEdit = { onEditCandidate(candidate) },
                        onDelete = { onDeleteCandidate(candidate) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupCandidateRow(
    serialNumber: Int,
    candidate: CandidateEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val extra = VoteBoxTheme.extra
    val accent = auroraAccentForColor(candidate.colorHex, serialNumber - 1)
    val cardShape = RoundedCornerShape(18.dp)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = cardShape,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, cardShape, ambientColor = accent.start.copy(alpha = 0.14f))
            .border(1.dp, extra.cardBorder, cardShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Vibrant Left Accent Stripe
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(Brush.verticalGradient(colors = listOf(accent.start, accent.end))),
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CandidateBadge(
                        symbol = candidate.symbol,
                        colorHex = candidate.colorHex,
                        photoUrl = candidate.photoUrl,
                        contentDescription = candidate.name,
                        size = 48.dp,
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "#${serialNumber.toString().padStart(2, '0')}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.start,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = candidate.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (candidate.subtitle.isNotBlank()) {
                            Text(
                                text = candidate.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${candidate.voteCount} vote${if (candidate.voteCount == 1) "" else "s"} recorded",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.7f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onMoveUp,
                            enabled = canMoveUp,
                            modifier = Modifier.testTag("candidate_up_${candidate.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "Move up",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = onMoveDown,
                            enabled = canMoveDown,
                            modifier = Modifier.testTag("candidate_down_${candidate.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = "Move down",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("candidate_edit_${candidate.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit ${candidate.name}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("candidate_delete_${candidate.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete ${candidate.name}",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val extra = VoteBoxTheme.extra
    val shape = RoundedCornerShape(22.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, ambientColor = extra.softShadowTint, spotColor = extra.softShadowTint)
            .border(width = 1.dp, color = extra.cardBorder, shape = shape),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (headerAction != null) {
                    Spacer(modifier = Modifier.size(12.dp))
                    headerAction()
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun SetupBottomActionBar(
    canStartVoting: Boolean,
    hasTitle: Boolean,
    candidateCount: Int,
    hasValidPin: Boolean,
    hasValidMaxVoters: Boolean,
    totalVotes: Int,
    onStartVoting: () -> Unit,
    onOpenResults: () -> Unit,
) {
    val extra = VoteBoxTheme.extra
    val startButtonLabel = when {
        !hasTitle -> "Enter Title"
        candidateCount < 2 -> "Need ${2 - candidateCount} More"
        !hasValidPin -> "Invalid PIN"
        !hasValidMaxVoters -> "Set Voter Limit"
        else -> "Start Voting"
    }
    Surface(
        color = extra.headerSurface,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = extra.cardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onOpenResults,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(58.dp)
                    .widthIn(min = 120.dp)
                    .testTag("setup_results_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (totalVotes > 0) "Results ($totalVotes)" else "Results",
                    fontWeight = FontWeight.Bold,
                )
            }

            AuroraGradientButton(
                onClick = onStartVoting,
                enabled = canStartVoting,
                brush = extra.brandBrush,
                height = 58.dp,
                cornerRadius = 16.dp,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 380.dp)
                    .testTag("start_voting_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (canStartVoting) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = startButtonLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (canStartVoting) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
