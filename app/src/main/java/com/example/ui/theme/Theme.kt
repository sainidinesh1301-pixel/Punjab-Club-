package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val PunjabClubColorScheme = darkColorScheme(
    primary = ClubYellow,
    onPrimary = InkBlack,
    primaryContainer = RoyalBlueBadge,
    onPrimaryContainer = ClubYellow,
    secondary = FacebookBlue,
    onSecondary = PureWhite,
    secondaryContainer = RoyalBlueCardElevated,
    onSecondaryContainer = PureWhite,
    tertiary = MobileGreen,
    onTertiary = PureWhite,
    background = RoyalBlueDeep,
    onBackground = PureWhite,
    surface = RoyalBlueMid,
    onSurface = PureWhite,
    surfaceVariant = RoyalBlueCard,
    onSurfaceVariant = SoftWhite,
    surfaceContainerLowest = RoyalBlueBadge,
    surfaceContainerLow = RoyalBlueDeep,
    surfaceContainer = RoyalBlueCard,
    surfaceContainerHigh = RoyalBlueCardElevated,
    surfaceContainerHighest = RoyalBlueBright,
    outline = ClubYellow,
    outlineVariant = ClubYellow.copy(alpha = 0.45f),
    error = GmailRed,
    onError = PureWhite
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PunjabClubTheme(
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    val boostedDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * 1.15f).coerceIn(1.12f, 1.32f)
    )
    CompositionLocalProvider(LocalDensity provides boostedDensity) {
        MaterialTheme(
            colorScheme = PunjabClubColorScheme,
            typography = AppTypography,
            shapes = AppShapes
        ) {
            ProvideTextStyle(
                value = TextStyle(
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                content = content
            )
        }
    }
}
