package com.example.progr3ss.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.progr3ss.model.ScheduleResponse
import com.example.progr3ss.repository.ScheduleRepository
import kotlinx.coroutines.launch

class ScheduleDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _schedule = MutableLiveData<ScheduleResponse>()
    val schedule: LiveData<ScheduleResponse> = _schedule

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun load(id: Long) {
        _loading.value = true
        viewModelScope.launch {
            repository.getScheduleById(id)
                .onSuccess { _schedule.value = it }
                .onFailure { _error.value = it.message ?: "Failed to load schedule" }
            _loading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}