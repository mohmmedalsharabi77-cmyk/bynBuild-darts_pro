package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.game.DartsViewModel
import com.example.settings.AppLanguage
import com.example.ui.game.GameArenaScreen
import com.example.ui.home.HomeScreen
import com.example.ui.localization.LocalAppStrings
import com.example.ui.localization.stringsFor
import com.example.ui.settings.SettingsScreen
import com.example.ui.stats.StatsScreen
import com.example.ui.theme.DartsProTheme
import com.example.ui.tournament.TournamentScreen

object DartsRoutes {
    const val HOME = "home"
    const val ARENA = "arena"
    const val TOURNAMENT = "tournament"
    const val STATS = "stats"
    const val SETTINGS = "settings"
}

@Composable
fun DartsProRoot(viewModel: DartsViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val players by viewModel.savedPlayers.collectAsStateWithLifecycle()
    val matches by viewModel.recentMatches.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val bracket by viewModel.tournamentBracket.collectAsStateWithLifecycle()

    val isArabic = settings.language == AppLanguage.AR
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = stringsFor(settings.language)

    val navController = rememberNavController()

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings
    ) {
        DartsProTheme(isArabic = isArabic) {
            NavHost(
                navController = navController,
                startDestination = DartsRoutes.HOME
            ) {
                composable(DartsRoutes.HOME) {
                    HomeScreen(
                        language = settings.language,
                        players = players,
                        onToggleLanguage = {
                            val next = if (isArabic) AppLanguage.EN else AppLanguage.AR
                            viewModel.setLanguage(next)
                        },
                        onOpenStats = { navController.navigate(DartsRoutes.STATS) },
                        onOpenSettings = { navController.navigate(DartsRoutes.SETTINGS) },
                        onOpenTournament = { navController.navigate(DartsRoutes.TOURNAMENT) },
                        onStartConfiguredMatch = { mode, p1, p2, startScore, aiDiff ->
                            viewModel.startMatch(
                                mode = mode,
                                player1Name = p1,
                                player2Name = p2,
                                startingScoreOverride = startScore,
                                aiDifficulty = aiDiff
                            )
                            navController.navigate(DartsRoutes.ARENA)
                        }
                    )
                }

                composable(DartsRoutes.ARENA) {
                    val nextTourneyMatch = bracket?.currentPlayableMatch
                    GameArenaScreen(
                        gameState = gameState,
                        settings = settings,
                        hasNextTournamentMatch = gameState.activeTournamentMatchId != null && nextTourneyMatch != null,
                        onBack = { navController.popBackStack() },
                        onToggleSound = { viewModel.setSoundEnabled(!settings.soundEnabled) },
                        onToggleZoom = { viewModel.toggleZoom() },
                        onClearPracticeBoard = { viewModel.clearPracticeBoard() },
                        onThrowTriggered = { viewModel.throwHumanDart(it) },
                        onPowerFeedback = { viewModel.onPowerFeedback(it) },
                        onFlightImpact = { viewModel.onFlightImpact(it) },
                        onRematch = {
                            val p1 = gameState.players.getOrNull(0)?.name ?: "Player 1"
                            val p2 = gameState.players.getOrNull(1)
                            viewModel.startMatch(
                                mode = gameState.mode,
                                player1Name = p1,
                                player2Name = p2?.name,
                                startingScoreOverride = gameState.mode.startingScore,
                                aiDifficulty = p2?.aiDifficulty ?: com.example.ai.AiDifficulty.MEDIUM
                            )
                        },
                        onNextTournamentMatch = {
                            if (nextTourneyMatch != null) {
                                viewModel.startTournamentMatch(nextTourneyMatch)
                            }
                        }
                    )
                }

                composable(DartsRoutes.TOURNAMENT) {
                    TournamentScreen(
                        bracket = bracket,
                        onBack = { navController.popBackStack() },
                        onCreateBracket = { viewModel.createTournament(it) },
                        onResetBracket = { viewModel.resetTournament() },
                        onPlayMatch = { match ->
                            viewModel.startTournamentMatch(match)
                            navController.navigate(DartsRoutes.ARENA)
                        }
                    )
                }

                composable(DartsRoutes.STATS) {
                    StatsScreen(
                        language = settings.language,
                        players = players,
                        matches = matches,
                        achievements = achievements,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(DartsRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onSetLanguage = { viewModel.setLanguage(it) },
                        onSetSoundEnabled = { viewModel.setSoundEnabled(it) },
                        onSetSoundVolume = { viewModel.setSoundVolume(it) },
                        onSetVibrationEnabled = { viewModel.setVibrationEnabled(it) },
                        onSetGraphicsQuality = { viewModel.setGraphicsQuality(it) },
                        onSetShowTrajectoryGuide = { viewModel.setShowTrajectoryGuide(it) },
                        onClearHistory = { viewModel.clearMatchHistory() }
                    )
                }
            }
        }
    }
}
