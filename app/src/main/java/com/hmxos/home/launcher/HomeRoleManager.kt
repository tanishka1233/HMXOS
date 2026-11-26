package com.hmxos.home.launcher

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight MVVM domain component for HOME-role state.
 *
 * Platform-free on purpose: JVM unit tests drive it with a fake backend.
 */
class HomeRoleManager(
    private val backend: HomeRoleBackend,
) {
    private val _state = MutableStateFlow(HomeRoleUiState())
    val state: StateFlow<HomeRoleUiState> = _state.asStateFlow()

    /** Re-reads real platform state; never assumes a previous grant is still valid. */
    fun refresh() {
        val snapshot = backend.snapshot()
        val isDefault = if (snapshot.roleManagerSupported && snapshot.roleAvailable) {
            snapshot.roleHeld
        } else {
            snapshot.legacyDefault
        }

        _state.value = HomeRoleUiState(
            supported = snapshot.roleManagerSupported,
            available = snapshot.roleAvailable,
            held = snapshot.roleHeld,
            isDefault = isDefault,
        )
    }

    fun canRequestRole(): Boolean {
        val current = _state.value
        return current.supported && current.available && !current.isDefault && !current.requestInProgress
    }

    /** Requires explicit user action; returns false if no system dialog can be shown. */
    fun requestRole(): Boolean {
        if (!canRequestRole()) return false

        val launched = backend.requestRole()
        if (!launched) {
            _state.value = _state.value.copy(
                message = "Role request is unavailable here. Open system settings and choose HMX Home as the default launcher.",
            )
            return false
        }

        _state.value = _state.value.copy(
            requestInProgress = true,
            denied = false,
            cancelled = false,
            message = null,
        )
        return true
    }

    /**
     * Handles the system dialog result. A RESULT_OK is not treated as proof:
     * platform state is re-read before the UI reports success.
     */
    fun onRequestResult(granted: Boolean) {
        if (!_state.value.requestInProgress) return

        refresh()
        val verified = _state.value
        _state.value = when {
            verified.isDefault -> verified.copy(message = "HMX Home is now the default launcher.")
            granted -> verified.copy(
                denied = true,
                message = "The system did not apply the change. Select HMX Home in system default apps.",
            )
            else -> verified.copy(
                cancelled = true,
                message = "Request cancelled. No default launcher change was made.",
            )
        }
    }
}
