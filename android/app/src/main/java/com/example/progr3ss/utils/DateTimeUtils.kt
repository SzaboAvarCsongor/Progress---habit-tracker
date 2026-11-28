package com.example.progr3ss.utils

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateTimeUtils {

    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun todayDate(): String = LocalDate.now().toString()

    fun currentTime(): String = LocalTime.now().format(timeFormat)

    // Helyi dátum + idő -> UTC ISO string (pl. 2026-11-04T08:00:00Z)
    fun toIsoUtc(date: String, time: String): String {
        val local = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time))
        return local.atZone(ZoneId.systemDefault()).toInstant().toString()
    }

    fun addMinutes(iso: String, minutes: Int): String =
        Instant.parse(iso).plusSeconds(minutes * 60L).toString()
}