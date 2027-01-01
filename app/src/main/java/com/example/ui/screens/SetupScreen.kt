package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CandidateEntity
import com.example.ui.components.CandidateBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VoteBoxTheme
import com.example.viewmodel.NOTA_COLOR_HEX
import com.example.viewmodel.NOTA_SYMBOL
import com.example.viewmodel.VoteBoxUiState

@Composable
fun SetupScreen(
    uiState: VoteBoxUiState,
    isDarkActive: Boolean,
    onTitleChange: (String) -> Unit,
    onSavePin: (String) -> Boolean,
    onSoundToggle: (Boolean) -> Unit,
    onNotaToggle: (Boolean) -> Unit,
    onConfirmToggle: (Boolean) -> Unit,
    onLiveTallyToggle: (Boolean) -> Unit,
    onVoterIdToggle: (Boolean) -> Unit,
    onAllowedVoterIdsChange: (String) -> Unit,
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

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            SetupBottomActionBar(
                canStartVoting = uiState.canStartVoting,
                candidateCount = uiState.candidates.size,
                totalVotes = uiState.summary.totalVotes,
                onStartVoting = onStartVoting,
                onOpenResults = onOpenResults,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            SetupHeroHeader(
                isDarkActive = isDarkActive,
                totalVotes = uiState.summary.totalVotes,
                candidateCount = uiState.candidates.size,
                onToggleTheme = onToggleTheme,
            )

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
                            )
                            BallotSettingsCard(
                                soundEnabled = uiState.config.soundEnabled,
                                includeNota = uiState.config.includeNota,
                                confirmBeforeVote = uiState.config.confirmBeforeVote,
                                showLiveTally = uiState.config.showLiveTally,
                                voterIdEnabled = uiState.config.voterIdVerificationEnabled,
                                allowedVoterIdsRaw = allowedIdsDraft,
                                allowedCount = uiState.config.allowedVoterIds.size,
                                usedVoterIdsCount = uiState.config.usedVoterIds.size,
                                onSoundToggle = onSoundToggle,
                                onNotaToggle = onNotaToggle,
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
                            includeNota = uiState.config.includeNota,
                            notaVotes = uiState.config.notaVoteCount,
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
                        )

                        CandidateManagerCard(
                            candidates = uiState.candidates,
                            includeNota = uiState.config.includeNota,
                            notaVotes = uiState.config.notaVoteCount,
                            onAddCandidate = onAddCandidate,
                            onEditCandidate = onEditCandidate,
                            onDeleteCandidate = onDeleteCandidate,
                            onMoveUp = onMoveCandidateUp,
                            onMoveDown = onMoveCandidateDown,
                            onLoadSampleSlate = onLoadSampleSlate,
                        )

                        BallotSettingsCard(
                            soundEnabled = uiState.config.soundEnabled,
                            includeNota = uiState.config.includeNota,
                            confirmBeforeVote = uiState.config.confirmBeforeVote,
                            showLiveTally = uiState.config.showLiveTally,
                            voterIdEnabled = uiState.config.voterIdVerificationEnabled,
                            allowedVoterIdsRaw = allowedIdsDraft,
                            allowedCount = uiState.config.allowedVoterIds.size,
                            usedVoterIdsCount = uiState.config.usedVoterIds.size,
                            onSoundToggle = onSoundToggle,
                            onNotaToggle = onNotaToggle,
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
    }
}

@Composable
private fun SetupHeroHeader(
    isDarkActive: Boolean,
    totalVotes: Int,
    candidateCount: Int,
    onToggleTheme: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_civic_banner_1798824094744)
    } else {
        null
    }
    val extra = VoteBoxTheme.extra

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(extra.consoleHeaderBg),
    ) {
        AsyncImage(
            model = R.drawable.img_civic_banner_1798824094744,
            contentDescription = stringResource(R.string.cd_civic_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            extra.consoleHeaderBg.copy(alpha = 0.90f),
                            extra.consoleHeaderBg.copy(alpha = 0.55f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.22f),
                                RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HowToVote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "VoteBox",
                            style = MaterialTheme.typography.headlineMedium,
                            color = extra.consoleHeaderText,
                        )
                        Text(
                            text = "EVM Kiosk Setup & Admin",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.consoleHeaderSubtext,
                        )
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("setup_theme_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (isDarkActive) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = extra.consoleHeaderText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderStatusPill(label = "$candidateCount Candidates")
                HeaderStatusPill(label = "$totalVotes Votes Cast")
                HeaderStatusPill(label = "PIN Locked")
            }
        }
    }
}

@Composable
private fun HeaderStatusPill(label: String) {
    Surface(
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(100.dp),
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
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
) {
    SectionCard(title = "Election Details", subtitle = "Configure ballot title and security PIN") {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Election / Poll Title") },
            placeholder = { Text("Student Council President 2027") },
            singleLine = true,
            colors = voteBoxTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("election_title_input"),
        )

        Spacer(modifier = Modifier.height(14.dp))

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
                val msg = if (pinDraft.length < 4) {
                    "Enter 4 digits to update (active PIN: $savedPin)"
                } else {
                    "Required to unlock kiosk, view results, or reset votes"
                }
                Text(msg)
            },
            colors = voteBoxTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_pin_input"),
        )
    }
}

@Composable
private fun voteBoxTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
)

@Composable
private fun BallotSettingsCard(
    soundEnabled: Boolean,
    includeNota: Boolean,
    confirmBeforeVote: Boolean,
    showLiveTally: Boolean,
    voterIdEnabled: Boolean,
    allowedVoterIdsRaw: String,
    allowedCount: Int,
    usedVoterIdsCount: Int,
    onSoundToggle: (Boolean) -> Unit,
    onNotaToggle: (Boolean) -> Unit,
    onConfirmToggle: (Boolean) -> Unit,
    onLiveTallyToggle: (Boolean) -> Unit,
    onVoterIdToggle: (Boolean) -> Unit,
    onAllowedVoterIdsChange: (String) -> Unit,
    onClearUsedVoterIds: () -> Unit,
    onTestSound: () -> Unit,
) {
    SectionCard(title = "Kiosk & Ballot Rules", subtitle = "Customize audio, verification, and safety") {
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

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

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
                    colors = voteBoxTextFieldColors(),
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
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(100.dp),
                        ),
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

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SettingSwitchRow(
            title = "Include \"NOTA\" Option",
            description = "Automatically append None of the Above to the ballot",
            checked = includeNota,
            onCheckedChange = onNotaToggle,
            testTag = "switch_include_nota",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SettingSwitchRow(
            title = "Confirm Vote Popup",
            description = "Ask voters to confirm their selection before locking it in",
            checked = confirmBeforeVote,
            onCheckedChange = onConfirmToggle,
            testTag = "switch_confirm_vote",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SettingSwitchRow(
            title = "Show Live Vote Count",
            description = "Display subtle total votes badge in kiosk header",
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
    includeNota: Boolean,
    notaVotes: Int,
    onAddCandidate: () -> Unit,
    onEditCandidate: (CandidateEntity) -> Unit,
    onDeleteCandidate: (CandidateEntity) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onLoadSampleSlate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(
        title = "Candidates & Options",
        subtitle = "Minimum 2 candidates required before locking kiosk",
        modifier = modifier,
        headerAction = {
            FilledTonalButton(
                onClick = onAddCandidate,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("add_candidate_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Add", fontWeight = FontWeight.Bold)
            }
        },
    ) {
        if (candidates.size < 2) {
            Surface(
                color = VoteBoxTheme.extra.amberContainer,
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
                        tint = VoteBoxTheme.extra.amberAccent,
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
                        color = VoteBoxTheme.extra.onAmberContainer,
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
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(18.dp),
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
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
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No candidates added yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add your own candidates or load a quick sample slate to test the voting booth.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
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
                            Text("Add Candidate", fontWeight = FontWeight.Bold)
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                if (includeNota) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(16.dp),
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = (candidates.size + 1).toString().padStart(2, '0'),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            CandidateBadge(
                                symbol = NOTA_SYMBOL,
                                colorHex = NOTA_COLOR_HEX,
                                photoUrl = "",
                                contentDescription = "None of the Above",
                                size = 44.dp,
                                isNota = true,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "None of the Above (NOTA)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Auto-appended option • $notaVotes votes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "AUTO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp),
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 34.dp, height = 38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = serialNumber.toString().padStart(2, '0'),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                CandidateBadge(
                    symbol = candidate.symbol,
                    colorHex = candidate.colorHex,
                    photoUrl = candidate.photoUrl,
                    contentDescription = candidate.name,
                    size = 46.dp,
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = candidate.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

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

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp),
            ),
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
    candidateCount: Int,
    totalVotes: Int,
    onStartVoting: () -> Unit,
    onOpenResults: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            ),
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
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(58.dp)
                    .widthIn(min = 128.dp)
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

            Button(
                onClick = onStartVoting,
                enabled = canStartVoting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 380.dp)
                    .height(58.dp)
                    .testTag("start_voting_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (candidateCount < 2) {
                        "Need ${2 - candidateCount} More Candidate${if (candidateCount == 1) "" else "s"}"
                    } else {
                        stringResource(R.string.start_voting_cta)
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
