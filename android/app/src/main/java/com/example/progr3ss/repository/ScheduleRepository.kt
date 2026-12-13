package com.example.progr3ss.repository

import android.content.Context
import com.example.progr3ss.model.*
import com.example.progr3ss.network.RetrofitClient
import com.example.progr3ss.network.bodyOrThrow

class ScheduleRepository(context: Context) {

    private val api by lazy { RetrofitClient.getInstance(context) }

    suspend fun getScheduleByDay(day: String): List<ScheduleResponse> =
        api.getScheduleByDay(day)

    suspend fun getScheduleById(id: Long): Result<ScheduleResponse> = runCatching {
        api.getScheduleById(id).bodyOrThrow("Failed to load schedule")
    }

    suspend fun updateSchedule(id: Long, body: UpdateScheduleRequest): Result<ScheduleResponse> =
        runCatching {
            api.updateSchedule(id, body).bodyOrThrow("Failed to update schedule")
        }
    suspend fun deleteSchedule(id: Long): Result<Unit> = runCatching {
        val response = api.deleteSchedule(id)
        if (!response.isSuccessful) {
            error("Failed to delete schedule (${response.code()})")
        }
    }

    suspend fun createProgress(
        scheduleId: Long,
        date: String,
        loggedTime: Double?,
        notes: String?,
        isCompleted: Boolean
    ): Result<ProgressResponseDto> = runCatching {
        api.createProgress(
            CreateProgressRequest(
                scheduleId = scheduleId,
                date = date,
                loggedTime = loggedTime,
                notes = notes,
                isCompleted = isCompleted
            )
        ).bodyOrThrow("Failed to add progress")
    }

    suspend fun createRecurringSchedule(
        habitId: Long,
        startTime: String,
        endTime: String?,
        durationMinutes: Int,
        repeatPattern: String,
        repeatDays: Int,
        notes: String?
    ): Result<List<ScheduleResponse>> = runCatching {
        api.createRecurringSchedule(
            CreateRecurringScheduleRequest(
                habitId = habitId,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = durationMinutes,
                repeatPattern = repeatPattern,
                repeatDays = repeatDays,
                notes = notes
            )
        ).bodyOrThrow("Failed to create schedule")
    }

    suspend fun createCustomSchedule(
        habitId: Long,
        date: String,
        startTime: String,
        endTime: String?,
        durationMinutes: Int,
        notes: String?
    ): Result<ScheduleResponse> = runCatching {
        api.createCustomSchedule(
            CreateCustomScheduleRequest(
                habitId = habitId,
                date = date,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = durationMinutes,
                notes = notes
            )
        ).bodyOrThrow("Failed to create schedule")
    }
}