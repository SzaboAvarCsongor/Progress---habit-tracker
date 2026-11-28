package com.example.progr3ss.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.progr3ss.R
import com.example.progr3ss.databinding.ItemHomeScheduleBinding
import com.example.progr3ss.model.ScheduleResponse
import java.time.format.DateTimeFormatter

class HomeScheduleAdapter(
    private val onItemClick: (ScheduleResponse) -> Unit = {}
) : ListAdapter<ScheduleResponse, HomeScheduleAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHomeScheduleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }

    class ViewHolder(private val binding: ItemHomeScheduleBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

        fun bind(item: ScheduleResponse, onItemClick: (ScheduleResponse) -> Unit) {
            binding.tvTitle.text = item.habit?.name ?: "Unknown Habit"

            val start = item.startTime?.format(timeFormat)
            val end = item.endTime?.format(timeFormat)
            binding.tvTime.text = when {
                start != null && end != null -> "$start - $end"
                start != null -> start
                else -> ""
            }

            if (item.notes.isNullOrBlank()) {
                binding.tvNotes.visibility = View.GONE
            } else {
                binding.tvNotes.text = item.notes
                binding.tvNotes.visibility = View.VISIBLE
            }

            // Státusz: Planned / Completed / Skipped
            val status = item.status ?: "Planned"
            binding.tvStatus.text = status
            binding.tvStatus.setTextColor(
                when (status) {
                    "Completed" -> 0xFF2E7D32.toInt()
                    "Skipped" -> 0xFFC62828.toInt()
                    else -> 0xFF1565C0.toInt()
                }
            )
            // A pipa csak a teljesített elemeknél teljes erősségű
            binding.ivIcon.setImageResource(R.drawable.ic_habit)
            binding.ivIcon.alpha = if (status == "Completed") 1f else 0.3f

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ScheduleResponse>() {
        override fun areItemsTheSame(old: ScheduleResponse, new: ScheduleResponse) =
            old.id == new.id

        override fun areContentsTheSame(old: ScheduleResponse, new: ScheduleResponse) =
            old == new
    }
}