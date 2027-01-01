package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppMode
import com.example.data.ElectionConfig
import com.example.safety.CrashGuard
import com.example.safety.CrashReport
import com.example.ui.screens.CrashFallbackScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.VoteBoxTheme
import com.example.viewmodel.BallotOption
import com.example.viewmodel.ElectionSummary
import com.example.viewmodel.VoteBoxUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `main activity boots safely without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        CrashGuard.clearCrash(context)
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertTrue(controller.get() != null)
        controller.pause().stop().destroy()
    }

    @Test
    fun `voting screen renders ballot cards without intrinsic measurement crash`() {
        val options = listOf(
            BallotOption(
                id = 1L,
                name = "Maya Patel",
                subtitle = "Forward Campus Alliance",
                symbol = "🌟",
                colorHex = 0xFF4F46E5,
            ),
            BallotOption(
                id = 2L,
                name = "Jordan Brooks",
                subtitle = "Student Voices Coalition",
                symbol = "🚀",
                colorHex = 0xFF10B981,
            ),
        )
        val state = VoteBoxUiState(
            isLoaded = true,
            config = ElectionConfig(
                electionTitle = "Student Council 2027",
                activeMode = AppMode.VOTING,
                includeNota = false,
            ),
            ballotOptions = options,
            summary = ElectionSummary(
                sortedOptions = options,
                totalVotes = 0,
                leadingVoteCount = 0,
                winners = emptyList(),
                isTie = false,
            ),
        )

        composeRule.setContent {
            VoteBoxTheme {
                VotingScreen(
                    uiState = state,
                    onVoteTap = {},
                    onRequestAdminUnlock = {},
                    onToggleLiveTally = {},
                    onVerifyVoterId = {},
                    onClearVoterIdError = {},
                    onChangeVerifiedVoterId = {},
                )
            }
        }

        composeRule.onNodeWithTag("vote_button_1").assertIsDisplayed()
        composeRule.onNodeWithTag("vote_button_2").assertIsDisplayed()
    }

    @Test
    fun `crash fallback screen displays retry and safe reset actions`() {
        composeRule.setContent {
            CrashFallbackScreen(
                report = CrashReport(
                    title = "Recovered Safely",
                    message = "Corrupted state detected",
                ),
                onRetry = {},
                onSafeReset = {},
            )
        }

        composeRule.onNodeWithTag("crash_fallback_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("crash_retry_button").assertIsDisplayed()
        composeRule.onNodeWithTag("crash_safe_reset_button").assertIsDisplayed()
    }
}
