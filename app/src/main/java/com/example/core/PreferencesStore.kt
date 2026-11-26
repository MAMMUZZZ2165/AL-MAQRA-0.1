package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alMaqraDataStore by preferencesDataStore(name = "al_maqra_prefs")

class PreferencesStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("preferred_language")
    private val keyArabicFontScale = floatPreferencesKey("arabic_font_scale")

    val languageFlow: Flow<AppLanguage> = context.alMaqraDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    val arabicFontScaleFlow: Flow<Float> = context.alMaqraDataStore.data.map { prefs ->
        (prefs[keyArabicFontScale] ?: 1.0f).coerceIn(0.85f, 1.5f)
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
}
