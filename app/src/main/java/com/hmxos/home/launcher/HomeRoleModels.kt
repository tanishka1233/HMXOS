package com.hmxos.home.launcher

/**
 * Pure snapshot of launcher-role state. Contains no Android framework types so
 * that role logic can be unit tested on the JVM.
 */
data class HomeRoleSnapshot(
    val roleManagerSupported: Boolean,
    val roleAvailable: Boolean,
    val roleHeld: Boolean,
    val legacyDefault: Boolean,
)

data class HomeRoleUiState(
    val supported: Boolean = false,
    val available: Boolean = false,
    val held: Boolean = false,
    val isDefault: Boolean = false,
    val requestInProgress: Boolean = false,
    val denied: Boolean = false,
    val cancelled: Boolean = false,
    val message: String? = null,
)
