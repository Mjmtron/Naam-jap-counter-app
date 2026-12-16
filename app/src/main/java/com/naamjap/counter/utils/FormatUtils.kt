package com.naamjap.counter.utils

object FormatUtils {
    fun formatNaam(count: Long): String {
        return when {
            count >= 10_000_000 -> "${count / 10_000_000}Cr"
            count >= 100_000    -> "${count / 100_000}L"
            count >= 1_000      -> "${count / 1_000}K"
            else                -> count.toString()
        }
    }

    /** Indian-style digit grouping, e.g. 1728 -> "1,728", 100000 -> "1,00,000". */
    fun groupDigits(count: Long): String {
        val s = count.toString()
        if (s.length <= 3) return s
        val head = s.substring(0, s.length - 3)
        val tail = s.substring(s.length - 3)
        val sb = StringBuilder()
        var i = head.length
        while (i > 2) {
            sb.insert(0, head.substring(i - 2, i))
            sb.insert(0, ",")
            i -= 2
        }
        sb.insert(0, head.substring(0, i))
        return "$sb,$tail"
    }
}
