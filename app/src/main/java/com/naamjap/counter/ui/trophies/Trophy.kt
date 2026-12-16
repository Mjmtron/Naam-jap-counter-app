package com.naamjap.counter.ui.trophies

import com.naamjap.counter.utils.FormatUtils

/**
 * Trophy system, fully formula-driven (nothing is stored per-item — with a
 * trophy every 1 lakh up to 100 crore, plus a sub-trophy every 16 mala inside
 * every 1 lakh block, the total count is ~580,000 and can never be held as a
 * static list or as individual "unlocked" flags in SharedPreferences).
 *
 * Unlock state and progress are always derived on the fly from the user's
 * total naam count.
 */

const val NAAM_PER_MALA: Long = 108L
const val LAKH: Long = 100_000L
const val CRORE: Long = 100L * LAKH
const val MAX_TOTAL_NAAM: Long = 100L * CRORE // 100 crore ceiling for the trophy system
const val MAX_LAKH_INDEX: Int = (MAX_TOTAL_NAAM / LAKH).toInt() // 10,000

const val MALA_STEP_COUNT: Long = 16L
const val MALA_STEP_NAAM: Long = MALA_STEP_COUNT * NAAM_PER_MALA // 1,728 naam
const val MAX_SUB_PER_BLOCK: Int = (LAKH / MALA_STEP_NAAM).toInt() // 57

enum class TrophyKind { LAKH, MALA }

enum class TrophyTier { BRONZE, SILVER, GOLD, PLATINUM, DIAMOND, COSMIC }

data class Trophy(
    val kind: TrophyKind,
    val index: Int,              // 1-based within its kind/block
    val title: String,           // e.g. "1L Naam Jap", "1Cr Naam Jap", "16 Mala"
    val tier: TrophyTier,
    val unlocked: Boolean,
    val progressCurrent: Long,   // achieved count towards this trophy
    val progressTarget: Long     // count needed for this trophy
)

object TrophyEngine {

    /** Which tier band a "every 1 lakh" trophy falls into, purely by index (1..10,000). */
    fun lakhTier(index: Int): TrophyTier = when (index) {
        in 1..9 -> TrophyTier.BRONZE          // 1L – 9L
        in 10..99 -> TrophyTier.SILVER        // 10L – 90L
        in 100..999 -> TrophyTier.GOLD        // 1Cr – 9Cr
        in 1000..4999 -> TrophyTier.PLATINUM  // 10Cr – 49Cr
        in 5000..9999 -> TrophyTier.DIAMOND   // 50Cr – 99Cr
        else -> TrophyTier.COSMIC             // 100Cr, final trophy
    }

    /** Sub-trophies get a light shine every 8th step and gold on the last one of the block. */
    fun malaTier(subIndex: Int): TrophyTier = when {
        subIndex >= MAX_SUB_PER_BLOCK -> TrophyTier.GOLD
        subIndex % 8 == 0 -> TrophyTier.SILVER
        else -> TrophyTier.BRONZE
    }

    fun lakhTrophy(index: Int, total: Long): Trophy {
        val threshold = index.toLong() * LAKH
        return Trophy(
            kind = TrophyKind.LAKH,
            index = index,
            title = "${FormatUtils.formatNaam(threshold)} Naam Jap",
            tier = lakhTier(index),
            unlocked = total >= threshold,
            progressCurrent = total.coerceIn(0, threshold),
            progressTarget = threshold
        )
    }

    /** blockIndex is 1-based: block 1 = naam 1..1,00,000, block 2 = 1,00,001..2,00,000, etc. */
    fun malaTrophy(blockIndex: Int, subIndex: Int, total: Long): Trophy {
        val blockStart = (blockIndex - 1).toLong() * LAKH
        val target = subIndex.toLong() * MALA_STEP_NAAM
        val withinBlock = (total - blockStart).coerceIn(0, LAKH)
        return Trophy(
            kind = TrophyKind.MALA,
            index = subIndex,
            title = "${subIndex * MALA_STEP_COUNT} Mala",
            tier = malaTier(subIndex),
            unlocked = withinBlock >= target,
            progressCurrent = withinBlock.coerceIn(0, target),
            progressTarget = target
        )
    }

    /** The 1-lakh block the user is currently filling up (their "active" block). */
    fun currentBlockIndex(total: Long): Int =
        (total / LAKH).toInt().coerceAtMost(MAX_LAKH_INDEX - 1) + 1

    fun totalLakhTrophiesUnlocked(total: Long): Int =
        (total / LAKH).toInt().coerceAtMost(MAX_LAKH_INDEX)

    /** Detects freshly-crossed trophies between an old and new total, for unlock popups. */
    fun crossedTrophies(prevTotal: Long, newTotal: Long): List<Trophy> {
        if (newTotal <= prevTotal) return emptyList()
        val result = mutableListOf<Trophy>()

        val prevLakh = (prevTotal / LAKH).toInt()
        val newLakh = (newTotal / LAKH).toInt().coerceAtMost(MAX_LAKH_INDEX)
        for (i in (prevLakh + 1)..newLakh) {
            result.add(lakhTrophy(i, newTotal))
        }

        // Sub-trophies only need checking within the block(s) actually touched.
        val prevBlock = (prevTotal / LAKH).toInt() + 1
        val newBlock = (newTotal / LAKH).toInt() + 1
        for (block in prevBlock..newBlock) {
            val blockStart = (block - 1).toLong() * LAKH
            val prevWithin = (prevTotal - blockStart).coerceIn(0, LAKH)
            val newWithin = (newTotal - blockStart).coerceIn(0, LAKH)
            val prevSub = (prevWithin / MALA_STEP_NAAM).toInt()
            val newSub = (newWithin / MALA_STEP_NAAM).toInt().coerceAtMost(MAX_SUB_PER_BLOCK)
            for (s in (prevSub + 1)..newSub) {
                result.add(malaTrophy(block, s, newTotal))
            }
        }
        return result
    }
}
