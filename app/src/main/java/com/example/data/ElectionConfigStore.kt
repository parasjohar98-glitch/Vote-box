package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.safety.CrashGuard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.voteBoxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "votebox_state_v1",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

enum class AppMode {
    SETUP,
    VOTING,
    RESULTS,
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class ElectionConfig(
    val electionTitle: String = "Student Council President 2027",
    val adminPin: String = "1234",
    val soundEnabled: Boolean = true,
    val includeNota: Boolean = true,
    val confirmBeforeVote: Boolean = true,
    val showLiveTally: Boolean = true,
    val voterIdVerificationEnabled: Boolean = false,
    val allowedVoterIdsRaw: String = "",
    val usedVoterIds: Set<String> = emptySet(),
    val maxVotersEnabled: Boolean = false,
    val maxVoters: Int = 0,
    val notaVoteCount: Int = 0,
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val activeMode: AppMode = AppMode.SETUP,
) {
    /** Normalized uppercase set of allowed Voter IDs parsed from comma/newline separated text. */
    val allowedVoterIds: Set<String>
        get() = parseVoterIds(allowedVoterIdsRaw)

    /** Effective positive limit when Max Voters Limit toggle is active. */
    val effectiveMaxVoters: Int
        get() = if (maxVotersEnabled && maxVoters > 0) maxVoters else 0

    companion object {
        const val DEFAULT_PIN = "1234"
        const val DEFAULT_TITLE = "Student Council President 2027"

        fun normalizeVoterId(raw: String): String = raw.trim().uppercase()

        fun isValidPin(raw: String): Boolean = raw.length == 4 && raw.all { it.isDigit() }

        fun parseVoterIds(raw: String): Set<String> = raw
            .split(',', '\n', '\r', ';')
            .map { normalizeVoterId(it) }
            .filter { it.isNotEmpty() }
            .toSet()
    }
}

class ElectionConfigStore(private val context: Context) {

    private object Keys {
        val ELECTION_TITLE = stringPreferencesKey("election_title")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val INCLUDE_NOTA = booleanPreferencesKey("include_nota")
        val CONFIRM_BEFORE_VOTE = booleanPreferencesKey("confirm_before_vote")
        val SHOW_LIVE_TALLY = booleanPreferencesKey("show_live_tally")
        val VOTER_ID_ENABLED = booleanPreferencesKey("voter_id_verification_enabled")
        val ALLOWED_VOTER_IDS_RAW = stringPreferencesKey("allowed_voter_ids_raw")
        val USED_VOTER_IDS = stringSetPreferencesKey("used_voter_ids")
        val MAX_VOTERS_ENABLED = booleanPreferencesKey("max_voters_enabled")
        val MAX_VOTERS = intPreferencesKey("max_voters")
        val NOTA_VOTE_COUNT = intPreferencesKey("nota_vote_count")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val ACTIVE_MODE = stringPreferencesKey("active_mode")
    }

    // Schema-safe DataStore flow that quarantines/recovers from corrupted preferences or invalid fields
    val configFlow: Flow<ElectionConfig> = context.voteBoxDataStore.data
        .catch {
            // Fall back to safe defaults without crashing launch
            emit(emptyPreferences())
        }
        .map { prefs ->
            sanitizePreferences(prefs)
        }

    private fun sanitizePreferences(prefs: Preferences): ElectionConfig {
        val rawTheme = runCatching { prefs[Keys.THEME_PREFERENCE] }.getOrNull()
            ?: ThemePreference.LIGHT.name
        val themePref = runCatching { ThemePreference.valueOf(rawTheme) }
            .getOrDefault(ThemePreference.LIGHT)

        val rawMode = runCatching { prefs[Keys.ACTIVE_MODE] }.getOrNull()
            ?: AppMode.SETUP.name
        val mode = runCatching { AppMode.valueOf(rawMode) }
            .getOrDefault(AppMode.SETUP)

        val rawPin = runCatching { prefs[Keys.ADMIN_PIN] }.getOrNull() ?: ElectionConfig.DEFAULT_PIN
        val safePin = if (ElectionConfig.isValidPin(rawPin)) rawPin else ElectionConfig.DEFAULT_PIN

        val rawNotaCount = runCatching { prefs[Keys.NOTA_VOTE_COUNT] }.getOrNull() ?: 0
        val rawMaxVoters = runCatching { prefs[Keys.MAX_VOTERS] }.getOrNull() ?: 0
        val safeNota = if (rawNotaCount >= 0) rawNotaCount else 0
        val safeMaxVoters = if (rawMaxVoters >= 0) rawMaxVoters else 0

        val safeUsedIds = runCatching { prefs[Keys.USED_VOTER_IDS] }.getOrNull()
            ?.mapNotNull { id ->
                val norm = ElectionConfig.normalizeVoterId(id)
                norm.takeIf { it.isNotEmpty() }
            }
            ?.toSet()
            ?: emptySet()

        return ElectionConfig(
            electionTitle = runCatching { prefs[Keys.ELECTION_TITLE] }.getOrNull()
                ?: ElectionConfig.DEFAULT_TITLE,
            adminPin = safePin,
            soundEnabled = runCatching { prefs[Keys.SOUND_ENABLED] }.getOrNull() ?: true,
            includeNota = runCatching { prefs[Keys.INCLUDE_NOTA] }.getOrNull() ?: true,
            confirmBeforeVote = runCatching { prefs[Keys.CONFIRM_BEFORE_VOTE] }.getOrNull() ?: true,
            showLiveTally = runCatching { prefs[Keys.SHOW_LIVE_TALLY] }.getOrNull() ?: true,
            voterIdVerificationEnabled = runCatching { prefs[Keys.VOTER_ID_ENABLED] }.getOrNull() ?: false,
            allowedVoterIdsRaw = runCatching { prefs[Keys.ALLOWED_VOTER_IDS_RAW] }.getOrNull() ?: "",
            usedVoterIds = safeUsedIds,
            maxVotersEnabled = runCatching { prefs[Keys.MAX_VOTERS_ENABLED] }.getOrNull()
                ?: (safeMaxVoters > 0),
            maxVoters = safeMaxVoters,
            notaVoteCount = safeNota,
            themePreference = themePref,
            activeMode = mode,
        )
    }

    private suspend fun safeEdit(transform: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        runCatching {
            context.voteBoxDataStore.edit(transform)
        }
    }

    suspend fun setElectionTitle(title: String) = safeEdit { it[Keys.ELECTION_TITLE] = title }

    suspend fun setAdminPin(pin: String) {
        if (!ElectionConfig.isValidPin(pin)) return
        safeEdit { it[Keys.ADMIN_PIN] = pin }
    }

    suspend fun setSoundEnabled(enabled: Boolean) = safeEdit { it[Keys.SOUND_ENABLED] = enabled }

    suspend fun setIncludeNota(enabled: Boolean) = safeEdit { it[Keys.INCLUDE_NOTA] = enabled }

    suspend fun setConfirmBeforeVote(enabled: Boolean) = safeEdit { it[Keys.CONFIRM_BEFORE_VOTE] = enabled }

    suspend fun setShowLiveTally(enabled: Boolean) = safeEdit { it[Keys.SHOW_LIVE_TALLY] = enabled }

    suspend fun setVoterIdVerificationEnabled(enabled: Boolean) =
        safeEdit { it[Keys.VOTER_ID_ENABLED] = enabled }

    suspend fun setAllowedVoterIdsRaw(raw: String) = safeEdit { it[Keys.ALLOWED_VOTER_IDS_RAW] = raw }

    suspend fun markVoterIdUsed(voterId: String) {
        val normalized = ElectionConfig.normalizeVoterId(voterId)
        if (normalized.isEmpty()) return
        safeEdit { prefs ->
            val current = runCatching { prefs[Keys.USED_VOTER_IDS] }.getOrNull() ?: emptySet()
            prefs[Keys.USED_VOTER_IDS] = current + normalized
        }
    }

    suspend fun setMaxVotersEnabled(enabled: Boolean) = safeEdit { it[Keys.MAX_VOTERS_ENABLED] = enabled }

    suspend fun setMaxVoters(limit: Int) = safeEdit { it[Keys.MAX_VOTERS] = limit.coerceAtLeast(0) }

    suspend fun clearUsedVoterIds() = safeEdit { it[Keys.USED_VOTER_IDS] = emptySet() }

    suspend fun incrementNotaVote() = safeEdit { prefs ->
        val safePrev = (runCatching { prefs[Keys.NOTA_VOTE_COUNT] }.getOrNull() ?: 0).coerceAtLeast(0)
        prefs[Keys.NOTA_VOTE_COUNT] = safePrev + 1
    }

    suspend fun resetNotaVotes() = safeEdit { it[Keys.NOTA_VOTE_COUNT] = 0 }

    suspend fun setThemePreference(preference: ThemePreference) =
        safeEdit { it[Keys.THEME_PREFERENCE] = preference.name }

    suspend fun setActiveMode(mode: AppMode) = safeEdit { it[Keys.ACTIVE_MODE] = mode.name }

    suspend fun resetForNewElection() = safeEdit { prefs ->
        prefs[Keys.ELECTION_TITLE] = ""
        prefs[Keys.NOTA_VOTE_COUNT] = 0
        prefs[Keys.USED_VOTER_IDS] = emptySet()
        prefs[Keys.ALLOWED_VOTER_IDS_RAW] = ""
        prefs[Keys.MAX_VOTERS_ENABLED] = false
        prefs[Keys.MAX_VOTERS] = 0
        prefs[Keys.ACTIVE_MODE] = AppMode.SETUP.name
    }

    suspend fun factoryWipeAll() = safeEdit { it.clear() }

    /**
     * Safely clears ONLY the "votebox_state_v1" store, falling back to quarantining/deleting
     * the underlying preferences_pb file if DataStore itself is corrupted.
     */
    suspend fun safeResetStateOnly() {
        val cleared = runCatching {
            context.voteBoxDataStore.edit { it.clear() }
        }.isSuccess
        if (!cleared) {
            CrashGuard.quarantineAndDeleteVoteBoxStateFile(context)
        }
    }
}
