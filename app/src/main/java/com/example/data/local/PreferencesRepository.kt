package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "siteeng_prefs")

data class UserPreferences(
    val showPersianNotes: Boolean = true,
    val forceOfflineMode: Boolean = false,
    val darkThemeEnabled: Boolean = false,
    val fontScale: Float = 1.0f,
    val dailyDrillIndex: Int = 0,
    val studyStreakDays: Int = 1,
    val lastStudyEpochDay: Long = 0L,
    val hasDismissedWelcomeGuide: Boolean = false
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SHOW_PERSIAN_NOTES = booleanPreferencesKey("show_persian_notes")
        val FORCE_OFFLINE_MODE = booleanPreferencesKey("force_offline_mode")
        val DARK_THEME_ENABLED = booleanPreferencesKey("dark_theme_enabled")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DAILY_DRILL_INDEX = intPreferencesKey("daily_drill_index")
        val STUDY_STREAK_DAYS = intPreferencesKey("study_streak_days")
        val LAST_STUDY_EPOCH_DAY = longPreferencesKey("last_study_epoch_day")
        val HAS_DISMISSED_WELCOME_GUIDE = booleanPreferencesKey("has_dismissed_welcome_guide")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                showPersianNotes = prefs[Keys.SHOW_PERSIAN_NOTES] ?: true,
                forceOfflineMode = prefs[Keys.FORCE_OFFLINE_MODE] ?: false,
                darkThemeEnabled = prefs[Keys.DARK_THEME_ENABLED] ?: false,
                fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
                dailyDrillIndex = prefs[Keys.DAILY_DRILL_INDEX] ?: 0,
                studyStreakDays = prefs[Keys.STUDY_STREAK_DAYS] ?: 1,
                lastStudyEpochDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: 0L,
                hasDismissedWelcomeGuide = prefs[Keys.HAS_DISMISSED_WELCOME_GUIDE] ?: false
            )
        }

    suspend fun togglePersianNotes() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SHOW_PERSIAN_NOTES] ?: true
            prefs[Keys.SHOW_PERSIAN_NOTES] = !current
        }
    }

    suspend fun toggleForceOfflineMode() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FORCE_OFFLINE_MODE] ?: false
            prefs[Keys.FORCE_OFFLINE_MODE] = !current
        }
    }

    suspend fun toggleDarkTheme() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DARK_THEME_ENABLED] ?: false
            prefs[Keys.DARK_THEME_ENABLED] = !current
        }
    }

    suspend fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.35f)
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = clamped
        }
    }

    suspend fun advanceDailyDrill(totalDrills: Int) {
        if (totalDrills <= 0) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DAILY_DRILL_INDEX] ?: 0
            prefs[Keys.DAILY_DRILL_INDEX] = (current + 1) % totalDrills
        }
    }

    suspend fun recordPracticeActivity() {
        val today = System.currentTimeMillis() / (1000L * 60L * 60L * 24L)
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: 0L
            val currentStreak = prefs[Keys.STUDY_STREAK_DAYS] ?: 0
            when {
                lastDay == today -> {
                    if (currentStreak == 0) prefs[Keys.STUDY_STREAK_DAYS] = 1
                }
                lastDay == today - 1L -> {
                    prefs[Keys.STUDY_STREAK_DAYS] = currentStreak + 1
                    prefs[Keys.LAST_STUDY_EPOCH_DAY] = today
                }
                else -> {
                    prefs[Keys.STUDY_STREAK_DAYS] = maxOf(1, currentStreak)
                    prefs[Keys.LAST_STUDY_EPOCH_DAY] = today
                }
            }
        }
    }

    suspend fun setWelcomeGuideDismissed(dismissed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_DISMISSED_WELCOME_GUIDE] = dismissed
        }
    }

    suspend fun getPreferencesOnce(): UserPreferences = preferencesFlow.first()

    suspend fun restorePreferences(target: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_PERSIAN_NOTES] = target.showPersianNotes
            prefs[Keys.FORCE_OFFLINE_MODE] = target.forceOfflineMode
            prefs[Keys.DARK_THEME_ENABLED] = target.darkThemeEnabled
            prefs[Keys.FONT_SCALE] = target.fontScale.coerceIn(0.85f, 1.35f)
            prefs[Keys.DAILY_DRILL_INDEX] = target.dailyDrillIndex.coerceAtLeast(0)
            prefs[Keys.STUDY_STREAK_DAYS] = target.studyStreakDays.coerceAtLeast(1)
            prefs[Keys.LAST_STUDY_EPOCH_DAY] = target.lastStudyEpochDay.coerceAtLeast(0L)
            prefs[Keys.HAS_DISMISSED_WELCOME_GUIDE] = target.hasDismissedWelcomeGuide
        }
    }
}
