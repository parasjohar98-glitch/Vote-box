package com.example.viewmodel

import com.example.data.AppMode
import com.example.data.CandidateEntity
import com.example.data.ElectionConfig
import com.example.data.ThemePreference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val NOTA_OPTION_ID = -1L
const val NOTA_COLOR_HEX = 0xFF64748B
const val NOTA_SYMBOL = "🚫"

data class BallotOption(
    val id: Long,
    val name: String,
    val subtitle: String,
    val symbol: String,
    val colorHex: Long,
    val photoUrl: String = "",
    val voteCount: Int = 0,
    val isNota: Boolean = false,
)

data class ElectionSummary(
    val sortedOptions: List<BallotOption>,
    val totalVotes: Int,
    val leadingVoteCount: Int,
    val winners: List<BallotOption>,
    val isTie: Boolean,
)

sealed interface PinGatePurpose {
    data object UnlockFromVoting : PinGatePurpose
    data object OpenResultsFromSetup : PinGatePurpose
}

data class CandidateEditorState(
    val existingId: Long? = null,
    val name: String = "",
    val subtitle: String = "",
    val symbol: String = "🌟",
    val colorHex: Long = 0xFF4F46E5,
    val photoUrl: String = "",
    val nameError: String? = null,
)

data class VoteBoxUiState(
    val isLoaded: Boolean = false,
    val config: ElectionConfig = ElectionConfig(),
    val candidates: List<CandidateEntity> = emptyList(),
    val ballotOptions: List<BallotOption> = emptyList(),
    val summary: ElectionSummary = ElectionSummary(
        sortedOptions = emptyList(),
        totalVotes = 0,
        leadingVoteCount = 0,
        winners = emptyList(),
        isTie = false,
    ),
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
) {
    val activeMode: AppMode get() = config.activeMode
    val hasValidMaxVoters: Boolean
        get() = !config.maxVotersEnabled || config.maxVoters > 0
    val canStartVoting: Boolean
        get() = candidates.size >= 2 &&
            config.electionTitle.isNotBlank() &&
            ElectionConfig.isValidPin(config.adminPin) &&
            hasValidMaxVoters
    val themePreference: ThemePreference get() = config.themePreference
    val isMaxVotersReached: Boolean
        get() = config.effectiveMaxVoters > 0 && summary.totalVotes >= config.effectiveMaxVoters
    val showCompletionFreeze: Boolean
        get() = isMaxVotersReached && recordedOption == null
    val isVoterIdGateVisible: Boolean
        get() = config.voterIdVerificationEnabled &&
            verifiedVoterId == null &&
            recordedOption == null &&
            !isMaxVotersReached
}

object ResultsExporter {

    fun buildTextSummary(
        electionTitle: String,
        summary: ElectionSummary,
    ): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val sb = StringBuilder()
        sb.appendLine("========================================")
        sb.appendLine("VOTEBOX ELECTION RESULTS")
        sb.appendLine("========================================")
        sb.appendLine("Election: ${electionTitle.ifBlank { "Untitled Election" }}")
        sb.appendLine("Exported: $timestamp")
        sb.appendLine("Total Votes Cast: ${summary.totalVotes}")
        sb.appendLine()

        if (summary.totalVotes > 0) {
            if (summary.isTie) {
                val names = summary.winners.joinToString(", ") { it.name }
                sb.appendLine("Outcome: TIE ($names — ${summary.leadingVoteCount} votes each)")
            } else if (summary.winners.isNotEmpty()) {
                val w = summary.winners.first()
                sb.appendLine("Winner: ${w.name} (${w.voteCount} votes)")
            }
            sb.appendLine()
        }

        sb.appendLine("Breakdown:")
        summary.sortedOptions.forEachIndexed { idx, opt ->
            val pct = if (summary.totalVotes > 0) {
                (opt.voteCount.toFloat() / summary.totalVotes.toFloat()) * 100f
            } else {
                0f
            }
            val rolePart = if (opt.subtitle.isNotBlank()) " (${opt.subtitle})" else ""
            sb.appendLine(
                String.format(
                    Locale.US,
                    "%d. %s%s — %d votes (%.1f%%)",
                    idx + 1,
                    opt.name,
                    rolePart,
                    opt.voteCount,
                    pct,
                ),
            )
        }
        sb.appendLine("========================================")
        return sb.toString().trimEnd()
    }

    fun buildCsvSummary(
        electionTitle: String,
        summary: ElectionSummary,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Rank,Election,Candidate,Party_or_Subtitle,Type,Votes,Percentage")
        summary.sortedOptions.forEachIndexed { idx, opt ->
            val pct = if (summary.totalVotes > 0) {
                (opt.voteCount.toFloat() / summary.totalVotes.toFloat()) * 100f
            } else {
                0f
            }
            val type = if (opt.isNota) "NOTA" else "Candidate"
            sb.appendLine(
                listOf(
                    (idx + 1).toString(),
                    escapeCsv(electionTitle.ifBlank { "Untitled Election" }),
                    escapeCsv(opt.name),
                    escapeCsv(opt.subtitle),
                    type,
                    opt.voteCount.toString(),
                    String.format(Locale.US, "%.1f%%", pct),
                ).joinToString(","),
            )
        }
        return sb.toString().trimEnd()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }
}
