package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alMaqraDataStore by preferencesDataStore(name = "al_maqra_prefs")

class PreferencesStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("preferred_language")
    private val keyArabicFontScale = floatPreferencesKey("arabic_font_scale")
    private val keyOfflineModeEnabled = booleanPreferencesKey("offline_mode_enabled")
    private val keyPushNotificationsEnabled = booleanPreferencesKey("push_notifications_enabled")
    private val keyDailyReminderEnabled = booleanPreferencesKey("daily_reminder_enabled")
    private val keyDailyReminderHour = intPreferencesKey("daily_reminder_hour")
    private val keyDailyReminderMinute = intPreferencesKey("daily_reminder_minute")

    val languageFlow: Flow<AppLanguage> = context.alMaqraDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    val arabicFontScaleFlow: Flow<Float> = context.alMaqraDataStore.data.map { prefs ->
        (prefs[keyArabicFontScale] ?: 1.0f).coerceIn(0.85f, 1.5f)
    }

    val offlineModeEnabledFlow: Flow<Boolean> = context.alMaqraDataStore.data.map { prefs ->
        prefs[keyOfflineModeEnabled] ?: false
    }

    val pushNotificationsEnabledFlow: Flow<Boolean> = context.alMaqraDataStore.data.map { prefs ->
        prefs[keyPushNotificationsEnabled] ?: true
    }

    val dailyReminderEnabledFlow: Flow<Boolean> = context.alMaqraDataStore.data.map { prefs ->
        prefs[keyDailyReminderEnabled] ?: false
    }

    val dailyReminderTimeFlow: Flow<Pair<Int, Int>> = context.alMaqraDataStore.data.map { prefs ->
        val hour = (prefs[keyDailyReminderHour] ?: 6).coerceIn(0, 23)
        val minute = (prefs[keyDailyReminderMinute] ?: 30).coerceIn(0, 59)
        hour to minute
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.alMaqraDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }

    suspend fun setArabicFontScale(scale: Float) {
        context.alMaqraDataStore.edit { prefs ->
            prefs[keyArabicFontScale] = scale.coerceIn(0.85f, 1.5f)
        }
    }

    suspend fun setOfflineModeEnabled(enabled: Boolean) {
        context.alMaqraDataStore.edit { prefs ->
            prefs[keyOfflineModeEnabled] = enabled
        }
    }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        context.alMaqraDataStore.edit { prefs ->
            prefs[keyPushNotificationsEnabled] = enabled
        }
    }

    suspend fun setDailyReminder(enabled: Boolean, hour: Int = 6, minute: Int = 30) {
        context.alMaqraDataStore.edit { prefs ->
            prefs[keyDailyReminderEnabled] = enabled
            prefs[keyDailyReminderHour] = hour.coerceIn(0, 23)
            prefs[keyDailyReminderMinute] = minute.coerceIn(0, 59)
        }
    }

    fun hasSeenOfficialWhatsAppPopupFlow(uid: String): Flow<Boolean> {
        val key = booleanPreferencesKey("seen_official_wa_group_v2_$uid")
        return context.alMaqraDataStore.data.map { prefs -> prefs[key] ?: false }
    }

    suspend fun markOfficialWhatsAppPopupSeen(uid: String) {
        val key = booleanPreferencesKey("seen_official_wa_group_v2_$uid")
        context.alMaqraDataStore.edit { prefs ->
            prefs[key] = true
        }
    }

    fun hasCompletedActionTooltipsFlow(uid: String): Flow<Boolean> {
        val key = booleanPreferencesKey("completed_action_tooltips_v1_$uid")
        return context.alMaqraDataStore.data.map { prefs -> prefs[key] ?: false }
    }

    suspend fun setActionTooltipsCompleted(uid: String, completed: Boolean) {
        val key = booleanPreferencesKey("completed_action_tooltips_v1_$uid")
        context.alMaqraDataStore.edit { prefs ->
            prefs[key] = completed
        }
    }
}
