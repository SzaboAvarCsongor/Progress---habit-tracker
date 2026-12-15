package com.example.progr3ss.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.progr3ss.model.Profile
import com.example.progr3ss.repository.ProfileRepository
import kotlinx.coroutines.launch

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application)

    private val _profile = MutableLiveData<Profile>()
    val profile: LiveData<Profile> = _profile

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _saving = MutableLiveData(false)
    val saving: LiveData<Boolean> = _saving

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    init {
        load()
    }

    fun load() {
        _loading.value = true
        viewModelScope.launch {
            repository.getProfile()
                .onSuccess { _profile.value = it }
                .onFailure { _error.value = it.message ?: "Failed to load profile" }
            _loading.value = false
        }
    }

    fun save(username: String, imageBytes: ByteArray?) {
        if (_saving.value == true) return

        val name = username.trim()
        if (name.isBlank()) {
            _error.value = "Username is required"
            return
        }

        val current = _profile.value
        val nameChanged = current?.username != name
        if (!nameChanged && imageBytes == null) {
            _error.value = "Nothing to save"
            return
        }

        _saving.value = true
        viewModelScope.launch {
            var failed = false

            if (imageBytes != null) {
                repository.uploadProfileImage(imageBytes).onFailure {
                    _error.value = it.message ?: "Failed to upload image"
                    failed = true
                }
            }
            if (!failed && nameChanged) {
                repository.updateUsername(name).onFailure {
                    _error.value = it.message ?: "Failed to update profile"
                    failed = true
                }
            }

            _saving.value = false
            if (!failed) _saved.value = true
        }
    }

    fun clearError() {
        _error.value = null
    }
}