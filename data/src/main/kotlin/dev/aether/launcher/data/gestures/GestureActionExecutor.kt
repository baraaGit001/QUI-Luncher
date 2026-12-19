package dev.aether.launcher.data.gestures

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.aether.launcher.core.model.GestureAction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GestureActionExecutor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var torchEnabled = false

    fun execute(
        action: GestureAction,
        hapticsEnabled: Boolean,
        onOpenDrawer: () -> Unit,
        onOpenSearch: () -> Unit,
        onOpenSettings: () -> Unit,
        onLockScreenRequest: () -> Unit
    ) {
        if (hapticsEnabled) performHapticTick()
        when (action) {
            GestureAction.None -> Unit
            GestureAction.OpenDrawer -> onOpenDrawer()
            GestureAction.OpenSearch -> onOpenSearch()
            GestureAction.OpenSettings -> onOpenSettings()
            GestureAction.ExpandNotifications -> expandNotifications()
            GestureAction.ToggleFlashlight -> toggleFlashlight()
            GestureAction.LockScreen -> onLockScreenRequest()
            is GestureAction.LaunchApp -> launchPackage(action.packageName)
        }
    }

    @SuppressLint("WrongConstant", "PrivateApi")
    private fun expandNotifications() {
        runCatching {
            val statusBarService = context.getSystemService("statusbar")
            val managerClass = Class.forName("android.app.StatusBarManager")
            val method = managerClass.getMethod("expandNotificationsPanel")
            method.invoke(statusBarService)
        }
    }

    private fun toggleFlashlight() {
        runCatching {
            val cameraManager = context.getSystemService(CameraManager::class.java)
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            torchEnabled = !torchEnabled
            cameraManager.setTorchMode(cameraId, torchEnabled)
        }
    }

    private fun launchPackage(packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
        context.startActivity(intent)
    }

    private fun performHapticTick() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Vibrator::class.java)
            }
            vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}