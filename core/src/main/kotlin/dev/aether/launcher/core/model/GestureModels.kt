package dev.aether.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class GestureType(val label: String) {
    SWIPE_UP("Swipe Up"),
    SWIPE_DOWN("Swipe Down"),
    DOUBLE_TAP("Double Tap"),
    PINCH_IN("Pinch In"),
    PINCH_OUT("Pinch Out"),
    LONG_PRESS("Long Press"),
    TWO_FINGER_SWIPE_UP("Two-Finger Swipe Up"),
    TWO_FINGER_SWIPE_DOWN("Two-Finger Swipe Down")
}

@Serializable
sealed interface GestureAction {
    @Serializable
    data object None : GestureAction

    @Serializable
    data object OpenDrawer : GestureAction

    @Serializable
    data object OpenSearch : GestureAction

    @Serializable
    data object OpenSettings : GestureAction

    @Serializable
    data object ExpandNotifications : GestureAction

    @Serializable
    data object ToggleFlashlight : GestureAction

    @Serializable
    data object LockScreen : GestureAction

    @Serializable
    data class LaunchApp(val packageName: String) : GestureAction
}

@Serializable
data class GestureBinding(
    val gesture: GestureType,
    val action: GestureAction
)

object DefaultGestures {
    val bindings: Map<GestureType, GestureAction> = mapOf(
        GestureType.SWIPE_UP to GestureAction.OpenDrawer,
        GestureType.SWIPE_DOWN to GestureAction.ExpandNotifications,
        GestureType.DOUBLE_TAP to GestureAction.LockScreen,
        GestureType.PINCH_IN to GestureAction.OpenSettings,
        GestureType.PINCH_OUT to GestureAction.OpenSearch,
        GestureType.LONG_PRESS to GestureAction.OpenSettings,
        GestureType.TWO_FINGER_SWIPE_UP to GestureAction.ToggleFlashlight,
        GestureType.TWO_FINGER_SWIPE_DOWN to GestureAction.None
    )
}