package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val CleanMinimalismLightColorScheme = lightColorScheme(
    primary = PrimaryVibrant,
    onPrimary = SurfaceMinimal,
    primaryContainer = PrimaryContainerVibrant,
    onPrimaryContainer = OnPrimaryContainerVibrant,
    background = BackgroundMinimal,
    onBackground = OnBackgroundMinimal,
    surface = SurfaceMinimal,
    onSurface = OnSurfaceMinimal,
    surfaceVariant = SurfaceVariantMinimal,
    onSurfaceVariant = OnSurfaceVariantMinimal,
    outline = OutlineMinimal,
    outlineVariant = OutlineVariantMinimal,
    secondary = SecondaryVibrant,
    secondaryContainer = SecondaryContainerVibrant,
    onSecondaryContainer = OnSecondaryContainerVibrant
)

private val CleanMinimalismDarkColorScheme = darkColorScheme(
    primary = PrimaryContainerVibrant,
    onPrimary = OnPrimaryContainerVibrant,
    primaryContainer = PrimaryVibrant,
    onPrimaryContainer = PrimaryContainerVibrant,
    background = OnBackgroundMinimal,
    onBackground = BackgroundMinimal,
    surface = OnSurfaceMinimal,
    onSurface = SurfaceMinimal,
    surfaceVariant = OnSurfaceVariantMinimal,
    onSurfaceVariant = SurfaceVariantMinimal,
    outline = OutlineVariantMinimal,
    outlineVariant = OutlineMinimal,
    secondary = SecondaryContainerVibrant,
    secondaryContainer = SecondaryVibrant,
    onSecondaryContainer = SecondaryContainerVibrant
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set default to false to ensure the designed Clean Minimalism color identity remains pristine
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CleanMinimalismDarkColorScheme
        else -> CleanMinimalismLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
