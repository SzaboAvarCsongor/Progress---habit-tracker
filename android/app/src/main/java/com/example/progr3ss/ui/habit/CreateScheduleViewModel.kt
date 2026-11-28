package com.example.progr3ss.ui.habit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.progr3ss.model.HabitResponse
import com.example.progr3ss.repository.HabitRepository
import com.example.progr3ss.repository.ScheduleRepository
import com.example.progr3ss.utils.DateTimeUtils
import kotlinx.coroutines.launch

class CreateScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val habitRepository = HabitRepository(application)
    private val scheduleRepository = ScheduleRepository(application)

    // Ezek a ViewModelben élnek, így forgatásnál sem vesznek el
    var date: String = DateTimeUtils.todayDate()
    var startTime: String = DateTimeUtils.currentTime()

    private val _habits = MutableLiveData<List<HabitResponse>>(emptyList())
    val habits: LiveData<List<HabitResponse>> = _habits

    private val _loading = MutableLiveData(true)
    val loading: LiveData<Boolean> = _loading

    private val _saving = MutableLiveData(false)
    val saving: LiveData<Boolean> = _saving

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    init {
        loadHabits()
    }

    fun loadHabits() {
        _loading.value = true
        viewModelScope.launch {
            habitRepository.getHabits()
                .onSuccess { _habits.value = it }
                .onFailure { _error.value = it.message ?: "Failed to load habits" }
            _loading.value = false
        }
    }

    fun createSchedule(
        habit: HabitResponse?,
        durationText: String,
        repeatPattern: String,
        notes: String
    ) {
        if (_saving.value == true) return

        val duration = durationText.toIntOrNull()
        val validationError = when {
            habit == null -> "Choose a habit"
            duration == null || duration <= 0 -> "Duration must be at least 1 minute"
            else -> null
        }
        if (validationError != null) {
            _error.value = validationError
            return
        }

        val startIso = DateTimeUtils.toIsoUtc(date, startTime)
        val endIso = DateTimeUtils.addMinutes(startIso, duration!!)
        val cleanNotes = notes.trim().ifBlank { null }

        _saving.value = true
        viewModelScope.launch {
            val result = if (repeatPattern == "none") {
                scheduleRepository.createCustomSchedule(
                    habitId = habit!!.id,
                    date = date,
                    startTime = startIso,
                    endTime = endIso,
                    durationMinutes = duration,
                    notes = cleanNotes
                ).map { listOf(it) }
            } else {
                scheduleRepository.createRecurringSchedule(
                    habitId = habit!!.id,
                    startTime = startIso,
                    endTime = endIso,
                    durationMinutes = duration,
                    repeatPattern = repeatPattern,
                    repeatDays = 30,
                    notes = cleanNotes
                )
            }
            result
                .onSuccess { _saved.value = true }
                .onFailure { _error.value = it.message ?: "Failed to create schedule" }
            _saving.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}