package com.example.progr3ss.ui.habit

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
import com.example.progr3ss.databinding.FragmentAddHabitBinding

class AddHabitFragment : Fragment() {

    private var _binding: FragmentAddHabitBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddHabitViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddHabitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCreateHabit.setOnClickListener {
            val category = viewModel.categories.value
                ?.getOrNull(binding.spinnerCategory.selectedItemPosition)
            viewModel.createHabit(
                name = binding.etName.text.toString(),
                description = binding.etDescription.text.toString(),
                goal = binding.etGoal.text.toString(),
                category = category
            )
        }

        binding.btnGoSchedule.setOnClickListener {
            findNavController().navigate(R.id.action_addHabitFragment_to_createScheduleFragment)
        }

        viewModel.categories.observe(viewLifecycleOwner) { categories ->
            binding.spinnerCategory.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                categories.map { it.name }
            )
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.saving.observe(viewLifecycleOwner) { saving ->
            binding.btnCreateHabit.isEnabled = !saving
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), "Habit created", Toast.LENGTH_SHORT).show()
                // Vissza a Home-ra, ami újratölti az adatokat
                findNavController().popBackStack(R.id.homeFragment, false)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}