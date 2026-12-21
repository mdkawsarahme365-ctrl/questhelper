package com.xawsar.questhelper

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuestViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuestRepository(application)
    private val allQuests = defaultQuests()

    private val _quests = MutableStateFlow(allQuests)
    val quests: StateFlow<List<Quest>> = _quests.asStateFlow()

    init {
        viewModelScope.launch {
            repository.resetIfNewDay(allQuests)
            repository.questsFlow(allQuests).collect { updated ->
                _quests.value = updated
            }
        }
    }

    fun toggleQuest(questId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.setCompleted(questId, completed)
        }
    }
}
