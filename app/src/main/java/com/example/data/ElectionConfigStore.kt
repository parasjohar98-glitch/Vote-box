package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.voteBoxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "votebox_preferences",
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
    val notaVoteCount: Int = 0,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val activeMode: AppMode = AppMode.SETUP,
) {
    /** Normalized uppercase set of allowed Voter IDs parsed from comma/newline separated text. */
    val allowedVoterIds: Set<String>
        get() = parseVoterIds(allowedVoterIdsRaw)

    companion object {
        fun normalizeVoterId(raw: String): String = raw.trim().uppercase()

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
        val NOTA_VOTE_COUNT = intPreferencesKey("nota_vote_count")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val ACTIVE_MODE = stringPreferencesKey("active_mode")
    }

    val configFlow: Flow<ElectionConfig> = context.voteBoxDataStore.data.map { prefs ->
        val rawTheme = prefs[Keys.THEME_PREFERENCE] ?: ThemePreference.SYSTEM.name
        val themePref = runCatching { ThemePreference.valueOf(rawTheme) }
            .getOrDefault(ThemePreference.SYSTEM)

        val rawMode = prefs[Keys.ACTIVE_MODE] ?: AppMode.SETUP.name
        val mode = runCatching { AppMode.valueOf(rawMode) }
            .getOrDefault(AppMode.SETUP)

        ElectionConfig(
            electionTitle = prefs[Keys.ELECTION_TITLE] ?: "Student Council President 2027",
            adminPin = prefs[Keys.ADMIN_PIN] ?: "1234",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            includeNota = prefs[Keys.INCLUDE_NOTA] ?: true,
            confirmBeforeVote = prefs[Keys.CONFIRM_BEFORE_VOTE] ?: true,
            showLiveTally = prefs[Keys.SHOW_LIVE_TALLY] ?: true,
            voterIdVerificationEnabled = prefs[Keys.VOTER_ID_ENABLED] ?: false,
            allowedVoterIdsRaw = prefs[Keys.ALLOWED_VOTER_IDS_RAW] ?: "",
            usedVoterIds = prefs[Keys.USED_VOTER_IDS] ?: emptySet(),
            notaVoteCount = prefs[Keys.NOTA_VOTE_COUNT] ?: 0,
            themePreference = themePref,
            activeMode = mode,
        )
    }

    suspend fun setElectionTitle(title: String) {
        context.voteBoxDataStore.edit { it[Keys.ELECTION_TITLE] = title }
    }

    suspend fun setAdminPin(pin: String) {
        context.voteBoxDataStore.edit { it[Keys.ADMIN_PIN] = pin }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.voteBoxDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setIncludeNota(enabled: Boolean) {
        context.voteBoxDataStore.edit { it[Keys.INCLUDE_NOTA] = enabled }
    }

    suspend fun setConfirmBeforeVote(enabled: Boolean) {
        context.voteBoxDataStore.edit { it[Keys.CONFIRM_BEFORE_VOTE] = enabled }
    }

    suspend fun setShowLiveTally(enabled: Boolean) {
        context.voteBoxDataStore.edit { it[Keys.SHOW_LIVE_TALLY] = enabled }
    }

    suspend fun setVoterIdVerificationEnabled(enabled: Boolean) {
        context.voteBoxDataStore.edit { it[Keys.VOTER_ID_ENABLED] = enabled }
    }

    suspend fun setAllowedVoterIdsRaw(raw: String) {
        context.voteBoxDataStore.edit { it[Keys.ALLOWED_VOTER_IDS_RAW] = raw }
    }

    suspend fun markVoterIdUsed(voterId: String) {
        val normalized = ElectionConfig.normalizeVoterId(voterId)
        if (normalized.isEmpty()) return
        context.voteBoxDataStore.edit { prefs ->
            val current = prefs[Keys.USED_VOTER_IDS] ?: emptySet()
            prefs[Keys.USED_VOTER_IDS] = current + normalized
        }
    }

    suspend fun clearUsedVoterIds() {
        context.voteBoxDataStore.edit { it[Keys.USED_VOTER_IDS] = emptySet() }
    }

    suspend fun incrementNotaVote() {
        context.voteBoxDataStore.edit { prefs ->
            prefs[Keys.NOTA_VOTE_COUNT] = (prefs[Keys.NOTA_VOTE_COUNT] ?: 0) + 1
        }
    }

    suspend fun resetNotaVotes() {
        context.voteBoxDataStore.edit { it[Keys.NOTA_VOTE_COUNT] = 0 }
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.voteBoxDataStore.edit { it[Keys.THEME_PREFERENCE] = preference.name }
    }

    suspend fun setActiveMode(mode: AppMode) {
        context.voteBoxDataStore.edit { it[Keys.ACTIVE_MODE] = mode.name }
    }

    suspend fun resetForNewElection() {
        context.voteBoxDataStore.edit { prefs ->
            prefs[Keys.ELECTION_TITLE] = ""
            prefs[Keys.NOTA_VOTE_COUNT] = 0
            prefs[Keys.USED_VOTER_IDS] = emptySet()
            prefs[Keys.ALLOWED_VOTER_IDS_RAW] = ""
            prefs[Keys.ACTIVE_MODE] = AppMode.SETUP.name
        }
    }
}
