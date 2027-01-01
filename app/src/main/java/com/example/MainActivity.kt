package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.EvmAudioEngine
import com.example.data.AppMode
import com.example.data.ElectionConfigStore
import com.example.data.ThemePreference
import com.example.data.VoteBoxDatabase
import com.example.data.VoteBoxRepository
import com.example.safety.CrashGuard
import com.example.safety.CrashReport
import com.example.ui.components.AdminUnlockedMenuDialog
import com.example.ui.components.CandidateEditorDialog
import com.example.ui.components.ExportResultsDialog
import com.example.ui.components.PinGateDialog
import com.example.ui.components.ResetElectionDialog
import com.example.ui.components.SelfCheckDialog
import com.example.ui.components.VoteConfirmModal
import com.example.ui.screens.CrashFallbackScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SafeLoadingShell
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.VoteBoxTheme
import com.example.viewmodel.PinGatePurpose
import com.example.viewmodel.ResultsExporter
import com.example.viewmodel.VoteBoxViewModel
import com.example.viewmodel.VoteBoxViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    @Volatile
    private var isKioskVolumeLockActive: Boolean = false

    fun setKioskVolumeLockActive(active: Boolean) {
        isKioskVolumeLockActive = active
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val blocked = runCatching {
            isKioskVolumeLockActive && isBlockedKioskKey(event.keyCode)
        }.getOrDefault(false)
        if (blocked) {
            return true
        }
        return runCatching { super.dispatchKeyEvent(event) }.getOrDefault(false)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val blocked = runCatching {
            isKioskVolumeLockActive && isBlockedKioskKey(keyCode)
        }.getOrDefault(false)
        if (blocked) {
            return true
        }
        return runCatching { super.onKeyDown(keyCode, event) }.getOrDefault(false)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        val blocked = runCatching {
            isKioskVolumeLockActive && isBlockedKioskKey(keyCode)
        }.getOrDefault(false)
        if (blocked) {
            return true
        }
        return runCatching { super.onKeyUp(keyCode, event) }.getOrDefault(false)
    }

    private fun isBlockedKioskKey(keyCode: Int): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_VOLUME_MUTE,
            KeyEvent.KEYCODE_MUTE,
            KeyEvent.KEYCODE_MEDIA_PLAY,
            KeyEvent.KEYCODE_MEDIA_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            KeyEvent.KEYCODE_MEDIA_STOP,
            KeyEvent.KEYCODE_MEDIA_NEXT,
            KeyEvent.KEYCODE_MEDIA_PREVIOUS,
            KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
            KeyEvent.KEYCODE_MEDIA_REWIND,
            KeyEvent.KEYCODE_HEADSETHOOK,
            -> true
            else -> false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install global uncaught exception guard before any UI or storage initialization
        CrashGuard.install(applicationContext)
        super.onCreate(savedInstanceState)

        runCatching {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                ),
            )
        }

        setContent {
            var bootAttempt by remember { mutableIntStateOf(0) }
            var bootError by remember { mutableStateOf<CrashReport?>(null) }
            val crashFromGuard by CrashGuard.crashState.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()

            val dependencies = remember(bootAttempt) {
                runCatching {
                    val database = VoteBoxDatabase.getInstance(applicationContext)
                    val configStore = ElectionConfigStore(applicationContext)
                    val repository = VoteBoxRepository(database.candidateDao(), configStore)
                    val audioEngine = EvmAudioEngine()
                    Triple(configStore, repository, audioEngine)
                }.onFailure { err ->
                    bootError = CrashReport(
                        title = "Safe Boot Activated",
                        message = "${err::class.simpleName ?: "Error"}: ${err.localizedMessage ?: "Failed to initialize local storage."}",
                    )
                }.getOrNull()
            }

            val activeCrash = bootError ?: crashFromGuard
            if (activeCrash != null || dependencies == null) {
                CrashFallbackScreen(
                    report = activeCrash ?: CrashReport(
                        title = "Safe Boot Activated",
                        message = "Storage could not be opened. Try Retry or Safe Reset.",
                    ),
                    onRetry = {
                        bootError = null
                        CrashGuard.clearCrash(applicationContext)
                        bootAttempt++
                    },
                    onSafeReset = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                // Clear ONLY votebox_state_v1 — leave other app data untouched
                                val clearedViaStore = runCatching {
                                    dependencies?.first?.safeResetStateOnly()
                                }.isSuccess
                                if (!clearedViaStore || dependencies == null) {
                                    CrashGuard.quarantineAndDeleteVoteBoxStateFile(applicationContext)
                                }
                            }
                            bootError = null
                            CrashGuard.clearCrash(applicationContext)
                            bootAttempt++
                        }
                    },
                )
            } else {
                val (_, repository, audioEngine) = dependencies
                val viewModel: VoteBoxViewModel = viewModel(
                    key = "votebox_vm_$bootAttempt",
                    factory = VoteBoxViewModelFactory(repository, audioEngine),
                )
                VoteBoxApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun VoteBoxApp(viewModel: VoteBoxViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (uiState.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
    }

    val activity = context as? ComponentActivity
    val mainActivity = context as? MainActivity
    val isKioskLockActive = uiState.isLoaded &&
        uiState.activeMode == AppMode.VOTING &&
        !uiState.isMaxVotersReached &&
        !uiState.showAdminUnlockedMenu &&
        uiState.pinGatePurpose == null

    DisposableEffect(mainActivity, isKioskLockActive) {
        mainActivity?.setKioskVolumeLockActive(isKioskLockActive)
        onDispose {
            mainActivity?.setKioskVolumeLockActive(false)
        }
    }

    LaunchedEffect(useDarkTheme, uiState.isLoaded) {
        if (!uiState.isLoaded) return@LaunchedEffect
        runCatching {
            activity?.enableEdgeToEdge(
                statusBarStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                },
            )
        }
    }

    // Export CSV via SAF CreateDocument (zero storage permissions needed!)
    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        if (uri != null) {
            val csv = ResultsExporter.buildCsvSummary(
                electionTitle = uiState.config.electionTitle,
                summary = uiState.summary,
            )
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                viewModel.showMessage("CSV results saved successfully.")
            }.onFailure {
                viewModel.showMessage("Could not save CSV file.")
            }
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    // Safe Hydration Flag: show lightweight loading shell until client state finishes loading
    if (!uiState.isLoaded) {
        SafeLoadingShell()
        return
    }

    VoteBoxTheme(darkTheme = useDarkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = uiState.activeMode,
                animationSpec = tween(durationMillis = 260),
                label = "votebox_mode_switch",
            ) { mode ->
                when (mode) {
                        AppMode.SETUP -> {
                            SetupScreen(
                                uiState = uiState,
                                isDarkActive = useDarkTheme,
                                onTitleChange = viewModel::updateElectionTitle,
                                onSavePin = viewModel::updateAdminPin,
                                onSoundToggle = viewModel::setSoundEnabled,
                                onConfirmToggle = viewModel::setConfirmBeforeVote,
                                onLiveTallyToggle = viewModel::setShowLiveTally,
                                onVoterIdToggle = viewModel::setVoterIdVerificationEnabled,
                                onAllowedVoterIdsChange = viewModel::setAllowedVoterIdsRaw,
                                onMaxVotersEnabledToggle = viewModel::setMaxVotersEnabled,
                                onMaxVotersChange = viewModel::setMaxVoters,
                                onClearUsedVoterIds = viewModel::clearUsedVoterIds,
                                onTestSound = viewModel::testBeepSound,
                                onToggleTheme = viewModel::toggleDarkLight,
                                onAddCandidate = viewModel::openAddCandidateEditor,
                                onEditCandidate = viewModel::openEditCandidateEditor,
                                onDeleteCandidate = viewModel::deleteCandidate,
                                onMoveCandidateUp = viewModel::moveCandidateUp,
                                onMoveCandidateDown = viewModel::moveCandidateDown,
                                onLoadSampleSlate = viewModel::loadSampleSlate,
                                onStartVoting = viewModel::startVotingMode,
                                onOpenResults = viewModel::requestResultsFromSetup,
                            )
                        }

                        AppMode.VOTING -> {
                            VotingScreen(
                                uiState = uiState,
                                onVoteTap = viewModel::onVoteButtonTapped,
                                onRequestAdminUnlock = { fromBack ->
                                    viewModel.requestPinUnlockFromVoting(fromBackButton = fromBack)
                                },
                                onToggleLiveTally = viewModel::setShowLiveTally,
                                onVerifyVoterId = viewModel::verifyAndUnlockVoterId,
                                onClearVoterIdError = viewModel::clearVoterIdError,
                                onChangeVerifiedVoterId = viewModel::changeVerifiedVoterId,
                            )
                        }

                        AppMode.RESULTS -> {
                            ResultsScreen(
                                uiState = uiState,
                                isDarkActive = useDarkTheme,
                                onResumeVoting = viewModel::resumeVotingFromResults,
                                onReturnToSetup = viewModel::returnToSetupFromResults,
                                onOpenExport = viewModel::openExportSheet,
                                onOpenReset = viewModel::openResetDialog,
                                onToggleTheme = viewModel::toggleDarkLight,
                            )
                        }
                    }
                }

            // Global Snackbar Host
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 78.dp),
            )

            // Modals & Overlays
            uiState.candidateEditor?.let { editor ->
                CandidateEditorDialog(
                    editor = editor,
                    onUpdate = viewModel::updateCandidateEditor,
                    onSave = viewModel::saveCandidateEditor,
                    onDismiss = viewModel::dismissCandidateEditor,
                )
            }

            uiState.pendingVoteOption?.let { option ->
                VoteConfirmModal(
                    option = option,
                    onConfirm = viewModel::confirmPendingVote,
                    onCancel = viewModel::cancelPendingVote,
                )
            }

            uiState.pinGatePurpose?.let { purpose ->
                val title = when (purpose) {
                    PinGatePurpose.UnlockFromVoting -> "Unlock Admin Controls"
                    PinGatePurpose.OpenResultsFromSetup -> "PIN Required for Results"
                }
                val subtitle = when (purpose) {
                    PinGatePurpose.UnlockFromVoting -> "Enter the 4-digit Admin PIN to exit the voting kiosk."
                    PinGatePurpose.OpenResultsFromSetup -> "Enter the 4-digit Admin PIN to view live election totals."
                }
                PinGateDialog(
                    title = title,
                    subtitle = subtitle,
                    errorText = uiState.pinError,
                    shakeTrigger = uiState.pinShakeTrigger,
                    onSubmitPin = viewModel::submitAdminPin,
                    onDismiss = viewModel::dismissPinGate,
                )
            }

            if (uiState.showAdminUnlockedMenu) {
                AdminUnlockedMenuDialog(
                    onOpenResults = viewModel::adminJumpToResults,
                    onOpenSetup = viewModel::adminJumpToSetup,
                    onOpenSelfCheck = viewModel::openSelfCheckDialog,
                    onStayInVoting = viewModel::dismissAdminUnlockedMenu,
                )
            }

            if (uiState.showSelfCheckDialog) {
                val maxLabel = if (uiState.config.effectiveMaxVoters > 0) {
                    "${uiState.config.effectiveMaxVoters} voters"
                } else {
                    "Unlimited"
                }
                SelfCheckDialog(
                    candidateCount = uiState.candidates.size,
                    totalVotes = uiState.summary.totalVotes,
                    usedVoterIdsCount = uiState.config.usedVoterIds.size,
                    maxVotersLabel = maxLabel,
                    soundEnabled = uiState.config.soundEnabled,
                    onFactoryWipe = viewModel::performFactoryWipe,
                    onDismiss = viewModel::dismissSelfCheckDialog,
                )
            }

            if (uiState.showExportSheet) {
                val summaryText = remember(uiState.config.electionTitle, uiState.summary) {
                    ResultsExporter.buildTextSummary(
                        electionTitle = uiState.config.electionTitle,
                        summary = uiState.summary,
                    )
                }
                ExportResultsDialog(
                    previewText = summaryText,
                    onCopyText = {
                        val copied = runCatching {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("VoteBox Results", summaryText))
                        }.isSuccess
                        viewModel.dismissExportSheet()
                        viewModel.showMessage(
                            if (copied) "Results summary copied to clipboard." else "Could not copy results.",
                        )
                    },
                    onShareText = {
                        runCatching {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${uiState.config.electionTitle} — Results")
                                putExtra(Intent.EXTRA_TEXT, summaryText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Election Results"))
                        }.onFailure {
                            viewModel.showMessage("No sharing app available on this device.")
                        }
                        viewModel.dismissExportSheet()
                    },
                    onDownloadCsv = {
                        val safeName = uiState.config.electionTitle
                            .lowercase()
                            .replace(Regex("[^a-z0-9]+"), "_")
                            .trim('_')
                            .ifBlank { "votebox" }
                        viewModel.dismissExportSheet()
                        runCatching {
                            saveCsvLauncher.launch("${safeName}_results.csv")
                        }.onFailure {
                            viewModel.showMessage("File export is unavailable on this device.")
                        }
                    },
                    onDismiss = viewModel::dismissExportSheet,
                )
            }

            if (uiState.showResetDialog) {
                ResetElectionDialog(
                    totalVotes = uiState.summary.totalVotes,
                    onResetVotesOnly = viewModel::resetVotesKeepCandidates,
                    onStartNewElection = viewModel::resetAndStartNewElection,
                    onDismiss = viewModel::dismissResetDialog,
                )
            }
        }
    }
}
