package com.example.spartanlink.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun todayUtcMillis(): Long {
        val local = Calendar.getInstance()
        val utcCalendar = Calendar.getInstance(utc)
        utcCalendar.clear()
        utcCalendar.set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
        return utcCalendar.timeInMillis
    }

    fun formatDate(utcMillis: Long): String {
        val format = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        format.timeZone = utc
        return format.format(Date(utcMillis))
    }

    fun formatTimestamp(millis: Long): String {
        val format = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        return format.format(Date(millis))
    }
}
