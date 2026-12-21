package com.xawsar.questhelper

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "quest_helper_prefs")

class QuestRepository(private val context: Context) {

    private val lastResetDateKey = stringPreferencesKey("last_reset_date")

    private fun completedKey(questId: String) =
        booleanPreferencesKey("completed_$questId")

    fun questsFlow(allQuests: List<Quest>): Flow<List<Quest>> {
        return context.dataStore.data.map { prefs ->
            allQuests.map { quest ->
                quest.copy(completed = prefs[completedKey(quest.id)] ?: false)
            }
        }
    }

    suspend fun setCompleted(questId: String, completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[completedKey(questId)] = completed
        }
    }

    suspend fun resetIfNewDay(allQuests: List<Quest>) {
        val today = LocalDate.now().toString()
        context.dataStore.edit { prefs ->
            val lastDate = prefs[lastResetDateKey]
            if (lastDate != today) {
                allQuests.forEach { quest ->
                    prefs[completedKey(quest.id)] = false
                }
                prefs[lastResetDateKey] = today
            }
        }
    }
}
