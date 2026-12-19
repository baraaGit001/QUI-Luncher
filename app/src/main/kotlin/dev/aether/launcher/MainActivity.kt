package dev.aether.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dagger.hilt.android.AndroidEntryPoint
import dev.aether.launcher.core.model.LayoutEngineConfig
import dev.aether.launcher.feature.drawer.AppDrawerScreen
import dev.aether.launcher.feature.home.HomeScreen
import dev.aether.launcher.feature.home.HybridHomePager
import dev.aether.launcher.feature.home.PresetResolver
import dev.aether.launcher.feature.home.SpringPhysics
import dev.aether.launcher.feature.settings.LayoutMixerScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var drawerOpen by remember { mutableStateOf(false) }
                var settingsOpen by remember { mutableStateOf(false) }
                var layoutConfig by remember { mutableStateOf(LayoutEngineConfig()) }

                BackHandler(enabled = drawerOpen || settingsOpen) {
                    if (settingsOpen) settingsOpen = false else drawerOpen = false
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    HybridHomePager(config = layoutConfig) { page ->
                        if (page.pageIndex == 0) {
                            HomeScreen(onOpenDrawer = { drawerOpen = true })
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxSize().padding(24.dp)
                                ) {
                                    Text(page.title, style = MaterialTheme.typography.headlineMedium)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Preset: ${layoutConfig.preset.name} • Font: ${layoutConfig.fontFamilyId}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    Button(onClick = { drawerOpen = true }) {
                                        Text("Open App Drawer")
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    TextButton(onClick = { settingsOpen = true }) {
                                        Text("Customize Layout")
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = { settingsOpen = true },
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 12.dp, end = 14.dp)
                    ) {
                        Text(
                            text = "Mix",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = drawerOpen && !settingsOpen,
                        enter = slideInVertically(
                            animationSpec = SpringPhysics.sheet(layoutConfig.enableIosSpringPhysics),
                            initialOffsetY = { it / 2 }
                        ) + fadeIn(),
                        exit = slideOutVertically(
                            animationSpec = SpringPhysics.sheet(layoutConfig.enableIosSpringPhysics),
                            targetOffsetY = { it / 2 }
                        ) + fadeOut()
                    ) {
                        AppDrawerScreen(onDismiss = { drawerOpen = false })
                    }

                    AnimatedVisibility(
                        visible = settingsOpen,
                        enter = slideInVertically(
                            animationSpec = SpringPhysics.sheet(layoutConfig.enableIosSpringPhysics),
                            initialOffsetY = { it / 3 }
                        ) + fadeIn(),
                        exit = slideOutVertically(
                            animationSpec = SpringPhysics.sheet(layoutConfig.enableIosSpringPhysics),
                            targetOffsetY = { it / 3 }
                        ) + fadeOut()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxSize().statusBarsPadding()
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    TextButton(onClick = { settingsOpen = false }) {
                                        Text("Done")
                                    }
                                }
                                LayoutMixerScreen(
                                    config = layoutConfig,
                                    onUpdate = { layoutConfig = it },
                                    onPresetSelect = { preset ->
                                        layoutConfig = PresetResolver.apply(preset, layoutConfig)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
