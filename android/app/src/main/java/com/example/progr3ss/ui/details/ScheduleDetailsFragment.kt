package com.example.progr3ss.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.progr3ss.databinding.FragmentScheduleDetailsBinding
import com.example.progr3ss.model.ScheduleResponse
import java.time.format.DateTimeFormatter

class ScheduleDetailsFragment : Fragment() {

    private var _binding: FragmentScheduleDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailsViewModel by viewModels()
    private lateinit var adapter: ProgressAdapter

    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ProgressAdapter()
        binding.rvProgress.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProgress.adapter = adapter

        viewModel.schedule.observe(viewLifecycleOwner) { bind(it) }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.loading.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        val id = requireArguments().getLong("scheduleId")
        viewModel.load(id)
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

        // Progress bar: teljesített vagy naplózott idő / tervezett időtartam
        val progress = s.progress.orEmpty()
        val percent = when {
            s.status == "Completed" || progress.any { it.isCompleted } -> 100
            (s.durationMinutes ?: 0) > 0 -> {
                val logged = progress.sumOf { it.loggedTime ?: 0.0 }
                ((logged / s.durationMinutes!!) * 100).toInt().coerceIn(0, 100)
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