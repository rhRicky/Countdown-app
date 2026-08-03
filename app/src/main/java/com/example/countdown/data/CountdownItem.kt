package com.example.countdown.data

import kotlinx.serialization.Serializable
import java.util.Calendar
import java.util.TimeZone

@Serializable
data class CountdownItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val targetDate: Long,
    val color: Int = 0xFF2196F3.toInt()
)

fun calculateDaysLeft(targetDate: Long): Long {
    val tz = TimeZone.getTimeZone("UTC")
    val now = Calendar.getInstance(tz)
    now.set(Calendar.HOUR_OF_DAY, 0)
    now.set(Calendar.MINUTE, 0)
    now.set(Calendar.SECOND, 0)
    now.set(Calendar.MILLISECOND, 0)

    val target = Calendar.getInstance(tz)
    target.timeInMillis = targetDate
    target.set(Calendar.HOUR_OF_DAY, 0)
    target.set(Calendar.MINUTE, 0)
    target.set(Calendar.SECOND, 0)
    target.set(Calendar.MILLISECOND, 0)

    return (target.timeInMillis - now.timeInMillis) / (1000 * 60 * 60 * 24)
}
