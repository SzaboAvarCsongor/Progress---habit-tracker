package com.example.progr3ss.ui.details

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.progr3ss.databinding.DialogAddProgressBinding
import com.example.progr3ss.databinding.DialogEditScheduleBinding
import com.example.progr3ss.databinding.FragmentScheduleDetailsBinding
import com.example.progr3ss.model.ScheduleResponse
import com.example.progr3ss.model.UpdateScheduleRequest
import com.example.progr3ss.utils.DateTimeUtils
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import com.example.progr3ss.R

class ScheduleDetailsFragment : Fragment() {

    private var _binding: FragmentScheduleDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailsViewModel by viewModels()
    private lateinit var adapter: ProgressAdapter

    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
    private var scheduleId: Long = 0
    private var current: ScheduleResponse? = null

    private val statuses = listOf("Planned", "Completed", "Skipped")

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
        binding.btnEditSchedule.setOnClickListener { current?.let { showEditDialog(it) } }
        binding.btnEditNotes.setOnClickListener { current?.let { showEditNotesDialog(it) } }

        viewModel.schedule.observe(viewLifecycleOwner) {
            current = it
            bind(it)
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.loading.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.saving.observe(viewLifecycleOwner) { saving ->
            binding.btnAddProgress.isEnabled = !saving
            binding.btnEditSchedule.isEnabled = !saving
            binding.btnEditNotes.isEnabled = !saving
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
        // ⋮ menü a Delete lehetőséggel
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_schedule_details, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return if (menuItem.itemId == R.id.action_delete) {
                    confirmDelete()
                    true
                } else false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        // Sikeres törlés után vissza a Home-ra
        viewModel.deleted.observe(viewLifecycleOwner) { deleted ->
            if (deleted) {
                Toast.makeText(requireContext(), "Schedule deleted", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        viewModel.load(scheduleId)
    }

    private fun confirmDelete() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete schedule")
            .setMessage("Are you sure?")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteSchedule(scheduleId) }
            .setNegativeButton("Cancel", null)
            .show()
    }
    // ---------- Add progress ----------

    private fun showAddProgressDialog() {
        val dialogBinding = DialogAddProgressBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add progress")
            .setView(dialogBinding.root)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val minutes = dialogBinding.etLoggedTime.text.toString().trim().toDoubleOrNull()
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

    // ---------- Edit notes ----------

    private fun showEditNotesDialog(s: ScheduleResponse) {
        val density = resources.displayMetrics.density
        val pad = (24 * density).toInt()

        val input = EditText(requireContext()).apply {
            setText(s.notes.orEmpty())
            hint = "Notes"
            minHeight = (48 * density).toInt()
        }

        // A padding a konténeren van, így nem kell a korlátozott setView(...)
        val container = android.widget.FrameLayout(requireContext()).apply {
            setPadding(pad, pad / 2, pad, 0)
            addView(
                input,
                android.widget.FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit notes")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                viewModel.updateSchedule(
                    scheduleId,
                    UpdateScheduleRequest(notes = input.text.toString().trim()),
                    "Notes saved"
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------- Edit schedule ----------

    private fun showEditDialog(s: ScheduleResponse) {
        val d = DialogEditScheduleBinding.inflate(layoutInflater)

        val originalDate = s.startTime?.toLocalDate()?.toString() ?: LocalDate.now().toString()
        var date = originalDate
        var start = s.startTime?.toLocalTime()?.format(timeFormat) ?: "09:00"
        var duration = s.durationMinutes ?: 30

        fun endText(): String =
            LocalTime.parse(start).plusMinutes(duration.toLong()).format(timeFormat)

        fun refreshLabels() {
            d.btnEditDate.text = date
            d.btnEditStart.text = "Start: $start"
            d.btnEditEnd.text = "End: ${endText()}"
        }

        d.etEditDuration.setText(duration.toString())
        d.etEditNotes.setText(s.notes.orEmpty())
        d.spinnerStatus.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, statuses
        )
        d.spinnerStatus.setSelection(statuses.indexOf(s.status).coerceAtLeast(0))
        refreshLabels()

        // Az időtartam a "forrás": ha átírod, a vége újraszámolódik
        d.etEditDuration.doAfterTextChanged {
            it.toString().toIntOrNull()?.takeIf { v -> v > 0 }?.let { v ->
                duration = v
                refreshLabels()
            }
        }

        d.btnEditDate.setOnClickListener {
            val cur = LocalDate.parse(date)
            DatePickerDialog(
                requireContext(),
                { _, y, m, day ->
                    date = LocalDate.of(y, m + 1, day).toString()
                    refreshLabels()
                },
                cur.year, cur.monthValue - 1, cur.dayOfMonth
            ).show()
        }

        d.btnEditStart.setOnClickListener {
            val cur = LocalTime.parse(start)
            TimePickerDialog(
                requireContext(),
                { _, h, min ->
                    start = String.format(Locale.US, "%02d:%02d", h, min)
                    refreshLabels()
                },
                cur.hour, cur.minute, true
            ).show()
        }

        d.btnEditEnd.setOnClickListener {
            val cur = LocalTime.parse(endText())
            TimePickerDialog(
                requireContext(),
                { _, h, min ->
                    val minutes = java.time.Duration
                        .between(LocalTime.parse(start), LocalTime.of(h, min)).toMinutes().toInt()
                    if (minutes <= 0) {
                        Toast.makeText(
                            requireContext(), "End must be after start", Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        d.etEditDuration.setText(minutes.toString())
                    }
                },
                cur.hour, cur.minute, true
            ).show()
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Edit schedule")
            .setView(d.root)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val minutes = d.etEditDuration.text.toString().toIntOrNull()
            if (minutes == null || minutes <= 0) {
                Toast.makeText(
                    requireContext(), "Duration must be at least 1 minute", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val startIso = DateTimeUtils.toIsoUtc(date, start)
            val request = UpdateScheduleRequest(
                startTime = startIso,
                endTime = DateTimeUtils.addMinutes(startIso, minutes),
                durationMinutes = minutes,
                status = statuses[d.spinnerStatus.selectedItemPosition],
                // a dátumot csak akkor küldjük, ha megváltozott
                date = if (date != originalDate) "${date}T00:00:00.000Z" else null,
                notes = d.etEditNotes.text.toString().trim()
            )
            viewModel.updateSchedule(scheduleId, request, "Schedule updated")
            dialog.dismiss()
        }
    }

    // ---------- Megjelenítés ----------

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
                val logged = ordered.drop(lastCompletedIdx + 1).sumOf { it.loggedTime ?: 0.0 }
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