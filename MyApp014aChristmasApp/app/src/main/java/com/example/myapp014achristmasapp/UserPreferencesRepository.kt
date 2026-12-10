package com.example.myapp014achristmasapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "handball_christmas_prefs")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val JERSEY_NUMBER = intPreferencesKey("jersey_number")
        val STARS_COUNT = intPreferencesKey("stars_count")
    }

    val playerNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PLAYER_NAME] ?: context.getString(R.string.default_player_name)
    }

    val jerseyNumberFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[JERSEY_NUMBER] ?: 7
    }

    val starsCountFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[STARS_COUNT] ?: 0
    }

    suspend fun saveProfile(name: String, jerseyNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[PLAYER_NAME] = name
            prefs[JERSEY_NUMBER] = jerseyNumber
        }
    }

    suspend fun addStar() {
        context.dataStore.edit { prefs ->
            val current = prefs[STARS_COUNT] ?: 0
            prefs[STARS_COUNT] = current + 1
        }
    }

    suspend fun resetStars() {
        context.dataStore.edit { prefs ->
            prefs[STARS_COUNT] = 0
        }
    }
}