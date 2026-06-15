package com.example.sleeptracker.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sleeptracker.R
import com.example.sleeptracker.data.SleepEntry
import com.example.sleeptracker.databinding.ItemSleepEntryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SleepEntryAdapter(
    private val onEntryClickListener: (SleepEntry) -> Unit,
    private val onDeleteClickListener: (SleepEntry) -> Unit
) : ListAdapter<SleepEntry, SleepEntryAdapter.ViewHolder>(SleepDiffCallback()) {

    private var sleepGoalDuration: Float = 8.0f

    fun setSleepGoalDuration(duration: Float) {
        if (sleepGoalDuration != duration) {
            sleepGoalDuration = duration
            notifyDataSetChanged()
        }
    }

    private val dateFormatter = SimpleDateFormat("d MMMM (EEEE)", Locale("ru"))
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale("ru"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSleepEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemSleepEntryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SleepEntry) {
            binding.textDate.text = dateFormatter.format(Date(item.bedTimeMilli))

            binding.textDuration.text = binding.root.context.getString(
                R.string.hours_format,
                item.durationHours.toInt()
            ) + " " + binding.root.context.getString(R.string.hours_suffix)

            val bedtimeStr = timeFormatter.format(Date(item.bedTimeMilli))
            val wakeupStr = timeFormatter.format(Date(item.wakeTimeMilli))
            binding.textInterval.text = "Отбой: $bedtimeStr  •  Подъём: $wakeupStr"

            val qualityDesc = when (item.quality) {
                1 -> "Очень плохо"
                2 -> "Плохо"
                3 -> "Удовлетворительно"
                4 -> "Хорошо"
                5 -> "Отлично"
                else -> "Неизвестно"
            }
            binding.textQuality.text = "Качество: $qualityDesc (${item.quality}/5)"

            val colorRes = when (item.quality) {
                1 -> R.color.quality_very_bad
                2 -> R.color.quality_bad
                3 -> R.color.quality_fair
                4 -> R.color.quality_good
                5 -> R.color.quality_excellent
                else -> R.color.text_slate_400
            }
            binding.qualityColorIndicator.backgroundTintList = ContextCompat.getColorStateList(
                binding.root.context,
                colorRes
            )

            val diff = item.durationHours - sleepGoalDuration
            val diffFormatted = String.format(Locale.US, "%.1f", Math.abs(diff))
            if (diff >= 0f) {
                binding.textGoalComparison.text = "Цель выполнена! (+$diffFormatted ч)"
                binding.textGoalComparison.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.quality_good)
                )
            } else {
                binding.textGoalComparison.text = "Недосып: -$diffFormatted ч"
                binding.textGoalComparison.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.quality_bad)
                )
            }

            if (item.notes.trim().isNotEmpty()) {
                binding.textNotes.visibility = ViewGroup.VISIBLE
                binding.textNotes.text = "Заметки: ${item.notes}"
            } else {
                binding.textNotes.visibility = ViewGroup.GONE
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClickListener(item)
            }

            binding.root.setOnClickListener {
                onEntryClickListener(item)
            }
        }
    }
}

class SleepDiffCallback : DiffUtil.ItemCallback<SleepEntry>() {
    override fun areItemsTheSame(oldItem: SleepEntry, newItem: SleepEntry): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: SleepEntry, newItem: SleepEntry): Boolean {
        return oldItem == newItem
    }
}
