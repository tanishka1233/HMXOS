package com.hmxos.home

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import com.hmxos.home.launcher.AppContainer
import com.hmxos.home.ui.home.HomeScreen
import com.hmxos.home.ui.home.HomeViewModel
import com.hmxos.home.ui.home.HomeViewModelFactory
import com.hmxos.home.ui.theme.HmxHomeTheme

/** Single launcher Activity. Phase 1 deliberately keeps navigation minimal. */
class MainActivity : ComponentActivity() {

    private lateinit var viewModel: HomeViewModel
    private lateinit var appContainer: AppContainer

    private val roleRequestLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (::viewModel.isInitialized) {
                viewModel.onRoleRequestResult(result.resultCode == Activity.RESULT_OK)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Android 15 interprets non-floating windows as ALWAYS for cutouts; set it
        // explicitly on supported versions to avoid the splash/inset regression.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }

        appContainer = (application as HmxHomeApplication).container
        appContainer.roleLauncherBinder.attachLauncher(roleRequestLauncher)

        viewModel = ViewModelProvider(
            this,
            HomeViewModelFactory(appContainer.homeRoleManager),
        )[HomeViewModel::class.java]

        setContent {
            HmxHomeTheme {
                val state by viewModel.state.collectAsState()
                HomeScreen(
                    state = state,
                    onRequestDefaultHome = viewModel::requestDefaultHome,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) viewModel.onResume()
    }

    override fun onDestroy() {
        if (::appContainer.isInitialized) {
            appContainer.roleLauncherBinder.detachLauncher()
        }
        super.onDestroy()
    }
}
