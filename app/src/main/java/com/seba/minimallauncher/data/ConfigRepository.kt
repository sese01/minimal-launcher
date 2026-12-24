package com.seba.minimallauncher.data

import android.content.Context
import com.seba.minimallauncher.model.FolderConfig
import com.seba.minimallauncher.model.LauncherConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ConfigRepository(context: Context) {
    private val configFile = File(context.filesDir, "launcher_config.json")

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
            if (folders.isEmpty()) DefaultConfig.create()
            else LauncherConfig(showIcons, favorites, hidden, folders, launchCounts)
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
        }
        configFile.writeText(json.toString(2))
    }

    fun reset(): LauncherConfig {
        val default = DefaultConfig.create()
        save(default)
        return default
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
