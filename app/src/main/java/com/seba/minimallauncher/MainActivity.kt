package com.seba.minimallauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.seba.minimallauncher.data.AppRepository
import com.seba.minimallauncher.data.ConfigRepository
import com.seba.minimallauncher.data.DefaultConfig
import com.seba.minimallauncher.model.AppEntry
import com.seba.minimallauncher.model.FolderConfig
import com.seba.minimallauncher.model.LauncherConfig
import com.seba.minimallauncher.ui.LauncherScreen
import com.seba.minimallauncher.ui.theme.MinimalLauncherTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    private lateinit var appRepo: AppRepository
    private lateinit var configRepo: ConfigRepository

    private var apps by mutableStateOf<Map<String, AppEntry>>(emptyMap())
    private var config by mutableStateOf(LauncherConfig())
    private var timeText by mutableStateOf("")
    private var dateText by mutableStateOf("")
    private var isSearchOpen by mutableStateOf(false)
    private var wallpaperBitmap by mutableStateOf<Bitmap?>(null)

    private val pickWallpaperLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val bmp = configRepo.saveWallpaper(uri)
            if (bmp != null) {
                wallpaperBitmap = bmp
                updateConfig(config.copy(hasCustomWallpaper = true))
            }
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_PACKAGE_ADDED,
                Intent.ACTION_PACKAGE_REMOVED,
                Intent.ACTION_PACKAGE_REPLACED -> reloadAppsAndSyncConfig()
            }
        }
    }

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateClock()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appRepo = AppRepository(this)
        configRepo = ConfigRepository(this)
        config = configRepo.load()
        if (config.hasCustomWallpaper) {
            wallpaperBitmap = configRepo.loadWallpaper()
        }
        updateClock()
        reloadAppsAndSyncConfig()

        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageReceiver, pkgFilter, ContextCompat.RECEIVER_EXPORTED)

        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(this, timeReceiver, timeFilter, ContextCompat.RECEIVER_NOT_EXPORTED)

        setContent {
            MinimalLauncherTheme {
                LauncherScreen(
                    timeText = timeText,
                    dateText = dateText,
                    apps = apps,
                    config = config,
                    isSearchOpen = isSearchOpen,
                    onSearchOpenChange = { isSearchOpen = it },
                    onLaunchApp = { pkg ->
                        isSearchOpen = false
                        val updatedCounts = config.launchCounts.toMutableMap()
                        updatedCounts[pkg] = (updatedCounts[pkg] ?: 0) + 1
                        updateConfig(config.copy(launchCounts = updatedCounts))
                        appRepo.launchApp(pkg)
                    },
                    onOpenAppInfo = { pkg -> appRepo.openAppInfo(pkg) },
                    onToggleMonochromeIcons = { enabled ->
                        updateConfig(config.copy(showMonochromeIcons = enabled))
                    },
                    onToggleFavorite = { pkg ->
                        val favs = config.favorites.toMutableList()
                        if (favs.contains(pkg)) favs.remove(pkg) else favs.add(pkg)
                        updateConfig(config.copy(favorites = favs))
                    },
                    onToggleHidden = { pkg ->
                        val hidden = config.hiddenPackages.toMutableList()
                        if (hidden.contains(pkg)) hidden.remove(pkg) else hidden.add(pkg)
                        updateConfig(config.copy(hiddenPackages = hidden))
                    },
                    onMoveAppToFolder = { pkg, targetFolderId ->
                        val updatedFolders = config.folders.map { folder ->
                            val clean = folder.packages.filterNot { it == pkg }
                            if (folder.id == targetFolderId) folder.copy(packages = clean + pkg)
                            else folder.copy(packages = clean)
                        }
                        val updatedHidden = config.hiddenPackages.filterNot { it == pkg }
                        updateConfig(config.copy(folders = updatedFolders, hiddenPackages = updatedHidden))
                    },
                    onCreateFolder = { name ->
                        val trimmed = name.trim()
                        if (trimmed.isNotEmpty()) {
                            val newFolder = FolderConfig(
                                id = "f_${UUID.randomUUID().toString().take(8)}",
                                name = trimmed,
                                packages = emptyList()
                            )
                            updateConfig(config.copy(folders = config.folders + newFolder))
                        }
                    },
                    onRenameFolder = { folderId, newName ->
                        val trimmed = newName.trim()
                        if (trimmed.isNotEmpty()) {
                            val updated = config.folders.map {
                                if (it.id == folderId) it.copy(name = trimmed) else it
                            }
                            updateConfig(config.copy(folders = updated))
                        }
                    },
                    onMoveFolder = { folderId, delta ->
                        val list = config.folders.toMutableList()
                        val idx = list.indexOfFirst { it.id == folderId }
                        val target = idx + delta
                        if (idx >= 0 && target in list.indices) {
                            val item = list.removeAt(idx)
                            list.add(target, item)
                            updateConfig(config.copy(folders = list))
                        }
                    },
                    onDeleteFolder = { folderId ->
                        val target = config.folders.firstOrNull { it.id == folderId } ?: return@LauncherScreen
                        if (folderId == DefaultConfig.FALLBACK_FOLDER_ID) return@LauncherScreen
                        val updated = config.folders
                            .filterNot { it.id == folderId }
                            .map { folder ->
                                if (folder.id == DefaultConfig.FALLBACK_FOLDER_ID) {
                                    folder.copy(packages = (folder.packages + target.packages).distinct())
                                } else folder
                            }
                        updateConfig(config.copy(folders = updated))
                    },
                    onResetConfig = {
                        wallpaperBitmap = null
                        config = configRepo.reset()
                        reloadAppsAndSyncConfig()
                    },
                    wallpaperBitmap = wallpaperBitmap,
                    onPickWallpaper = { pickWallpaperLauncher.launch("image/*") },
                    onClearWallpaper = {
                        configRepo.clearWallpaper()
                        wallpaperBitmap = null
                        updateConfig(config.copy(hasCustomWallpaper = false))
                    },
                    onWallpaperDarknessChange = { value ->
                        updateConfig(config.copy(wallpaperDarkness = value.coerceIn(0.55f, 0.94f)))
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        isSearchOpen = false
    }

    override fun onResume() {
        super.onResume()
        updateClock()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageReceiver) }
        runCatching { unregisterReceiver(timeReceiver) }
        super.onDestroy()
    }

    private fun updateClock() {
        val now = Date()
        timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        dateText = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "CO"))
            .format(now)
            .replaceFirstChar { it.uppercase() }
    }

    private fun reloadAppsAndSyncConfig() {
        val installed = appRepo.loadLaunchableApps()
        apps = installed

        val assigned = config.folders.flatMap { it.packages }.toSet()
        val hiddenSet = config.hiddenPackages.toSet()
        val newlyInstalled = installed.keys.filter { it !in assigned && it !in hiddenSet }
        if (newlyInstalled.isNotEmpty()) {
            val hasFallback = config.folders.any { it.id == DefaultConfig.FALLBACK_FOLDER_ID }
            val updatedFolders = if (hasFallback) {
                config.folders.map { folder ->
                    if (folder.id == DefaultConfig.FALLBACK_FOLDER_ID) {
                        folder.copy(packages = (folder.packages + newlyInstalled).distinct())
                    } else folder
                }
            } else {
                config.folders + FolderConfig(
                    id = DefaultConfig.FALLBACK_FOLDER_ID,
                    name = "Sistema y Utilidades",
                    packages = newlyInstalled
                )
            }
            updateConfig(config.copy(folders = updatedFolders))
        }
    }

    private fun updateConfig(newConfig: LauncherConfig) {
        config = newConfig
        configRepo.save(newConfig)
    }
}
