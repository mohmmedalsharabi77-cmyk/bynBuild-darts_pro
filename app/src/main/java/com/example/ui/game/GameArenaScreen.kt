package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.PlayerMatchState
import com.example.graphics.Dartboard3DView
import com.example.physics.ThrowParameters
import com.example.scoring.DartHit
import com.example.settings.AppSettings
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricSapphire
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.TournamentCrimson
import com.example.ui.theme.TournamentEmerald
import com.example.ui.theme.WarmIvory

@Composable
fun GameArenaScreen(
    gameState: GameUiState,
    settings: AppSettings,
    hasNextTournamentMatch: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleZoom: () -> Unit,
    onClearPracticeBoard: () -> Unit,
    onThrowTriggered: (ThrowParameters) -> Unit,
    onPowerFeedback: (Float?) -> Unit,
    onFlightImpact: (DartHit) -> Unit,
    onRematch: () -> Unit,
    onNextTournamentMatch: () -> Unit
) {
    val strings = LocalAppStrings.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left/Start HUD panel
                Column(
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TopArenaBar(
                        mode = gameState.mode,
                        currentRound = gameState.currentRound,
                        soundEnabled = settings.soundEnabled,
                        zoomEnabled = gameState.zoomEnabled,
                        onBack = onBack,
                        onToggleSound = onToggleSound,
                        onToggleZoom = onToggleZoom,
                        onClearPractice = if (gameState.mode == GameMode.PRACTICE) onClearPracticeBoard else null
                    )
                    ScoreboardRow(
                        players = gameState.players,
                        activeIndex = gameState.activePlayerIndex
                    )
                    TurnDetailsPanel(gameState = gameState)
                    PowerAndHintBar(gameState = gameState)
                }

                // Right/End 3D Viewport
                Box(
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxHeight()
                ) {
                    Dartboard3DCanvasBox(
                        gameState = gameState,
                        settings = settings,
                        onFlightImpact = onFlightImpact,
                        onThrowTriggered = onThrowTriggered,
                        onPowerFeedback = onPowerFeedback
                    )
                    HitCalloutOverlay(gameState = gameState)
                }
            }
        } else {
            // Portrait Layout
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TopArenaBar(
                        mode = gameState.mode,
                        currentRound = gameState.currentRound,
                        soundEnabled = settings.soundEnabled,
                        zoomEnabled = gameState.zoomEnabled,
                        onBack = onBack,
                        onToggleSound = onToggleSound,
                        onToggleZoom = onToggleZoom,
                        onClearPractice = if (gameState.mode == GameMode.PRACTICE) onClearPracticeBoard else null
                    )
                    ScoreboardRow(
                        players = gameState.players,
                        activeIndex = gameState.activePlayerIndex
                    )
                    TurnDetailsPanel(gameState = gameState)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Dartboard3DCanvasBox(
                        gameState = gameState,
                        settings = settings,
                        onFlightImpact = onFlightImpact,
                        onThrowTriggered = onThrowTriggered,
                        onPowerFeedback = onPowerFeedback
                    )
                    HitCalloutOverlay(gameState = gameState)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    PowerAndHintBar(gameState = gameState)
                }
            }
        }

        // Winner / Match Complete Overlay
        val winnerIdx = gameState.winnerIndex
        if (winnerIdx != null && winnerIdx in gameState.players.indices) {
            MatchResultOverlay(
                winner = gameState.players[winnerIdx],
                players = gameState.players,
                hasNextTournamentMatch = hasNextTournamentMatch,
                onRematch = onRematch,
                onNextTournamentMatch = onNextTournamentMatch,
                onBackHome = onBack
            )
        }
    }
}

@Composable
private fun Dartboard3DCanvasBox(
    gameState: GameUiState,
    settings: AppSettings,
    onFlightImpact: (DartHit) -> Unit,
    onThrowTriggered: (ThrowParameters) -> Unit,
    onPowerFeedback: (Float?) -> Unit
) {
    Dartboard3DView(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dartboard_3d_view"),
        embeddedDarts = gameState.embeddedDarts,
        activePlayerIndex = gameState.activePlayerIndex,
        canInteract = gameState.canHumanThrow,
        graphicsQuality = settings.graphicsQuality,
        showTrajectoryGuide = settings.showTrajectoryGuide || gameState.mode == GameMode.PRACTICE,
        zoomEnabled = gameState.zoomEnabled,
        pendingFlight = gameState.pendingFlight,
        flightId = gameState.flightId,
        onFlightImpact = onFlightImpact,
        onThrowTriggered = onThrowTriggered,
        onPowerFeedback = onPowerFeedback
    )
}

@Composable
private fun TopArenaBar(
    mode: GameMode,
    currentRound: Int,
    soundEnabled: Boolean,
    zoomEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleZoom: () -> Unit,
    onClearPractice: (() -> Unit)?
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("arena_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_back),
                    tint = WarmIvory
                )
            }
            Column {
                Text(
                    text = strings.modeTitle(mode),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampionshipGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val roundText = if (mode.maxRounds != null) {
                    "${strings.roundLabel} $currentRound/${mode.maxRounds}"
                } else {
                    "${strings.roundLabel} $currentRound" + if (mode.isCountdown) " • ${strings.doubleOutRuleHint}" else ""
                }
                Text(
                    text = roundText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onClearPractice != null) {
                IconButton(
                    onClick = onClearPractice,
                    modifier = Modifier.testTag("clear_practice_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CleaningServices,
                        contentDescription = strings.clearBoard,
                        tint = ElectricSapphire
                    )
                }
            }
            IconButton(
                onClick = onToggleZoom,
                modifier = Modifier.testTag("toggle_zoom_button")
            ) {
                Icon(
                    imageVector = if (zoomEnabled) Icons.Filled.ZoomOut else Icons.Filled.ZoomIn,
                    contentDescription = stringResource(id = R.string.cd_zoom_toggle),
                    tint = if (zoomEnabled) ChampionshipGold else WarmIvory
                )
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("toggle_sound_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = stringResource(id = R.string.cd_sound_toggle),
                    tint = if (soundEnabled) WarmIvory else TournamentCrimson
                )
            }
        }
    }
}

@Composable
private fun ScoreboardRow(
    players: List<PlayerMatchState>,
    activeIndex: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        players.forEachIndexed { idx, player ->
            val isActive = idx == activeIndex
            val accent = if (idx == 0) ChampionshipGold else ElectricSapphire
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) ArenaSurfaceElevated else ArenaSurface
                ),
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) accent else Color.White.copy(alpha = 0.08f)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) accent else MutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = String.format("AVG %.1f", player.threeDartAverage),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Text(
                        text = player.score.toString(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = WarmIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnDetailsPanel(gameState: GameUiState) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 3 Dart slots
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (slot in 0 until 3) {
                val hit = gameState.currentTurnHits.getOrNull(slot)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (hit != null) ArenaSurfaceElevated else ArenaSurface,
                    border = BorderStroke(
                        1.dp,
                        when {
                            hit == null -> Color.White.copy(alpha = 0.08f)
                            hit.points >= 50 -> ChampionshipGold
                            hit.multiplier >= 2 -> TournamentEmerald
                            else -> Color.White.copy(alpha = 0.22f)
                        }
                    ),
                    modifier = Modifier.width(66.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = hit?.label ?: "•",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (hit != null) WarmIvory else MutedSlate
                        )
                    }
                }
            }
        }

        // Checkout helper badge when <= 170
        if (gameState.checkoutSuggestion.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TournamentEmerald.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, TournamentEmerald.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "${strings.checkoutLabel}: ${gameState.checkoutSuggestion.joinToString(" • ") { it.label }}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = TournamentEmerald,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun PowerAndHintBar(gameState: GameUiState) {
    val strings = LocalAppStrings.current
    val power = gameState.dragPower
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ArenaSurface,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when {
                gameState.isAiThinking || gameState.activePlayer?.isAi == true -> {
                    Text(
                        text = strings.aiThinking,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectricSapphire
                    )
                }
                power != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.powerLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                        Text(
                            text = "${(power * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = WarmIvory
                        )
                    }
                    LinearProgressIndicator(
                        progress = { power },
                        color = when {
                            power in 0.45f..0.72f -> TournamentEmerald
                            power > 0.85f -> TournamentCrimson
                            else -> ChampionshipGold
                        },
                        trackColor = ArenaSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
                else -> {
                    Text(
                        text = strings.pullToThrowHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun HitCalloutOverlay(gameState: GameUiState) {
    val text = gameState.calloutText
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = text != null,
            enter = fadeIn() + scaleIn(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut()
        ) {
            if (text != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (gameState.calloutIsAlert) TournamentCrimson else ArenaObsidian.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.5.dp,
                        if (gameState.calloutIsAlert) WarmIvory else ChampionshipGold
                    )
                ) {
                    Text(
                        text = text,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = WarmIvory,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchResultOverlay(
    winner: PlayerMatchState,
    players: List<PlayerMatchState>,
    hasNextTournamentMatch: Boolean,
    onRematch: () -> Unit,
    onNextTournamentMatch: () -> Unit,
    onBackHome: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaObsidian.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ArenaSurface),
            border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ChampionshipGold.copy(alpha = 0.16f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = ChampionshipGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = if (!winner.isAi) strings.winnerTitle else strings.loserTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampionshipGold
                )
                Text(
                    text = winner.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    players.forEach { p ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArenaSurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(p.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                    Text(
                                        "${strings.threeDartAvgLabel}: ${String.format("%.1f", p.threeDartAverage)} • ${strings.highestTurnLabel}: ${p.highestTurn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlate
                                    )
                                }
                                Text(
                                    text = "${p.dartsThrown} ${strings.dartsThrownLabel}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = ChampionshipGold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (hasNextTournamentMatch) {
                    Button(
                        onClick = onNextTournamentMatch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ArenaObsidian
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.nextMatch, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onRematch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ArenaObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rematch_button")
                    ) {
                        Text(strings.rematch, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = onBackHome,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.backHome, color = WarmIvory)
                }
            }
        }
    }
}
