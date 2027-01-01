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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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
        val showAdminUnlockedMenu: Boolean = false,
        val showExportSheet: Boolean = false,
        val showResetDialog: Boolean = false,
        val snackbarMessage: String? = null,
    )

    private val transientState = MutableStateFlow(TransientState())
    private val _uiState = MutableStateFlow(VoteBoxUiState())
    val uiState: StateFlow<VoteBoxUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var ledResetJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                repository.configFlow,
                repository.candidatesFlow,
                transientState,
            ) { config, candidates, transient ->
                val options = buildBallotOptions(candidates, config)
                val summary = buildSummary(options)
                VoteBoxUiState(
                    isLoaded = true,
                    config = config,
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
                    showAdminUnlockedMenu = transient.showAdminUnlockedMenu,
                    showExportSheet = transient.showExportSheet,
                    showResetDialog = transient.showResetDialog,
                    snackbarMessage = transient.snackbarMessage,
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun buildBallotOptions(
        candidates: List<CandidateEntity>,
        config: ElectionConfig,
    ): List<BallotOption> {
        val list = candidates.map {
            BallotOption(
                id = it.id,
                name = it.name,
                subtitle = it.subtitle,
                symbol = it.symbol,
                colorHex = it.colorHex,
                photoUrl = it.photoUrl,
                voteCount = it.voteCount,
                isNota = false,
            )
        }.toMutableList()

        if (config.includeNota) {
            list.add(
                BallotOption(
                    id = NOTA_OPTION_ID,
                    name = "None of the Above",
                    subtitle = "NOTA — Abstain from selecting a candidate",
                    symbol = NOTA_SYMBOL,
                    colorHex = NOTA_COLOR_HEX,
                    voteCount = config.notaVoteCount,
                    isNota = true,
                ),
            )
        }
        return list
    }

    private fun buildSummary(options: List<BallotOption>): ElectionSummary {
        val sorted = options.sortedWith(
            compareByDescending<BallotOption> { it.voteCount }
                .thenBy { it.isNota }
                .thenBy { it.name.lowercase() },
        )
        val total = sorted.sumOf { it.voteCount }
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
        if (digitsOnly.length != 4) {
            showMessage("Admin PIN must be exactly 4 digits.")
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

    fun setIncludeNota(enabled: Boolean) {
        viewModelScope.launch { repository.setIncludeNota(enabled) }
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

    fun clearUsedVoterIds() {
        transientState.update { it.copy(verifiedVoterId = null, voterIdError = null) }
        viewModelScope.launch {
            repository.clearUsedVoterIds()
            showMessage("Cleared used Voter IDs log.")
        }
    }

    fun verifyAndUnlockVoterId(rawInput: String) {
        val state = _uiState.value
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

    fun cycleThemePreference() {
        val current = _uiState.value.config.themePreference
        val next = when (current) {
            ThemePreference.SYSTEM -> ThemePreference.DARK
            ThemePreference.DARK -> ThemePreference.LIGHT
            ThemePreference.LIGHT -> ThemePreference.SYSTEM
        }
        viewModelScope.launch { repository.setThemePreference(next) }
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
        showMessage("Played confirmation beep.")
    }

    fun loadSampleSlate() {
        viewModelScope.launch {
            if (_uiState.value.config.electionTitle.isBlank()) {
                repository.setElectionTitle("Student Council President 2027")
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

    // --- Navigation & Kiosk Lock ---

    fun startVotingMode() {
        val state = _uiState.value
        if (state.config.electionTitle.isBlank()) {
            showMessage("Enter an election title before starting.")
            return
        }
        if (state.candidates.size < 2) {
            showMessage("Add at least 2 candidates to start voting.")
            return
        }
        viewModelScope.launch {
            transientState.update { it.copy(verifiedVoterId = null, voterIdError = null) }
            repository.setActiveMode(AppMode.VOTING)
        }
    }

    fun resumeVotingFromResults() {
        val state = _uiState.value
        if (state.candidates.size < 2) {
            showMessage("Add at least 2 candidates to resume voting.")
            viewModelScope.launch { repository.setActiveMode(AppMode.SETUP) }
            return
        }
        viewModelScope.launch {
            transientState.update { it.copy(verifiedVoterId = null, voterIdError = null) }
            repository.setActiveMode(AppMode.VOTING)
        }
    }

    fun returnToSetupFromResults() {
        viewModelScope.launch { repository.setActiveMode(AppMode.SETUP) }
    }

    fun requestPinUnlockFromVoting() {
        if (transientState.value.recordedOption != null) return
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

        // PIN valid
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
                viewModelScope.launch { repository.setActiveMode(AppMode.RESULTS) }
            }
        }
    }

    fun dismissAdminUnlockedMenu() {
        transientState.update { it.copy(showAdminUnlockedMenu = false) }
    }

    fun adminJumpToSetup() {
        transientState.update { it.copy(showAdminUnlockedMenu = false) }
        viewModelScope.launch { repository.setActiveMode(AppMode.SETUP) }
    }

    fun adminJumpToResults() {
        transientState.update { it.copy(showAdminUnlockedMenu = false) }
        viewModelScope.launch { repository.setActiveMode(AppMode.RESULTS) }
    }

    // --- Voting Flow ---

    fun onVoteButtonTapped(option: BallotOption) {
        if (transientState.value.recordedOption != null || transientState.value.pendingVoteOption != null) {
            return
        }

        // Light up tactile hardware LED on the pressed row
        ledResetJob?.cancel()
        transientState.update { it.copy(activeLedOptionId = option.id) }

        val config = _uiState.value.config
        if (config.confirmBeforeVote) {
            transientState.update { it.copy(pendingVoteOption = option) }
        } else {
            commitVote(option)
        }
    }

    fun cancelPendingVote() {
        transientState.update {
            it.copy(
                pendingVoteOption = null,
                activeLedOptionId = null,
            )
        }
    }

    fun confirmPendingVote() {
        val option = transientState.value.pendingVoteOption ?: return
        transientState.update { it.copy(pendingVoteOption = null) }
        commitVote(option)
    }

    private fun commitVote(option: BallotOption) {
        val currentVoterId = transientState.value.verifiedVoterId
        if (_uiState.value.config.soundEnabled) {
            audioEngine.playVoteBeep()
        }

        viewModelScope.launch {
            repository.castVote(
                candidateId = option.id,
                isNota = option.isNota,
                voterId = if (_uiState.value.config.voterIdVerificationEnabled) currentVoterId else null,
            )
        }

        countdownJob?.cancel()
        transientState.update {
            it.copy(
                verifiedVoterId = null,
                voterIdError = null,
                recordedOption = option,
                activeLedOptionId = option.id,
                recordedCountdownProgress = 1f,
                recordedSecondsLeft = 3,
            )
        }

        countdownJob = viewModelScope.launch {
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
            transientState.update {
                it.copy(
                    recordedOption = null,
                    activeLedOptionId = null,
                    recordedCountdownProgress = 1f,
                    recordedSecondsLeft = 3,
                )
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
        viewModelScope.launch {
            repository.resetVotesOnly()
            showMessage("All vote counts reset to zero.")
        }
    }

    fun resetAndStartNewElection() {
        transientState.update { it.copy(showResetDialog = false) }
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

    companion object {
        private val DEFAULT_COLOR_CYCLE = listOf(
            0xFF2563EB,
            0xFF059669,
            0xFF7C3AED,
            0xFFD97706,
            0xFFDC2626,
            0xFF0891B2,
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
