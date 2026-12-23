package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.ThemeColorOption
import com.example.data.ThemeModeOption

val VyaparShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun VyaparTheme(
    themeColor: ThemeColorOption = ThemeColorOption.VYAPAR_RED,
    themeMode: ThemeModeOption = ThemeModeOption.LIGHT,
    appTheme: AppThemeData? = null,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeModeOption.SYSTEM -> isSystemInDarkTheme()
        ThemeModeOption.LIGHT -> false
        ThemeModeOption.DARK -> true
    }

    val colorScheme = if (isDark) {
        val (primary, container, onContainer) = if (appTheme != null) {
            Triple(appTheme.primary, appTheme.primary.copy(alpha = 0.25f), appTheme.primary)
        } else when (themeColor) {
            ThemeColorOption.VYAPAR_RED -> Triple(VyaparRedDarkPrimary, VyaparRedDarkContainer, VyaparRedContainer)
            ThemeColorOption.ROYAL_BLUE -> Triple(RoyalBlueDarkPrimary, RoyalBlueDarkContainer, RoyalBlueContainer)
            ThemeColorOption.EMERALD_GREEN -> Triple(EmeraldDarkPrimary, EmeraldDarkContainer, EmeraldContainer)
            ThemeColorOption.DEEP_INDIGO -> Triple(DeepIndigoDarkPrimary, DeepIndigoDarkContainer, DeepIndigoContainer)
        }
        darkColorScheme(
            primary = primary,
            onPrimary = if (primary == Color(0xFF000000)) Color(0xFFFFD700) else Color.White,
            primaryContainer = container,
            onPrimaryContainer = onContainer,
            secondary = InfoBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFF15375E),
            onSecondaryContainer = InfoBlueContainer,
            tertiary = ReceiveGreen,
            onTertiary = Color.White,
            background = VyaparDarkBg,
            onBackground = VyaparDarkOnBg,
            surface = VyaparDarkSurface,
            onSurface = VyaparDarkOnBg,
            surfaceVariant = VyaparDarkSurfaceVariant,
            onSurfaceVariant = VyaparDarkOnSurfaceVariant,
            outline = VyaparDarkOutline,
            error = VyaparRedDarkPrimary
        )
    } else {
        if (appTheme != null) {
            val primary = appTheme.primary
            val background = appTheme.background
            val card = appTheme.card
            lightColorScheme(
                primary = primary,
                onPrimary = if (primary == Color(0xFF000000)) Color(0xFFFFD700) else Color.White,
                primaryContainer = primary.copy(alpha = 0.14f),
                onPrimaryContainer = if (primary == Color(0xFF000000)) Color(0xFF1E1E1E) else primary,
                secondary = if (primary == Color(0xFF000000)) Color(0xFFB8860B) else primary,
                onSecondary = Color.White,
                secondaryContainer = primary.copy(alpha = 0.08f),
                onSecondaryContainer = primary,
                tertiary = ReceiveGreen,
                onTertiary = Color.White,
                background = background,
                onBackground = Color(0xFF111827),
                surface = card,
                onSurface = Color(0xFF111827),
                surfaceVariant = background,
                onSurfaceVariant = Color(0xFF4B5563),
                outline = primary.copy(alpha = 0.35f),
                error = PayRed
            )
        } else {
            val (primary, container, onContainer) = when (themeColor) {
                ThemeColorOption.VYAPAR_RED -> Triple(VyaparRedPrimary, VyaparRedContainer, VyaparRedOnContainer)
                ThemeColorOption.ROYAL_BLUE -> Triple(RoyalBluePrimary, RoyalBlueContainer, RoyalBlueOnContainer)
                ThemeColorOption.EMERALD_GREEN -> Triple(EmeraldPrimary, EmeraldContainer, EmeraldOnContainer)
                ThemeColorOption.DEEP_INDIGO -> Triple(DeepIndigoPrimary, DeepIndigoContainer, DeepIndigoOnContainer)
            }
            lightColorScheme(
                primary = primary,
                onPrimary = Color.White,
                primaryContainer = container,
                onPrimaryContainer = onContainer,
                secondary = InfoBlue,
                onSecondary = Color.White,
                secondaryContainer = InfoBlueContainer,
                onSecondaryContainer = Color(0xFF0A2E57),
                tertiary = ReceiveGreen,
                onTertiary = Color.White,
                background = VyaparLightBg,
                onBackground = VyaparLightOnBg,
                surface = VyaparLightSurface,
                onSurface = VyaparLightOnBg,
                surfaceVariant = VyaparLightSurfaceVariant,
                onSurfaceVariant = VyaparLightOnSurfaceVariant,
                outline = VyaparLightOutline,
                error = PayRed
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KharchaTypography,
        shapes = VyaparShapes,
        content = content
    )
}
