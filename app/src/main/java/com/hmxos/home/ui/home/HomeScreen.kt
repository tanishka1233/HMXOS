package com.hmxos.home.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmxos.home.launcher.HomeRoleUiState
import com.hmxos.home.ui.theme.GlacierTeal
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Phase 1 placeholder home screen. The full home UI is Phase 2. */
@Composable
fun HomeScreen(
    state: HomeRoleUiState,
    onRequestDefaultHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(60_000L)
            now = LocalDateTime.now()
        }
    }

    val dateText = remember(now) {
        DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.getDefault()).format(now)
    }
    val timeText = remember(now) {
        DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).format(now)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(
                WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom),
            )
            .displayCutoutPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "HMX OS",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    letterSpacing = 3.sp,
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    text = "HMX HOME",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 6.sp,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .width(56.dp)
                        .height(3.dp)
                        .background(GlacierTeal),
                )
                Spacer(Modifier.height(36.dp))
                Text(text = dateText, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    text = timeText,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val statusText = if (state.isDefault) {
                    "Default launcher · Active"
                } else {
                    "Default launcher · Not set"
                }
                Text(
                    text = statusText,
                    color = if (state.isDefault) GlacierTeal else MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(20.dp))

                when {
                    state.isDefault -> Text(
                        text = "HMX Home opens when you press Home.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )

                    state.supported && state.available -> Button(
                        onClick = onRequestDefaultHome,
                        enabled = !state.requestInProgress,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierTeal,
                            contentColor = ObsidianTextColor,
                        ),
                    ) {
                        Text(text = "Set HMX Home as default")
                    }

                    else -> Text(
                        text = "This Android build does not offer the HOME role request. Choose HMX Home in system default apps.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                state.message?.let { message ->
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(32.dp))
                Text(
                    text = "Phase 1 foundation · Full home screen arrives in Phase 2",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private val ObsidianTextColor = androidx.compose.ui.graphics.Color(0xFF08090B)
