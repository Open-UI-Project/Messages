package org.openui.sms.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

class AppSettings(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("openui_sms_settings", Context.MODE_PRIVATE)

    private val _ghostMode = MutableStateFlow(prefs.getBoolean(KEY_GHOST_MODE, false))
    val ghostMode: StateFlow<Boolean> = _ghostMode.asStateFlow()

    private val _wallpaperUri = MutableStateFlow(prefs.getString(KEY_WALLPAPER_URI, null))
    val wallpaperUri: StateFlow<String?> = _wallpaperUri.asStateFlow()

    private val _wallpaperType = MutableStateFlow(prefs.getString(KEY_WALLPAPER_TYPE, TYPE_NONE) ?: TYPE_NONE)
    val wallpaperType: StateFlow<String> = _wallpaperType.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.getString(KEY_THEME_MODE, THEME_SYSTEM) ?: THEME_SYSTEM)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _designStyle = MutableStateFlow(prefs.getString(KEY_DESIGN_STYLE, STYLE_OPENUI) ?: STYLE_OPENUI)
    val designStyle: StateFlow<String> = _designStyle.asStateFlow()

    private val _monetEnabled = MutableStateFlow<Boolean?>(
        if (prefs.contains(KEY_MONET_ENABLED)) prefs.getBoolean(KEY_MONET_ENABLED, true) else null
    )
    /** `null` means "use the default of the current design style". */
    val monetEnabled: StateFlow<Boolean?> = _monetEnabled.asStateFlow()

    private val _seedColor = MutableStateFlow<Int?>(
        if (prefs.contains(KEY_SEED_COLOR)) prefs.getInt(KEY_SEED_COLOR, 0) else null
    )
    val seedColor: StateFlow<Int?> = _seedColor.asStateFlow()

    private val _blurEnabled = MutableStateFlow(prefs.getBoolean(KEY_BLUR_ENABLED, true))
    val blurEnabled: StateFlow<Boolean> = _blurEnabled.asStateFlow()

    private val _floatingNavEnabled = MutableStateFlow(prefs.getBoolean(KEY_FLOATING_NAV, false))
    val floatingNavEnabled: StateFlow<Boolean> = _floatingNavEnabled.asStateFlow()

    private val _fontPath = MutableStateFlow(prefs.getString(KEY_FONT_PATH, null))
    val fontPath: StateFlow<String?> = _fontPath.asStateFlow()

    private val _fontName = MutableStateFlow(prefs.getString(KEY_FONT_NAME, null))
    val fontName: StateFlow<String?> = _fontName.asStateFlow()

    private val _appIcon = MutableStateFlow(prefs.getString(KEY_APP_ICON, ICON_DEFAULT) ?: ICON_DEFAULT)
    val appIcon: StateFlow<String> = _appIcon.asStateFlow()

    fun isGhostMode(): Boolean = _ghostMode.value

    fun setGhostMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GHOST_MODE, enabled).apply()
        _ghostMode.value = enabled
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
        _themeMode.value = mode
    }

    fun setDesignStyle(style: String) {
        prefs.edit().putString(KEY_DESIGN_STYLE, style).apply()
        _designStyle.value = style
    }

    fun setMonetEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MONET_ENABLED, enabled).apply()
        _monetEnabled.value = enabled
    }

    fun isMonetEnabledFor(designStyle: String): Boolean =
        _monetEnabled.value ?: (designStyle == STYLE_MATERIAL3_EXPRESSIVE)

    fun setSeedColor(color: Int?) {
        prefs.edit().apply {
            if (color == null) remove(KEY_SEED_COLOR) else putInt(KEY_SEED_COLOR, color)
        }.apply()
        _seedColor.value = color
    }

    fun setBlurEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BLUR_ENABLED, enabled).apply()
        _blurEnabled.value = enabled
    }

    fun isBlurEnabled(): Boolean = _blurEnabled.value

    fun setFloatingNavEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FLOATING_NAV, enabled).apply()
        _floatingNavEnabled.value = enabled
    }

    fun saveFontFromUri(uri: Uri): Boolean {
        return try {
            val targetFile = File(context.filesDir, "custom_font.ttf")
            val stream = context.contentResolver.openInputStream(uri) ?: return false
            stream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
            // Make sure the file can actually be used as a typeface.
            val typeface = android.graphics.Typeface.createFromFile(targetFile)
            if (typeface == null) {
                targetFile.delete()
                return false
            }
            val displayName = queryDisplayName(uri) ?: targetFile.name
            prefs.edit()
                .putString(KEY_FONT_PATH, targetFile.absolutePath)
                .putString(KEY_FONT_NAME, displayName)
                .apply()
            _fontPath.value = targetFile.absolutePath
            _fontName.value = displayName
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun clearFont() {
        try {
            val file = File(context.filesDir, "custom_font.ttf")
            if (file.exists()) file.delete()
        } catch (_: Exception) {}
        prefs.edit()
            .remove(KEY_FONT_PATH)
            .remove(KEY_FONT_NAME)
            .apply()
        _fontPath.value = null
        _fontName.value = null
    }

    fun setAppIcon(iconId: String) {
        prefs.edit().putString(KEY_APP_ICON, iconId).apply()
        _appIcon.value = iconId
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun saveWallpaperFromBitmap(bitmap: android.graphics.Bitmap): Boolean {
        return try {
            val targetFile = File(context.filesDir, "custom_wallpaper.jpg")
            FileOutputStream(targetFile).use { output ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, output)
            }
            val savedUriString = Uri.fromFile(targetFile).toString()
            prefs.edit()
                .putString(KEY_WALLPAPER_URI, savedUriString)
                .putString(KEY_WALLPAPER_TYPE, TYPE_IMAGE)
                .apply()
            _wallpaperUri.value = savedUriString
            _wallpaperType.value = TYPE_IMAGE
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun saveWallpaperFromUri(sourceUri: Uri, isVideo: Boolean): Boolean {
        return try {
            val extension = if (isVideo) "mp4" else "media"
            val targetFile = File(context.filesDir, "custom_wallpaper.$extension")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            val savedUriString = Uri.fromFile(targetFile).toString()
            val type = if (isVideo) TYPE_VIDEO else {
                val mime = context.contentResolver.getType(sourceUri)?.lowercase() ?: ""
                if (mime.contains("gif") || sourceUri.toString().contains(".gif", ignoreCase = true)) {
                    TYPE_GIF
                } else {
                    TYPE_IMAGE
                }
            }

            prefs.edit()
                .putString(KEY_WALLPAPER_URI, savedUriString)
                .putString(KEY_WALLPAPER_TYPE, type)
                .apply()

            _wallpaperUri.value = savedUriString
            _wallpaperType.value = type
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun clearWallpaper() {
        try {
            val file1 = File(context.filesDir, "custom_wallpaper.media")
            if (file1.exists()) file1.delete()
            val file2 = File(context.filesDir, "custom_wallpaper.mp4")
            if (file2.exists()) file2.delete()
            val file3 = File(context.filesDir, "custom_wallpaper.jpg")
            if (file3.exists()) file3.delete()
        } catch (_: Exception) {}

        prefs.edit()
            .remove(KEY_WALLPAPER_URI)
            .remove(KEY_WALLPAPER_TYPE)
            .apply()

        _wallpaperUri.value = null
        _wallpaperType.value = TYPE_NONE
    }

    companion object {
        private const val KEY_GHOST_MODE = "ghost_mode"
        private const val KEY_WALLPAPER_URI = "wallpaper_uri"
        private const val KEY_WALLPAPER_TYPE = "wallpaper_type"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DESIGN_STYLE = "design_style"
        private const val KEY_MONET_ENABLED = "monet_enabled"
        private const val KEY_SEED_COLOR = "seed_color"
        private const val KEY_BLUR_ENABLED = "blur_enabled"
        private const val KEY_FLOATING_NAV = "floating_nav"
        private const val KEY_FONT_PATH = "custom_font_path"
        private const val KEY_FONT_NAME = "custom_font_name"
        private const val KEY_APP_ICON = "app_icon"

        const val ICON_DEFAULT = "default"
        const val ICON_MIKU = "miku"
        const val ICON_MARIN = "marin"
        const val ICON_EXPRESSIVE = "expressive"
        const val ICON_MINECRAFT = "minecraft"
        const val ICON_SAKURA = "sakura"

        const val THEME_SYSTEM = "system"
        const val THEME_DARK = "dark"
        const val THEME_LIGHT = "light"

        const val STYLE_OPENUI = "openui"
        const val STYLE_MATERIAL3_EXPRESSIVE = "material3_expressive"

        const val TYPE_NONE = "none"
        const val TYPE_IMAGE = "image"
        const val TYPE_GIF = "gif"
        const val TYPE_VIDEO = "video"

        @Volatile
        private var instance: AppSettings? = null

        fun getInstance(context: Context): AppSettings {
            return instance ?: synchronized(this) {
                instance ?: AppSettings(context.applicationContext).also { instance = it }
            }
        }
    }
}
