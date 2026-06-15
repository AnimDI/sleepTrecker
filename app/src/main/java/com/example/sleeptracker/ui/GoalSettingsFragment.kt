package com.example.sleeptracker.ui

import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.sleeptracker.SleepReminderReceiver
import com.example.sleeptracker.databinding.FragmentGoalSettingsBinding
import java.util.Calendar
import java.util.Locale

class GoalSettingsFragment : Fragment() {

    private var _binding: FragmentGoalSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var viewModel: SleepViewModel

    private data class PendingGoals(
        val duration: Float,
        val bedHour: Int,
        val bedMinute: Int,
        val wakeHour: Int,
        val wakeMinute: Int
    )
    private var pendingGoals: PendingGoals? = null

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val goals = pendingGoals
        if (goals != null) {
            saveGoalsToPreferencesAndSchedule(
                goals.duration,
                goals.bedHour,
                goals.bedMinute,
                goals.wakeHour,
                goals.wakeMinute
            )
            pendingGoals = null
        }
        if (!isGranted) {
            Toast.makeText(
                context,
                "Разрешение на уведомления отклонено. Напоминания не будут приходить.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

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
        viewModel = ViewModelProvider(this)[SleepViewModel::class.java]

        loadGoals()

        binding.btnSaveGoals.setOnClickListener {
            saveGoals()
        }

        binding.btnClearData.setOnClickListener {
            showClearDataConfirmationDialog()
        }
    }

    private fun showClearDataConfirmationDialog() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Сброс данных")
            .setMessage("Вы действительно хотите удалить все записи о сне из базы данных? Это действие необратимо.")
            .setPositiveButton("Удалить") { dialog, _ ->
                viewModel.clearAllEntries()
                Toast.makeText(context, "Все записи о сне удалены", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun loadGoals() {
        val duration = sharedPreferences.getFloat("sleep_goal_duration", 8.0f)
        val bedtime = sharedPreferences.getString("target_bedtime", "22:30") ?: "22:30"
        val wakeup = sharedPreferences.getString("target_wakeup", "06:30") ?: "06:30"

        binding.editGoalDuration.setText(duration.toString())

        val bedParts = bedtime.split(":")
        binding.editTargetBedtimeHour.setText(bedParts.getOrNull(0) ?: "22")
        binding.editTargetBedtimeMinute.setText(bedParts.getOrNull(1) ?: "30")

        val wakeParts = wakeup.split(":")
        binding.editTargetWakeupHour.setText(wakeParts.getOrNull(0) ?: "06")
        binding.editTargetWakeupMinute.setText(wakeParts.getOrNull(1) ?: "30")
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

        val bedHour = binding.editTargetBedtimeHour.text.toString().toIntOrNull()
        val bedMinute = binding.editTargetBedtimeMinute.text.toString().toIntOrNull()
        val wakeHour = binding.editTargetWakeupHour.text.toString().toIntOrNull()
        val wakeMinute = binding.editTargetWakeupMinute.text.toString().toIntOrNull()

        if (bedHour == null || bedHour !in 0..23 ||
            bedMinute == null || bedMinute !in 0..59 ||
            wakeHour == null || wakeHour !in 0..23 ||
            wakeMinute == null || wakeMinute !in 0..59
        ) {
            Toast.makeText(
                context,
                "Введите корректное время (Часы: 0-23, Минуты: 0-59)!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        checkNotificationPermissionAndSave(duration, bedHour, bedMinute, wakeHour, wakeMinute)
    }

    private fun checkNotificationPermissionAndSave(
        duration: Float,
        bedHour: Int,
        bedMinute: Int,
        wakeHour: Int,
        wakeMinute: Int
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(),
                    permission
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                saveGoalsToPreferencesAndSchedule(duration, bedHour, bedMinute, wakeHour, wakeMinute)
            } else {
                pendingGoals = PendingGoals(duration, bedHour, bedMinute, wakeHour, wakeMinute)
                requestNotificationPermissionLauncher.launch(permission)
            }
        } else {
            saveGoalsToPreferencesAndSchedule(duration, bedHour, bedMinute, wakeHour, wakeMinute)
        }
    }

    private fun saveGoalsToPreferencesAndSchedule(
        duration: Float,
        bedHour: Int,
        bedMinute: Int,
        wakeHour: Int,
        wakeMinute: Int
    ) {
        val bedtime = String.format(Locale.US, "%02d:%02d", bedHour, bedMinute)
        val wakeup = String.format(Locale.US, "%02d:%02d", wakeHour, wakeMinute)

        val editor = sharedPreferences.edit()
        editor.putFloat("sleep_goal_duration", duration)
        editor.putString("target_bedtime", bedtime)
        editor.putString("target_wakeup", wakeup)
        editor.apply()

        scheduleSleepReminder(bedHour, bedMinute)

        Toast.makeText(context, "Настройки целей успешно сохранены!", Toast.LENGTH_SHORT).show()
    }

    private fun scheduleSleepReminder(hour: Int, minute: Int) {
        val context = requireContext()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val intent = Intent(context, SleepReminderReceiver::class.java)

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            pendingIntentFlags
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setRepeating(
            android.app.AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            android.app.AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
