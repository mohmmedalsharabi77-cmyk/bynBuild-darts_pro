package com.example.ui.settings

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.settings.AppLanguage
import com.example.settings.AppSettings
import com.example.settings.GraphicsQuality
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.TournamentCrimson
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetSoundVolume: (Float) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onSetGraphicsQuality: (GraphicsQuality) -> Unit,
    onSetShowTrajectoryGuide: (Boolean) -> Unit,
    onClearHistory: () -> Unit
) {
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = ArenaObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(strings.settingsTitle, color = WarmIvory) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = WarmIvory
                        )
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Language Card
                item {
                    SettingCard(title = strings.languageLabel) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = settings.language == AppLanguage.AR,
                                onClick = { onSetLanguage(AppLanguage.AR) },
                                label = { Text("العربية (RTL)") },
                                modifier = Modifier.testTag("lang_ar_chip")
                            )
                            FilterChip(
                                selected = settings.language == AppLanguage.EN,
                                onClick = { onSetLanguage(AppLanguage.EN) },
                                label = { Text("English (LTR)") },
                                modifier = Modifier.testTag("lang_en_chip")
                            )
                        }
                    }
                }

                // Sound & Volume Card
                item {
                    SettingCard(title = strings.soundEffectsLabel) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.soundEffectsLabel, color = WarmIvory)
                            Switch(
                                checked = settings.soundEnabled,
                                onCheckedChange = onSetSoundEnabled,
                                modifier = Modifier.testTag("sound_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${strings.volumeLabel}: ${(settings.soundVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                        Slider(
                            value = settings.soundVolume,
                            onValueChange = onSetSoundVolume,
                            enabled = settings.soundEnabled,
                            colors = SliderDefaults.colors(
                                thumbColor = ChampionshipGold,
                                activeTrackColor = ChampionshipGold
                            )
                        )
                    }
                }

                // Vibration & Trajectory Guide
                item {
                    SettingCard(title = strings.vibrationLabel) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.vibrationLabel, color = WarmIvory)
                            Switch(
                                checked = settings.vibrationEnabled,
                                onCheckedChange = onSetVibrationEnabled,
                                modifier = Modifier.testTag("vibration_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.trajectoryGuideLabel, color = WarmIvory)
                                Text(
                                    strings.trajectoryGuideDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                            Switch(
                                checked = settings.showTrajectoryGuide,
                                onCheckedChange = onSetShowTrajectoryGuide,
                                modifier = Modifier.testTag("trajectory_switch")
                            )
                        }
                    }
                }

                // 3D Graphics Quality
                item {
                    SettingCard(title = strings.graphicsQualityLabel) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GraphicsQuality.entries.forEach { q ->
                                FilterChip(
                                    selected = settings.graphicsQuality == q,
                                    onClick = { onSetGraphicsQuality(q) },
                                    label = { Text(strings.qualityLabel(q)) },
                                    modifier = Modifier.testTag("quality_${q.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Clear History
                item {
                    OutlinedButton(
                        onClick = {
                            onClearHistory()
                            scope.launch {
                                snackbarHostState.showSnackbar(strings.clearHistoryConfirm)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.clearHistoryButton, color = TournamentCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ChampionshipGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
