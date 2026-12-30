package com.siteliv.gamewordquest.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.wordQuestDataStore: DataStore<Preferences> by preferencesDataStore(name = "wordquest_prefs")

data class SavedSettings(
    val seenStreakToday: Boolean,
    val musicEnabled: Boolean,
    val musicVolume: Float,
    val hapticsEnabled: Boolean,
    val coins: Int,
    val xp: Int,
    val currentLevel: Int
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SEEN_STREAK_TODAY = booleanPreferencesKey("seen_streak_today")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COINS = intPreferencesKey("coins")
        val XP = intPreferencesKey("xp")
        val CURRENT_LEVEL = intPreferencesKey("current_level")
    }

    suspend fun loadInitial(): SavedSettings {
        val prefs = context.wordQuestDataStore.data.first()
        return SavedSettings(
            seenStreakToday = prefs[Keys.SEEN_STREAK_TODAY] ?: false,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.3f,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            coins = prefs[Keys.COINS] ?: 1250,
            xp = prefs[Keys.XP] ?: 1850,
            currentLevel = prefs[Keys.CURRENT_LEVEL] ?: 42
        )
    }

    suspend fun markStreakSeen() {
        context.wordQuestDataStore.edit { it[Keys.SEEN_STREAK_TODAY] = true }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.wordQuestDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.wordQuestDataStore.edit { it[Keys.MUSIC_VOLUME] = volume }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.wordQuestDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun saveProgress(coins: Int, xp: Int, currentLevel: Int) {
        context.wordQuestDataStore.edit {
            it[Keys.COINS] = coins
            it[Keys.XP] = xp
            it[Keys.CURRENT_LEVEL] = currentLevel
        }
    }
}
