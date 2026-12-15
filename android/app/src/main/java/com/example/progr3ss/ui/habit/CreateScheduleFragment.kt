package com.example.progr3ss.ui.habit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.progr3ss.R
import com.example.progr3ss.databinding.FragmentCreateScheduleBinding
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

class CreateScheduleFragment : Fragment() {

    private var _binding: FragmentCreateScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateScheduleViewModel by viewModels()

    // Megjelenített címke -> a backendnek küldött érték
    private val repeatLabels = listOf("Once", "Daily", "Weekdays", "Weekends")
    private val repeatValues = listOf("none", "daily", "weekdays", "weekends")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.spinnerRepeat.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, repeatLabels
        )
        binding.spinnerRepeat.setSelection(1) // Daily

        binding.btnDate.text = viewModel.date
        binding.btnTime.text = viewModel.startTime
        binding.btnDate.setOnClickListener { pickDate() }
        binding.btnTime.setOnClickListener { pickTime() }

        binding.btnCreateSchedule.setOnClickListener {
            val habit = viewModel.habits.value
                ?.getOrNull(binding.spinnerHabit.selectedItemPosition)
            viewModel.createSchedule(
                habit = habit,
                durationText = binding.etDuration.text.toString(),
                repeatPattern = repeatValues[binding.spinnerRepeat.selectedItemPosition],
                notes = binding.etNotes.text.toString()
            )
        }

        binding.btnCancelSchedule.setOnClickListener {
            // Mentés nélkül vissza az előző képernyőre
            findNavController().popBackStack()
        }

        binding.btnGoAddHabit.setOnClickListener {
            findNavController().navigate(R.id.action_createScheduleFragment_to_addHabitFragment)
        }

        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            binding.spinnerHabit.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                habits.map { it.name }
            )
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.saving.observe(viewLifecycleOwner) { saving ->
            binding.btnCreateSchedule.isEnabled = !saving
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), "Schedule created", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack(R.id.homeFragment, false)
            }
        }
    }

    private fun pickDate() {
        val current = runCatching { LocalDate.parse(viewModel.date) }
            .getOrDefault(LocalDate.now())
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                viewModel.date = LocalDate.of(year, month + 1, day).toString()
                binding.btnDate.text = viewModel.date
            },
            current.year, current.monthValue - 1, current.dayOfMonth
        ).show()
    }

    private fun pickTime() {
        val current = runCatching { LocalTime.parse(viewModel.startTime) }
            .getOrDefault(LocalTime.of(9, 0))
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                viewModel.startTime = String.format(Locale.US, "%02d:%02d", hour, minute)
                binding.btnTime.text = viewModel.startTime
            },
            current.hour, current.minute, true
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}