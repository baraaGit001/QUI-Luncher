package dev.aether.launcher.core.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.AppEntry

enum class LongPressAction {
    APP_SHORTCUTS,
    EDIT_ICON_LABEL,
    ADD_TO_FOLDER,
    LOCK_APP,
    HIDE_APP,
    APP_INFO,
    REMOVE_FROM_HOME,
    UNINSTALL
}

@Composable
fun AppActionPopup(
    expanded: Boolean,
    app: AppEntry,
    onDismiss: () -> Unit,
    onAction: (LongPressAction) -> Unit,
    modifier: Modifier = Modifier,
    showRemoveFromHome: Boolean = true,
    allowUninstall: Boolean = true
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Text(
            text = app.displayLabel,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        HorizontalDivider()
        val items = buildList {
            add(LongPressAction.APP_SHORTCUTS to "Shortcuts")
            add(LongPressAction.EDIT_ICON_LABEL to "Edit icon & label")
            add(LongPressAction.ADD_TO_FOLDER to "Add to folder")
            add(LongPressAction.LOCK_APP to if (app.isLocked) "Unlock app" else "Lock app")
            add(LongPressAction.HIDE_APP to if (app.isHidden) "Unhide app" else "Hide app")
            add(LongPressAction.APP_INFO to "App info")
            if (showRemoveFromHome) add(LongPressAction.REMOVE_FROM_HOME to "Remove from home")
            if (allowUninstall) add(LongPressAction.UNINSTALL to "Uninstall")
        }
        items.forEach { (action, label) ->
            val tint = if (action == LongPressAction.UNINSTALL)
                MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
            DropdownMenuItem(
                text = { Text(label, color = tint) },
                onClick = {
                    onDismiss()
                    onAction(action)
                }
            )
        }
    }
}
