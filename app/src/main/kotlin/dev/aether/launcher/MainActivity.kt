package dev.aether.launcher

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.compose.runtime.CompositionLocalProvider
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.ui.LocalAppLaunchGate
import dev.aether.launcher.data.privacy.BiometricLockManager
import javax.inject.Inject
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.aether.launcher.core.theme.AetherTheme
import dev.aether.launcher.feature.drawer.AppDrawerScreen
import dev.aether.launcher.feature.home.FreeFormEditorScreen
import dev.aether.launcher.feature.home.HomeEditSheet
import dev.aether.launcher.feature.home.QuickControlCenterSheet
import dev.aether.launcher.feature.home.HomeScreen
import dev.aether.launcher.feature.home.SpringPhysics
import dev.aether.launcher.feature.settings.SettingsScreen
import dev.aether.launcher.feature.settings.SettingsViewModel

private enum class LauncherDestination { HOME, DRAWER, SETTINGS, FREE_FORM }

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var biometricLockManager: BiometricLockManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val settings = settingsState.settings

            AetherTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                accentColorArgb = settings.accentColorArgb,
                fontFamilyId = settings.fontFamilyId
            ) {
                var destination by remember { mutableStateOf(LauncherDestination.HOME) }
                val launchGate = remember(this@MainActivity) {
                    { app: AppEntry, proceed: () -> Unit ->
                        if (!app.isLocked || !biometricLockManager.canAuthenticate(this@MainActivity)) {
                            proceed()
                        } else {
                            biometricLockManager.authenticate(
                                activity = this@MainActivity,
                                title = "Unlock ${app.displayLabel}",
                                onSuccess = proceed,
                                onError = { }
                            )
                        }
                    }
                }
                var showHomeEditSheet by remember { mutableStateOf(false) }
                var showControlCenter by remember { mutableStateOf(false) }

                BackHandler(enabled = showHomeEditSheet || destination != LauncherDestination.HOME) {
                    if (showHomeEditSheet) {
                        showHomeEditSheet = false
                    } else {
                        destination = LauncherDestination.HOME
                    }
                }

                CompositionLocalProvider(LocalAppLaunchGate provides launchGate) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = {
                                    if (destination == LauncherDestination.HOME) {
                                        showHomeEditSheet = true
                                    }
                                }
                            )
                        }
                ) {
                    HomeScreen(
                        onOpenDrawer = { destination = LauncherDestination.DRAWER }
                    )

                    if (showControlCenter) {
                        QuickControlCenterSheet(
                            onDismiss = { showControlCenter = false },
                            onOpenSettings = { destination = LauncherDestination.SETTINGS }
                        )
                    }

                    if (showHomeEditSheet && destination == LauncherDestination.HOME) {
                        HomeEditSheet(
                            onDismiss = { showHomeEditSheet = false },
                            onOpenSettings = { destination = LauncherDestination.SETTINGS },
                            onOpenPresets = { destination = LauncherDestination.SETTINGS },
                            onAddPage = { destination = LauncherDestination.SETTINGS },
                            onOpenWidgets = { destination = LauncherDestination.SETTINGS },
                            onOpenFreeFormEditor = { destination = LauncherDestination.FREE_FORM },
                            onOpenControlCenter = { showControlCenter = true }
                        )
                    }

                    AnimatedVisibility(
                        visible = destination == LauncherDestination.DRAWER,
                        enter = slideInVertically(
                            animationSpec = SpringPhysics.sheet(settings.iosSpringPhysics),
                            initialOffsetY = { it / 2 }
                        ) + fadeIn(),
                        exit = slideOutVertically(
                            animationSpec = SpringPhysics.sheet(settings.iosSpringPhysics),
                            targetOffsetY = { it / 2 }
                        ) + fadeOut()
                    ) {
                        AppDrawerScreen(
                            onDismiss = { destination = LauncherDestination.HOME },
                            onOpenSettings = { destination = LauncherDestination.SETTINGS }
                        )
                    }

                    AnimatedVisibility(
                        visible = destination == LauncherDestination.FREE_FORM,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        FreeFormEditorScreen(
                            onClose = { destination = LauncherDestination.HOME }
                        )
                    }

                    AnimatedVisibility(
                        visible = destination == LauncherDestination.SETTINGS,
                        enter = slideInVertically(
                            animationSpec = SpringPhysics.sheet(settings.iosSpringPhysics),
                            initialOffsetY = { it / 4 }
                        ) + fadeIn(),
                        exit = slideOutVertically(
                            animationSpec = SpringPhysics.sheet(settings.iosSpringPhysics),
                            targetOffsetY = { it / 4 }
                        ) + fadeOut()
                    ) {
                        SettingsScreen(
                            onBack = { destination = LauncherDestination.HOME },
                            viewModel = settingsViewModel
                        )
                    }
                }
                }
            }
        }
    }
}
