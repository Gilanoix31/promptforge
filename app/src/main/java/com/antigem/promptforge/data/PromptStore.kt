package com.antigem.promptforge.data

import android.content.Context
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

class PromptStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("promptforge_store", Context.MODE_PRIVATE)

    fun loadSaved(): List<SavedPrompt> {
        val raw = prefs.getString(KEY_SAVED, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.optJSONObject(i) ?: continue
                    val level = PromptLevel.entries.firstOrNull { it.name == o.optString("level") } ?: PromptLevel.SIMPLE
                    add(
                        SavedPrompt(
                            id = o.optString("id"),
                            title = o.optString("title", "Untitled prompt"),
                            level = level,
                            prompt = o.optString("prompt"),
                            system = o.optString("system").takeIf { it.isNotBlank() },
                            user = o.optString("user").takeIf { it.isNotBlank() },
                            score = o.optInt("score", 0),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            isFavorite = o.optBoolean("isFavorite", false),
                        )
                    )
                }
            }.filter { it.id.isNotBlank() && it.prompt.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSaved(prompts: List<SavedPrompt>) {
        val array = JSONArray()
        prompts.forEach { p ->
            array.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("level", p.level.name)
                    put("prompt", p.prompt)
                    put("system", p.system ?: "")
                    put("user", p.user ?: "")
                    put("score", p.score)
                    put("createdAt", p.createdAt)
                    put("isFavorite", p.isFavorite)
                }
            )
        }
        prefs.edit().putString(KEY_SAVED, array.toString()).apply()
    }

    fun loadTheme(): ThemeMode = ThemeMode.fromKey(prefs.getString(KEY_THEME, null))

    fun saveTheme(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.key).apply()
    }

    fun loadDefaultLevel(): PromptLevel {
        val name = prefs.getString(KEY_DEFAULT_LEVEL, null)
        return PromptLevel.entries.firstOrNull { it.name == name } ?: PromptLevel.SIMPLE
    }

    fun saveDefaultLevel(level: PromptLevel) {
        prefs.edit().putString(KEY_DEFAULT_LEVEL, level.name).apply()
    }

    private companion object {
        const val KEY_SAVED = "saved_prompts"
        const val KEY_THEME = "theme_mode"
        const val KEY_DEFAULT_LEVEL = "default_level"
    }
}
