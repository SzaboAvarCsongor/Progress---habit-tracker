package com.example.progr3ss.repository

import android.content.Context
import com.example.progr3ss.model.HabitResponse
import com.example.progr3ss.model.Profile
import com.example.progr3ss.network.RetrofitClient
import com.example.progr3ss.network.bodyOrThrow

class ProfileRepository(context: Context) {

    private val api by lazy { RetrofitClient.getInstance(context) }

    suspend fun getProfile(): Result<Profile> = runCatching {
        api.getProfile().bodyOrThrow("Failed to load profile")
    }

    suspend fun getHabitsByUser(userId: Long): Result<List<HabitResponse>> = runCatching {
        api.getHabitsByUser(userId).bodyOrThrow("Failed to load habits")
    }

    // Best effort: ha a szerver hívás sikertelen, a kijelentkezés helyben akkor is megtörténik
    suspend fun logout(): Result<Unit> = runCatching {
        api.logout()
        Unit
    }
}