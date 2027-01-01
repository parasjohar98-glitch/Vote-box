package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class VoteBoxRepository(
    private val candidateDao: CandidateDao,
    private val configStore: ElectionConfigStore,
) {
    val candidatesFlow: Flow<List<CandidateEntity>> = candidateDao.observeAll()
        .catch { emit(emptyList()) }
        .map { list ->
            list.map { c ->
                c.copy(
                    name = c.name.ifBlank { "Option #${c.id}" },
                    voteCount = c.voteCount.coerceAtLeast(0),
                )
            }
        }
    val configFlow: Flow<ElectionConfig> = configStore.configFlow

    suspend fun addCandidate(
        name: String,
        subtitle: String,
        symbol: String,
        colorHex: Long,
        photoUrl: String,
    ) {
        val nextOrder = candidateDao.getMaxDisplayOrder() + 1
        candidateDao.insert(
            CandidateEntity(
                name = name.trim(),
                subtitle = subtitle.trim(),
                symbol = symbol,
                colorHex = colorHex,
                photoUrl = photoUrl.trim(),
                displayOrder = nextOrder,
            ),
        )
    }

    suspend fun updateCandidate(candidate: CandidateEntity) {
        candidateDao.update(candidate)
    }

    suspend fun deleteCandidate(id: Long) {
        candidateDao.deleteById(id)
    }

    suspend fun swapCandidateOrder(first: CandidateEntity, second: CandidateEntity) {
        candidateDao.updateAll(
            listOf(
                first.copy(displayOrder = second.displayOrder),
                second.copy(displayOrder = first.displayOrder),
            ),
        )
    }

    suspend fun loadSampleSlate() {
        val startOrder = candidateDao.getMaxDisplayOrder() + 1
        val samples = listOf(
            CandidateEntity(
                name = "Maya Patel",
                subtitle = "Forward Campus Alliance",
                symbol = "🌟",
                colorHex = 0xFF4F46E5,
                displayOrder = startOrder,
            ),
            CandidateEntity(
                name = "Jordan Brooks",
                subtitle = "Student Voices Coalition",
                symbol = "🚀",
                colorHex = 0xFF10B981,
                displayOrder = startOrder + 1,
            ),
            CandidateEntity(
                name = "Elena Chen",
                subtitle = "Green Future Initiative",
                symbol = "🌿",
                colorHex = 0xFFFF6B6B,
                displayOrder = startOrder + 2,
            ),
        )
        candidateDao.insertAll(samples)
    }

    suspend fun castVote(
        candidateId: Long,
        isNota: Boolean,
        voterId: String? = null,
    ): Result<Unit> = runCatching {
        if (isNota) {
            configStore.incrementNotaVote()
        } else {
            candidateDao.incrementVote(candidateId)
        }
        // Only mark the Voter ID as used after the vote increment has succeeded
        if (!voterId.isNullOrBlank()) {
            configStore.markVoterIdUsed(voterId)
        }
    }

    suspend fun resetVotesOnly() {
        candidateDao.resetAllVotes()
        configStore.resetNotaVotes()
        configStore.clearUsedVoterIds()
    }

    suspend fun startNewElection() {
        candidateDao.deleteAll()
        configStore.resetForNewElection()
    }

    suspend fun factoryWipeAll() {
        runCatching { candidateDao.deleteAll() }
        configStore.safeResetStateOnly()
    }

    suspend fun safeResetStateOnly() {
        configStore.safeResetStateOnly()
    }

    suspend fun setElectionTitle(title: String) = configStore.setElectionTitle(title)
    suspend fun setAdminPin(pin: String) = configStore.setAdminPin(pin)
    suspend fun setSoundEnabled(enabled: Boolean) = configStore.setSoundEnabled(enabled)
    suspend fun setIncludeNota(enabled: Boolean) = configStore.setIncludeNota(enabled)
    suspend fun setConfirmBeforeVote(enabled: Boolean) = configStore.setConfirmBeforeVote(enabled)
    suspend fun setShowLiveTally(enabled: Boolean) = configStore.setShowLiveTally(enabled)
    suspend fun setVoterIdVerificationEnabled(enabled: Boolean) =
        configStore.setVoterIdVerificationEnabled(enabled)
    suspend fun setAllowedVoterIdsRaw(raw: String) = configStore.setAllowedVoterIdsRaw(raw)
    suspend fun setMaxVotersEnabled(enabled: Boolean) = configStore.setMaxVotersEnabled(enabled)
    suspend fun setMaxVoters(limit: Int) = configStore.setMaxVoters(limit)
    suspend fun clearUsedVoterIds() = configStore.clearUsedVoterIds()
    suspend fun setThemePreference(preference: ThemePreference) = configStore.setThemePreference(preference)
    suspend fun setActiveMode(mode: AppMode) = configStore.setActiveMode(mode)
}
