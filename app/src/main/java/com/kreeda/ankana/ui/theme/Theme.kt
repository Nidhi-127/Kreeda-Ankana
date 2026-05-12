package com.kreeda.ankana.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary                = ElectricPurple,
    onPrimary              = DarkOnBackground,
    primaryContainer       = PurpleDark,
    onPrimaryContainer     = PurpleContainer,
    secondary              = NeonTeal,
    onSecondary            = DarkBackground,
    secondaryContainer     = TealContainer,
    onSecondaryContainer   = DarkBackground,
    tertiary               = NeonTeal,
    background             = DarkBackground,
    onBackground           = DarkOnBackground,
    surface                = DarkSurface,
    onSurface              = DarkOnSurface,
    surfaceVariant         = DarkSurfaceContainer,
    onSurfaceVariant       = DarkOnSurfaceVariant,
    outline                = DarkOutline,
    outlineVariant         = DarkOutlineVariant,
    error                  = CrimsonRed,
)

private val LightColorScheme = lightColorScheme(
    primary                = ElectricPurple,
    onPrimary              = LightBackground,
    primaryContainer       = PurpleContainer,
    onPrimaryContainer     = OnPurpleContainer,
    secondary              = TealDark,
    onSecondary            = LightBackground,
    secondaryContainer     = TealContainer,
    onSecondaryContainer   = OnPurpleContainer,
    tertiary               = NeonTeal,
    background             = LightBackground,
    onBackground           = LightOnBackground,
    surface                = LightSurface,
    onSurface              = LightOnSurface,
    surfaceVariant         = LightSurfaceContainerHigh,
    onSurfaceVariant       = LightOnSurfaceVariant,
    outline                = LightOutline,
    outlineVariant         = LightOutlineVariant,
    error                  = CrimsonRed,
)

@Composable
fun KreedaAnkanaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = KreedaTypography,
        content     = content
    )
}
