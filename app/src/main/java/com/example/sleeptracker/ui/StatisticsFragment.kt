package com.example.sleeptracker.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.sleeptracker.databinding.FragmentStatisticsBinding
import java.util.Locale

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SleepViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SleepViewModel::class.java]

        val sharedPreferences = requireContext().getSharedPreferences(
            "sleep_tracker_prefs",
            Context.MODE_PRIVATE
        )
        val goalHours = sharedPreferences.getFloat("sleep_goal_duration", 8.0f)

        viewModel.getEntriesForLastDays(7).observe(viewLifecycleOwner) { entries ->
            if (entries.isNullOrEmpty()) {
                binding.barChart.visibility = View.GONE
                binding.textNoStatsData.visibility = View.VISIBLE
                binding.textAvgDuration.text = "0 ч"
                binding.textAvgQuality.text = "0 / 5"
                binding.barChart.setData(emptyList(), goalHours)
            } else {
                binding.barChart.visibility = View.VISIBLE
                binding.textNoStatsData.visibility = View.GONE

                var totalDuration = 0.0
                var totalQuality = 0.0
                for (entry in entries) {
                    totalDuration += entry.durationHours
                    totalQuality += entry.quality
                }
                val avgDuration = totalDuration / entries.size
                val avgQuality = totalQuality / entries.size

                binding.textAvgDuration.text = String.format(Locale.getDefault(), "%.1f ч", avgDuration)
                binding.textAvgQuality.text = String.format(Locale.getDefault(), "%.1f / 5", avgQuality)

                binding.barChart.setData(entries, goalHours)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
