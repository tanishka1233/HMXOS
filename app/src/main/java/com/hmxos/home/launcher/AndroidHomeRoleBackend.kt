package com.hmxos.home.launcher

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import com.hmxos.home.AppIdentity

/**
 * Android implementation of the HOME role integration.
 *
 * The user always approves the role through the system dialog created by
 * RoleManager. This class never attempts to change the default launcher
 * programmatically and never reports success before a fresh state check.
 */
class AndroidHomeRoleBackend(
    private val context: Context,
) : HomeRoleBackend, HomeRoleLauncherBinder {

    private var launcher: ActivityResultLauncher<Intent>? = null

    override fun attachLauncher(launcher: ActivityResultLauncher<Intent>) {
        this.launcher = launcher
    }

    override fun detachLauncher() {
        launcher = null
    }

    override fun snapshot(): HomeRoleSnapshot {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager: RoleManager? = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return HomeRoleSnapshot(
                    roleManagerSupported = true,
                    roleAvailable = true,
                    roleHeld = roleManager.isRoleHeld(RoleManager.ROLE_HOME),
                    legacyDefault = false,
                )
            }
            // Role role exists on the platform but is not offered by this OEM build.
            return HomeRoleSnapshot(
                roleManagerSupported = true,
                roleAvailable = false,
                roleHeld = false,
                legacyDefault = isLegacyDefault(),
            )
        }

        // API 26-28: RoleManager does not exist. Fall back to the resolved HOME activity.
        return HomeRoleSnapshot(
            roleManagerSupported = false,
            roleAvailable = false,
            roleHeld = false,
            legacyDefault = isLegacyDefault(),
        )
    }

    override fun requestRole(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false

        val roleManager: RoleManager = context.getSystemService(RoleManager::class.java) ?: return false
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) return false

        val activeLauncher = launcher ?: return false
        val requestIntent: Intent = try {
            roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
        } catch (_: SecurityException) {
            null
        } ?: return false

        return try {
            activeLauncher.launch(requestIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun isLegacyDefault(): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolvedPackage: String? = context.packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
        return resolvedPackage == AppIdentity.APPLICATION_ID
    }
}
