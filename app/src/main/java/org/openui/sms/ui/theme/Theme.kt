package org.openui.sms.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.openui.sms.data.AppSettings
import java.io.File

data class AppCustomColors(
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primaryBrand: Color,
    val onAccent: Color,
    val dialerGreen: Color,
    val actionRed: Color,
    val incomingBubble: Color,
    val isDark: Boolean,
    val isExpressive: Boolean
)

val LocalAppColors = staticCompositionLocalOf {
    AppCustomColors(
        background = OpenUIBlack,
        surface = OpenUISurface,
        card = OpenUICardBackground,
        cardElevated = OpenUIPillBackground,
        divider = OpenUIDivider,
        textPrimary = OpenUITextPrimary,
        textSecondary = OpenUITextSecondary,
        textMuted = OpenUITextSecondary,
        primaryBrand = Color(0xFF00A88F),
        onAccent = Color.White,
        dialerGreen = Color(0xFF00C853),
        actionRed = Color(0xFFFF5252),
        incomingBubble = OpenUIIncomingBubble,
        isDark = true,
        isExpressive = false
    )
}

object AppTheme {
    val colors: AppCustomColors
        @Composable
        get() = LocalAppColors.current
}

private val OpenUIDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00A88F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF00A88F),
    onPrimaryContainer = Color.White,
    secondary = OpenUIAvatarBlue,
    onSecondary = Color.White,
    tertiary = OpenUIPillBackground,
    background = OpenUIBlack,
    onBackground = OpenUITextPrimary,
    surface = OpenUISurface,
    onSurface = OpenUITextPrimary,
    surfaceVariant = OpenUICardBackground,
    onSurfaceVariant = OpenUITextSecondary,
    outline = OpenUIDivider
)

private val OpenUILightColorScheme = lightColorScheme(
    primary = Color(0xFF008069),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF008069),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF4A68D6),
    onSecondary = Color.White,
    tertiary = OpenUILightPill,
    background = OpenUILightBackground,
    onBackground = OpenUILightTextPrimary,
    surface = OpenUILightSurface,
    onSurface = OpenUILightTextPrimary,
    surfaceVariant = OpenUILightCard,
    onSurfaceVariant = OpenUILightTextSecondary,
    outline = OpenUILightDivider
)

/** Maps a Material color scheme onto the app palette (used by Monet / custom seed colors). */
private fun appColorsFromScheme(
    scheme: ColorScheme,
    isDark: Boolean,
    isExpressive: Boolean
): AppCustomColors = AppCustomColors(
    background = scheme.background,
    surface = scheme.surface,
    card = scheme.surfaceVariant,
    cardElevated = scheme.secondaryContainer,
    divider = scheme.outlineVariant,
    textPrimary = scheme.onSurface,
    textSecondary = scheme.onSurfaceVariant,
    textMuted = scheme.onSurfaceVariant.copy(alpha = 0.72f),
    primaryBrand = scheme.primary,
    onAccent = scheme.onPrimary,
    dialerGreen = scheme.tertiary,
    actionRed = scheme.error,
    incomingBubble = scheme.surfaceVariant,
    isDark = isDark,
    isExpressive = isExpressive
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val appSettings = remember(context) { AppSettings.getInstance(context) }
    val themeMode by appSettings.themeMode.collectAsState()
    val designStyle by appSettings.designStyle.collectAsState()
    val monetEnabled by appSettings.monetEnabled.collectAsState()

    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppSettings.THEME_LIGHT -> false
        AppSettings.THEME_DARK -> true
        else -> systemDark
    }

    val isExpressive = designStyle == AppSettings.STYLE_MATERIAL3_EXPRESSIVE
    val monetOn = monetEnabled ?: isExpressive

    val fontPath by appSettings.fontPath.collectAsState()
    val customFontFamily by produceState<FontFamily?>(initialValue = null, key1 = fontPath) {
        value = withContext(Dispatchers.IO) { loadFontFamily(fontPath) }
    }

    val baseTypography = if (isExpressive) ExpressiveTypography else Typography
    val typography = remember(baseTypography, customFontFamily) {
        val family = customFontFamily
        if (family != null) baseTypography.withFontFamily(family) else baseTypography
    }

    val seedColor by appSettings.seedColor.collectAsState()
    val expressiveScheme = rememberMonetColorScheme(isDark = isDark, enabled = monetOn, seed = seedColor)
    val useSchemeColors = isExpressive || monetOn || seedColor != null
    val colorScheme = when {
        useSchemeColors -> expressiveScheme
        isDark -> OpenUIDarkColorScheme
        else -> OpenUILightColorScheme
    }

    val appColors = if (useSchemeColors) {
        appColorsFromScheme(
            scheme = expressiveScheme,
            isDark = isDark,
            isExpressive = isExpressive
        )
    } else {
        if (isDark) {
            AppCustomColors(
                background = OpenUIBlack,
                surface = OpenUISurface,
                card = OpenUICardBackground,
                cardElevated = OpenUIPillBackground,
                divider = OpenUIDivider,
                textPrimary = OpenUITextPrimary,
                textSecondary = OpenUITextSecondary,
                textMuted = OpenUITextSecondary,
                primaryBrand = Color(0xFF00A88F),
                onAccent = Color.White,
                dialerGreen = Color(0xFF00C853),
                actionRed = Color(0xFFFF5252),
                incomingBubble = OpenUIIncomingBubble,
                isDark = true,
                isExpressive = false
            )
        } else {
            AppCustomColors(
                background = OpenUILightBackground,
                surface = OpenUILightSurface,
                card = OpenUILightCard,
                cardElevated = OpenUILightCardElevated,
                divider = OpenUILightDivider,
                textPrimary = OpenUILightTextPrimary,
                textSecondary = OpenUILightTextSecondary,
                textMuted = Color(0xFFA0A0A5),
                primaryBrand = Color(0xFF008069),
                onAccent = Color.White,
                dialerGreen = Color(0xFF00873D),
                actionRed = Color(0xFFD32F2F),
                incomingBubble = OpenUILightIncomingBubble,
                isDark = false,
                isExpressive = false
            )
        }
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

/** Loads a user-provided font file (.ttf/.otf) from the app storage. */
private fun loadFontFamily(path: String?): FontFamily? {
    if (path.isNullOrBlank()) return null
    return try {
        val file = File(path)
        if (!file.exists() || file.length() == 0L) return null
        FontFamily(Font(file = file))
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
