package com.example.todolist.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferencesRepository(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val COLOR_ENABLED = booleanPreferencesKey("color_enabled")
        const val DEFAULT_COLOR_ENABLED = false
    }

    private val _isColorEnabled = MutableStateFlow(DEFAULT_COLOR_ENABLED)
    val isColorEnabled: StateFlow<Boolean> = _isColorEnabled

    init {
        CoroutineScope(Dispatchers.IO).launch {
            dataStore.data.map { preferences ->
                preferences[COLOR_ENABLED] ?: DEFAULT_COLOR_ENABLED
            }.collect { value ->
                _isColorEnabled.value = value
            }
        }
    }

    suspend fun setColorEnabled(enabled: Boolean) {
        _isColorEnabled.value = enabled
        dataStore.edit { preferences ->
            preferences[COLOR_ENABLED] = enabled
        }
    }
}