package com.hmxos.home.launcher

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher

/** Pure backend contract: no Android state is exposed except the request launch. */
interface HomeRoleBackend {
    fun snapshot(): HomeRoleSnapshot

    /** Returns true only when a user-visible system request was actually launched. */
    fun requestRole(): Boolean
}

/** Implemented by the Android backend so an Activity can attach its result launcher. */
interface HomeRoleLauncherBinder {
    fun attachLauncher(launcher: ActivityResultLauncher<Intent>)
    fun detachLauncher()
}

interface AppContainer {
    val homeRoleManager: HomeRoleManager
    val roleLauncherBinder: HomeRoleLauncherBinder
}

/** Manual DI container. No DI framework is used in Phase 1. */
class DefaultAppContainer(context: Context) : AppContainer {
    private val backend = AndroidHomeRoleBackend(context.applicationContext)

    override val homeRoleManager: HomeRoleManager = HomeRoleManager(backend)
    override val roleLauncherBinder: HomeRoleLauncherBinder = backend
}
