package com.example.sleeptracker.ui

import android.app.TimePickerDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.sleeptracker.databinding.FragmentGoalSettingsBinding

class GoalSettingsFragment : Fragment() {

    private var _binding: FragmentGoalSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoalSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences(
            "sleep_tracker_prefs",
            Context.MODE_PRIVATE
        )

        loadGoals()

        binding.btnTargetBedtime.setOnClickListener {
            val currentTime = binding.textTargetBedtime.text.toString()
            val parts = currentTime.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 22
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 30

            TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    val formatted = String.format("%02d:%02d", selectedHour, selectedMinute)
                    binding.textTargetBedtime.text = formatted
                },
                hour,
                minute,
                true
            ).show()
        }

        binding.btnTargetWakeup.setOnClickListener {
            val currentTime = binding.textTargetWakeup.text.toString()
            val parts = currentTime.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 6
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 30

            TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    val formatted = String.format("%02d:%02d", selectedHour, selectedMinute)
                    binding.textTargetWakeup.text = formatted
                },
                hour,
                minute,
                true
            ).show()
        }

        binding.btnSaveGoals.setOnClickListener {
            saveGoals()
        }
    }

    private fun loadGoals() {
        val duration = sharedPreferences.getFloat("sleep_goal_duration", 8.0f)
        val bedtime = sharedPreferences.getString("target_bedtime", "22:30")
        val wakeup = sharedPreferences.getString("target_wakeup", "06:30")

        binding.editGoalDuration.setText(duration.toString())
        binding.textTargetBedtime.text = bedtime
        binding.textTargetWakeup.text = wakeup
    }

    private fun saveGoals() {
        val durationStr = binding.editGoalDuration.text.toString()
        val duration = durationStr.toFloatOrNull()

        if (duration == null || duration <= 0f || duration > 24f) {
            Toast.makeText(
                context,
                "Введите корректную цель сна (от 1 до 24 часов)!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val bedtime = binding.textTargetBedtime.text.toString()
        val wakeup = binding.textTargetWakeup.text.toString()

        sharedPreferences.edit().apply {
            putFloat("sleep_goal_duration", duration)
            putString("target_bedtime", bedtime)
            putString("target_wakeup", wakeup)
            apply()
        }

        Toast.makeText(context, "Настройки целей успешно сохранены!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
