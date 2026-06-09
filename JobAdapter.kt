package com.example.jobportal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.example.jobportal.data.Job
import com.example.jobportal.databinding.ItemJobBinding

/**
 * Demonstrates:
 *  - RecyclerView Adapter (Cycle-1)
 *  - Context Menu registration on each item (Cycle-1: Context Menu)
 *  - Android Animation: scale_up applied to each card as it appears
 */
class JobAdapter(
    private var jobs: List<Job>,
    private val onJobClick: (Job) -> Unit,
    private val onJobLongClick: (Job, View) -> Unit
) : RecyclerView.Adapter<JobAdapter.JobViewHolder>() {

    inner class JobViewHolder(val binding: ItemJobBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(job: Job) {
            binding.tvJobTitle.text    = job.title
            binding.tvCompany.text     = job.company
            binding.tvLocation.text    = "📍 ${job.location}"
            binding.tvSalary.text      = job.salary
            binding.tvJobTypeBadge.text = job.type

            // Animation: scale_up each card
            val anim = AnimationUtils.loadAnimation(binding.root.context, R.anim.scale_up)
            binding.root.startAnimation(anim)

            binding.root.setOnClickListener { onJobClick(job) }
            binding.root.setOnLongClickListener { v ->
                onJobLongClick(job, v)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = ItemJobBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return JobViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) =
        holder.bind(jobs[position])

    override fun getItemCount() = jobs.size

    fun updateJobs(newJobs: List<Job>) {
        jobs = newJobs
        notifyDataSetChanged()
    }

    fun getJobAt(position: Int) = jobs[position]
}
