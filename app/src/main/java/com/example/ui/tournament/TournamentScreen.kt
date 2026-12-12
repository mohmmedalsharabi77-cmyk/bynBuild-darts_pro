package com.example.ui.tournament

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiDifficulty
import com.example.game.TournamentBracket
import com.example.game.TournamentMatch
import com.example.game.TournamentParticipant
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricSapphire
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.TournamentEmerald
import com.example.ui.theme.WarmIvory

private data class ParticipantDraft(
    val name: String,
    val isAi: Boolean,
    val diff: AiDifficulty
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentScreen(
    bracket: TournamentBracket?,
    onBack: () -> Unit,
    onCreateBracket: (List<TournamentParticipant>) -> Unit,
    onResetBracket: () -> Unit,
    onPlayMatch: (TournamentMatch) -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        containerColor = ArenaObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.tournamentTitle, color = WarmIvory) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = WarmIvory
                        )
                    }
                },
                actions = {
                    if (bracket != null) {
                        IconButton(onClick = onResetBracket) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = strings.resetBracket,
                                tint = ChampionshipGold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ArenaSurface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (bracket == null) {
                TournamentBuilderContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    onCreateBracket = onCreateBracket
                )
            } else {
                TournamentBracketContent(
                    bracket = bracket,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp),
                    onPlayMatch = onPlayMatch,
                    onResetBracket = onResetBracket
                )
            }
        }
    }
}

@Composable
private fun TournamentBuilderContent(
    modifier: Modifier = Modifier,
    onCreateBracket: (List<TournamentParticipant>) -> Unit
) {
    val strings = LocalAppStrings.current
    var bracketSize by remember { mutableIntStateOf(4) }
    val drafts = remember {
        mutableStateListOf(
            ParticipantDraft("Player 1", false, AiDifficulty.MEDIUM),
            ParticipantDraft("Alex AI", true, AiDifficulty.EASY),
            ParticipantDraft("Maya AI", true, AiDifficulty.MEDIUM),
            ParticipantDraft("Viktor Pro", true, AiDifficulty.PRO),
            ParticipantDraft("Sam", false, AiDifficulty.MEDIUM),
            ParticipantDraft("Leo AI", true, AiDifficulty.EASY),
            ParticipantDraft("Nadia AI", true, AiDifficulty.MEDIUM),
            ParticipantDraft("Kaito Pro", true, AiDifficulty.PRO)
        )
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.playersCountLabel, style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(4, 8).forEach { count ->
                            FilterChip(
                                selected = bracketSize == count,
                                onClick = { bracketSize = count },
                                label = { Text("$count") }
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(drafts.take(bracketSize)) { index, draft ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedTextField(
                            value = draft.name,
                            onValueChange = { drafts[index] = draft.copy(name = it.take(18)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (draft.isAi) strings.aiLabel else strings.humanLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (draft.isAi) ElectricSapphire else ChampionshipGold
                            )
                            Switch(
                                checked = draft.isAi,
                                onCheckedChange = { drafts[index] = draft.copy(isAi = it) }
                            )
                        }
                    }
                    if (draft.isAi) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AiDifficulty.entries.forEach { d ->
                                FilterChip(
                                    selected = draft.diff == d,
                                    onClick = { drafts[index] = draft.copy(diff = d) },
                                    label = { Text(strings.difficultyLabel(d)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val participants = drafts.take(bracketSize).mapIndexed { idx, d ->
                        TournamentParticipant(
                            id = idx + 1,
                            name = d.name.trim().ifEmpty { "Player ${idx + 1}" },
                            isAi = d.isAi,
                            aiDifficulty = d.diff
                        )
                    }
                    onCreateBracket(participants)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampionshipGold,
                    contentColor = ArenaObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("create_tournament_button")
            ) {
                Text(strings.createBracket, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TournamentBracketContent(
    bracket: TournamentBracket,
    modifier: Modifier = Modifier,
    onPlayMatch: (TournamentMatch) -> Unit,
    onResetBracket: () -> Unit
) {
    val strings = LocalAppStrings.current
    val rounds = bracket.matches.groupBy { it.roundIndex }.toSortedMap()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        bracket.champion?.let { champ ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                    border = BorderStroke(1.5.dp, ChampionshipGold),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = ChampionshipGold,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.championBanner, style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                            Text(champ.name, style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                        }
                        Button(
                            onClick = onResetBracket,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian)
                        ) {
                            Text(strings.resetBracket)
                        }
                    }
                }
            }
        }

        rounds.forEach { (roundIdx, matchesInRound) ->
            item {
                val roundTitle = when {
                    bracket.size == 8 && roundIdx == 0 -> strings.quarterfinal
                    (bracket.size == 8 && roundIdx == 1) || (bracket.size == 4 && roundIdx == 0) -> strings.semifinal
                    else -> strings.finalRound
                }
                Text(
                    text = roundTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampionshipGold
                )
            }

            itemsIndexed(matchesInRound) { _, match ->
                val isNext = bracket.currentPlayableMatch?.matchId == match.matchId
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isNext) ArenaSurfaceElevated else ArenaSurface
                    ),
                    border = BorderStroke(
                        width = if (isNext) 1.5.dp else 1.dp,
                        color = if (isNext) ChampionshipGold else Color.White.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BracketPlayerRow(
                                name = match.player1?.name ?: "TBD",
                                isWinner = match.winner != null && match.winner.id == match.player1?.id
                            )
                            BracketPlayerRow(
                                name = match.player2?.name ?: "TBD",
                                isWinner = match.winner != null && match.winner.id == match.player2?.id
                            )
                        }

                        if (match.isReadyToPlay) {
                            Button(
                                onClick = { onPlayMatch(match) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampionshipGold,
                                    contentColor = ArenaObsidian
                                ),
                                modifier = Modifier.testTag("play_tournament_match_${match.matchId}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.playMatch, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BracketPlayerRow(name: String, isWinner: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isWinner) TournamentEmerald.copy(alpha = 0.18f) else ArenaObsidian.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(0.92f)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
            color = if (isWinner) TournamentEmerald else WarmIvory,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
