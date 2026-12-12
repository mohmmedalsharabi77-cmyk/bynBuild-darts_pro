package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val totalDartsThrown: Int = 0,
    val totalScoreAccumulated: Int = 0,
    val highestTurnScore: Int = 0,
    val highestCheckout: Int = 0,
    val bullseyesHit: Int = 0,
    val highScoreBest: Int = 0,
    val tournamentsWon: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val threeDartAverage: Float
        get() = if (totalDartsThrown == 0) 0f else (totalScoreAccumulated.toFloat() / totalDartsThrown) * 3f
}

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeName: String,
    val player1Name: String,
    val player2Name: String?,
    val winnerName: String,
    val player1FinalScore: Int,
    val player2FinalScore: Int?,
    val player1ThreeDartAvg: Float,
    val player1Darts: Int,
    val highestTurn: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val progress: Int = 0,
    val target: Int = 1,
    val unlocked: Boolean = false,
    val unlockedAt: Long? = null
)
