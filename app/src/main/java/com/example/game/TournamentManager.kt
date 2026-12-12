package com.example.game

import com.example.ai.AiDifficulty

data class TournamentParticipant(
    val id: Int,
    val name: String,
    val isAi: Boolean,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM
)

data class TournamentMatch(
    val matchId: Int,
    val roundIndex: Int, // 0 = Quarterfinal (if 8p), 1 = Semifinal, 2 = Final
    val slotIndex: Int,
    val player1: TournamentParticipant?,
    val player2: TournamentParticipant?,
    val winner: TournamentParticipant? = null
) {
    val isReadyToPlay: Boolean
        get() = player1 != null && player2 != null && winner == null
}

data class TournamentBracket(
    val size: Int, // 4 or 8
    val matches: List<TournamentMatch>,
    val champion: TournamentParticipant? = null
) {
    val currentPlayableMatch: TournamentMatch?
        get() = matches.firstOrNull { it.isReadyToPlay }
}

object TournamentManager {

    fun createBracket(participants: List<TournamentParticipant>): TournamentBracket {
        require(participants.size == 4 || participants.size == 8) {
            "Tournament requires 4 or 8 participants"
        }
        val matches = mutableListOf<TournamentMatch>()
        var nextId = 1

        if (participants.size == 8) {
            // Round 0: 4 Quarterfinals
            for (i in 0 until 4) {
                matches.add(
                    TournamentMatch(
                        matchId = nextId++,
                        roundIndex = 0,
                        slotIndex = i,
                        player1 = participants[i * 2],
                        player2 = participants[i * 2 + 1]
                    )
                )
            }
            // Round 1: 2 Semifinals
            for (i in 0 until 2) {
                matches.add(
                    TournamentMatch(
                        matchId = nextId++,
                        roundIndex = 1,
                        slotIndex = i,
                        player1 = null,
                        player2 = null
                    )
                )
            }
            // Round 2: Final
            matches.add(
                TournamentMatch(
                    matchId = nextId,
                    roundIndex = 2,
                    slotIndex = 0,
                    player1 = null,
                    player2 = null
                )
            )
        } else {
            // 4-player bracket: Round 0 = 2 Semifinals, Round 1 = Final
            for (i in 0 until 2) {
                matches.add(
                    TournamentMatch(
                        matchId = nextId++,
                        roundIndex = 0,
                        slotIndex = i,
                        player1 = participants[i * 2],
                        player2 = participants[i * 2 + 1]
                    )
                )
            }
            matches.add(
                TournamentMatch(
                    matchId = nextId,
                    roundIndex = 1,
                    slotIndex = 0,
                    player1 = null,
                    player2 = null
                )
            )
        }

        return TournamentBracket(size = participants.size, matches = matches)
    }

    fun recordWinner(
        bracket: TournamentBracket,
        matchId: Int,
        winner: TournamentParticipant
    ): TournamentBracket {
        val updated = bracket.matches.toMutableList()
        val idx = updated.indexOfFirst { it.matchId == matchId }
        if (idx == -1) return bracket

        val finished = updated[idx].copy(winner = winner)
        updated[idx] = finished

        val nextRound = finished.roundIndex + 1
        val nextSlot = finished.slotIndex / 2
        val feedsPlayer1 = finished.slotIndex % 2 == 0

        val nextMatchIdx = updated.indexOfFirst {
            it.roundIndex == nextRound && it.slotIndex == nextSlot
        }
        if (nextMatchIdx != -1) {
            val nextMatch = updated[nextMatchIdx]
            updated[nextMatchIdx] = if (feedsPlayer1) {
                nextMatch.copy(player1 = winner)
            } else {
                nextMatch.copy(player2 = winner)
            }
            return bracket.copy(matches = updated)
        }

        // No next match -> this was the Final!
        return bracket.copy(matches = updated, champion = winner)
    }
}
