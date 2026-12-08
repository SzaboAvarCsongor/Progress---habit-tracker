package com.example.progr3ss.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.progr3ss.databinding.DialogAddProgressBinding
import com.example.progr3ss.databinding.FragmentScheduleDetailsBinding
import com.example.progr3ss.model.ScheduleResponse
import java.time.format.DateTimeFormatter

class ScheduleDetailsFragment : Fragment() {

    private var _binding: FragmentScheduleDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailsViewModel by viewModels()
    private lateinit var adapter: ProgressAdapter

    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
    private var scheduleId: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scheduleId = requireArguments().getLong("scheduleId")

        adapter = ProgressAdapter()
        binding.rvProgress.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProgress.adapter = adapter

        binding.btnAddProgress.setOnClickListener { showAddProgressDialog() }

        viewModel.schedule.observe(viewLifecycleOwner) { bind(it) }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.loading.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.saving.observe(viewLifecycleOwner) { saving ->
            binding.btnAddProgress.isEnabled = !saving
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                viewModel.clearMessage()
            }
        }

        viewModel.load(scheduleId)
    }

    private fun showAddProgressDialog() {
        val dialogBinding = DialogAddProgressBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add progress")
            .setView(dialogBinding.root)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        // Külön kötjük, hogy hibás adatnál ne záródjon be az ablak
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val timeText = dialogBinding.etLoggedTime.text.toString().trim()
            val minutes = timeText.toDoubleOrNull()
            val completed = dialogBinding.cbCompleted.isChecked

            if (minutes == null && !completed) {
                Toast.makeText(
                    requireContext(),
                    "Enter the logged time or mark it as completed",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            viewModel.addProgress(
                scheduleId = scheduleId,
                loggedTime = minutes,
                notes = dialogBinding.etProgressNotes.text.toString(),
                completed = completed
            )
            dialog.dismiss()
        }
    }

    private fun bind(s: ScheduleResponse) {
        val habit = s.habit
        binding.tvHabitName.text = habit?.name ?: "Unknown habit"
        binding.tvCategory.text = "Category: ${habit?.category?.name ?: "Other"}"
        binding.tvDescription.text = habit?.description.orEmpty()
        binding.tvGoal.text = if (habit?.goal.isNullOrBlank()) "" else "Goal: ${habit?.goal}"

        val date = s.startTime?.toLocalDate()?.toString() ?: s.date?.take(10).orEmpty()
        val start = s.startTime?.format(timeFormat)
        val end = s.endTime?.format(timeFormat)
        val time = when {
            start != null && end != null -> "$start - $end"
            start != null -> start
            else -> ""
        }
        binding.tvWhen.text = "$date  $time".trim()
        binding.tvStatus.text = "Status: ${s.status ?: "Planned"}"

        val progress = s.progress.orEmpty()
        val ordered = progress.sortedBy { it.id }
        val latest = ordered.lastOrNull()
        val lastCompletedIdx = ordered.indexOfLast { it.isCompleted }
        val duration = s.durationMinutes ?: 0

        val percent = when {
            latest == null -> if (s.status == "Completed") 100 else 0
            latest.isCompleted -> 100
            duration > 0 -> {
                // csak a legutóbbi "completed" utáni bejegyzések számítanak
                val logged = ordered.drop(lastCompletedIdx + 1)
                    .sumOf { it.loggedTime ?: 0.0 }
                ((logged / duration) * 100).toInt().coerceIn(0, 100)
            }
            else -> 0
        }
        binding.progressBar.progress = percent
        binding.tvProgressText.text = "$percent%"

        binding.tvNotes.text = if (s.notes.isNullOrBlank()) "No notes" else s.notes

        adapter.submitList(progress.sortedByDescending { it.date })
        binding.tvNoActivity.visibility = if (progress.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}