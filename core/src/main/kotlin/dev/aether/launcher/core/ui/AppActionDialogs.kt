package dev.aether.launcher.core.ui

import android.content.pm.ShortcutInfo
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.AppEntry

@Composable
fun RenameAppDialog(
    app: AppEntry,
    onDismiss: () -> Unit,
    onConfirm: (String?) -> Unit
) {
    var text by remember(app.key.stableId) { mutableStateOf(app.customLabel ?: app.label) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename app") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Display label") },
                    placeholder = { Text(app.label) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            if (app.customLabel != null) {
                TextButton(
                    onClick = {
                        onConfirm(null)
                        onDismiss()
                    }
                ) {
                    Text("Reset")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleaned = text.trim()
                    onConfirm(cleaned.takeIf { it.isNotEmpty() && it != app.label })
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        }
    )
}

@Composable
fun AppShortcutsDialog(
    app: AppEntry,
    shortcuts: List<ShortcutInfo>,
    onDismiss: () -> Unit,
    onShortcutClick: (ShortcutInfo) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(app.displayLabel) },
        text = {
            if (shortcuts.isEmpty()) {
                Text(
                    text = "No shortcuts available. Set QUI as the default home app to access app shortcuts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    shortcuts.forEach { info ->
                        val title = info.shortLabel?.toString()
                            ?: info.longLabel?.toString()
                            ?: info.id
                        val subtitle = info.longLabel?.toString()?.takeIf { it != title }
                        ListItem(
                            headlineContent = { Text(title) },
                            supportingContent = subtitle?.let { s -> { Text(s) } },
                            modifier = Modifier.clickable {
                                onDismiss()
                                onShortcutClick(info)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
