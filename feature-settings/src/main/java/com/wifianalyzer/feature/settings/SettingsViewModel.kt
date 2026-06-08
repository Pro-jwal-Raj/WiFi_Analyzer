package com.wifianalyzer.feature.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val scanIntervalMs: Long = 3000L,
    val dataRetentionDays: Int = 7
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val THEME_KEY = stringPreferencesKey("theme_mode")
    private val SCAN_INTERVAL_KEY = longPreferencesKey("scan_interval")
    private val RETENTION_KEY = intPreferencesKey("data_retention_days")

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            context.dataStore.data.collect { prefs ->
                _settings.value = AppSettings(
                    themeMode = ThemeMode.valueOf(prefs[THEME_KEY] ?: ThemeMode.SYSTEM.name),
                    scanIntervalMs = prefs[SCAN_INTERVAL_KEY] ?: 3000L,
                    dataRetentionDays = prefs[RETENTION_KEY] ?: 7
                )
            }
        }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            context.dataStore.edit { it[THEME_KEY] = mode.name }
        }
    }

    fun setScanInterval(ms: Long) {
        viewModelScope.launch {
            context.dataStore.edit { it[SCAN_INTERVAL_KEY] = ms }
        }
    }

    fun setDataRetention(days: Int) {
        viewModelScope.launch {
            context.dataStore.edit { it[RETENTION_KEY] = days }
        }
    }
}
