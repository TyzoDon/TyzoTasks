package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tyzoDataStore: DataStore<Preferences> by preferencesDataStore(name = "tyzo_prefs")

class ThemePreferencesRepository(context: Context) {
  private val dataStore = context.applicationContext.tyzoDataStore

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val GRID_LAYOUT = booleanPreferencesKey("grid_layout")
  }

  val themeMode: Flow<ThemeMode> =
    dataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_MODE]
      enumValues<ThemeMode>().firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

  val isGridLayout: Flow<Boolean> =
    dataStore.data.map { prefs -> prefs[Keys.GRID_LAYOUT] ?: false }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setGridLayout(enabled: Boolean) {
    dataStore.edit { prefs -> prefs[Keys.GRID_LAYOUT] = enabled }
  }
}
