package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "localx_prefs")

data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHTS_OUT,
    val autoGeneratePosts: Boolean = true,
    val preferTemplatesWhenSlow: Boolean = true,
    val showSourceBadges: Boolean = true,
    val temperature: Float = 0.75f,
    val contextLength: Int = 1024,
    val customModelUri: String? = null,
    val customModelName: String? = null,
    val activeUserHandle: String = "you"
)

class ThemePreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_GENERATE = booleanPreferencesKey("auto_generate_posts")
        val PREFER_TEMPLATES_SLOW = booleanPreferencesKey("prefer_templates_when_slow")
        val SHOW_SOURCE_BADGES = booleanPreferencesKey("show_source_badges")
        val TEMPERATURE = floatPreferencesKey("temperature")
        val CONTEXT_LENGTH = intPreferencesKey("context_length")
        val CUSTOM_MODEL_URI = stringPreferencesKey("custom_model_uri")
        val CUSTOM_MODEL_NAME = stringPreferencesKey("custom_model_name")
        val ACTIVE_USER_HANDLE = stringPreferencesKey("active_user_handle")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHTS_OUT.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.LIGHTS_OUT
        AppPreferences(
            themeMode = themeMode,
            autoGeneratePosts = prefs[Keys.AUTO_GENERATE] ?: true,
            preferTemplatesWhenSlow = prefs[Keys.PREFER_TEMPLATES_SLOW] ?: true,
            showSourceBadges = prefs[Keys.SHOW_SOURCE_BADGES] ?: true,
            temperature = prefs[Keys.TEMPERATURE] ?: 0.75f,
            contextLength = prefs[Keys.CONTEXT_LENGTH] ?: 1024,
            customModelUri = prefs[Keys.CUSTOM_MODEL_URI],
            customModelName = prefs[Keys.CUSTOM_MODEL_NAME],
            activeUserHandle = prefs[Keys.ACTIVE_USER_HANDLE] ?: "you"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoGeneratePosts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_GENERATE] = enabled }
    }

    suspend fun setPreferTemplatesWhenSlow(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PREFER_TEMPLATES_SLOW] = enabled }
    }

    suspend fun setShowSourceBadges(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SOURCE_BADGES] = enabled }
    }

    suspend fun setTemperature(value: Float) {
        context.dataStore.edit { it[Keys.TEMPERATURE] = value.coerceIn(0.1f, 1.4f) }
    }

    suspend fun setContextLength(value: Int) {
        context.dataStore.edit { it[Keys.CONTEXT_LENGTH] = value.coerceIn(512, 2048) }
    }

    suspend fun setActiveUserHandle(handle: String) {
        context.dataStore.edit { it[Keys.ACTIVE_USER_HANDLE] = handle }
    }

    suspend fun setCustomModel(uri: String?, name: String?) {
        context.dataStore.edit {
            if (uri == null) {
                it.remove(Keys.CUSTOM_MODEL_URI)
                it.remove(Keys.CUSTOM_MODEL_NAME)
            } else {
                it[Keys.CUSTOM_MODEL_URI] = uri
                it[Keys.CUSTOM_MODEL_NAME] = name ?: "Custom GGUF"
            }
        }
    }
}
