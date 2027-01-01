package com.example.pomotimer.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class TimerSettings(val work: Int = 25, val rest: Int = 5, val cycles: Int = 4)

class SettingsRepository(private val context: Context) {

    private val workKey = intPreferencesKey("work_minutes")
    private val restKey = intPreferencesKey("break_minutes")
    private val cyclesKey = intPreferencesKey("cycles")

    suspend fun load(): TimerSettings = context.dataStore.data.map { prefs ->
        TimerSettings(
            work = prefs[workKey] ?: 25,
            rest = prefs[restKey] ?: 5,
            cycles = prefs[cyclesKey] ?: 4
        )
    }.first()

    suspend fun save(settings: TimerSettings) {
        context.dataStore.edit { prefs ->
            prefs[workKey] = settings.work
            prefs[restKey] = settings.rest
            prefs[cyclesKey] = settings.cycles
        }
    }
}