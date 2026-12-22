package dev.aether.launcher.core.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.BadgeStyle
import dev.aether.launcher.core.model.IconShapeType
import dev.aether.launcher.core.theme.toComposeShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconView(
    app: AppEntry,
    icon: ImageBitmap?,
    iconSize: Dp,
    iconShape: IconShapeType,
    badgeStyle: BadgeStyle,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelColor: Color = Color.White,
    onLongClick: (() -> Unit)? = null
) {
    val badgeDescription = if (app.badgeCount > 0 && badgeStyle != BadgeStyle.HIDDEN) {
        if (app.badgeCount == 1) ", 1 notification" else ", ${app.badgeCount} notifications"
    } else ""

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                role = Role.Button,
                onClickLabel = "Open ${app.displayLabel}",
                onLongClickLabel = if (onLongClick != null) "App options" else null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "${app.displayLabel}$badgeDescription"
            }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(iconShape.toComposeShape())
                    .let { if (icon == null) it.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)) else it },
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(iconSize)
                    )
                } else {
                    Text(
                        text = app.initial.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = labelColor
                    )
                }
            }

            if (app.badgeCount > 0 && badgeStyle != BadgeStyle.HIDDEN) {
                BadgeIndicator(
                    count = app.badgeCount,
                    style = badgeStyle,
                    modifier = Modifier.offset(x = 4.dp, y = (-4).dp)
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.displayLabel,
                style = MaterialTheme.typography.labelSmall.copy(shadow = Shadow(color = Color.Black.copy(alpha = 0.7f), offset = Offset(0f, 1f), blurRadius = 6f)),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun BadgeIndicator(
    count: Int,
    style: BadgeStyle,
    modifier: Modifier = Modifier
) {
    when (style) {
        BadgeStyle.HIDDEN -> Unit
        BadgeStyle.DOT -> Box(
            modifier = modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        BadgeStyle.COUNT -> Box(
            modifier = modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (count > 99) "99+" else count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
