package com.seba.minimallauncher.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.seba.minimallauncher.model.FolderConfig
import com.seba.minimallauncher.model.LauncherConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class ConfigRepository(private val context: Context) {
    private val configFile = File(context.filesDir, "launcher_config.json")
    private val wallpaperFile = File(context.filesDir, "custom_wallpaper.jpg")

    fun load(): LauncherConfig {
        if (!configFile.exists()) {
            val default = DefaultConfig.create()
            save(default)
            return default
        }
        return runCatching {
            val json = JSONObject(configFile.readText())
            val showIcons = json.optBoolean("showMonochromeIcons", true)
            val favorites = json.optJSONArray("favorites").toStringList()
            val hidden = json.optJSONArray("hiddenPackages").toStringList()
            val foldersArray = json.optJSONArray("folders") ?: JSONArray()
            val folders = buildList {
                for (i in 0 until foldersArray.length()) {
                    val f = foldersArray.getJSONObject(i)
                    add(
                        FolderConfig(
                            id = f.getString("id"),
                            name = f.getString("name"),
                            packages = f.optJSONArray("packages").toStringList()
                        )
                    )
                }
            }
            val countsObj = json.optJSONObject("launchCounts")
            val launchCounts = buildMap {
                if (countsObj != null) {
                    val keys = countsObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        put(key, countsObj.optInt(key, 0))
                    }
                }
            }
            val hasWallpaper = json.optBoolean("hasCustomWallpaper", false)
            val darkness = json.optDouble("wallpaperDarkness", 0.78).toFloat().coerceIn(0.55f, 0.94f)
            val autoLaunch = json.optBoolean("autoLaunchSingleMatch", true)
            val dockMax = json.optInt("dockMaxItems", 8).coerceIn(5, 8)
            val folderCols = json.optInt("folderColumns", 2).coerceIn(2, 3)
            val swipeLeft = json.optString("swipeLeftPackage", "com.android.camera")
            val swipeRight = json.optString("swipeRightPackage", "com.whatsapp")
            if (folders.isEmpty()) DefaultConfig.create()
            else LauncherConfig(
                showIcons, favorites, hidden, folders, launchCounts,
                hasWallpaper, darkness, autoLaunch, dockMax, folderCols,
                swipeLeft, swipeRight
            )
        }.getOrElse {
            DefaultConfig.create()
        }
    }

    fun save(config: LauncherConfig) {
        val json = JSONObject().apply {
            put("showMonochromeIcons", config.showMonochromeIcons)
            put("favorites", JSONArray(config.favorites))
            put("hiddenPackages", JSONArray(config.hiddenPackages))
            put("folders", JSONArray().apply {
                config.folders.forEach { folder ->
                    put(JSONObject().apply {
                        put("id", folder.id)
                        put("name", folder.name)
                        put("packages", JSONArray(folder.packages))
                    })
                }
            })
            put("launchCounts", JSONObject().apply {
                config.launchCounts.forEach { (pkg, count) ->
                    if (count > 0) put(pkg, count)
                }
            })
            put("hasCustomWallpaper", config.hasCustomWallpaper)
            put("wallpaperDarkness", config.wallpaperDarkness.toDouble())
            put("autoLaunchSingleMatch", config.autoLaunchSingleMatch)
            put("dockMaxItems", config.dockMaxItems)
            put("folderColumns", config.folderColumns)
            put("swipeLeftPackage", config.swipeLeftPackage)
            put("swipeRightPackage", config.swipeRightPackage)
        }
        configFile.writeText(json.toString(2))
    }

    fun reset(): LauncherConfig {
        clearWallpaper()
        val default = DefaultConfig.create()
        save(default)
        return default
    }

    fun saveWallpaper(uri: Uri): Bitmap? {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null
            val maxDim = 1600
            val scale = if (raw.width > maxDim || raw.height > maxDim) {
                minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height)
            } else 1f
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else raw
            FileOutputStream(wallpaperFile).use { out ->
                resized.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            resized
        }.getOrNull()
    }

    fun loadWallpaper(): Bitmap? {
        if (!wallpaperFile.exists()) return null
        return runCatching { BitmapFactory.decodeFile(wallpaperFile.absolutePath) }.getOrNull()
    }

    fun exportConfigJson(): String {
        if (!configFile.exists()) save(DefaultConfig.create())
        return configFile.readText()
    }

    fun importConfigJson(jsonText: String): LauncherConfig? {
        return runCatching {
            val json = JSONObject(jsonText)
            val foldersArray = json.optJSONArray("folders") ?: return null
            if (foldersArray.length() == 0) return null
            configFile.writeText(jsonText)
            load()
        }.getOrNull()
    }

    fun clearWallpaper() {
        if (wallpaperFile.exists()) wallpaperFile.delete()
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                add(getString(i))
            }
        }
    }
}
