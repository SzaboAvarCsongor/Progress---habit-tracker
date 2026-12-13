package com.example.progr3ss.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.progr3ss.model.ScheduleResponse
import com.example.progr3ss.repository.ScheduleRepository
import com.example.progr3ss.utils.DateTimeUtils
import kotlinx.coroutines.launch
import com.example.progr3ss.model.UpdateScheduleRequest
class ScheduleDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _schedule = MutableLiveData<ScheduleResponse>()
    val schedule: LiveData<ScheduleResponse> = _schedule

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _saving = MutableLiveData(false)
    val saving: LiveData<Boolean> = _saving

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private val _deleted = MutableLiveData(false)
    val deleted: LiveData<Boolean> = _deleted
    fun load(id: Long) {
        _loading.value = true
        viewModelScope.launch {
            repository.getScheduleById(id)
                .onSuccess { _schedule.value = it }
                .onFailure { _error.value = it.message ?: "Failed to load schedule" }
            _loading.value = false
        }
    }

    fun addProgress(scheduleId: Long, loggedTime: Double?, notes: String, completed: Boolean) {
        if (_saving.value == true) return
        _saving.value = true
        viewModelScope.launch {
            repository.createProgress(
                scheduleId = scheduleId,
                date = DateTimeUtils.todayDate(),
                loggedTime = loggedTime,
                notes = notes.trim().ifBlank { null },
                isCompleted = completed
            ).onSuccess {
                _message.value = "Progress added"
                load(scheduleId)
            }.onFailure {
                _error.value = it.message ?: "Failed to add progress"
            }
            _saving.value = false
        }
    }

    fun updateSchedule(id: Long, body: UpdateScheduleRequest, successMessage: String) {
        if (_saving.value == true) return
        _saving.value = true
        viewModelScope.launch {
            repository.updateSchedule(id, body)
                .onSuccess {
                    _message.value = successMessage
                    load(id)
                }
                .onFailure { _error.value = it.message ?: "Failed to update schedule" }
            _saving.value = false
        }
    }

    fun deleteSchedule(id: Long) {
        if (_saving.value == true) return
        _saving.value = true
        viewModelScope.launch {
            repository.deleteSchedule(id)
                .onSuccess { _deleted.value = true }
                .onFailure { _error.value = it.message ?: "Failed to delete schedule" }
            _saving.value = false
        }
    }
    fun clearError() {
        _error.value = null
    }

    fun clearMessage() {
        _message.value = null
    }
}