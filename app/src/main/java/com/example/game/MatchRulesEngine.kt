package com.example.game

import com.example.ai.AiDifficulty
import com.example.scoring.DartHit

enum class GameMode(val startingScore: Int, val isCountdown: Boolean, val maxRounds: Int?) {
    VS_AI(startingScore = 501, isCountdown = true, maxRounds = null),
    LOCAL_2P(startingScore = 501, isCountdown = true, maxRounds = null),
    PRACTICE(startingScore = 0, isCountdown = false, maxRounds = null),
    MODE_301(startingScore = 301, isCountdown = true, maxRounds = null),
    MODE_501(startingScore = 501, isCountdown = true, maxRounds = null),
    HIGH_SCORE(startingScore = 0, isCountdown = false, maxRounds = 10),
    TOURNAMENT(startingScore = 301, isCountdown = true, maxRounds = null)
}

data class PlayerMatchState(
    val id: Int,
    val name: String,
    val isAi: Boolean,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val score: Int,
    val turnStartScore: Int,
    val dartsThrown: Int = 0,
    val totalPointsScored: Int = 0,
    val highestTurn: Int = 0,
    val highestCheckout: Int = 0,
    val bullseyesHit: Int = 0,
    val turnsCompleted: Int = 0
) {
    val threeDartAverage: Float
        get() = if (dartsThrown == 0) 0f else (totalPointsScored.toFloat() / dartsThrown) * 3f
}

sealed class DartTurnOutcome {
    data class Scored(val hit: DartHit, val newScore: Int, val turnTotal: Int, val turnComplete: Boolean) : DartTurnOutcome()
    data class Bust(val hit: DartHit, val restoredScore: Int) : DartTurnOutcome()
    data class MatchWon(val hit: DartHit, val winnerIndex: Int, val checkoutScore: Int) : DartTurnOutcome()
}

object MatchRulesEngine {

    fun applyDart(
        mode: GameMode,
        players: List<PlayerMatchState>,
        activePlayerIndex: Int,
        currentTurnHits: List<DartHit>,
        hit: DartHit,
        currentRound: Int
    ): Pair<List<PlayerMatchState>, DartTurnOutcome> {
        val player = players[activePlayerIndex]
        val updatedList = players.toMutableList()

        if (mode.isCountdown) {
            val candidateScore = player.score - hit.points
            val isBust = candidateScore < 0 ||
                candidateScore == 1 ||
                (candidateScore == 0 && !hit.isDoubleOutEligible)

            if (isBust) {
                val restored = player.copy(
                    score = player.turnStartScore,
                    dartsThrown = player.dartsThrown + 1,
                    turnsCompleted = player.turnsCompleted + 1
                )
                updatedList[activePlayerIndex] = restored
                return updatedList to DartTurnOutcome.Bust(hit, player.turnStartScore)
            }

            if (candidateScore == 0 && hit.isDoubleOutEligible) {
                val turnSum = currentTurnHits.sumOf { it.points } + hit.points
                val checkoutVal = player.turnStartScore
                val wonPlayer = player.copy(
                    score = 0,
                    dartsThrown = player.dartsThrown + 1,
                    totalPointsScored = player.totalPointsScored + hit.points,
                    highestTurn = maxOf(player.highestTurn, turnSum),
                    highestCheckout = maxOf(player.highestCheckout, checkoutVal),
                    bullseyesHit = player.bullseyesHit + if (hit.isBullseye) 1 else 0,
                    turnsCompleted = player.turnsCompleted + 1
                )
                updatedList[activePlayerIndex] = wonPlayer
                return updatedList to DartTurnOutcome.MatchWon(hit, activePlayerIndex, checkoutVal)
            }

            val turnDartsNow = currentTurnHits.size + 1
            val turnSum = currentTurnHits.sumOf { it.points } + hit.points
            val turnComplete = turnDartsNow >= 3
            val updatedPlayer = player.copy(
                score = candidateScore,
                dartsThrown = player.dartsThrown + 1,
                totalPointsScored = player.totalPointsScored + hit.points,
                highestTurn = if (turnComplete) maxOf(player.highestTurn, turnSum) else player.highestTurn,
                bullseyesHit = player.bullseyesHit + if (hit.isBullseye) 1 else 0,
                turnsCompleted = if (turnComplete) player.turnsCompleted + 1 else player.turnsCompleted
            )
            updatedList[activePlayerIndex] = updatedPlayer
            return updatedList to DartTurnOutcome.Scored(hit, candidateScore, turnSum, turnComplete)
        } else {
            // Practice or High Score (accumulating score)
            val newScore = player.score + hit.points
            val turnDartsNow = currentTurnHits.size + 1
            val turnSum = currentTurnHits.sumOf { it.points } + hit.points
            val turnComplete = turnDartsNow >= 3
            val updatedPlayer = player.copy(
                score = newScore,
                dartsThrown = player.dartsThrown + 1,
                totalPointsScored = player.totalPointsScored + hit.points,
                highestTurn = maxOf(player.highestTurn, turnSum),
                bullseyesHit = player.bullseyesHit + if (hit.isBullseye) 1 else 0,
                turnsCompleted = if (turnComplete) player.turnsCompleted + 1 else player.turnsCompleted
            )
            updatedList[activePlayerIndex] = updatedPlayer

            val maxRounds = mode.maxRounds
            val isLastPlayerInRound = activePlayerIndex == players.lastIndex
            if (maxRounds != null && turnComplete && isLastPlayerInRound && currentRound >= maxRounds) {
                val winnerIndex = updatedList.indices.maxByOrNull { updatedList[it].score } ?: 0
                return updatedList to DartTurnOutcome.MatchWon(hit, winnerIndex, updatedList[winnerIndex].score)
            }

            return updatedList to DartTurnOutcome.Scored(hit, newScore, turnSum, turnComplete)
        }
    }
}
