package com.hmxos.home.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.hmxos.home.launcher.HomeRoleManager
import com.hmxos.home.launcher.HomeRoleUiState
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(
    private val roleManager: HomeRoleManager,
) : ViewModel() {

    val state: StateFlow<HomeRoleUiState> = roleManager.state

    init {
        roleManager.refresh()
    }

    fun onResume() {
        // Role can be changed outside the app; always re-read when returning home.
        roleManager.refresh()
    }

    fun requestDefaultHome() {
        roleManager.requestRole()
    }

    fun onRoleRequestResult(granted: Boolean) {
        roleManager.onRequestResult(granted)
    }
}

class HomeViewModelFactory(
    private val roleManager: HomeRoleManager,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(roleManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
