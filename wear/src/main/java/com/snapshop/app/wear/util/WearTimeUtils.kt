package com.snapshop.app.wear.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatWearSearchTimestamp(timestamp: Long): String? {
    if (timestamp <= 0L) return null

    val date = Date(timestamp)
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { time = date }
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeLabel = timeFormat.format(date)

    return when {
        isSameDay(now, then) -> "Today · $timeLabel"
        isYesterday(now, then) -> "Yesterday · $timeLabel"
        isSameYear(now, then) -> {
            SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(date)
        }
        else -> SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(date)
    }
}

private fun isSameDay(first: Calendar, second: Calendar): Boolean =
    first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
        first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)

private fun isYesterday(now: Calendar, then: Calendar): Boolean {
    val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return isSameDay(yesterday, then)
}

private fun isSameYear(first: Calendar, second: Calendar): Boolean =
    first.get(Calendar.YEAR) == second.get(Calendar.YEAR)
