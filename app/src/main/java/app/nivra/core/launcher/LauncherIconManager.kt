package app.nivra.core.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import app.nivra.domain.model.AppLauncherIcon

object LauncherIconManager {

    fun currentIcon(context: Context): AppLauncherIcon {
        val pm = context.packageManager
        for (icon in AppLauncherIcon.entries) {
            val state = pm.getComponentEnabledSetting(ComponentName(context, icon.aliasClassName))
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return icon
            }
        }
        // When never explicitly changed yet, Vault Prism has enabled="true" in AndroidManifest
        return AppLauncherIcon.VAULT_PRISM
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
