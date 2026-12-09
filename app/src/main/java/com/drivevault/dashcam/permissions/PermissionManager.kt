package com.drivevault.dashcam.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@SuppressLint("InlinedApi")
object PermissionManager {

    val REQUIRED_PERMISSIONS: List<String> = buildList {
        add(Manifest.permission.CAMERA)
        add(Manifest.permission.RECORD_AUDIO)
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }


    val RECORDING_START_PERMISSIONS: List<String> = listOf(Manifest.permission.CAMERA)

    // Clips live in app storage and are exported through MediaStore, which needs
    // no read permission. Location is used only by the foreground recording
    // service the user starts, so background location is not requested.
    val OPTIONAL_PERMISSIONS: List<String> = emptyList()

    val REQUESTABLE_PERMISSIONS: List<String> = REQUIRED_PERMISSIONS + OPTIONAL_PERMISSIONS

    /** Background location is no longer requested; recording runs as a foreground service. */
    fun isBackgroundLocationGranted(context: Context): Boolean = true

    fun isPermissionGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun areAllRequiredGranted(context: Context): Boolean {
        return REQUIRED_PERMISSIONS.all { isPermissionGranted(context, it) }
    }

    fun getMissingPermissions(context: Context): List<String> {
        return REQUIRED_PERMISSIONS.filter { !isPermissionGranted(context, it) }
    }

    fun getMissingRecordingStartPermissions(context: Context): List<String> {
        return RECORDING_START_PERMISSIONS.filter { !isPermissionGranted(context, it) }
    }

    fun getMissingRequestablePermissions(context: Context): List<String> {
        return REQUESTABLE_PERMISSIONS.filter { !isPermissionGranted(context, it) }
    }

    fun getPermissionDescription(permission: String): String = when (permission) {
        Manifest.permission.CAMERA -> "Required for dashcam video recording"
        Manifest.permission.RECORD_AUDIO -> "Required for audio recording in clips"
        Manifest.permission.ACCESS_FINE_LOCATION -> "Required for GPS overlay with speed and coordinates"
        Manifest.permission.ACCESS_COARSE_LOCATION -> "Required for approximate location"
        Manifest.permission.POST_NOTIFICATIONS -> "Required for recording service notification"
        else -> "Required for full app functionality"
    }

    fun getPermissionIcon(permission: String): String = when (permission) {
        Manifest.permission.CAMERA -> "camera"
        Manifest.permission.RECORD_AUDIO -> "mic"
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION -> "location"
        Manifest.permission.POST_NOTIFICATIONS -> "notification"
        else -> "storage"
    }
}
