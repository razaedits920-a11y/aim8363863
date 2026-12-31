package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = VelvetRosePrimary,
    onPrimary = VelvetRoseOnPrimary,
    primaryContainer = DustyRoseContainer,
    onPrimaryContainer = DeepGarnetOnContainer,
    secondary = ChampagneGoldSecondary,
    onSecondary = VelvetRoseOnPrimary,
    secondaryContainer = SoftAmberContainer,
    onSecondaryContainer = EspressoGoldOnContainer,
    tertiary = SageDuskTertiary,
    onTertiary = VelvetRoseOnPrimary,
    tertiaryContainer = SoftSageContainer,
    onTertiaryContainer = EspressoInk,
    background = ParchmentBackground,
    onBackground = EspressoInk,
    surface = IvorySurface,
    onSurface = EspressoInk,
    surfaceVariant = BlushLinenVariant,
    onSurfaceVariant = WarmCocoa,
    outline = RoseOutline,
    outlineVariant = RoseOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = RoseGoldPrimary,
    onPrimary = DeepPlumOnPrimary,
    primaryContainer = DeepGarnetContainer,
    onPrimaryContainer = BlushOnDarkContainer,
    secondary = BurnishedChampagneSecondary,
    onSecondary = DeepPlumOnPrimary,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = CreamOnDarkAmber,
    tertiary = MutedSageDarkTertiary,
    onTertiary = DarkSageContainer,
    tertiaryContainer = DarkSageContainer,
    onTertiaryContainer = WarmPearl,
    background = MidnightBackground,
    onBackground = WarmPearl,
    surface = DarkVelvetSurface,
    onSurface = WarmPearl,
    surfaceVariant = DarkRoseAshVariant,
    onSurfaceVariant = RoseTaupe,
    outline = DarkRoseOutline,
    outlineVariant = DarkRoseOutlineVariant
)

val StoryShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OurForeverStoryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = StoryShapes,
        content = content
    )
}
