package com.naamjap.counter.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.naamjap.counter.data.db.NaamDatabase
import com.naamjap.counter.data.repository.NaamRepository
import com.naamjap.counter.databinding.FragmentSettingsBinding
import com.naamjap.counter.notification.NaamAlarmScheduler
import com.naamjap.counter.ui.dialogs.AddEntryDialog
import com.naamjap.counter.ui.dialogs.SubtractEntryDialog
import com.naamjap.counter.utils.PreferenceManager
import com.naamjap.counter.viewmodel.MainViewModel
import com.naamjap.counter.viewmodel.MainViewModelFactory

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val db = NaamDatabase.getInstance(requireContext())
        MainViewModelFactory(NaamRepository(db.dailyNaamDao()), PreferenceManager(requireContext()))
    }

    private lateinit var prefManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefManager = PreferenceManager(requireContext())

        binding.etNaamLabel.setText(prefManager.naamLabel)

        // Reminders toggle — reflect saved state
        binding.switchReminders.isChecked = prefManager.areRemindersEnabled
        updateReminderStatus(prefManager.areRemindersEnabled)

        binding.switchReminders.setOnCheckedChangeListener { _, isChecked ->
            prefManager.areRemindersEnabled = isChecked
            updateReminderStatus(isChecked)
            if (isChecked) {
                NaamAlarmScheduler.schedule(requireContext())
                Toast.makeText(requireContext(), "Hourly reminders enabled", Toast.LENGTH_SHORT).show()
            } else {
                NaamAlarmScheduler.cancel(requireContext())
                Toast.makeText(requireContext(), "Hourly reminders disabled", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnAddEntry.setOnClickListener {
            AddEntryDialog().show(parentFragmentManager, "AddEntryDialog")
        }

        binding.btnSubtractEntry.setOnClickListener {
            SubtractEntryDialog().show(parentFragmentManager, "SubtractEntryDialog")
        }

        binding.btnSaveLabel.setOnClickListener {
            val label = binding.etNaamLabel.text.toString().trim()
            if (label.isEmpty()) {
                Toast.makeText(requireContext(), "Label cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefManager.naamLabel = label
            Toast.makeText(requireContext(), "Label saved", Toast.LENGTH_SHORT).show()
        }

        binding.btnResetAll.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset All Data")
                .setMessage("This will permanently delete all naam history and reset your streak. This cannot be undone.")
                .setPositiveButton("Reset") { _, _ ->
                    viewModel.resetAllData()
                    Toast.makeText(requireContext(), "All data reset", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Manual streak override
        updateStreakStatusText()

        binding.btnSaveStreak.setOnClickListener {
            val input = binding.etStreakValue.text.toString().trim()
            val value = input.toIntOrNull()
            if (value == null || value < 0) {
                Toast.makeText(requireContext(), "Enter a valid streak (0 or more)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.setStreakOverride(value)
            updateStreakStatusText()
            binding.etStreakValue.text?.clear()
            Toast.makeText(requireContext(), "Streak updated to $value — it'll keep counting up automatically from here", Toast.LENGTH_LONG).show()
        }

        binding.btnResetStreakAuto.setOnClickListener {
            viewModel.clearStreakOverride()
            updateStreakStatusText()
            Toast.makeText(requireContext(), "Streak is back to auto mode", Toast.LENGTH_SHORT).show()
        }

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                viewModel.consumeErrorEvent()
            }
        }

        viewModel.streak.observe(viewLifecycleOwner) {
            updateStreakStatusText()
        }
    }

    private fun updateStreakStatusText() {
        val override = prefManager.streakOverrideValue
        val streak = viewModel.streak.value ?: 0
        binding.tvCurrentStreakStatus.text = if (override != null) {
            "Currently showing: $streak (manual override active)"
        } else {
            "Currently showing: $streak (auto)"
        }
    }

    private fun updateReminderStatus(enabled: Boolean) {
        binding.tvReminderStatus.text = if (enabled)
            getString(com.naamjap.counter.R.string.reminders_enabled)
        else
            getString(com.naamjap.counter.R.string.reminders_disabled)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
