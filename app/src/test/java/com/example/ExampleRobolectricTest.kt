package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiDifficulty
import com.example.database.DartsDatabase
import com.example.database.DartsRepository
import com.example.game.GameMode
import com.example.game.PlayerMatchState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var db: DartsDatabase
    private lateinit var repository: DartsRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DartsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DartsRepository(db.dartsDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `read app_name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Darts Pro", appName)
    }

    @Test
    fun `home screen displays modes and toggles language`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_modes_grid").performScrollToNode(hasTestTag("mode_vs_ai"))
        composeRule.onNodeWithTag("mode_vs_ai").assertIsDisplayed()
        composeRule.onNodeWithTag("home_modes_grid").performScrollToNode(hasTestTag("mode_501"))
        composeRule.onNodeWithTag("mode_501").assertIsDisplayed()
        composeRule.onNodeWithTag("home_modes_grid").performScrollToNode(hasTestTag("toggle_language_button"))
        composeRule.onNodeWithTag("toggle_language_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lang_ar_chip").assertIsDisplayed()
    }

    @Test
    fun `room repository persists match results and unlocks achievements`() = runTest {
        val players = listOf(
            PlayerMatchState(
                id = 0,
                name = "Ahmad",
                isAi = false,
                score = 0,
                turnStartScore = 100,
                dartsThrown = 9,
                totalPointsScored = 301,
                highestTurn = 180,
                highestCheckout = 100,
                bullseyesHit = 1
            ),
            PlayerMatchState(
                id = 1,
                name = "AI (PRO)",
                isAi = true,
                aiDifficulty = AiDifficulty.PRO,
                score = 80,
                turnStartScore = 80,
                dartsThrown = 9,
                totalPointsScored = 221
            )
        )

        repository.recordMatchResult(
            mode = GameMode.MODE_301,
            playersState = players,
            winnerIndex = 0,
            isTournamentChampion = true
        )

        val savedPlayers = repository.players.first()
        val ahmad = savedPlayers.first { it.name == "Ahmad" }
        assertEquals(1, ahmad.matchesPlayed)
        assertEquals(1, ahmad.matchesWon)
        assertEquals(180, ahmad.highestTurnScore)
        assertEquals(100, ahmad.highestCheckout)

        val history = repository.recentMatches.first()
        assertEquals(1, history.size)
        assertEquals("Ahmad", history.first().winnerName)

        val achievements = repository.achievements.first()
        assertTrue(achievements.first { it.id == "first_match" }.unlocked)
        assertTrue(achievements.first { it.id == "club_180" }.unlocked)
        assertTrue(achievements.first { it.id == "high_checkout_100" }.unlocked)
        assertTrue(achievements.first { it.id == "ai_pro_slayer" }.unlocked)
        assertTrue(achievements.first { it.id == "tournament_champ" }.unlocked)
    }
}
