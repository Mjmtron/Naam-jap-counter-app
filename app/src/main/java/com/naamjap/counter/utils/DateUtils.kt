package com.naamjap.counter.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun today(): String = formatter.format(Date())

    fun format(date: Date): String = formatter.format(date)

    fun getPastDates(n: Int): List<String> {
        val cal = Calendar.getInstance()
        return (0 until n).map {
            val date = formatter.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, -1)
            date
        }
    }

    /** Ascending dates strictly after [startExclusive] up to and including [endInclusive]. */
    fun getDatesBetween(startExclusive: String, endInclusive: String): List<String> {
        val start = formatter.parse(startExclusive) ?: return emptyList()
        val end = formatter.parse(endInclusive) ?: return emptyList()
        if (!start.before(end) && start != end) return emptyList()
        val cal = Calendar.getInstance()
        cal.time = start
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val result = mutableListOf<String>()
        while (!cal.time.after(end)) {
            result.add(formatter.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }
}
