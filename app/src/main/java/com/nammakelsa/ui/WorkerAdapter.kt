package com.nammakelsa.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.nammakelsa.R
import com.nammakelsa.databinding.ItemWorkerCardBinding
import com.nammakelsa.model.Worker

class WorkerAdapter(
    private val onCallClick: (Worker) -> Unit,
    private val onItemClick: (Worker) -> Unit
) : ListAdapter<Worker, WorkerAdapter.WorkerViewHolder>(WorkerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
        val binding = ItemWorkerCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WorkerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class WorkerViewHolder(private val binding: ItemWorkerCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(worker: Worker) {
            binding.tvName.text = worker.name
            binding.chipSkill.text = worker.skill
            binding.tvDailyRate.text = "₹${worker.dailyRate}/day"
            
            val availabilityColor = if (worker.isAvailable) {
                itemView.context.getColor(R.color.available_green)
            } else {
                itemView.context.getColor(R.color.busy_gray)
            }
            binding.vAvailability.background.setTint(availabilityColor)

            Glide.with(binding.ivAvatar)
                .load(worker.photoUrl)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(binding.ivAvatar)

            binding.btnCall.setOnClickListener { onCallClick(worker) }
            itemView.setOnClickListener { onItemClick(worker) }
        }
    }

    class WorkerDiffCallback : DiffUtil.ItemCallback<Worker>() {
        override fun areItemsTheSame(oldItem: Worker, newItem: Worker) = oldItem.uid == newItem.uid
        override fun areContentsTheSame(oldItem: Worker, newItem: Worker) = oldItem == newItem
    }
}
