package com.mmbsmm.tgcompose.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.ThemeController

/** M3 Expressive shape scale: much rounder containers than classic M3. */
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(44.dp),
)

val ExpressiveTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
)

/** Build the MD3E colour scheme from a built-in palette using ColorBlender-style harmony. */
private fun paletteColorScheme(p: BuiltInPalette, dark: Boolean, mode: BlendMode): androidx.compose.material3.ColorScheme {
    val swatches = blendPalette(if (dark) p.accent2 else p.accent, mode)
    val primary = swatches[0]
    val secondary = swatches[1]
    val tertiary = swatches[2]
    val surface = if (dark) p.ink else p.paper
    val surfaceContainer = if (dark) p.ink2.copy(alpha = 0.35f) else p.paper2
    val onSurface = if (dark) p.paper else p.ink
    val outline = if (dark) p.ink2 else p.olive
    return if (dark) {
        darkColorScheme(
            primary = primary, secondary = secondary, tertiary = tertiary,
            background = p.ink, surface = surface, surfaceContainer = surfaceContainer,
            onSurface = onSurface, onSurfaceVariant = p.ink2, outline = outline,
            primaryContainer = primary.copy(alpha = 0.28f), onPrimaryContainer = p.paper2,
        )
    } else {
        lightColorScheme(
            primary = primary, secondary = secondary, tertiary = tertiary,
            background = p.paper, surface = surface, surfaceContainer = surfaceContainer,
            onSurface = onSurface, onSurfaceVariant = p.ink2, outline = outline,
            primaryContainer = primary.copy(alpha = 0.14f), onPrimaryContainer = p.ink,
        )
    }
}

@Composable
private fun md3eColorScheme(a: Appearance, dark: Boolean, context: Context): androidx.compose.material3.ColorScheme {
    return if (a.effectiveMonet) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        paletteColorScheme(a.palette, dark, a.blendMode)
    }
}

/**
 * One entry point, two real design systems:
 *  - MD3E wraps content in MaterialTheme (material3 1.5.0 expressive shapes / typography)
 *    with either wallpaper Monet or a 7-palette-derived scheme.
 *  - MIUIX wraps content in MiuixTheme with a ThemeController; MonetSystem with null
 *    keyColor uses the wallpaper, Monet* with a keyColor seeds from the chosen palette.
 */
@Composable
fun AppTheme(a: Appearance, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val dark = if (a.followSystemDark) systemDark else a.dark

    when (a.style) {
        UiStyle.MD3E -> {
            MaterialTheme(
                colorScheme = md3eColorScheme(a, dark, context),
                shapes = ExpressiveShapes,
                typography = ExpressiveTypography,
                content = content,
            )
        }
        UiStyle.MIUIX -> {
            val controller = remember(a.colorSource, a.palette, a.followSystemDark, a.dark, systemDark) {
                val mode = if (a.followSystemDark) ColorSchemeMode.MonetSystem
                    else if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
                // null keyColor => system wallpaper; non-null => seed from the built-in palette.
                val seed = if (a.colorSource == ColorSource.BUILT_IN) a.palette.accent else null
                ThemeController(colorSchemeMode = mode, keyColor = seed, isDark = if (a.followSystemDark) null else dark)
            }
            MiuixTheme(controller = controller, content = content)
        }
    }
}
