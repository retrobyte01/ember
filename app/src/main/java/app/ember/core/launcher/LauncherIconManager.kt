package app.ember.core.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import app.ember.domain.model.AppLauncherIcon

object LauncherIconManager {

    fun currentIcon(context: Context): AppLauncherIcon {
        val pm = context.packageManager
        for (icon in AppLauncherIcon.entries) {
            val state = pm.getComponentEnabledSetting(ComponentName(context, icon.aliasClassName))
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return icon
            }
        }
        // When never explicitly changed yet, Ember has enabled="true" in AndroidManifest
        return AppLauncherIcon.EMBER_BOT
    }

    /**
     * Ensures at least one launcher alias remains active across app upgrades.
     */
    fun ensureActiveAlias(context: Context) {
        val pm = context.packageManager
        val hasEnabled = AppLauncherIcon.entries.any { icon ->
            val state = pm.getComponentEnabledSetting(ComponentName(context, icon.aliasClassName))
            state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == AppLauncherIcon.EMBER_BOT)
        }
        if (!hasEnabled) {
            applyIcon(context, AppLauncherIcon.EMBER_BOT)
        }
    }

    fun applyIcon(context: Context, target: AppLauncherIcon) {
        val pm = context.packageManager
        // Enable target FIRST so there is never a window with zero active launcher aliases
        pm.setComponentEnabledSetting(
            ComponentName(context, target.aliasClassName),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        for (icon in AppLauncherIcon.entries) {
            if (icon != target) {
                pm.setComponentEnabledSetting(
                    ComponentName(context, icon.aliasClassName),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
