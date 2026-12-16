package com.naamjap.counter.ui.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.naamjap.counter.data.db.NaamDatabase
import com.naamjap.counter.data.repository.NaamRepository
import com.naamjap.counter.databinding.DialogSubtractEntryBinding
import com.naamjap.counter.utils.DateUtils
import com.naamjap.counter.utils.PreferenceManager
import com.naamjap.counter.viewmodel.MainViewModel
import com.naamjap.counter.viewmodel.MainViewModelFactory
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

class SubtractEntryDialog : BottomSheetDialogFragment() {

    private var _binding: DialogSubtractEntryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val db = NaamDatabase.getInstance(requireContext())
        MainViewModelFactory(NaamRepository(db.dailyNaamDao()), PreferenceManager(requireContext()))
    }

    private var selectedDate: String = DateUtils.today()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSubtractEntryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        selectedDate = DateUtils.today()

        // Explicitly check toggles to avoid -1 checkedButtonId bug
        binding.toggleUnitGroup.check(binding.btnNaam.id)
        binding.toggleDateGroup.check(binding.btnToday.id)

        binding.toggleDateGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedDate = when (checkedId) {
                    binding.btnToday.id -> DateUtils.today()
                    binding.btnPast.id -> {
                        val cal = Calendar.getInstance()
                        cal.add(Calendar.DAY_OF_YEAR, -1)
                        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                    }
                    else -> DateUtils.today()
                }
            }
        }

        binding.btnCancel.setOnClickListener { dismiss() }

        binding.btnConfirm.setOnClickListener {
            val input = binding.etCount.text.toString().trim()
            if (input.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a count", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val value = input.toLongOrNull()
            if (value == null || value <= 0) {
                Toast.makeText(requireContext(), "Enter a valid count greater than 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val isMala = binding.toggleUnitGroup.checkedButtonId == binding.btnMala.id
            val finalCount = if (isMala) value * 108L else value
            viewModel.subtractManualEntry(selectedDate, finalCount)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
