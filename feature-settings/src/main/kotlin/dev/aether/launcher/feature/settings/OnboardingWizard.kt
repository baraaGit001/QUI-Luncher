package dev.aether.launcher.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.DrawerLayoutMode

@Composable
fun OnboardingWizard(
    onSelectDrawerLayout: (DrawerLayoutMode) -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Step ${step + 1} of 3",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (step) {
                    0 -> {
                        Text("Welcome to Aether Launcher", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Zero ads, zero telemetry, and every customization feature unlocked from day one.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    1 -> {
                        Text("Choose your App Drawer", style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DrawerLayoutMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onSelectDrawerLayout(mode) },
                                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                    }
                    else -> {
                        Text("Optional Notification Badges", style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Grant Notification Access only if you want unread counts and dots on app icons. Aether never reads or stores notification text.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = onRequestNotificationAccess) {
                            Text("Enable Notification Badges")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 0) {
                    OutlinedButton(onClick = { step -= 1 }) { Text("Back") }
                } else {
                    Spacer(modifier = Modifier.height(1.dp))
                }
                Button(onClick = { if (step < 2) step += 1 else onComplete() }) {
                    Text(if (step < 2) "Next" else "Finish")
                }
            }
        }
    }
}