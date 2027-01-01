package com.mmbsmm.tgcompose.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Local preferences for the settings pages that are not backed by TDLib. */
class SettingsPrefs(private val context: Context, private val scope: CoroutineScope) {

    val state: StateFlow<Map<String, String>> = context.settingsStore.data.map { p ->
        p.asMap().mapKeys { it.key.name }.mapValues { it.value.toString() }
    }.stateIn(scope, SharingStarted.Eagerly, emptyMap())

    fun bool(key: String, default: Boolean = false): Boolean =
        state.value[key]?.toBooleanStrictOrNull() ?: default

    fun string(key: String, default: String = ""): String = state.value[key] ?: default

    fun set(key: String, value: String) {
        scope.launch {
            context.settingsStore.edit { p -> p[stringPreferencesKey(key)] = value }
        }
    }

    fun toggle(key: String, default: Boolean = false) {
        val next = !bool(key, default)
        scope.launch {
            context.settingsStore.edit { p -> p[booleanPreferencesKey(key)] = next }
        }
    }
}
