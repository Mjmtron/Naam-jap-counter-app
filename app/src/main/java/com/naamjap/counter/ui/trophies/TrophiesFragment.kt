package com.naamjap.counter.ui.trophies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.tabs.TabLayout
import com.naamjap.counter.data.db.NaamDatabase
import com.naamjap.counter.data.repository.NaamRepository
import com.naamjap.counter.databinding.FragmentTrophiesBinding
import com.naamjap.counter.utils.FormatUtils
import com.naamjap.counter.utils.PreferenceManager
import com.naamjap.counter.viewmodel.MainViewModel
import com.naamjap.counter.viewmodel.MainViewModelFactory

class TrophiesFragment : Fragment() {

    private var _binding: FragmentTrophiesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val db = NaamDatabase.getInstance(requireContext())
        MainViewModelFactory(
            NaamRepository(db.dailyNaamDao()),
            PreferenceManager(requireContext())
        )
    }

    private lateinit var adapter: TrophyAdapter

    private var currentTotal: Long = 0L
    private var selectedTab: Int = 0 // 0 = Lakh, 1 = Mala
    private var selectedBlock: Int = 1
    private var hasCenteredOnCurrent = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrophiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TrophyAdapter()
        binding.rvTrophies.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvTrophies.adapter = adapter

        binding.tabTrophyType.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                selectedTab = tab.position
                binding.blockNavRow.visibility = if (selectedTab == 1) View.VISIBLE else View.GONE
                refreshList()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.btnBlockPrev.setOnClickListener {
            if (selectedBlock > 1) {
                selectedBlock--
                refreshList()
            }
        }
        binding.btnBlockNext.setOnClickListener {
            if (selectedBlock < MAX_LAKH_INDEX) {
                selectedBlock++
                refreshList()
            }
        }

        viewModel.totalNaam.observe(viewLifecycleOwner) { total ->
            currentTotal = total
            if (!hasCenteredOnCurrent) {
                selectedBlock = TrophyEngine.currentBlockIndex(total)
                hasCenteredOnCurrent = true
            }
            refreshList()
        }
    }

    private fun refreshList() {
        if (selectedTab == 0) {
            // Lakh Milestones tab: scroll the RecyclerView to the currently active
            // milestone by pre-building only the surrounding window lazily via
            // submitList — 10,000 lightweight items is cheap to hold in memory.
            val trophies = (1..MAX_LAKH_INDEX).map { TrophyEngine.lakhTrophy(it, currentTotal) }
            adapter.submitList(trophies) {
                if (!scrolledOnce) {
                    val target = (TrophyEngine.totalLakhTrophiesUnlocked(currentTotal) - 2)
                        .coerceIn(0, trophies.size - 1)
                    binding.rvTrophies.scrollToPosition(target)
                    scrolledOnce = true
                }
            }
        } else {
            val blockStart = (selectedBlock - 1).toLong() * LAKH + 1
            val blockEnd = selectedBlock.toLong() * LAKH
            binding.tvBlockLabel.text =
                "Lakh Block $selectedBlock of $MAX_LAKH_INDEX  (${FormatUtils.groupDigits(blockStart)} – ${FormatUtils.groupDigits(blockEnd)})"
            val trophies = (1..MAX_SUB_PER_BLOCK).map {
                TrophyEngine.malaTrophy(selectedBlock, it, currentTotal)
            }
            adapter.submitList(trophies)
        }
    }

    private var scrolledOnce = false

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
