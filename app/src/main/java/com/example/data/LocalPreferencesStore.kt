package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languitoDataStore by preferencesDataStore(name = "languito_prefs")

data class LocalUiPrefs(
    val interfaceLanguage: InterfaceLanguage = InterfaceLanguage.PERSIAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val persianNumerals: Boolean = true,
)

class LocalPreferencesStore(private val context: Context) {
    private object Keys {
        val INTERFACE_LANG = stringPreferencesKey("interface_lang")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PERSIAN_NUMERALS = booleanPreferencesKey("persian_numerals")
    }

    val prefsFlow: Flow<LocalUiPrefs> = context.languitoDataStore.data.map { prefs ->
        LocalUiPrefs(
            interfaceLanguage = InterfaceLanguage.fromCode(prefs[Keys.INTERFACE_LANG]),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            persianNumerals = prefs[Keys.PERSIAN_NUMERALS] ?: true,
        )
    }

    suspend fun setInterfaceLanguage(lang: InterfaceLanguage) {
        context.languitoDataStore.edit { it[Keys.INTERFACE_LANG] = lang.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.languitoDataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setPersianNumerals(enabled: Boolean) {
        context.languitoDataStore.edit { it[Keys.PERSIAN_NUMERALS] = enabled }
    }
}
