package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.DartsProApp
import com.example.ai.AiDifficulty
import com.example.ai.DartAiEngine
import com.example.database.AchievementEntity
import com.example.database.MatchHistoryEntity
import com.example.database.PlayerEntity
import com.example.graphics.EmbeddedDartVisual
import com.example.physics.DartFlightResult
import com.example.physics.DartPhysicsEngine
import com.example.physics.ThrowParameters
import com.example.scoring.CheckoutCalculator
import com.example.scoring.CheckoutTarget
import com.example.scoring.DartHit
import com.example.scoring.HitRing
import com.example.settings.AppLanguage
import com.example.settings.AppSettings
import com.example.settings.GraphicsQuality
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val mode: GameMode = GameMode.MODE_501,
    val players: List<PlayerMatchState> = emptyList(),
    val activePlayerIndex: Int = 0,
    val currentRound: Int = 1,
    val currentTurnHits: List<DartHit> = emptyList(),
    val embeddedDarts: List<EmbeddedDartVisual> = emptyList(),
    val pendingFlight: Pair<DartFlightResult, Int>? = null,
    val flightId: Long = 0L,
    val isFlightInProgress: Boolean = false,
    val isAiThinking: Boolean = false,
    val calloutText: String? = null,
    val calloutIsAlert: Boolean = false,
    val winnerIndex: Int? = null,
    val checkoutSuggestion: List<CheckoutTarget> = emptyList(),
    val dragPower: Float? = null,
    val zoomEnabled: Boolean = false,
    val activeTournamentMatchId: Int? = null
) {
    val activePlayer: PlayerMatchState?
        get() = players.getOrNull(activePlayerIndex)

    val canHumanThrow: Boolean
        get() = winnerIndex == null &&
            !isFlightInProgress &&
            !isAiThinking &&
            activePlayer?.isAi == false
}

class DartsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DartsProApp
    private val repository = app.repository
    private val settingsStore = app.settingsDataStore
    private val soundManager = app.soundManager
    private val hapticsManager = app.hapticsManager
    private val aiEngine = DartAiEngine()

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val savedPlayers: StateFlow<List<PlayerEntity>> = repository.players
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentMatches: StateFlow<List<MatchHistoryEntity>> = repository.recentMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _gameState = MutableStateFlow(GameUiState())
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private val _tournamentBracket = MutableStateFlow<TournamentBracket?>(null)
    val tournamentBracket: StateFlow<TournamentBracket?> = _tournamentBracket.asStateFlow()

    private var aiTurnJob: Job? = null
    private var clearBoardJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            settings.collect { s ->
                soundManager.soundEnabled = s.soundEnabled
                soundManager.volume = s.soundVolume
                hapticsManager.vibrationEnabled = s.vibrationEnabled
            }
        }
    }

    fun startMatch(
        mode: GameMode,
        player1Name: String,
        player2Name: String?,
        startingScoreOverride: Int? = null,
        aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
        tournamentMatchId: Int? = null
    ) {
        aiTurnJob?.cancel()
        clearBoardJob?.cancel()

        val startScore = startingScoreOverride ?: mode.startingScore
        val p1 = PlayerMatchState(
            id = 0,
            name = player1Name.trim().ifEmpty { "Player 1" },
            isAi = false,
            score = startScore,
            turnStartScore = startScore
        )

        val playersList = buildList {
            add(p1)
            when (mode) {
                GameMode.VS_AI -> {
                    add(
                        PlayerMatchState(
                            id = 1,
                            name = player2Name?.takeIf { it.isNotBlank() } ?: "AI (${aiDifficulty.name})",
                            isAi = true,
                            aiDifficulty = aiDifficulty,
                            score = startScore,
                            turnStartScore = startScore
                        )
                    )
                }
                GameMode.LOCAL_2P -> {
                    add(
                        PlayerMatchState(
                            id = 1,
                            name = player2Name?.trim()?.ifEmpty { "Player 2" } ?: "Player 2",
                            isAi = false,
                            score = startScore,
                            turnStartScore = startScore
                        )
                    )
                }
                GameMode.TOURNAMENT -> {
                    // Tournament passes explicit P1/P2 via startTournamentMatch
                }
                else -> Unit
            }
        }

        _gameState.value = GameUiState(
            mode = mode,
            players = playersList,
            activePlayerIndex = 0,
            currentRound = 1,
            checkoutSuggestion = if (mode.isCountdown) {
                CheckoutCalculator.suggestCheckout(startScore, 3)
            } else {
                emptyList()
            },
            activeTournamentMatchId = tournamentMatchId
        )
    }

    fun createTournament(participants: List<TournamentParticipant>) {
        _tournamentBracket.value = TournamentManager.createBracket(participants)
    }

    fun resetTournament() {
        _tournamentBracket.value = null
    }

    fun startTournamentMatch(match: TournamentMatch) {
        val p1 = match.player1 ?: return
        val p2 = match.player2 ?: return
        aiTurnJob?.cancel()
        clearBoardJob?.cancel()

        val startScore = GameMode.TOURNAMENT.startingScore
        val playersList = listOf(
            PlayerMatchState(
                id = p1.id,
                name = p1.name,
                isAi = p1.isAi,
                aiDifficulty = p1.aiDifficulty,
                score = startScore,
                turnStartScore = startScore
            ),
            PlayerMatchState(
                id = p2.id,
                name = p2.name,
                isAi = p2.isAi,
                aiDifficulty = p2.aiDifficulty,
                score = startScore,
                turnStartScore = startScore
            )
        )

        _gameState.value = GameUiState(
            mode = GameMode.TOURNAMENT,
            players = playersList,
            activePlayerIndex = 0,
            currentRound = 1,
            checkoutSuggestion = CheckoutCalculator.suggestCheckout(startScore, 3),
            activeTournamentMatchId = match.matchId
        )

        if (playersList[0].isAi) {
            scheduleAiThrow()
        }
    }

    fun onPowerFeedback(power: Float?) {
        _gameState.update { it.copy(dragPower = power) }
    }

    fun toggleZoom() {
        _gameState.update { it.copy(zoomEnabled = !it.zoomEnabled) }
    }

    fun clearPracticeBoard() {
        val st = _gameState.value
        if (st.mode == GameMode.PRACTICE && !st.isFlightInProgress) {
            _gameState.update { it.copy(embeddedDarts = emptyList(), currentTurnHits = emptyList(), calloutText = null) }
        }
    }

    fun throwHumanDart(params: ThrowParameters) {
        val state = _gameState.value
        if (!state.canHumanThrow) return

        val flight = DartPhysicsEngine.simulateFlight(params)
        soundManager.playThrow()

        _gameState.update {
            it.copy(
                pendingFlight = flight to state.activePlayerIndex,
                flightId = it.flightId + 1L,
                isFlightInProgress = true,
                dragPower = null,
                calloutText = null
            )
        }
    }

    fun onFlightImpact(hit: DartHit) {
        val state = _gameState.value
        if (!state.isFlightInProgress) return
        val flightInfo = state.pendingFlight
        val pitchDeg = flightInfo?.first?.impactPitchDeg ?: 6f
        val yawDeg = flightInfo?.first?.impactYawDeg ?: 0f
        val activeIdx = state.activePlayerIndex

        // Audio & haptics on impact
        if (hit.isBullseye) {
            soundManager.playBullseye()
            hapticsManager.vibrateBullseye()
            val activeName = state.players.getOrNull(activeIdx)?.name
            if (activeName != null && state.players.getOrNull(activeIdx)?.isAi == false) {
                viewModelScope.launch { repository.recordBullseyeInstant(activeName) }
            }
        } else {
            soundManager.playHitBoard(hit.nearWire)
            hapticsManager.vibrateImpact(hit.ring == HitRing.TRIPLE || hit.ring == HitRing.DOUBLE)
        }

        val newVisual = EmbeddedDartVisual(
            hit = hit,
            pitchDeg = pitchDeg,
            yawDeg = yawDeg,
            playerIndex = activeIdx,
            impactTimeNanos = System.nanoTime()
        )

        val (updatedPlayers, outcome) = MatchRulesEngine.applyDart(
            mode = state.mode,
            players = state.players,
            activePlayerIndex = activeIdx,
            currentTurnHits = state.currentTurnHits,
            hit = hit,
            currentRound = state.currentRound
        )

        val updatedEmbedded = (state.embeddedDarts + newVisual).takeLast(6)

        when (outcome) {
            is DartTurnOutcome.MatchWon -> {
                val winner = updatedPlayers[outcome.winnerIndex]
                val humanWon = !winner.isAi
                if (humanWon) soundManager.playWin() else soundManager.playLose()

                var isTourneyChamp = false
                val tourneyMatchId = state.activeTournamentMatchId
                if (state.mode == GameMode.TOURNAMENT && tourneyMatchId != null) {
                    val bracket = _tournamentBracket.value
                    val tMatch = bracket?.matches?.firstOrNull { it.matchId == tourneyMatchId }
                    val winnerParticipant = if (outcome.winnerIndex == 0) tMatch?.player1 else tMatch?.player2
                    if (bracket != null && winnerParticipant != null) {
                        val nextBracket = TournamentManager.recordWinner(bracket, tourneyMatchId, winnerParticipant)
                        _tournamentBracket.value = nextBracket
                        isTourneyChamp = nextBracket.champion != null
                    }
                }

                viewModelScope.launch {
                    repository.recordMatchResult(
                        mode = state.mode,
                        playersState = updatedPlayers,
                        winnerIndex = outcome.winnerIndex,
                        isTournamentChampion = isTourneyChamp
                    )
                }

                _gameState.update {
                    it.copy(
                        players = updatedPlayers,
                        currentTurnHits = it.currentTurnHits + hit,
                        embeddedDarts = updatedEmbedded,
                        isFlightInProgress = false,
                        isAiThinking = false,
                        winnerIndex = outcome.winnerIndex,
                        calloutText = if (hit.points > 0) "${hit.label} • ${hit.points}" else hit.label,
                        calloutIsAlert = false,
                        checkoutSuggestion = emptyList()
                    )
                }
            }

            is DartTurnOutcome.Bust -> {
                soundManager.playBust()
                hapticsManager.vibrateBust()
                _gameState.update {
                    it.copy(
                        players = updatedPlayers,
                        currentTurnHits = it.currentTurnHits + hit,
                        embeddedDarts = updatedEmbedded,
                        isFlightInProgress = false,
                        calloutText = "BUST!",
                        calloutIsAlert = true,
                        checkoutSuggestion = emptyList()
                    )
                }
                scheduleNextTurnAdvance(delayMs = 1050L)
            }

            is DartTurnOutcome.Scored -> {
                val newHits = state.currentTurnHits + hit
                val turnSum = newHits.sumOf { it.points }
                val callout = when {
                    outcome.turnComplete && turnSum == 180 -> "180!"
                    hit.ring == HitRing.INNER_BULL -> "BULL • 50"
                    hit.ring == HitRing.OUTER_BULL -> "25"
                    else -> "${hit.label} • ${hit.points}"
                }

                val dartsLeft = (3 - newHits.size).coerceAtLeast(0)
                val checkout = if (state.mode.isCountdown && dartsLeft > 0) {
                    CheckoutCalculator.suggestCheckout(outcome.newScore, dartsLeft)
                } else {
                    emptyList()
                }

                _gameState.update {
                    it.copy(
                        players = updatedPlayers,
                        currentTurnHits = newHits,
                        embeddedDarts = updatedEmbedded,
                        isFlightInProgress = false,
                        calloutText = callout,
                        calloutIsAlert = false,
                        checkoutSuggestion = checkout
                    )
                }

                if (outcome.turnComplete) {
                    scheduleNextTurnAdvance(delayMs = 950L)
                } else if (updatedPlayers[activeIdx].isAi) {
                    scheduleAiThrow()
                }
            }
        }
    }

    private fun scheduleNextTurnAdvance(delayMs: Long) {
        clearBoardJob?.cancel()
        clearBoardJob = viewModelScope.launch {
            delay(delayMs)
            val state = _gameState.value
            if (state.winnerIndex != null) return@launch

            val nextIdx = (state.activePlayerIndex + 1) % state.players.size
            val nextRound = if (nextIdx == 0) state.currentRound + 1 else state.currentRound

            val updatedPlayers = state.players.mapIndexed { idx, p ->
                if (idx == nextIdx) p.copy(turnStartScore = p.score) else p
            }
            val nextPlayer = updatedPlayers[nextIdx]
            val nextCheckout = if (state.mode.isCountdown) {
                CheckoutCalculator.suggestCheckout(nextPlayer.score, 3)
            } else {
                emptyList()
            }

            _gameState.update {
                it.copy(
                    players = updatedPlayers,
                    activePlayerIndex = nextIdx,
                    currentRound = nextRound,
                    currentTurnHits = emptyList(),
                    embeddedDarts = emptyList(),
                    calloutText = null,
                    checkoutSuggestion = nextCheckout
                )
            }

            if (nextPlayer.isAi) {
                scheduleAiThrow()
            }
        }
    }

    private fun scheduleAiThrow() {
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            _gameState.update { it.copy(isAiThinking = true) }
            delay(750L)
            val state = _gameState.value
            val aiPlayer = state.activePlayer ?: return@launch
            if (!aiPlayer.isAi || state.winnerIndex != null) {
                _gameState.update { it.copy(isAiThinking = false) }
                return@launch
            }

            val dartsLeft = (3 - state.currentTurnHits.size).coerceIn(1, 3)
            val shot = aiEngine.planShot(
                difficulty = aiPlayer.aiDifficulty,
                currentScore = aiPlayer.score,
                dartsLeftInTurn = dartsLeft,
                isCountdownMode = state.mode.isCountdown
            )
            val flight = DartPhysicsEngine.simulateFlight(shot.throwParameters)
            soundManager.playThrow()

            _gameState.update {
                it.copy(
                    isAiThinking = false,
                    pendingFlight = flight to state.activePlayerIndex,
                    flightId = it.flightId + 1L,
                    isFlightInProgress = true
                )
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.setLanguage(language) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setSoundEnabled(enabled) }
    }

    fun setSoundVolume(volume: Float) {
        viewModelScope.launch { settingsStore.setSoundVolume(volume) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setVibrationEnabled(enabled) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        viewModelScope.launch { settingsStore.setGraphicsQuality(quality) }
    }

    fun setShowTrajectoryGuide(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowTrajectoryGuide(show) }
    }

    fun clearMatchHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    override fun onCleared() {
        super.onCleared()
        aiTurnJob?.cancel()
        clearBoardJob?.cancel()
    }
}
