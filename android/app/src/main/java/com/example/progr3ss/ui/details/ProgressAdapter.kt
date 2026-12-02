package com.example.progr3ss.ui.details

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.progr3ss.databinding.ItemProgressBinding
import com.example.progr3ss.model.ProgressResponseDto

class ProgressAdapter :
    ListAdapter<ProgressResponseDto, ProgressAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProgressBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemProgressBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProgressResponseDto) {
            binding.tvProgressDate.text = item.date?.take(10) ?: "-"

            val parts = mutableListOf<String>()
            item.loggedTime?.let { parts.add("${it.toInt()} min") }
            parts.add(if (item.isCompleted) "completed" else "not completed")
            binding.tvProgressInfo.text = parts.joinToString(", ")

            if (item.notes.isNullOrBlank()) {
                binding.tvProgressNotes.visibility = View.GONE
            } else {
                binding.tvProgressNotes.text = item.notes
                binding.tvProgressNotes.visibility = View.VISIBLE
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ProgressResponseDto>() {
        override fun areItemsTheSame(old: ProgressResponseDto, new: ProgressResponseDto) =
            old.id == new.id

        override fun areContentsTheSame(old: ProgressResponseDto, new: ProgressResponseDto) =
            old == new
    }
}