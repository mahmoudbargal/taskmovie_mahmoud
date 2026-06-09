package com.mahmoud.task.platform

import android.os.Build

private const val ADB_REVERSE_HOST_URL = "http://127.0.0.1:8080"
private const val EMULATOR_HOST_URL = "http://10.0.2.2:8080"
private const val LAN_HOST_URL = "http://192.168.234.127:8080"

actual val moviesApiBaseUrls: List<String> =
    if (isProbablyEmulator()) {
        listOf(EMULATOR_HOST_URL, ADB_REVERSE_HOST_URL, LAN_HOST_URL)
    } else {
        listOf(ADB_REVERSE_HOST_URL, LAN_HOST_URL, EMULATOR_HOST_URL)
    }

private fun isProbablyEmulator(): Boolean =
    Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.startsWith("unknown") ||
        Build.MODEL.contains("google_sdk", ignoreCase = true) ||
        Build.MODEL.contains("Emulator", ignoreCase = true) ||
        Build.MODEL.contains("Android SDK built for", ignoreCase = true) ||
        Build.MANUFACTURER.contains("Genymotion", ignoreCase = true) ||
        Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic") ||
        Build.PRODUCT == "google_sdk"
