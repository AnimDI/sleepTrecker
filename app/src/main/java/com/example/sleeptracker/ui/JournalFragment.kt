package com.example.sleeptracker.ui

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleeptracker.R
import com.example.sleeptracker.data.SleepEntry
import com.example.sleeptracker.databinding.DialogAddSleepBinding
import com.example.sleeptracker.databinding.FragmentJournalBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class JournalFragment : Fragment() {

    private var _binding: FragmentJournalBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SleepViewModel
    private lateinit var adapter: SleepEntryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SleepViewModel::class.java]

        setupRecyclerView()

        viewModel.allEntries.observe(viewLifecycleOwner) { entries ->
            if (entries.isEmpty()) {
                binding.recyclerView.visibility = View.GONE
                binding.textEmpty.visibility = View.VISIBLE
            } else {
                binding.recyclerView.visibility = View.VISIBLE
                binding.textEmpty.visibility = View.GONE
                adapter.submitList(entries)
            }
        }

        binding.fabAdd.setOnClickListener {
            showAddSleepDialog()
        }
    }
    private fun setupRecyclerView() {
        adapter = SleepEntryAdapter(
            onEntryClickListener = { entry ->
                showAddSleepDialog(entry)
            },
            onDeleteClickListener = { entry ->
                viewModel.deleteEntry(entry)
                Toast.makeText(context, "Запись удалена", Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter
    }

    private fun showAddSleepDialog(existingEntry: SleepEntry? = null) {
        val dialog = Dialog(requireContext(), R.style.Theme_SleepTracker)
        val dialogBinding = DialogAddSleepBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        val bedtimeCalendar = Calendar.getInstance()
        val wakeupCalendar = Calendar.getInstance()

        if (existingEntry != null) {
            dialogBinding.dialogAddTitle.text = "Редактирование записи"
            bedtimeCalendar.timeInMillis = existingEntry.bedTimeMilli
            wakeupCalendar.timeInMillis = existingEntry.wakeTimeMilli

            val bedHour = String.format(Locale.US, "%02d", bedtimeCalendar.get(Calendar.HOUR_OF_DAY))
            val bedMinute = String.format(Locale.US, "%02d", bedtimeCalendar.get(Calendar.MINUTE))
            val wakeHour = String.format(Locale.US, "%02d", wakeupCalendar.get(Calendar.HOUR_OF_DAY))
            val wakeMinute = String.format(Locale.US, "%02d", wakeupCalendar.get(Calendar.MINUTE))

            dialogBinding.editBedtimeHour.setText(bedHour)
            dialogBinding.editBedtimeMinute.setText(bedMinute)
            dialogBinding.editWakeupHour.setText(wakeHour)
            dialogBinding.editWakeupMinute.setText(wakeMinute)
            dialogBinding.editNotes.setText(existingEntry.notes)
        } else {
            bedtimeCalendar.add(Calendar.DAY_OF_YEAR, -1)
            bedtimeCalendar.set(Calendar.HOUR_OF_DAY, 23)
            bedtimeCalendar.set(Calendar.MINUTE, 0)
            bedtimeCalendar.set(Calendar.SECOND, 0)

            wakeupCalendar.set(Calendar.HOUR_OF_DAY, 7)
            wakeupCalendar.set(Calendar.MINUTE, 0)
            wakeupCalendar.set(Calendar.SECOND, 0)

            dialogBinding.editBedtimeHour.setText("23")
            dialogBinding.editBedtimeMinute.setText("00")
            dialogBinding.editWakeupHour.setText("07")
            dialogBinding.editWakeupMinute.setText("00")
        }

        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))

        val updatePreviews = {
            val bedHour = dialogBinding.editBedtimeHour.text.toString().toIntOrNull() ?: 23
            val bedMinute = dialogBinding.editBedtimeMinute.text.toString().toIntOrNull() ?: 0
            val wakeHour = dialogBinding.editWakeupHour.text.toString().toIntOrNull() ?: 7
            val wakeMinute = dialogBinding.editWakeupMinute.text.toString().toIntOrNull() ?: 0

            bedtimeCalendar.set(Calendar.HOUR_OF_DAY, bedHour.coerceIn(0, 23))
            bedtimeCalendar.set(Calendar.MINUTE, bedMinute.coerceIn(0, 59))
            bedtimeCalendar.set(Calendar.SECOND, 0)

            wakeupCalendar.set(Calendar.HOUR_OF_DAY, wakeHour.coerceIn(0, 23))
            wakeupCalendar.set(Calendar.MINUTE, wakeMinute.coerceIn(0, 59))
            wakeupCalendar.set(Calendar.SECOND, 0)

            dialogBinding.textBedtimePreview.text = "Выбрано: ${formatter.format(bedtimeCalendar.time)}"
            dialogBinding.textWakeupPreview.text = "Выбрано: ${formatter.format(wakeupCalendar.time)}"

            val bedtimeMs = bedtimeCalendar.timeInMillis
            val wakeupMs = wakeupCalendar.timeInMillis

            if (wakeupMs > bedtimeMs) {
                val durationMs = wakeupMs - bedtimeMs
                val durationHours = durationMs / 3600000.0
                val quality = when {
                    durationHours >= 8.0 -> 5
                    durationHours >= 7.0 -> 4
                    durationHours >= 6.0 -> 3
                    durationHours >= 5.0 -> 2
                    else -> 1
                }
                val qualityDesc = when (quality) {
                    1 -> "Очень плохо"
                    2 -> "Плохо"
                    3 -> "Удовлетворительно"
                    4 -> "Хорошо"
                    5 -> "Отлично"
                    else -> ""
                }
                dialogBinding.textQualityDesc.text = "Качество сна:\n$qualityDesc ($quality/5) — Сон: ${String.format(Locale("ru"), "%.1f", durationHours)} ч"
            } else {
                dialogBinding.textQualityDesc.text = "Качество сна: — (Время подъёма должно быть позже времени отбоя!)"
            }
        }

        val textWatcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                updatePreviews()
            }
        }

        dialogBinding.editBedtimeHour.addTextChangedListener(textWatcher)
        dialogBinding.editBedtimeMinute.addTextChangedListener(textWatcher)
        dialogBinding.editWakeupHour.addTextChangedListener(textWatcher)
        dialogBinding.editWakeupMinute.addTextChangedListener(textWatcher)

        updatePreviews()

        dialogBinding.btnBedtimeDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    bedtimeCalendar.set(Calendar.YEAR, year)
                    bedtimeCalendar.set(Calendar.MONTH, month)
                    bedtimeCalendar.set(Calendar.DAY_OF_MONTH, day)
                    updatePreviews()
                },
                bedtimeCalendar.get(Calendar.YEAR),
                bedtimeCalendar.get(Calendar.MONTH),
                bedtimeCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        dialogBinding.btnWakeupDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    wakeupCalendar.set(Calendar.YEAR, year)
                    wakeupCalendar.set(Calendar.MONTH, month)
                    wakeupCalendar.set(Calendar.DAY_OF_MONTH, day)
                    updatePreviews()
                },
                wakeupCalendar.get(Calendar.YEAR),
                wakeupCalendar.get(Calendar.MONTH),
                wakeupCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
            val bedHour = dialogBinding.editBedtimeHour.text.toString().toIntOrNull()
            val bedMinute = dialogBinding.editBedtimeMinute.text.toString().toIntOrNull()
            val wakeHour = dialogBinding.editWakeupHour.text.toString().toIntOrNull()
            val wakeMinute = dialogBinding.editWakeupMinute.text.toString().toIntOrNull()

            if (bedHour == null || bedHour !in 0..23 ||
                bedMinute == null || bedMinute !in 0..59 ||
                wakeHour == null || wakeHour !in 0..23 ||
                wakeMinute == null || wakeMinute !in 0..59
            ) {
                Toast.makeText(
                    context,
                    "Пожалуйста, введите корректное время (Часы: 0-23, Минуты: 0-59)!",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            bedtimeCalendar.set(Calendar.HOUR_OF_DAY, bedHour)
            bedtimeCalendar.set(Calendar.MINUTE, bedMinute)
            bedtimeCalendar.set(Calendar.SECOND, 0)

            wakeupCalendar.set(Calendar.HOUR_OF_DAY, wakeHour)
            wakeupCalendar.set(Calendar.MINUTE, wakeMinute)
            wakeupCalendar.set(Calendar.SECOND, 0)

            val bedtimeMs = bedtimeCalendar.timeInMillis
            val wakeupMs = wakeupCalendar.timeInMillis

            if (wakeupMs <= bedtimeMs) {
                Toast.makeText(
                    context,
                    "Время подъёма должно быть позже времени отбоя!",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val durationMs = wakeupMs - bedtimeMs
            val durationHours = durationMs / 3600000.0
            val quality = when {
                durationHours >= 8.0 -> 5
                durationHours >= 7.0 -> 4
                durationHours >= 6.0 -> 3
                durationHours >= 5.0 -> 2
                else -> 1
            }

            val notes = dialogBinding.editNotes.text.toString()

            if (existingEntry != null) {
                val updatedEntry = existingEntry.copy(
                    bedTimeMilli = bedtimeMs,
                    wakeTimeMilli = wakeupMs,
                    quality = quality,
                    notes = notes
                )
                viewModel.updateEntry(updatedEntry)
                Toast.makeText(context, "Запись обновлена!", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.insertEntry(
                    bedTime = bedtimeMs,
                    wakeTime = wakeupMs,
                    quality = quality,
                    notes = notes
                )
                Toast.makeText(context, "Запись сохранена!", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        loadGoal()
    }

    private fun loadGoal() {
        val sharedPreferences = requireContext().getSharedPreferences(
            "sleep_tracker_prefs",
            android.content.Context.MODE_PRIVATE
        )
        val goalDuration = sharedPreferences.getFloat("sleep_goal_duration", 8.0f)
        binding.textJournalGoal.text = String.format(Locale.US, "Цель: %.1f ч  •  ", goalDuration)
        if (::adapter.isInitialized) {
            adapter.setSleepGoalDuration(goalDuration)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
