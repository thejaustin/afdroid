package dev.afdroid.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Violet40,
    onPrimary = Violet99,
    primaryContainer = Violet90,
    onPrimaryContainer = Violet10,
    secondary = NeutralVariant30,
    onSecondary = Neutral99,
    secondaryContainer = NeutralVariant90,
    onSecondaryContainer = NeutralVariant30,
    tertiary = Violet30,
    onTertiary = Violet99,
    tertiaryContainer = Violet95,
    onTertiaryContainer = Violet10,
    error = VioletError,
    onError = VioletOnError,
    errorContainer = VioletErrorContainer,
    onErrorContainer = VioletOnErrorContainer,
    background = Neutral99,
    onBackground = Neutral10,
    surface = Neutral99,
    onSurface = Neutral10,
    surfaceVariant = NeutralVariant90,
    onSurfaceVariant = NeutralVariant30,
    outline = NeutralVariant50
)

private val DarkColors = darkColorScheme(
    primary = Violet80,
    onPrimary = Violet20,
    primaryContainer = Violet30,
    onPrimaryContainer = Violet90,
    secondary = NeutralVariant80,
    onSecondary = Neutral20,
    secondaryContainer = NeutralVariant30,
    onSecondaryContainer = NeutralVariant90,
    tertiary = Violet80,
    onTertiary = Violet10,
    tertiaryContainer = Violet20,
    onTertiaryContainer = Violet90,
    error = VioletError,
    onError = VioletOnError,
    errorContainer = VioletOnErrorContainer,
    onErrorContainer = VioletErrorContainer,
    background = Neutral10,
    onBackground = Neutral90,
    surface = Neutral10,
    onSurface = Neutral90,
    surfaceVariant = NeutralVariant30,
    onSurfaceVariant = NeutralVariant80,
    outline = NeutralVariant60
)

@Composable
fun AfdroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AfdroidTypography,
        content = content
    )
}
