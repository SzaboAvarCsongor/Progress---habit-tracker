package com.example.progr3ss.repository

import android.content.Context
import com.example.progr3ss.model.HabitResponse
import com.example.progr3ss.model.Profile
import com.example.progr3ss.model.UpdateProfileRequest
import com.example.progr3ss.network.RetrofitClient
import com.example.progr3ss.network.bodyOrThrow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileRepository(context: Context) {

    private val api by lazy { RetrofitClient.getInstance(context) }

    suspend fun getProfile(): Result<Profile> = runCatching {
        api.getProfile().bodyOrThrow("Failed to load profile")
    }

    suspend fun getHabitsByUser(userId: Long): Result<List<HabitResponse>> = runCatching {
        api.getHabitsByUser(userId).bodyOrThrow("Failed to load habits")
    }

    suspend fun updateUsername(username: String): Result<Profile> = runCatching {
        api.updateProfile(UpdateProfileRequest(username = username))
            .bodyOrThrow("Failed to update profile")
    }

    suspend fun uploadProfileImage(jpegBytes: ByteArray): Result<Profile> = runCatching {
        val part = MultipartBody.Part.createFormData(
            "profileImage",
            "profile.jpg",
            jpegBytes.toRequestBody("image/jpeg".toMediaType())
        )
        api.uploadProfileImage(part).bodyOrThrow("Failed to upload image")
    }

    // Best effort: ha a szerver hívás sikertelen, a kijelentkezés helyben akkor is megtörténik
    suspend fun logout(): Result<Unit> = runCatching {
        api.logout()
        Unit
    }
}