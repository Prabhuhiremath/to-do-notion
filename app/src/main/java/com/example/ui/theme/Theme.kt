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

private val DarkColorScheme = darkColorScheme(
    primary = WorkspacePrimaryDark,
    onPrimary = WorkspaceTextPrimaryDark,
    secondary = WorkspaceSecondaryDark,
    onSecondary = WorkspaceTextPrimaryDark,
    background = WorkspaceBackgroundDark,
    onBackground = WorkspaceTextPrimaryDark,
    surface = WorkspaceSurfaceDark,
    onSurface = WorkspaceTextPrimaryDark,
    surfaceVariant = WorkspaceSecondaryDark,
    onSurfaceVariant = WorkspaceTextSecondaryDark,
    outline = WorkspaceOutlineDark,
    error = AccentRed,
    tertiary = SleekIndigo500
)

private val LightColorScheme = lightColorScheme(
    primary = WorkspacePrimaryLight,
    onPrimary = WorkspaceSurfaceLight,
    secondary = WorkspaceSecondaryLight,
    onSecondary = WorkspaceTextPrimaryLight,
    background = WorkspaceBackgroundLight,
    onBackground = WorkspaceTextPrimaryLight,
    surface = WorkspaceSurfaceLight,
    onSurface = WorkspaceTextPrimaryLight,
    surfaceVariant = WorkspaceSurfaceLight,
    onSurfaceVariant = WorkspaceTextSecondaryLight,
    outline = WorkspaceOutlineLight,
    error = AccentRed,
    tertiary = SleekIndigo500
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is intentionally bypassed here to enforce the branded strict notion/linear colors
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
