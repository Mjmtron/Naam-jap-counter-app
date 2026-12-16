package com.naamjap.counter.utils

object MilestoneUtils {

    // Mala-based doubling series: 1, 2, 4, 8, 16, 32, 64 malas (1 mala = 108 naam)
    // Results in: [108, 216, 432, 864, 1728, 3456, 6912]
    private val malaMilestones: List<Long> = generateSequence(1L) { it * 2 }
        .take(7)
        .map { it * 108L }
        .toList()

    // Higher naam milestones
    private val naamMilestones = listOf(
        10_000L, 25_000L, 50_000L,
        100_000L, 500_000L, 1_000_000L, 5_000_000L
    )

    val milestones: List<Long> = (malaMilestones + naamMilestones).sorted()

    fun crossedMilestone(prev: Long, new: Long): Long? {
        return milestones.firstOrNull { it in (prev + 1)..new }
    }

    fun milestoneLabel(value: Long): String {
        if (isMalaMilestone(value)) {
            val malaCount = value / 108L
            return "$malaCount Mala"
        }
        return FormatUtils.formatNaam(value)
    }

    fun nextMilestone(current: Long): Long? {
        return milestones.firstOrNull { it > current }
    }

    // True if value is exactly a power-of-2 number of malas
    fun isMalaMilestone(value: Long): Boolean {
        if (value <= 0L || value % 108L != 0L) return false
        val m = value / 108L
        return m > 0L && (m and (m - 1L)) == 0L
    }
}
