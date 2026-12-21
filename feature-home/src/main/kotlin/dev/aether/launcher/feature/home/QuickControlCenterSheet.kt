package dev.aether.launcher.feature.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.identity.ContextualHomeEngine
import dev.aether.launcher.core.identity.QuickControlAction
import dev.aether.launcher.core.identity.QuickControlCatalog
import dev.aether.launcher.core.identity.WorkspaceProfile

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickControlCenterSheet(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val window = remember { ContextualHomeEngine.currentWindow() }
    var activeWorkspace by remember { mutableStateOf(WorkspaceProfile.PERSONAL) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = window.greeting, style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Quick control center",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkspaceProfile.entries.forEach { profile ->
                    FilterChip(
                        selected = activeWorkspace == profile,
                        onClick = { activeWorkspace = profile },
                        label = { Text(profile.label) }
                    )
                }
            }
            HorizontalDivider()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickControlCatalog.defaultTiles.forEach { tile ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable {
                            if (tile.action == QuickControlAction.APP_SETTINGS) {
                                onDismiss()
                                onOpenSettings()
                            } else {
                                val action = when (tile.action) {
                                    QuickControlAction.WIFI -> Settings.ACTION_WIFI_SETTINGS
                                    QuickControlAction.BLUETOOTH -> Settings.ACTION_BLUETOOTH_SETTINGS
                                    QuickControlAction.DISPLAY -> Settings.ACTION_DISPLAY_SETTINGS
                                    QuickControlAction.SOUND_DND -> Settings.ACTION_SOUND_SETTINGS
                                    QuickControlAction.AIRPLANE -> Settings.ACTION_AIRPLANE_MODE_SETTINGS
                                    QuickControlAction.BATTERY -> Intent.ACTION_POWER_USAGE_SUMMARY
                                    QuickControlAction.SYSTEM_SETTINGS -> Settings.ACTION_SETTINGS
                                    QuickControlAction.APP_SETTINGS -> Settings.ACTION_SETTINGS
                                }
                                runCatching {
                                    context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                                onDismiss()
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(tileIcon(tile.action), contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(text = tile.label, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

private fun tileIcon(action: QuickControlAction): ImageVector = when (action) {
    QuickControlAction.WIFI -> Icons.Rounded.Wifi
    QuickControlAction.BLUETOOTH -> Icons.Rounded.Bluetooth
    QuickControlAction.DISPLAY -> Icons.Rounded.BrightnessMedium
    QuickControlAction.SOUND_DND -> Icons.Rounded.DoNotDisturbOn
    QuickControlAction.AIRPLANE -> Icons.Rounded.AirplanemodeActive
    QuickControlAction.BATTERY -> Icons.Rounded.BatteryStd
    QuickControlAction.APP_SETTINGS -> Icons.Rounded.Tune
    QuickControlAction.SYSTEM_SETTINGS -> Icons.Rounded.Settings
}
