package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.EvmAudioEngine
import com.example.data.AppMode
import com.example.data.CandidateEntity
import com.example.data.ElectionConfig
import com.example.data.ThemePreference
import com.example.data.VoteBoxRepository
import com.example.safety.CrashGuard
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.ceil

class VoteBoxViewModel(
    private val repository: VoteBoxRepository,
    private val audioEngine: EvmAudioEngine,
) : ViewModel() {

    private data class TransientState(
        val candidateEditor: CandidateEditorState? = null,
        val pendingVoteOption: BallotOption? = null,
        val recordedOption: BallotOption? = null,
        val recordedCountdownProgress: Float = 1f,
        val recordedSecondsLeft: Int = 3,
        val activeLedOptionId: Long? = null,
        val pinGatePurpose: PinGatePurpose? = null,
        val pinError: String? = null,
        val pinShakeTrigger: Int = 0,
        val verifiedVoterId: String? = null,
        val voterIdError: String? = null,
        val voterIdShakeTrigger: Int = 0,
        val isLockedScreen: Boolean = false,
        val showAdminUnlockedMenu: Boolean = false,
        val showExportSheet: Boolean = false,
        val showResetDialog: Boolean = false,
        val showSelfCheckDialog: Boolean = false,
        val snackbarMessage: String? = null,
    )

    private val transientState = MutableStateFlow(TransientState())
    private val _uiState = MutableStateFlow(VoteBoxUiState())
    val uiState: StateFlow<VoteBoxUiState> = _uiState.asStateFlow()

    // Atomic mutex guarding vote submission so multi-touch or rapid taps never double-vote
    private val isSubmittingVote = AtomicBoolean(false)
    private var countdownJob: Job? = null
    private var recoveredInvalidInitialMode = false

    private val coroutineErrorHandler = CoroutineExceptionHandler { _, throwable ->
        isSubmittingVote.set(false)
        CrashGuard.reportNonFatal(
            title = "VoteBox Recovered Safely",
            throwable = throwable,
        )
    }

    init {
        viewModelScope.launch(coroutineErrorHandler) {
            combine(
                repository.configFlow.catch { emit(ElectionConfig()) },
                repository.candidatesFlow.catch { emit(emptyList()) },
                transientState,
            ) { rawConfig, rawCandidates, transient ->
                val candidates = rawCandidates.map {
                    it.copy(voteCount = it.voteCount.coerceAtLeast(0))
                }
                val safeConfig = rawConfig.copy(
                    maxVoters = rawConfig.maxVoters.coerceAtLeast(0),
                )

                // Safe boot: avoid booting into a broken Voting Kiosk with fewer than 2 candidates
                val effectiveConfig = if (
                    !recoveredInvalidInitialMode &&
                    safeConfig.activeMode == AppMode.VOTING &&
                    candidates.size < 2
                ) {
                    recoveredInvalidInitialMode = true
                    viewModelScope.launch(coroutineErrorHandler) {
                        repository.stripLegacyNotaKeys()
                        repository.setActiveMode(AppMode.SETUP)
                    }
                    safeConfig.copy(activeMode = AppMode.SETUP)
                } else {
                    if (!recoveredInvalidInitialMode) {
                        viewModelScope.launch(coroutineErrorHandler) {
                            repository.stripLegacyNotaKeys()
                        }
                    }
                    recoveredInvalidInitialMode = true
                    safeConfig
                }

                val options = buildBallotOptions(candidates)
                val summary = buildSummary(options)
                VoteBoxUiState(
                    isLoaded = true,
                    config = effectiveConfig,
                    candidates = candidates,
                    ballotOptions = options,
                    summary = summary,
                    candidateEditor = transient.candidateEditor,
                    pendingVoteOption = transient.pendingVoteOption,
                    recordedOption = transient.recordedOption,
                    recordedCountdownProgress = transient.recordedCountdownProgress,
                    recordedSecondsLeft = transient.recordedSecondsLeft,
                    activeLedOptionId = transient.activeLedOptionId,
                    pinGatePurpose = transient.pinGatePurpose,
                    pinError = transient.pinError,
                    pinShakeTrigger = transient.pinShakeTrigger,
                    verifiedVoterId = transient.verifiedVoterId,
                    voterIdError = transient.voterIdError,
                    voterIdShakeTrigger = transient.voterIdShakeTrigger,
                    isLockedScreen = transient.isLockedScreen,
                    showAdminUnlockedMenu = transient.showAdminUnlockedMenu,
                    showExportSheet = transient.showExportSheet,
                    showResetDialog = transient.showResetDialog,
                    showSelfCheckDialog = transient.showSelfCheckDialog,
                    snackbarMessage = transient.snackbarMessage,
                )
            }
                .catch { throwable ->
                    CrashGuard.reportNonFatal(
                        title = "State Recovery Needed",
                        throwable = throwable,
                    )
                    emit(VoteBoxUiState(isLoaded = true))
                }
                .collect { newState ->
                    _uiState.value = newState
                }
        }
    }

    private fun clearTransientVotingLocks() {
        countdownJob?.cancel()
        countdownJob = null
        isSubmittingVote.set(false)
        audioEngine.stopCurrentTone()
        transientState.update {
            it.copy(
                pendingVoteOption = null,
                recordedOption = null,
                recordedCountdownProgress = 1f,
                recordedSecondsLeft = 3,
                activeLedOptionId = null,
                verifiedVoterId = null,
                voterIdError = null,
                isLockedScreen = false,
            )
        }
    }

    private fun buildBallotOptions(
        candidates: List<CandidateEntity>,
    ): List<BallotOption> {
        return candidates.map {
            BallotOption(
                id = it.id,
                name = it.name,
                subtitle = it.subtitle,
                symbol = it.symbol,
                colorHex = it.colorHex,
                photoUrl = it.photoUrl,
                voteCount = it.voteCount.coerceAtLeast(0),
            )
        }
    }

    private fun buildSummary(options: List<BallotOption>): ElectionSummary {
        val safeOptions = options.map { it.copy(voteCount = it.voteCount.coerceAtLeast(0)) }
        val sorted = safeOptions.sortedWith(
            compareByDescending<BallotOption> { it.voteCount }
                .thenBy { it.name.lowercase() },
        )
        val total = sorted.sumOf { it.voteCount.toLong() }.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
        val leading = sorted.maxOfOrNull { it.voteCount } ?: 0
        val leaders = if (leading > 0) sorted.filter { it.voteCount == leading } else emptyList()
        return ElectionSummary(
            sortedOptions = sorted,
            totalVotes = total,
            leadingVoteCount = leading,
            winners = leaders,
            isTie = leaders.size > 1,
        )
    }

    // --- Election Setup Actions ---

    fun updateElectionTitle(title: String) {
        viewModelScope.launch { repository.setElectionTitle(title) }
    }

    fun updateAdminPin(pin: String): Boolean {
        val digitsOnly = pin.filter { it.isDigit() }
        if (!ElectionConfig.isValidPin(digitsOnly)) {
            showMessage("Admin PIN must be exactly 4 numeric digits.")
            return false
        }
        viewModelScope.launch {
            repository.setAdminPin(digitsOnly)
            showMessage("Admin PIN updated.")
        }
        return true
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setConfirmBeforeVote(enabled: Boolean) {
        viewModelScope.launch { repository.setConfirmBeforeVote(enabled) }
    }

    fun setShowLiveTally(enabled: Boolean) {
        viewModelScope.launch { repository.setShowLiveTally(enabled) }
    }

    fun setVoterIdVerificationEnabled(enabled: Boolean) {
        transientState.update { it.copy(verifiedVoterId = null, voterIdError = null) }
        viewModelScope.launch { repository.setVoterIdVerificationEnabled(enabled) }
    }

    fun setAllowedVoterIdsRaw(raw: String) {
        viewModelScope.launch { repository.setAllowedVoterIdsRaw(raw) }
    }

    fun setMaxVotersEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMaxVotersEnabled(enabled) }
    }

    fun setMaxVoters(limit: Int) {
        viewModelScope.launch { repository.setMaxVoters(limit.coerceAtLeast(0)) }
    }

    fun clearUsedVoterIds() {
        transientState.update { it.copy(verifiedVoterId = null, voterIdError = null) }
        viewModelScope.launch {
            repository.clearUsedVoterIds()
            showMessage("Cleared used Voter IDs log.")
        }
    }

    fun verifyAndUnlockVoterId(rawInput: String) {
        val state = _uiState.value
        if (state.isMaxVotersReached) {
            triggerVoterIdError("Polling limit reached. Voting is closed.")
            return
        }
        val normalized = ElectionConfig.normalizeVoterId(rawInput)
        if (normalized.isEmpty()) {
            triggerVoterIdError("Please enter a Voter ID or Roll Number.")
            return
        }

        val allowed = state.config.allowedVoterIds
        if (allowed.isNotEmpty() && normalized !in allowed) {
            triggerVoterIdError("ID \"$normalized\" is not on the allowed voter list.")
            return
        }

        if (normalized in state.config.usedVoterIds) {
            triggerVoterIdError("ID \"$normalized\" has already cast a vote.")
            return
        }

        transientState.update {
            it.copy(
                verifiedVoterId = normalized,
                voterIdError = null,
            )
        }
    }

    fun clearVoterIdError() {
        transientState.update { it.copy(voterIdError = null) }
    }

    fun changeVerifiedVoterId() {
        if (isSubmittingVote.get()) return
        transientState.update {
            it.copy(
                verifiedVoterId = null,
                voterIdError = null,
                pendingVoteOption = null,
                activeLedOptionId = null,
            )
        }
    }

    private fun triggerVoterIdError(message: String) {
        if (_uiState.value.config.soundEnabled) {
            audioEngine.playErrorBeep()
        }
        transientState.update {
            it.copy(
                voterIdError = message,
                voterIdShakeTrigger = it.voterIdShakeTrigger + 1,
            )
        }
    }

    fun toggleDarkLight() {
        val current = _uiState.value.config.themePreference
        val next = when (current) {
            ThemePreference.DARK -> ThemePreference.LIGHT
            else -> ThemePreference.DARK
        }
        viewModelScope.launch { repository.setThemePreference(next) }
    }

    fun testBeepSound() {
        audioEngine.playVoteBeep()
        showMessage("Played Indian EVM confirmation beep.")
    }

    fun loadSampleSlate() {
        viewModelScope.launch {
            if (_uiState.value.config.electionTitle.isBlank()) {
                repository.setElectionTitle(ElectionConfig.DEFAULT_TITLE)
            }
            repository.loadSampleSlate()
            showMessage("Loaded 3 sample candidates.")
        }
    }

    // --- Candidate CRUD ---

    fun openAddCandidateEditor() {
        val nextColorIndex = _uiState.value.candidates.size % DEFAULT_COLOR_CYCLE.size
        transientState.update {
            it.copy(
                candidateEditor = CandidateEditorState(
                    colorHex = DEFAULT_COLOR_CYCLE[nextColorIndex],
                    symbol = DEFAULT_SYMBOL_CYCLE[nextColorIndex % DEFAULT_SYMBOL_CYCLE.size],
                ),
            )
        }
    }

    fun openEditCandidateEditor(candidate: CandidateEntity) {
        transientState.update {
            it.copy(
                candidateEditor = CandidateEditorState(
                    existingId = candidate.id,
                    name = candidate.name,
                    subtitle = candidate.subtitle,
                    symbol = candidate.symbol,
                    colorHex = candidate.colorHex,
                    photoUrl = candidate.photoUrl,
                ),
            )
        }
    }

    fun dismissCandidateEditor() {
        transientState.update { it.copy(candidateEditor = null) }
    }

    fun updateCandidateEditor(transform: (CandidateEditorState) -> CandidateEditorState) {
        transientState.update { state ->
            state.copy(candidateEditor = state.candidateEditor?.let(transform))
        }
    }

    fun saveCandidateEditor() {
        val editor = transientState.value.candidateEditor ?: return
        val trimmedName = editor.name.trim()
        if (trimmedName.isEmpty()) {
            transientState.update {
                it.copy(
                    candidateEditor = editor.copy(nameError = "Candidate name cannot be empty."),
                )
            }
            return
        }

        val existing = _uiState.value.candidates.firstOrNull { it.id == editor.existingId }
        transientState.update { it.copy(candidateEditor = null) }

        viewModelScope.launch {
            if (existing == null) {
                repository.addCandidate(
                    name = trimmedName,
                    subtitle = editor.subtitle,
                    symbol = editor.symbol,
                    colorHex = editor.colorHex,
                    photoUrl = editor.photoUrl,
                )
                showMessage("Added $trimmedName.")
            } else {
                repository.updateCandidate(
                    existing.copy(
                        name = trimmedName,
                        subtitle = editor.subtitle.trim(),
                        symbol = editor.symbol,
                        colorHex = editor.colorHex,
                        photoUrl = editor.photoUrl.trim(),
                    ),
                )
                showMessage("Updated $trimmedName.")
            }
        }
    }

    fun deleteCandidate(candidate: CandidateEntity) {
        viewModelScope.launch {
            repository.deleteCandidate(candidate.id)
            showMessage("Removed ${candidate.name}.")
        }
    }

    fun moveCandidateUp(index: Int) {
        val list = _uiState.value.candidates
        if (index <= 0 || index >= list.size) return
        viewModelScope.launch {
            repository.swapCandidateOrder(list[index], list[index - 1])
        }
    }

    fun moveCandidateDown(index: Int) {
        val list = _uiState.value.candidates
        if (index < 0 || index >= list.lastIndex) return
        viewModelScope.launch {
            repository.swapCandidateOrder(list[index], list[index + 1])
        }
    }

    // --- Navigation & Hard Kiosk Lock ---

    fun startVotingMode() {
        val state = _uiState.value
        when {
            state.config.electionTitle.isBlank() -> {
                showMessage("Enter an election title before starting.")
            }

            state.candidates.size < 2 -> {
                showMessage("Add at least 2 candidates to start voting.")
            }

            !ElectionConfig.isValidPin(state.config.adminPin) -> {
                showMessage("Set a valid 4-digit numeric Admin PIN.")
            }

            !state.hasValidMaxVoters -> {
                showMessage("Enter a positive Max Voters Limit or turn the limit off.")
            }

            else -> {
                clearTransientVotingLocks()
                viewModelScope.launch {
                    repository.setActiveMode(AppMode.VOTING)
                }
            }
        }
    }

    fun resumeVotingFromResults() {
        val state = _uiState.value
        if (state.candidates.size < 2) {
            showMessage("Add at least 2 candidates to resume voting.")
            clearTransientVotingLocks()
            viewModelScope.launch { repository.setActiveMode(AppMode.SETUP) }
            return
        }
        clearTransientVotingLocks()
        viewModelScope.launch {
            repository.setActiveMode(AppMode.VOTING)
        }
    }

    fun returnToSetupFromResults() {
        clearTransientVotingLocks()
        viewModelScope.launch { repository.setActiveMode(AppMode.SETUP) }
    }

    fun requestPinUnlockFromVoting(fromBackButton: Boolean = false) {
        if (isSubmittingVote.get() || transientState.value.recordedOption != null) return
        if (fromBackButton) {
            // Hard kiosk lock: keep voter strictly on the ballot and display a brief warning
            transientState.update {
                it.copy(snackbarMessage = "Voting is locked! Enter Admin PIN to exit.")
            }
            return
        }
        transientState.update {
            it.copy(
                pinGatePurpose = PinGatePurpose.UnlockFromVoting,
                pinError = null,
            )
        }
    }

    fun requestResultsFromSetup() {
        transientState.update {
            it.copy(
                pinGatePurpose = PinGatePurpose.OpenResultsFromSetup,
                pinError = null,
            )
        }
    }

    fun dismissPinGate() {
        transientState.update { it.copy(pinGatePurpose = null, pinError = null) }
    }

    fun submitAdminPin(enteredPin: String) {
        val state = _uiState.value
        val purpose = transientState.value.pinGatePurpose ?: return

        if (enteredPin != state.config.adminPin) {
            if (state.config.soundEnabled) {
                audioEngine.playErrorBeep()
            }
            transientState.update {
                it.copy(
                    pinError = "Incorrect PIN. Please try again.",
                    pinShakeTrigger = it.pinShakeTrigger + 1,
                )
            }
            return
        }

        when (purpose) {
            PinGatePurpose.UnlockFromVoting -> {
                transientState.update {
                    it.copy(
                        pinGatePurpose = null,
                        pinError = null,
                        showAdminUnlockedMenu = true,
                    )
                }
            }

            PinGatePurpose.OpenResultsFromSetup -> {
                transientState.update { it.copy(pinGatePurpose = null, pinError = null) }
                clearTransientVotingLocks()
                viewModelScope.launch { repository.setActiveMode(AppMode.RESULTS) }
            }
        }
    }

    fun dismissAdminUnlockedMenu() {
        transientState.update { it.copy(showAdminUnlockedMenu = false) }
    }

    fun adminJumpToSetup() {
        transientState.update { it.copy(showAdminUnlockedMenu = false) }
        clearTransientVotingLocks()
        viewModelScope.launch { repository.setActiveMode(AppMode.SETUP) }
    }

    fun adminJumpToResults() {
        transientState.update { it.copy(showAdminUnlockedMenu = false) }
        clearTransientVotingLocks()
        viewModelScope.launch { repository.setActiveMode(AppMode.RESULTS) }
    }

    fun openSelfCheckDialog() {
        transientState.update {
            it.copy(
                showAdminUnlockedMenu = false,
                showSelfCheckDialog = true,
            )
        }
    }

    fun dismissSelfCheckDialog() {
        transientState.update { it.copy(showSelfCheckDialog = false) }
    }

    fun performFactoryWipe() {
        transientState.update {
            it.copy(
                showSelfCheckDialog = false,
                showResetDialog = false,
                showAdminUnlockedMenu = false,
            )
        }
        clearTransientVotingLocks()
        viewModelScope.launch(coroutineErrorHandler) {
            repository.factoryWipeAll()
            showMessage("Storage wiped cleanly. Ready for fresh setup.")
        }
    }

    fun performSafeResetStateOnly(onComplete: () -> Unit = {}) {
        transientState.update { TransientState() }
        clearTransientVotingLocks()
        viewModelScope.launch(coroutineErrorHandler) {
            repository.safeResetStateOnly()
            onComplete()
            showMessage("Cleared votebox_state_v1 and recovered safely.")
        }
    }

    // --- Voting Flow (Mutex-Guarded) ---

    fun onVoteButtonTapped(option: BallotOption) {
        val state = _uiState.value
        if (state.isLockedScreen ||
            state.recordedOption != null ||
            state.pendingVoteOption != null ||
            isSubmittingVote.get()
        ) {
            return
        }
        if (state.isMaxVotersReached) {
            showMessage("Voting complete — maximum voter limit reached.")
            return
        }

        if (state.config.confirmBeforeVote) {
            transientState.update {
                it.copy(
                    pendingVoteOption = option,
                    activeLedOptionId = option.id,
                    isLockedScreen = true,
                )
            }
        } else {
            if (!isSubmittingVote.compareAndSet(false, true)) return
            transientState.update {
                it.copy(
                    activeLedOptionId = option.id,
                    isLockedScreen = true,
                )
            }
            commitVoteLocked(option)
        }
    }

    fun cancelPendingVote() {
        if (isSubmittingVote.get()) return
        transientState.update {
            it.copy(
                pendingVoteOption = null,
                activeLedOptionId = null,
                isLockedScreen = false,
            )
        }
    }

    fun confirmPendingVote() {
        val option = transientState.value.pendingVoteOption ?: return
        if (!isSubmittingVote.compareAndSet(false, true)) return
        transientState.update { it.copy(pendingVoteOption = null) }
        commitVoteLocked(option)
    }

    private fun commitVoteLocked(option: BallotOption) {
        val currentState = _uiState.value
        val currentVoterId = currentState.verifiedVoterId
        val voterIdToMark = if (currentState.config.voterIdVerificationEnabled) currentVoterId else null

        viewModelScope.launch {
            val result = repository.castVote(
                candidateId = option.id,
                voterId = voterIdToMark,
            )

            if (result.isFailure) {
                isSubmittingVote.set(false)
                transientState.update {
                    it.copy(
                        activeLedOptionId = null,
                        isLockedScreen = false,
                        snackbarMessage = "Could not record vote. Please try again.",
                    )
                }
                return@launch
            }

            if (currentState.config.soundEnabled) {
                audioEngine.playVoteBeep()
            }

            countdownJob?.cancel()

            // Immediately transition to full-screen Completion Freeze on the final allowed vote
            val effectiveLimit = currentState.config.effectiveMaxVoters
            val reachedLimitNow = effectiveLimit > 0 && (currentState.summary.totalVotes + 1) >= effectiveLimit
            if (reachedLimitNow) {
                isSubmittingVote.set(false)
                transientState.update {
                    it.copy(
                        verifiedVoterId = null,
                        voterIdError = null,
                        recordedOption = null,
                        activeLedOptionId = null,
                        isLockedScreen = false,
                        recordedCountdownProgress = 1f,
                        recordedSecondsLeft = 3,
                        snackbarMessage = "Final vote recorded! Voting limit reached.",
                    )
                }
                return@launch
            }

            transientState.update {
                it.copy(
                    verifiedVoterId = null,
                    voterIdError = null,
                    recordedOption = option,
                    activeLedOptionId = option.id,
                    isLockedScreen = true,
                    recordedCountdownProgress = 1f,
                    recordedSecondsLeft = 3,
                )
            }

            countdownJob = viewModelScope.launch {
                try {
                    val totalMs = 3000L
                    val stepMs = 40L
                    var elapsed = 0L
                    while (elapsed < totalMs) {
                        delay(stepMs)
                        elapsed = (elapsed + stepMs).coerceAtMost(totalMs)
                        val remainingMs = totalMs - elapsed
                        val progress = remainingMs.toFloat() / totalMs.toFloat()
                        val secsLeft = ceil(remainingMs / 1000.0).toInt().coerceIn(0, 3)
                        transientState.update {
                            it.copy(
                                recordedCountdownProgress = progress,
                                recordedSecondsLeft = secsLeft,
                            )
                        }
                    }
                } finally {
                    isSubmittingVote.set(false)
                    transientState.update {
                        it.copy(
                            recordedOption = null,
                            activeLedOptionId = null,
                            isLockedScreen = false,
                            recordedCountdownProgress = 1f,
                            recordedSecondsLeft = 3,
                        )
                    }
                }
            }
        }
    }

    // --- Export & Reset ---

    fun openExportSheet() {
        transientState.update { it.copy(showExportSheet = true) }
    }

    fun dismissExportSheet() {
        transientState.update { it.copy(showExportSheet = false) }
    }

    fun openResetDialog() {
        transientState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        transientState.update { it.copy(showResetDialog = false) }
    }

    fun resetVotesKeepCandidates() {
        transientState.update { it.copy(showResetDialog = false) }
        clearTransientVotingLocks()
        viewModelScope.launch {
            repository.resetVotesOnly()
            showMessage("All vote counts and voter ID logs reset to zero.")
        }
    }

    fun resetAndStartNewElection() {
        transientState.update { it.copy(showResetDialog = false) }
        clearTransientVotingLocks()
        viewModelScope.launch {
            repository.startNewElection()
            showMessage("Cleared election data for a new poll.")
        }
    }

    fun showMessage(message: String) {
        transientState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        transientState.update { it.copy(snackbarMessage = null) }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        audioEngine.release()
        super.onCleared()
    }

    companion object {
        private val DEFAULT_COLOR_CYCLE = listOf(
            0xFF4F46E5, // Royal Indigo
            0xFF10B981, // Fresh Emerald
            0xFFFF6B6B, // Coral
            0xFFF59E0B, // Sunny Amber
            0xFF8B5CF6, // Soft Violet
            0xFF06B6D4, // Aqua Teal
        )
        private val DEFAULT_SYMBOL_CYCLE = listOf("🌟", "🚀", "🌿", "⚡", "🏛️", "🔥")
    }
}

class VoteBoxViewModelFactory(
    private val repository: VoteBoxRepository,
    private val audioEngine: EvmAudioEngine,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VoteBoxViewModel::class.java)) {
            return VoteBoxViewModel(repository, audioEngine) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
