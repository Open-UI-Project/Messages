package org.openui.sms.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import org.openui.sms.R

data class AppIconOption(
    val id: String,
    @StringRes val labelRes: Int,
    @DrawableRes val previewRes: Int,
    val aliasClassName: String
)

/**
 * Switches the launcher icon by enabling the matching `<activity-alias>` from the manifest.
 * Every alias shares the same MainActivity, only its icon differs.
 */
object AppIcons {

    val options: List<AppIconOption> = listOf(
        AppIconOption(
            id = AppSettings.ICON_DEFAULT,
            labelRes = R.string.app_icon_default,
            previewRes = R.drawable.ic_launcher_default_tile,
            aliasClassName = "IconDefault"
        ),
        AppIconOption(
            id = AppSettings.ICON_MIKU,
            labelRes = R.string.app_icon_miku,
            previewRes = R.drawable.ic_launcher_miku_tile,
            aliasClassName = "IconMiku"
        ),
        AppIconOption(
            id = AppSettings.ICON_MARIN,
            labelRes = R.string.app_icon_marin,
            previewRes = R.drawable.ic_launcher_marin_tile,
            aliasClassName = "IconMarin"
        ),
        AppIconOption(
            id = AppSettings.ICON_EXPRESSIVE,
            labelRes = R.string.app_icon_expressive,
            previewRes = R.drawable.ic_launcher_expressive_tile,
            aliasClassName = "IconExpressive"
        ),
        AppIconOption(
            id = AppSettings.ICON_MINECRAFT,
            labelRes = R.string.app_icon_minecraft,
            previewRes = R.drawable.ic_launcher_minecraft_tile,
            aliasClassName = "IconMinecraft"
        ),
        AppIconOption(
            id = AppSettings.ICON_SAKURA,
            labelRes = R.string.app_icon_sakura,
            previewRes = R.drawable.ic_launcher_sakura_tile,
            aliasClassName = "IconSakura"
        )
    )

    fun optionFor(id: String?): AppIconOption =
        options.firstOrNull { it.id == id } ?: options.first()

    fun apply(context: Context, iconId: String) {
        val packageManager = context.packageManager
        val selected = optionFor(iconId)
        // Enable the new alias first so that the app never loses its launcher entry.
        setAliasEnabled(context, packageManager, selected.aliasClassName, enabled = true)
        options.forEach { option ->
            if (option.id != selected.id) {
                setAliasEnabled(context, packageManager, option.aliasClassName, enabled = false)
            }
        }
    }

    private fun setAliasEnabled(
        context: Context,
        packageManager: PackageManager,
        aliasClassName: String,
        enabled: Boolean
    ) {
        try {
            val component = ComponentName(context.packageName, "${context.packageName}.$aliasClassName")
            packageManager.setComponentEnabledSetting(
                component,
                if (enabled) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                },
                PackageManager.DONT_KILL_APP
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
