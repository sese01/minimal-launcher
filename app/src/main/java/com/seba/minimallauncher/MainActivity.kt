package com.seba.minimallauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.view.Display
import android.widget.Toast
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
    private var batteryPct by mutableStateOf(100)
    private var displayHz by mutableStateOf(90)
    private lateinit var displayManager: DisplayManager

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) {
            if (displayId == Display.DEFAULT_DISPLAY) updateDisplayHz()
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0 && scale > 0) batteryPct = (level * 100) / scale
        }
    }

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

    private val exportConfigLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(configRepo.exportConfigJson().toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(this, "Configuración exportada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val importConfigLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!text.isNullOrEmpty()) {
                    val imported = configRepo.importConfigJson(text)
                    if (imported != null) {
                        config = imported
                        reloadAppsAndSyncConfig()
                        Toast.makeText(this, "Configuración importada", Toast.LENGTH_SHORT).show()
                    }
                }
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
        displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        config = configRepo.load()
        if (config.hasCustomWallpaper) {
            wallpaperBitmap = configRepo.loadWallpaper()
        }
        updateClock()
        updateDisplayHz()
        reloadAppsAndSyncConfig()

        displayManager.registerDisplayListener(displayListener, Handler(Looper.getMainLooper()))
        val batIntent = ContextCompat.registerReceiver(
            this, batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        batIntent?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0 && scale > 0) batteryPct = (level * 100) / scale
        }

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
                    },
                    batteryPct = batteryPct,
                    displayHz = displayHz,
                    onOpenClock = { openClock() },
                    onOpenCalendar = { openCalendar() },
                    onExpandNotifications = { expandNotificationsPanel() },
                    onExpandControlCenter = { expandControlCenter() },
                    onToggleAutoLaunch = { enabled ->
                        updateConfig(config.copy(autoLaunchSingleMatch = enabled))
                    },
                    onDockMaxItemsChange = { max ->
                        updateConfig(config.copy(dockMaxItems = max.coerceIn(5, 8)))
                    },
                    onFolderColumnsChange = { cols ->
                        updateConfig(config.copy(folderColumns = cols.coerceIn(2, 3)))
                    },
                    onLockScreen = { lockScreenViaGestures() },
                    onExportConfig = { exportConfigLauncher.launch("minimal_launcher_backup.json") },
                    onImportConfig = { importConfigLauncher.launch(arrayOf("application/json")) },
                    onSwipeLeftPackageChange = { pkg -> updateConfig(config.copy(swipeLeftPackage = pkg)) },
                    onSwipeRightPackageChange = { pkg -> updateConfig(config.copy(swipeRightPackage = pkg)) }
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
        runCatching { unregisterReceiver(batteryReceiver) }
        runCatching { displayManager.unregisterDisplayListener(displayListener) }
        super.onDestroy()
    }

    private fun updateDisplayHz() {
        val d = displayManager.getDisplay(Display.DEFAULT_DISPLAY) ?: return
        displayHz = kotlin.math.round(d.refreshRate).toInt()
    }

    private fun openClock() {
        val launch = packageManager.getLaunchIntentForPackage("com.android.deskclock")
            ?: Intent(AlarmClock.ACTION_SHOW_ALARMS)
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(launch) }
    }

    private fun openCalendar() {
        val launch = packageManager.getLaunchIntentForPackage("com.google.android.calendar")
            ?: Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/"))
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(launch) }
    }

    private fun expandNotificationsPanel() {
        runCatching {
            val statusBarService = getSystemService("statusbar")
            val clazz = Class.forName("android.app.StatusBarManager")
            clazz.getMethod("expandNotificationsPanel").invoke(statusBarService)
        }
    }

    private fun expandControlCenter() {
        val ok = runCatching {
            val statusBarService = getSystemService("statusbar")
            val clazz = Class.forName("android.app.StatusBarManager")
            clazz.getMethod("expandSettingsPanel").invoke(statusBarService)
        }.isSuccess
        if (!ok) expandNotificationsPanel()
    }

    private fun lockScreenViaGestures() {
        val intent = Intent("com.seba.minimalgestures.LOCK_SCREEN").apply {
            setPackage("com.seba.minimalgestures")
        }
        sendBroadcast(intent)
    }

    private fun updateClock() {
        val now = Date()
        val nextTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val nextDate = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "CO"))
            .format(now)
            .replaceFirstChar { it.uppercase() }
        if (nextTime != timeText) timeText = nextTime
        if (nextDate != dateText) dateText = nextDate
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
