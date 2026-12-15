package com.example.progr3ss.network

import com.example.progr3ss.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/local/signin")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @Multipart
    @POST("auth/local/signup")
    suspend fun register(
        @Part("username") username: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody
    ): Response<AuthResponse>

    @POST("auth/local/refresh")
    suspend fun refresh(@Header("Authorization") bearerRefreshToken: String): Response<Tokens>

    @POST("auth/local/logout")
    suspend fun logout(): Response<Unit>

    @GET("profile")
    suspend fun getProfile(): Response<Profile>

    @PATCH("profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<Profile>

    @Multipart
    @POST("profile/upload-profile-image")
    suspend fun uploadProfileImage(@Part profileImage: MultipartBody.Part): Response<Profile>

    @GET("habit/user/{userId}")
    suspend fun getHabitsByUser(@Path("userId") userId: Long): Response<List<HabitResponse>>

    @GET("schedule/day")
    suspend fun getScheduleByDay(@Query("date") day: String): List<ScheduleResponse>

    @GET("schedule/{id}")
    suspend fun getScheduleById(@Path("id") id: Long): Response<ScheduleResponse>

    @PATCH("schedule/{id}")
    suspend fun updateSchedule(
        @Path("id") id: Long,
        @Body body: UpdateScheduleRequest
    ): Response<ScheduleResponse>

    @DELETE("schedule/{id}")
    suspend fun deleteSchedule(@Path("id") id: Long): Response<Unit>

    @GET("habit/categories")
    suspend fun getHabitCategories(): Response<List<HabitCategory>>

    @GET("habit")
    suspend fun getHabits(): Response<List<HabitResponse>>

    @POST("habit")
    suspend fun createHabit(@Body body: CreateHabitRequest): Response<HabitResponse>

    @POST("schedule/recurring")
    suspend fun createRecurringSchedule(
        @Body body: CreateRecurringScheduleRequest
    ): Response<List<ScheduleResponse>>

    @POST("schedule/custom")
    suspend fun createCustomSchedule(
        @Body body: CreateCustomScheduleRequest
    ): Response<ScheduleResponse>

    @POST("progress")
    suspend fun createProgress(@Body body: CreateProgressRequest): Response<ProgressResponseDto>
}