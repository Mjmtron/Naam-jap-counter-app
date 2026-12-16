package com.naamjap.counter.utils

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("naamjap_prefs", Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_NAAM_LABEL = "Naam"
        private const val KEY_NAAM_LABEL = "naam_label"
        private const val KEY_LAST_SEEN_TROPHY_TOTAL = "last_seen_trophy_total"
        private const val KEY_REMINDERS_ENABLED = "reminders_enabled"
        private const val KEY_STREAK_OVERRIDE_VALUE = "streak_override_value"
        private const val KEY_STREAK_OVERRIDE_DATE = "streak_override_date"
    }

    var naamLabel: String
        get() = prefs.getString(KEY_NAAM_LABEL, DEFAULT_NAAM_LABEL) ?: DEFAULT_NAAM_LABEL
        set(value) = prefs.edit().putString(KEY_NAAM_LABEL, value).apply()

    var areRemindersEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDERS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, value).apply()

    var lastSeenTrophyTotal: Long
        get() = prefs.getLong(KEY_LAST_SEEN_TROPHY_TOTAL, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SEEN_TROPHY_TOTAL, value).apply()

    /** Manually-entered streak baseline (e.g. after a reinstall) and the date it was set on.
     *  Null when no override is active — see MainViewModel.refreshStreak for how it's applied. */
    var streakOverrideValue: Int?
        get() = prefs.getInt(KEY_STREAK_OVERRIDE_VALUE, -1).takeIf { it >= 0 }
        set(value) {
            if (value == null) prefs.edit().remove(KEY_STREAK_OVERRIDE_VALUE).apply()
            else prefs.edit().putInt(KEY_STREAK_OVERRIDE_VALUE, value).apply()
        }

    var streakOverrideDate: String?
        get() = prefs.getString(KEY_STREAK_OVERRIDE_DATE, null)
        set(value) {
            if (value == null) prefs.edit().remove(KEY_STREAK_OVERRIDE_DATE).apply()
            else prefs.edit().putString(KEY_STREAK_OVERRIDE_DATE, value).apply()
        }

    fun clearStreakOverride() {
        prefs.edit()
            .remove(KEY_STREAK_OVERRIDE_VALUE)
            .remove(KEY_STREAK_OVERRIDE_DATE)
            .apply()
    }
}
