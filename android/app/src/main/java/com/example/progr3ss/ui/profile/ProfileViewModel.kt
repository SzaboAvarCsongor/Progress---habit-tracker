package com.example.progr3ss.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.progr3ss.model.HabitResponse
import com.example.progr3ss.model.Profile
import com.example.progr3ss.repository.ProfileRepository
import com.example.progr3ss.utils.SessionManager
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application)

    private val _profile = MutableLiveData<Profile>()
    val profile: LiveData<Profile> = _profile

    private val _habits = MutableLiveData<List<HabitResponse>>(emptyList())
    val habits: LiveData<List<HabitResponse>> = _habits

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loggedOut = MutableLiveData(false)
    val loggedOut: LiveData<Boolean> = _loggedOut

    fun load() {
        _loading.value = true
        viewModelScope.launch {
            repository.getProfile()
                .onSuccess { p ->
                    _profile.value = p
                    repository.getHabitsByUser(p.id.toLong())
                        .onSuccess { _habits.value = it }
                        .onFailure { _error.value = it.message ?: "Failed to load habits" }
                }
                .onFailure { _error.value = it.message ?: "Failed to load profile" }
            _loading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            // Előbb a szerver (még él a token), utána töröljük helyben
            repository.logout()
            SessionManager(getApplication<Application>().applicationContext).clearAuthToken()
            _loggedOut.value = true
        }
    }

    fun clearError() {
        _error.value = null
    }
}