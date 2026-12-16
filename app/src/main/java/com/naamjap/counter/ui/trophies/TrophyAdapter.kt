package com.naamjap.counter.ui.trophies

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.naamjap.counter.R
import com.naamjap.counter.databinding.ItemTrophyBinding
import com.naamjap.counter.utils.FormatUtils

class TrophyAdapter : ListAdapter<Trophy, TrophyAdapter.TrophyViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrophyViewHolder {
        val binding = ItemTrophyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrophyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrophyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TrophyViewHolder(private val binding: ItemTrophyBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(trophy: Trophy) {
            val context = binding.root.context
            binding.tvTrophyTitle.text = trophy.title
            binding.tvTrophyProgress.text =
                "${FormatUtils.groupDigits(trophy.progressCurrent)} / ${FormatUtils.groupDigits(trophy.progressTarget)}"

            val tierColorRes = when (trophy.tier) {
                TrophyTier.BRONZE -> R.color.tierBronze
                TrophyTier.SILVER -> R.color.tierSilver
                TrophyTier.GOLD -> R.color.tierGold
                TrophyTier.PLATINUM -> R.color.tierPlatinum
                TrophyTier.DIAMOND -> R.color.tierDiamond
                TrophyTier.COSMIC -> R.color.tierCosmic
            }
            val tintColor = if (trophy.unlocked) tierColorRes else R.color.colorLocked
            ImageViewCompat.setImageTintList(
                binding.ivTrophyIcon,
                ContextCompat.getColorStateList(context, tintColor)
            )

            binding.lockOverlay.visibility = if (trophy.unlocked) android.view.View.GONE else android.view.View.VISIBLE
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Trophy>() {
            override fun areItemsTheSame(old: Trophy, new: Trophy) =
                old.kind == new.kind && old.index == new.index

            override fun areContentsTheSame(old: Trophy, new: Trophy) = old == new
        }
    }
}
