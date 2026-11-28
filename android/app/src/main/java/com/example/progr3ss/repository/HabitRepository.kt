package com.example.progr3ss.repository

import android.content.Context
import com.example.progr3ss.model.CreateHabitRequest
import com.example.progr3ss.model.HabitCategory
import com.example.progr3ss.model.HabitResponse
import com.example.progr3ss.network.RetrofitClient
import com.example.progr3ss.network.bodyOrThrow

class HabitRepository(context: Context) {

    private val api by lazy { RetrofitClient.getInstance(context) }

    suspend fun getCategories(): Result<List<HabitCategory>> = runCatching {
        api.getHabitCategories().bodyOrThrow("Failed to load habit categories")
    }

    suspend fun getHabits(): Result<List<HabitResponse>> = runCatching {
        api.getHabits().bodyOrThrow("Failed to load habits")
    }

    suspend fun createHabit(
        name: String,
        description: String,
        categoryId: Long,
        goal: String
    ): Result<HabitResponse> = runCatching {
        api.createHabit(
            CreateHabitRequest(
                name = name,
                description = description.ifBlank { null },
                categoryId = categoryId,
                goal = goal
            )
        ).bodyOrThrow("Failed to create habit")
    }
}