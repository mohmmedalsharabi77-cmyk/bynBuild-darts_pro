package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    AR("ar", true),
    EN("en", false)
}

enum class GraphicsQuality(val textureSize: Int, val enableShadows: Boolean, val particleCount: Int, val targetFps: Int) {
    LOW(textureSize = 512, enableShadows = false, particleCount = 0, targetFps = 45),
    MEDIUM(textureSize = 1024, enableShadows = true, particleCount = 10, targetFps = 60),
    HIGH(textureSize = 2048, enableShadows = true, particleCount = 22, targetFps = 60)
}

data class AppSettings(
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.85f,
    val vibrationEnabled: Boolean = true,
    val language: AppLanguage = if (Locale.getDefault().language == "ar") AppLanguage.AR else AppLanguage.EN,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val showTrajectoryGuide: Boolean = true
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "darts_pro_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val SHOW_TRAJECTORY = booleanPreferencesKey("show_trajectory")
    }

    private val defaultLang = if (Locale.getDefault().language == "ar") AppLanguage.AR else AppLanguage.EN

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = (prefs[Keys.SOUND_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            language = prefs[Keys.LANGUAGE]?.let { code ->
                AppLanguage.entries.firstOrNull { it.code == code }
            } ?: defaultLang,
            graphicsQuality = prefs[Keys.GRAPHICS_QUALITY]?.let { q ->
                runCatching { GraphicsQuality.valueOf(q) }.getOrNull()
            } ?: GraphicsQuality.HIGH,
            showTrajectoryGuide = prefs[Keys.SHOW_TRAJECTORY] ?: true
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.settingsDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setGraphicsQuality(quality: GraphicsQuality) {
        context.settingsDataStore.edit { it[Keys.GRAPHICS_QUALITY] = quality.name }
    }

    suspend fun setShowTrajectoryGuide(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_TRAJECTORY] = show }
    }
}
