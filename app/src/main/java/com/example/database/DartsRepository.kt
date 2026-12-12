package com.example.database

import com.example.ai.AiDifficulty
import com.example.game.GameMode
import com.example.game.PlayerMatchState
import kotlinx.coroutines.flow.Flow

object AchievementIds {
    const val FIRST_MATCH = "first_match"
    const val FIRST_BULLSEYE = "first_bullseye"
    const val CLUB_180 = "club_180"
    const val HIGH_CHECKOUT_100 = "high_checkout_100"
    const val AI_PRO_SLAYER = "ai_pro_slayer"
    const val HIGH_SCORE_800 = "high_score_800"
    const val TOURNAMENT_CHAMP = "tournament_champ"
    const val VETERAN_10_WINS = "veteran_10_wins"

    val defaultDefinitions = listOf(
        AchievementEntity(FIRST_MATCH, progress = 0, target = 1),
        AchievementEntity(FIRST_BULLSEYE, progress = 0, target = 1),
        AchievementEntity(CLUB_180, progress = 0, target = 1),
        AchievementEntity(HIGH_CHECKOUT_100, progress = 0, target = 1),
        AchievementEntity(AI_PRO_SLAYER, progress = 0, target = 1),
        AchievementEntity(HIGH_SCORE_800, progress = 0, target = 1),
        AchievementEntity(TOURNAMENT_CHAMP, progress = 0, target = 1),
        AchievementEntity(VETERAN_10_WINS, progress = 0, target = 10)
    )
}

class DartsRepository(private val dao: DartsDao) {
    val players: Flow<List<PlayerEntity>> = dao.getAllPlayers()
    val recentMatches: Flow<List<MatchHistoryEntity>> = dao.getRecentMatches()
    val achievements: Flow<List<AchievementEntity>> = dao.getAllAchievements()

    suspend fun ensureSeeded() {
        dao.insertAchievementsIgnore(AchievementIds.defaultDefinitions)
        if (dao.getPlayerByName("Player 1") == null) {
            dao.insertPlayer(PlayerEntity(name = "Player 1"))
        }
    }

    suspend fun ensurePlayer(name: String): PlayerEntity {
        val clean = name.trim().ifEmpty { "Player 1" }
        return dao.getPlayerByName(clean) ?: run {
            val newPlayer = PlayerEntity(name = clean)
            val id = dao.insertPlayer(newPlayer)
            newPlayer.copy(id = id)
        }
    }

    suspend fun recordMatchResult(
        mode: GameMode,
        playersState: List<PlayerMatchState>,
        winnerIndex: Int,
        isTournamentChampion: Boolean = false
    ) {
        ensureSeeded()
        val p1 = playersState.firstOrNull() ?: return
        val p2 = playersState.getOrNull(1)
        val winner = playersState[winnerIndex]

        dao.insertMatch(
            MatchHistoryEntity(
                modeName = mode.name,
                player1Name = p1.name,
                player2Name = p2?.name,
                winnerName = winner.name,
                player1FinalScore = p1.score,
                player2FinalScore = p2?.score,
                player1ThreeDartAvg = p1.threeDartAverage,
                player1Darts = p1.dartsThrown,
                highestTurn = playersState.maxOfOrNull { it.highestTurn } ?: 0
            )
        )

        var totalHumanWins = 0
        for ((idx, state) in playersState.withIndex()) {
            if (state.isAi) continue
            val existing = ensurePlayer(state.name)
            val won = idx == winnerIndex
            val updated = existing.copy(
                matchesPlayed = existing.matchesPlayed + 1,
                matchesWon = existing.matchesWon + if (won) 1 else 0,
                totalDartsThrown = existing.totalDartsThrown + state.dartsThrown,
                totalScoreAccumulated = existing.totalScoreAccumulated + state.totalPointsScored,
                highestTurnScore = maxOf(existing.highestTurnScore, state.highestTurn),
                highestCheckout = maxOf(existing.highestCheckout, state.highestCheckout),
                bullseyesHit = existing.bullseyesHit + state.bullseyesHit,
                highScoreBest = if (mode == GameMode.HIGH_SCORE) {
                    maxOf(existing.highScoreBest, state.score)
                } else {
                    existing.highScoreBest
                },
                tournamentsWon = existing.tournamentsWon + if (won && isTournamentChampion) 1 else 0
            )
            dao.updatePlayer(updated)
            if (updated.matchesWon > totalHumanWins) {
                totalHumanWins = updated.matchesWon
            }

            if (state.bullseyesHit > 0) {
                unlockAchievement(AchievementIds.FIRST_BULLSEYE, 1, 1)
            }
            if (state.highestTurn >= 180) {
                unlockAchievement(AchievementIds.CLUB_180, 1, 1)
            }
            if (state.highestCheckout >= 100) {
                unlockAchievement(AchievementIds.HIGH_CHECKOUT_100, 1, 1)
            }
            if (mode == GameMode.HIGH_SCORE && state.score >= 800) {
                unlockAchievement(AchievementIds.HIGH_SCORE_800, 1, 1)
            }
            if (won && isTournamentChampion) {
                unlockAchievement(AchievementIds.TOURNAMENT_CHAMP, 1, 1)
            }
            if (won && p2?.isAi == true && p2.aiDifficulty == AiDifficulty.PRO) {
                unlockAchievement(AchievementIds.AI_PRO_SLAYER, 1, 1)
            }
        }

        unlockAchievement(AchievementIds.FIRST_MATCH, 1, 1)
        if (totalHumanWins > 0) {
            updateProgressAchievement(AchievementIds.VETERAN_10_WINS, totalHumanWins, 10)
        }
    }

    suspend fun recordBullseyeInstant(playerName: String) {
        ensureSeeded()
        unlockAchievement(AchievementIds.FIRST_BULLSEYE, 1, 1)
        val existing = ensurePlayer(playerName)
        dao.updatePlayer(existing.copy(bullseyesHit = existing.bullseyesHit + 1))
    }

    suspend fun clearHistory() {
        dao.clearMatchHistory()
    }

    private suspend fun unlockAchievement(id: String, progress: Int, target: Int) {
        val existing = dao.getAchievementById(id)
        if (existing?.unlocked == true) return
        dao.upsertAchievement(
            AchievementEntity(
                id = id,
                progress = progress.coerceAtLeast(target),
                target = target,
                unlocked = true,
                unlockedAt = System.currentTimeMillis()
            )
        )
    }

    private suspend fun updateProgressAchievement(id: String, progress: Int, target: Int) {
        val existing = dao.getAchievementById(id)
        val bestProgress = maxOf(existing?.progress ?: 0, progress).coerceAtMost(target)
        val unlocked = (existing?.unlocked == true) || bestProgress >= target
        dao.upsertAchievement(
            AchievementEntity(
                id = id,
                progress = bestProgress,
                target = target,
                unlocked = unlocked,
                unlockedAt = existing?.unlockedAt ?: if (unlocked) System.currentTimeMillis() else null
            )
        )
    }
}
