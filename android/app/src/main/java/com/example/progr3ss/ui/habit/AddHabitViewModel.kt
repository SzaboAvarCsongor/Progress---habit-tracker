package com.example.progr3ss.ui.habit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.progr3ss.model.HabitCategory
import com.example.progr3ss.repository.HabitRepository
import kotlinx.coroutines.launch

class AddHabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HabitRepository(application)

    private val _categories = MutableLiveData<List<HabitCategory>>(emptyList())
    val categories: LiveData<List<HabitCategory>> = _categories

    private val _loading = MutableLiveData(true)
    val loading: LiveData<Boolean> = _loading

    private val _saving = MutableLiveData(false)
    val saving: LiveData<Boolean> = _saving

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    init {
        loadCategories()
    }

    fun loadCategories() {
        _loading.value = true
        viewModelScope.launch {
            repository.getCategories()
                .onSuccess { _categories.value = it }
                .onFailure { _error.value = it.message ?: "Failed to load categories" }
            _loading.value = false
        }
    }

    fun createHabit(name: String, description: String, goal: String, category: HabitCategory?) {
        if (_saving.value == true) return

        val validationError = when {
            name.isBlank() -> "Habit name is required"
            category == null -> "Choose a category"
            goal.isBlank() -> "Goal is required"
            else -> null
        }
        if (validationError != null) {
            _error.value = validationError
            return
        }

        _saving.value = true
        viewModelScope.launch {
            repository.createHabit(name.trim(), description.trim(), category!!.id, goal.trim())
                .onSuccess { _saved.value = true }
                .onFailure { _error.value = it.message ?: "Failed to create habit" }
            _saving.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}