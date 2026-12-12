package com.example

import com.example.ai.AiDifficulty
import com.example.ai.DartAiEngine
import com.example.game.DartTurnOutcome
import com.example.game.GameMode
import com.example.game.MatchRulesEngine
import com.example.game.PlayerMatchState
import com.example.game.TournamentManager
import com.example.game.TournamentParticipant
import com.example.physics.DartPhysicsEngine
import com.example.scoring.CheckoutCalculator
import com.example.scoring.DartboardGeometry
import com.example.scoring.HitRing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class DartsEngineUnitTest {

    @Test
    fun `dartboard geometry scores bull, double, triple, single, and miss accurately`() {
        val innerBull = DartboardGeometry.evaluateHit(0f, 0f)
        assertEquals(HitRing.INNER_BULL, innerBull.ring)
        assertEquals(50, innerBull.points)
        assertTrue(innerBull.isDoubleOutEligible)

        val outerBull = DartboardGeometry.evaluateHit(0.010f, 0f)
        assertEquals(HitRing.OUTER_BULL, outerBull.ring)
        assertEquals(25, outerBull.points)

        // Top 12 o'clock Triple 20
        val t20Coords = DartboardGeometry.targetCenterFor(20, HitRing.TRIPLE)
        val t20 = DartboardGeometry.evaluateHit(t20Coords.first, t20Coords.second)
        assertEquals(20, t20.sector)
        assertEquals(HitRing.TRIPLE, t20.ring)
        assertEquals(60, t20.points)

        // Right 3 o'clock Double 6
        val d6Coords = DartboardGeometry.targetCenterFor(6, HitRing.DOUBLE)
        val d6 = DartboardGeometry.evaluateHit(d6Coords.first, d6Coords.second)
        assertEquals(6, d6.sector)
        assertEquals(HitRing.DOUBLE, d6.ring)
        assertEquals(12, d6.points)
        assertTrue(d6.isDoubleOutEligible)

        // Outside double ring -> Miss
        val miss = DartboardGeometry.evaluateHit(0.19f, 0f)
        assertEquals(HitRing.MISS, miss.ring)
        assertEquals(0, miss.points)
    }

    @Test
    fun `501 and 301 enforce Double Out and Bust rules`() {
        val player = PlayerMatchState(
            id = 0,
            name = "Tester",
            isAi = false,
            score = 40,
            turnStartScore = 60
        )

        // Hitting Single 20 from 40 leaves 20 (valid)
        val s20 = DartboardGeometry.evaluateHit(
            DartboardGeometry.targetCenterFor(20, HitRing.OUTER_SINGLE).first,
            DartboardGeometry.targetCenterFor(20, HitRing.OUTER_SINGLE).second
        )
        val (afterS20, outcome1) = MatchRulesEngine.applyDart(
            mode = GameMode.MODE_301,
            players = listOf(player),
            activePlayerIndex = 0,
            currentTurnHits = emptyList(),
            hit = s20,
            currentRound = 1
        )
        assertTrue(outcome1 is DartTurnOutcome.Scored)
        assertEquals(20, afterS20[0].score)

        // Hitting Single 20 from 20 -> 0 without Double -> BUST, restored to turnStartScore (60)
        val (afterBust, outcomeBust) = MatchRulesEngine.applyDart(
            mode = GameMode.MODE_501,
            players = afterS20,
            activePlayerIndex = 0,
            currentTurnHits = listOf(s20),
            hit = s20,
            currentRound = 1
        )
        assertTrue(outcomeBust is DartTurnOutcome.Bust)
        assertEquals(60, afterBust[0].score)

        // Hitting Double 20 from 40 -> MatchWon!
        val d20 = DartboardGeometry.evaluateHit(
            DartboardGeometry.targetCenterFor(20, HitRing.DOUBLE).first,
            DartboardGeometry.targetCenterFor(20, HitRing.DOUBLE).second
        )
        val (_, outcomeWin) = MatchRulesEngine.applyDart(
            mode = GameMode.MODE_501,
            players = listOf(player),
            activePlayerIndex = 0,
            currentTurnHits = emptyList(),
            hit = d20,
            currentRound = 1
        )
        assertTrue(outcomeWin is DartTurnOutcome.MatchWon)
    }

    @Test
    fun `checkout calculator finds 170 max checkout and 1-dart finishes`() {
        val c170 = CheckoutCalculator.suggestCheckout(170, 3)
        assertEquals(listOf("T20", "T20", "BULL"), c170.map { it.label })

        val c32 = CheckoutCalculator.suggestCheckout(32, 1)
        assertEquals(listOf("D16"), c32.map { it.label })
    }

    @Test
    fun `physics simulation is deterministic and inverse solver hits exact target`() {
        val shortTap = DartPhysicsEngine.computeThrowFromDrag(0f, 0.01f)
        assertNull(shortTap)

        val validThrow = DartPhysicsEngine.computeThrowFromDrag(0f, 0.23f)
        assertNotNull(validThrow)

        val targetX = 0.042f
        val targetY = 0.088f
        val solved = DartPhysicsEngine.solveThrowForTarget(targetX, targetY, forwardSpeed = 5.8f)
        val flight = DartPhysicsEngine.simulateFlight(solved)
        assertEquals(targetX, flight.impactX, 0.002f)
        assertEquals(targetY, flight.impactY, 0.002f)
    }

    @Test
    fun `ai pro has tighter dispersion than ai easy`() {
        val ai = DartAiEngine(Random(99))
        val easyErrors = (1..40).map {
            val s = ai.planShot(AiDifficulty.EASY, 501, 3, true)
            hypot(s.actualTargetX - s.intendedX, s.actualTargetY - s.intendedY)
        }.average()

        val proErrors = (1..40).map {
            val s = ai.planShot(AiDifficulty.PRO, 501, 3, true)
            hypot(s.actualTargetX - s.intendedX, s.actualTargetY - s.intendedY)
        }.average()

        assertTrue("Pro AI ($proErrors) should be more accurate than Easy AI ($easyErrors)", proErrors < easyErrors)
    }

    @Test
    fun `tournament bracket advances 4 players through final and crowns champion`() {
        val participants = listOf(
            TournamentParticipant(1, "P1", false),
            TournamentParticipant(2, "P2", true),
            TournamentParticipant(3, "P3", true),
            TournamentParticipant(4, "P4", true)
        )
        var bracket = TournamentManager.createBracket(participants)
        assertEquals(3, bracket.matches.size)

        val semi1 = bracket.currentPlayableMatch!!
        bracket = TournamentManager.recordWinner(bracket, semi1.matchId, participants[0])

        val semi2 = bracket.currentPlayableMatch!!
        bracket = TournamentManager.recordWinner(bracket, semi2.matchId, participants[2])

        val finalMatch = bracket.currentPlayableMatch!!
        assertEquals("P1", finalMatch.player1?.name)
        assertEquals("P3", finalMatch.player2?.name)

        bracket = TournamentManager.recordWinner(bracket, finalMatch.matchId, participants[0])
        assertEquals("P1", bracket.champion?.name)
    }
}
