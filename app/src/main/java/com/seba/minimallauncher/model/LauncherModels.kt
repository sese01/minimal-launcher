package com.seba.minimallauncher.model

import android.graphics.drawable.Drawable

data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null
)

data class FolderConfig(
    val id: String,
    val name: String,
    val packages: List<String>
)

data class LauncherConfig(
    val showMonochromeIcons: Boolean = true,
    val favorites: List<String> = emptyList(),
    val hiddenPackages: List<String> = emptyList(),
    val folders: List<FolderConfig> = emptyList(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val hasCustomWallpaper: Boolean = false,
    val wallpaperDarkness: Float = 0.78f,
    val autoLaunchSingleMatch: Boolean = true,
    val dockMaxItems: Int = 8,
    val folderColumns: Int = 2,
    val swipeLeftPackage: String = "com.android.camera",
    val swipeRightPackage: String = "com.whatsapp"
)
