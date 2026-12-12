package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Filter3
import androidx.compose.material.icons.filled.Filter5
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiDifficulty
import com.example.database.PlayerEntity
import com.example.game.GameMode
import com.example.settings.AppLanguage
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

private data class GameModeCardItem(
    val mode: GameMode,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String
)

@Composable
fun HomeScreen(
    language: AppLanguage,
    players: List<PlayerEntity>,
    onToggleLanguage: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTournament: () -> Unit,
    onStartConfiguredMatch: (
        mode: GameMode,
        p1Name: String,
        p2Name: String?,
        startingScore: Int?,
        aiDifficulty: AiDifficulty
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    var pendingSetupMode by remember { mutableStateOf<GameMode?>(null) }

    val totalMatches = remember(players) { players.sumOf { it.matchesPlayed } }
    val totalWins = remember(players) { players.sumOf { it.matchesWon } }
    val bestAvg = remember(players) {
        players.maxOfOrNull { it.threeDartAverage } ?: 0f
    }

    val modeItems = remember(strings) {
        listOf(
            GameModeCardItem(GameMode.VS_AI, strings.modeVsAi, strings.modeVsAiDesc, Icons.Filled.Psychology, ChampionshipGold, "mode_vs_ai"),
            GameModeCardItem(GameMode.LOCAL_2P, strings.modeLocal2P, strings.modeLocal2PDesc, Icons.Filled.Group, ElectricSapphire, "mode_local_2p"),
            GameModeCardItem(GameMode.MODE_301, strings.mode301, strings.mode301Desc, Icons.Filled.Filter3, TournamentCrimson, "mode_301"),
            GameModeCardItem(GameMode.MODE_501, strings.mode501, strings.mode501Desc, Icons.Filled.Filter5, TournamentEmerald, "mode_501"),
            GameModeCardItem(GameMode.HIGH_SCORE, strings.modeHighScore, strings.modeHighScoreDesc, Icons.Filled.SportsScore, Color(0xFFFF8C42), "mode_high_score"),
            GameModeCardItem(GameMode.PRACTICE, strings.modePractice, strings.modePracticeDesc, Icons.Filled.TrackChanges, Color(0xFF4CC9F0), "mode_practice"),
            GameModeCardItem(GameMode.TOURNAMENT, strings.modeTournament, strings.modeTournamentDesc, Icons.Filled.EmojiEvents, ChampionshipGold, "mode_tournament")
        )
    }

    Scaffold(
        containerColor = ArenaObsidian,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val columns = if (maxWidth >= 600.dp) 2 else 1

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 960.dp)
                    .align(Alignment.TopCenter)
                    .testTag("home_modes_grid")
            ) {
                // Hero Banner Header
                item(span = { GridItemSpan(columns) }) {
                    HeroHeaderCard(
                        language = language,
                        onToggleLanguage = onToggleLanguage,
                        onOpenStats = onOpenStats,
                        onOpenSettings = onOpenSettings
                    )
                }

                // Career Overview Strip
                item(span = { GridItemSpan(columns) }) {
                    CareerStatsStrip(
                        matches = totalMatches,
                        wins = totalWins,
                        avg = bestAvg,
                        onClick = onOpenStats
                    )
                }

                // Section Title
                item(span = { GridItemSpan(columns) }) {
                    Text(
                        text = strings.selectMode,
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }

                // 7 Game Mode Cards
                items(modeItems, key = { it.mode.name }) { item ->
                    ModeCard(
                        item = item,
                        onClick = {
                            if (item.mode == GameMode.TOURNAMENT) {
                                onOpenTournament()
                            } else {
                                pendingSetupMode = item.mode
                            }
                        }
                    )
                }
            }
        }
    }

    pendingSetupMode?.let { mode ->
        MatchSetupDialog(
            mode = mode,
            existingPlayers = players,
            onDismiss = { pendingSetupMode = null },
            onConfirm = { p1, p2, startScore, aiDiff ->
                pendingSetupMode = null
                onStartConfiguredMatch(mode, p1, p2, startScore, aiDiff)
            }
        )
    }
}

@Composable
private fun HeroHeaderCard(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = ArenaSurface),
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_arena_hero_1796919413719),
                contentDescription = stringResource(id = R.string.cd_arena_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ArenaObsidian.copy(alpha = 0.55f),
                                ArenaObsidian.copy(alpha = 0.35f),
                                ArenaObsidian.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // Top action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ArenaObsidian.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleLanguage() }
                        .testTag("toggle_language_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = ChampionshipGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.AR) "EN" else "العربية",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmIvory
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = ArenaObsidian.copy(alpha = 0.75f)
                    ) {
                        IconButton(
                            onClick = onOpenStats,
                            modifier = Modifier.testTag("open_stats_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = stringResource(id = R.string.cd_stats),
                                tint = ChampionshipGold
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = ArenaObsidian.copy(alpha = 0.75f)
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(id = R.string.cd_settings),
                                tint = WarmIvory
                            )
                        }
                    }
                }
            }

            // Bottom title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = strings.appTitle,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = ChampionshipGold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = strings.subtitleHero,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.offlineBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = TournamentEmerald
                )
            }
        }
    }
}

@Composable
private fun CareerStatsStrip(
    matches: Int,
    wins: Int,
    avg: Float,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaSurface),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatMiniItem(label = strings.matchesLabel, value = matches.toString())
            StatMiniItem(label = strings.winsLabel, value = wins.toString(), highlight = TournamentEmerald)
            StatMiniItem(label = strings.avgLabel, value = String.format("%.1f", avg), highlight = ChampionshipGold)
        }
    }
}

@Composable
private fun StatMiniItem(label: String, value: String, highlight: Color = WarmIvory) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = highlight
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSlate
        )
    }
}

@Composable
private fun ModeCard(
    item: GameModeCardItem,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(item.tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = item.accent.copy(alpha = 0.16f),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MatchSetupDialog(
    mode: GameMode,
    existingPlayers: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onConfirm: (p1: String, p2: String?, startingScore: Int?, aiDiff: AiDifficulty) -> Unit
) {
    val strings = LocalAppStrings.current
    val defaultP1 = existingPlayers.firstOrNull()?.name ?: "Player 1"
    var p1Name by remember { mutableStateOf(defaultP1) }
    var p2Name by remember { mutableStateOf("Player 2") }
    var aiDiff by remember { mutableStateOf(AiDifficulty.MEDIUM) }
    var startScore by remember {
        mutableIntStateOf(if (mode == GameMode.MODE_301) 301 else 501)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        titleContentColor = WarmIvory,
        title = {
            Column {
                Text(text = strings.modeTitle(mode), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = strings.setupMatch,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = p1Name,
                    onValueChange = { p1Name = it.take(18) },
                    label = { Text(strings.player1Name) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_p1_input")
                )

                if (mode == GameMode.LOCAL_2P) {
                    OutlinedTextField(
                        value = p2Name,
                        onValueChange = { p2Name = it.take(18) },
                        label = { Text(strings.player2Name) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_p2_input")
                    )
                }

                if (mode == GameMode.VS_AI) {
                    Text(
                        text = strings.aiDifficultyLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampionshipGold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = aiDiff == diff,
                                onClick = { aiDiff = diff },
                                label = { Text(strings.difficultyLabel(diff)) }
                            )
                        }
                    }
                }

                if (mode == GameMode.VS_AI || mode == GameMode.LOCAL_2P) {
                    Text(
                        text = strings.startingPointsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampionshipGold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(301, 501).forEach { pts ->
                            FilterChip(
                                selected = startScore == pts,
                                onClick = { startScore = pts },
                                label = { Text(pts.toString()) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val overrideScore = when (mode) {
                        GameMode.VS_AI, GameMode.LOCAL_2P -> startScore
                        else -> null
                    }
                    onConfirm(
                        p1Name,
                        if (mode == GameMode.LOCAL_2P) p2Name else null,
                        overrideScore,
                        aiDiff
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampionshipGold,
                    contentColor = ArenaObsidian
                ),
                modifier = Modifier.testTag("confirm_start_match_button")
            ) {
                Text(strings.startMatch, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = MutedSlate)
            }
        }
    )
}
