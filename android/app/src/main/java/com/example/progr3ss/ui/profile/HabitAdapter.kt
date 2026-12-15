package com.example.progr3ss.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.progr3ss.databinding.ItemHabitBinding
import com.example.progr3ss.model.HabitResponse

class HabitAdapter : ListAdapter<HabitResponse, HabitAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HabitResponse) {
            binding.tvHabitTitle.text = item.name
            binding.tvHabitCategory.text = item.category?.name ?: "Other"
            if (item.goal.isNullOrBlank()) {
                binding.tvHabitGoal.visibility = View.GONE
            } else {
                binding.tvHabitGoal.text = "Goal: ${item.goal}"
                binding.tvHabitGoal.visibility = View.VISIBLE
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<HabitResponse>() {
        override fun areItemsTheSame(old: HabitResponse, new: HabitResponse) = old.id == new.id
        override fun areContentsTheSame(old: HabitResponse, new: HabitResponse) = old == new
    }
}