// pasal-khata - Multiplatform Shop Ledger
// प्लेटफर्म: Android, Desktop (Windows/Mac/Linux), Web, iOS

package com.pasalkhata.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

object PasalKhataPlatform {
    const val VERSION = "0.4.0"
    
    val platformName: String
        get() = when {
            org.jetbrains.kotlin.platform.isAndroid -> "Android"
            org.jetbrains.kotlin.platform.isJvm -> "Desktop"
            org.jetbrains.kotlin.platform.isNative -> "iOS/Desktop"
            else -> "Web/Unknown"
        }

    fun getModules(): List<String> = listOf("billing", "inventory", "customers", "reports", "auto-update")

    @Composable
    fun PlatformInfo() {
        val platform by remember { mutableStateOf(platformName) }
        // Jetpack Compose UI for all platforms
    }
}
