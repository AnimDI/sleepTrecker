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

        adapter = SleepEntryAdapter { entry ->
            viewModel.deleteEntry(entry)
            Toast.makeText(context, "Запись удалена", Toast.LENGTH_SHORT).show()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter
    }

    private fun showAddSleepDialog() {
        val dialog = Dialog(requireContext(), R.style.Theme_SleepTracker)
        val dialogBinding = DialogAddSleepBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        val bedtimeCalendar = Calendar.getInstance()
        bedtimeCalendar.add(Calendar.DAY_OF_YEAR, -1)
        bedtimeCalendar.set(Calendar.HOUR_OF_DAY, 23)
        bedtimeCalendar.set(Calendar.MINUTE, 0)
        bedtimeCalendar.set(Calendar.SECOND, 0)

        val wakeupCalendar = Calendar.getInstance()
        wakeupCalendar.set(Calendar.HOUR_OF_DAY, 7)
        wakeupCalendar.set(Calendar.MINUTE, 0)
        wakeupCalendar.set(Calendar.SECOND, 0)

        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))

        val updatePreviews = {
            dialogBinding.textBedtimePreview.text = "Выбрано: ${formatter.format(bedtimeCalendar.time)}"
            dialogBinding.textWakeupPreview.text = "Выбрано: ${formatter.format(wakeupCalendar.time)}"
        }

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

        dialogBinding.btnBedtimeTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    bedtimeCalendar.set(Calendar.HOUR_OF_DAY, hour)
                    bedtimeCalendar.set(Calendar.MINUTE, minute)
                    updatePreviews()
                },
                bedtimeCalendar.get(Calendar.HOUR_OF_DAY),
                bedtimeCalendar.get(Calendar.MINUTE),
                true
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

        dialogBinding.btnWakeupTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    wakeupCalendar.set(Calendar.HOUR_OF_DAY, hour)
                    wakeupCalendar.set(Calendar.MINUTE, minute)
                    updatePreviews()
                },
                wakeupCalendar.get(Calendar.HOUR_OF_DAY),
                wakeupCalendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        dialogBinding.seekQuality.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val quality = progress + 1
                val desc = when (quality) {
                    1 -> "Очень плохо"
                    2 -> "Плохо"
                    3 -> "Удовлетворительно"
                    4 -> "Хорошо"
                    5 -> "Отлично"
                    else -> ""
                }
                dialogBinding.textQualityDesc.text = "$desc ($quality/5)"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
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

            val quality = dialogBinding.seekQuality.progress + 1
            val notes = dialogBinding.editNotes.text.toString()

            viewModel.insertEntry(
                bedTime = bedtimeMs,
                wakeTime = wakeupMs,
                quality = quality,
                notes = notes
            )

            Toast.makeText(context, "Запись сохранена!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
