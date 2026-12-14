package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GameSaveState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "fishing_master_save")

class GameRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(GameSaveState::class.java)
    private val saveKey = stringPreferencesKey("game_state_json")

    val saveStateFlow: Flow<GameSaveState> = context.gameDataStore.data.map { prefs ->
        val json = prefs[saveKey]
        if (json.isNullOrBlank()) {
            GameSaveState()
        } else {
            runCatching { adapter.fromJson(json) }.getOrNull() ?: GameSaveState()
        }
    }

    suspend fun loadInitialState(): GameSaveState {
        return saveStateFlow.first()
    }

    suspend fun saveState(state: GameSaveState) {
        val json = adapter.toJson(state)
        context.gameDataStore.edit { prefs ->
            prefs[saveKey] = json
        }
    }
}
