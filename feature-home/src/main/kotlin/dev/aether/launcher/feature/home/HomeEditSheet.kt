package dev.aether.launcher.feature.home

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeEditSheet(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPresets: () -> Unit,
    onAddPage: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenFreeFormEditor: () -> Unit = {},
    onOpenControlCenter: () -> Unit = {}
) {
    val context = LocalContext.current

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Home edit",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            HorizontalDivider()
            EditSheetRow(
                icon = Icons.Rounded.Settings,
                title = "Home settings",
                subtitle = "Grid, dock, drawer, typography, and motion",
                onClick = {
                    onDismiss()
                    onOpenSettings()
                }
            )
            EditSheetRow(
                icon = Icons.Rounded.Palette,
                title = "Layout presets",
                subtitle = "Switch preset layout configuration",
                onClick = {
                    onDismiss()
                    onOpenPresets()
                }
            )
            EditSheetRow(
                icon = Icons.Rounded.ViewQuilt,
                title = "Widgets",
                subtitle = "Browse and place home screen widgets",
                onClick = {
                    onDismiss()
                    onOpenWidgets()
                }
            )
            EditSheetRow(
                icon = Icons.Rounded.Wallpaper,
                title = "Wallpaper",
                subtitle = "Choose system or static wallpaper",
                onClick = {
                    onDismiss()
                    runCatching {
                        val intent = Intent.createChooser(
                            Intent(Intent.ACTION_SET_WALLPAPER),
                            "Set wallpaper"
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
            )
            EditSheetRow(
                icon = Icons.Rounded.ViewQuilt,
                title = "Free-form editor",
                subtitle = "Drag, snap, align, lock, and undo placements",
                onClick = {
                    onDismiss()
                    onOpenFreeFormEditor()
                }
            )
            EditSheetRow(
                icon = Icons.Rounded.Settings,
                title = "Quick control center",
                subtitle = "Contextual greeting, workspace mode, and system controls",
                onClick = {
                    onDismiss()
                    onOpenControlCenter()
                }
            )
            EditSheetRow(
                icon = Icons.Rounded.Add,
                title = "Add page",
                subtitle = "Create a new home screen page",
                onClick = {
                    onDismiss()
                    onAddPage()
                }
            )
        }
    }
}

@Composable
private fun EditSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick)
    )
}
