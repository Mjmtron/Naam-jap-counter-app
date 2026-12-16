package com.naamjap.counter.viewmodel

import androidx.lifecycle.*
import com.naamjap.counter.data.model.DailyNaam
import com.naamjap.counter.data.repository.NaamRepository
import com.naamjap.counter.utils.DateUtils
import com.naamjap.counter.utils.MilestoneUtils
import com.naamjap.counter.utils.PreferenceManager
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: NaamRepository,
    private val prefManager: PreferenceManager
) : ViewModel() {

    val totalNaam: LiveData<Long> = repository.getTotalNaamLive()

    val todayRecord: LiveData<DailyNaam?> = repository.getRecordForDateLive(DateUtils.today())

    val todaysNaam: LiveData<Long> = todayRecord.map { it?.naamCount ?: 0L }

    private val _streak = MutableLiveData<Int>(0)
    val streak: LiveData<Int> = _streak

    private val _milestoneEvent = MutableLiveData<Long?>(null)
    val milestoneEvent: LiveData<Long?> = _milestoneEvent

    private val _errorEvent = MutableLiveData<String?>(null)
    val errorEvent: LiveData<String?> = _errorEvent

    init {
        refreshStreak()
    }

    fun onTap() {
        viewModelScope.launch {
            val prevTotal = repository.getTotalNaam()
            repository.addNaam(DateUtils.today(), 1L)
            val newTotal = repository.getTotalNaam()
            checkMilestone(prevTotal, newTotal)
            refreshStreak()
        }
    }

    fun addManualEntry(date: String, naamCount: Long) {
        if (naamCount <= 0) {
            _errorEvent.value = "Count must be greater than 0"
            return
        }
        viewModelScope.launch {
            val prevTotal = repository.getTotalNaam()
            repository.addNaam(date, naamCount)
            val newTotal = repository.getTotalNaam()
            checkMilestone(prevTotal, newTotal)
            refreshStreak()
        }
    }

    fun subtractManualEntry(date: String, naamCount: Long) {
        if (naamCount <= 0) {
            _errorEvent.value = "Count must be greater than 0"
            return
        }
        viewModelScope.launch {
            val records = repository.getAllRecords()
            val existing = records.find { it.date == date }
            val currentCount = existing?.naamCount ?: 0L
            if (naamCount > currentCount) {
                _errorEvent.value = "Cannot subtract more than current count ($currentCount)"
                return@launch
            }
            repository.addNaam(date, -naamCount)
            refreshStreak()
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAll()
            prefManager.clearStreakOverride()
            _streak.value = 0
        }
    }

    /** Sets a manual streak baseline as of today (Settings → UPDATE STREAK MANUALLY). The
     *  displayed streak becomes this value, then keeps auto-incrementing on top of it for
     *  each consecutive day logged afterward — until a day is missed, at which point the
     *  override is stale and the streak falls back to being computed purely from history. */
    fun setStreakOverride(value: Int) {
        prefManager.streakOverrideValue = value
        prefManager.streakOverrideDate = DateUtils.today()
        refreshStreak()
    }

    /** Discards the manual override and goes back to the value computed from daily history. */
    fun clearStreakOverride() {
        prefManager.clearStreakOverride()
        refreshStreak()
    }

    fun consumeMilestoneEvent() {
        _milestoneEvent.value = null
    }

    fun consumeErrorEvent() {
        _errorEvent.value = null
    }

    private fun refreshStreak() {
        viewModelScope.launch {
            val records = repository.getAllRecords()
            val recordMap = records.associateBy { it.date }
            val today = DateUtils.today()

            val overrideValue = prefManager.streakOverrideValue
            val overrideDate = prefManager.streakOverrideDate

            if (overrideValue != null && overrideDate != null) {
                val datesSinceOverride = DateUtils.getDatesBetween(overrideDate, today)
                val allFilled = datesSinceOverride.all { (recordMap[it]?.naamCount ?: 0L) > 0L }
                if (allFilled) {
                    _streak.value = overrideValue + datesSinceOverride.size
                    return@launch
                }
                // A day was missed since the override was set — the manual baseline no
                // longer reflects reality, so fall through to pure auto-computed streak.
            }

            val todayCount = recordMap[today]?.naamCount ?: 0L
            val dates = DateUtils.getPastDates(365)
            var streak = 0
            for (date in dates) {
                if (date == today && todayCount == 0L) continue
                val count = recordMap[date]?.naamCount ?: 0L
                if (count > 0) {
                    streak++
                } else {
                    break
                }
            }
            _streak.value = streak
        }
    }

    private fun checkMilestone(prev: Long, new: Long) {
        val crossed = MilestoneUtils.crossedMilestone(prev, new)
        if (crossed != null) {
            _milestoneEvent.value = crossed
        }
    }
}
