package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.BudgetEngine
import com.example.model.SimulationState
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bayti_smart_budget")

class BudgetPreferencesRepository(private val context: Context) {

    private val moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(SimulationState::class.java)
    private val stateKey = stringPreferencesKey("simulation_state_json")

    suspend fun loadState(): SimulationState {
        val json = context.dataStore.data.map { prefs -> prefs[stateKey] }.first()
        if (!json.isNullOrBlank()) {
            try {
                adapter.fromJson(json)?.let { return it }
            } catch (_: Exception) {
                // Fall back to fresh demo state if schema changed
            }
        }
        val initial = BudgetEngine.createInitialDemoState()
        saveState(initial)
        return initial
    }

    suspend fun saveState(state: SimulationState) {
        val json = adapter.toJson(state)
        context.dataStore.edit { prefs ->
            prefs[stateKey] = json
        }
    }

    suspend fun resetToDemo(): SimulationState {
        val initial = BudgetEngine.createInitialDemoState()
        saveState(initial)
        return initial
    }
}
