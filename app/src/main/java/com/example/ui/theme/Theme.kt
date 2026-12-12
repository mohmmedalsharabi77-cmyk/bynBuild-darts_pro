package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val DartsDarkColorScheme = darkColorScheme(
    primary = ChampionshipGold,
    onPrimary = ArenaObsidian,
    primaryContainer = ChampionshipGoldDark,
    onPrimaryContainer = WarmIvory,
    secondary = ElectricSapphire,
    onSecondary = ArenaObsidian,
    tertiary = TournamentEmerald,
    onTertiary = WarmIvory,
    error = TournamentCrimson,
    onError = WarmIvory,
    background = ArenaObsidian,
    onBackground = WarmIvory,
    surface = ArenaSurface,
    onSurface = WarmIvory,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = ArenaBorder
)

private val DartsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun DartsProTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DartsDarkColorScheme,
        typography = buildDartsTypography(isArabic),
        shapes = DartsShapes,
        content = content
    )
}
