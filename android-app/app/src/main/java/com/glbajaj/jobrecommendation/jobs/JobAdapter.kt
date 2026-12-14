package com.glbajaj.jobrecommendation.jobs

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.glbajaj.jobrecommendation.R
import com.glbajaj.jobrecommendation.models.Job

/**
 * RecyclerView Adapter for displaying Job Cards as depicted in Figure 5.2 of the Report.
 * Displays Title, Company, Location, Salary, Job Type and "APPLY" action button.
 */
class JobAdapter(
    private var jobs: List<Job>,
    private val onApplyClicked: (Job) -> Unit,
    private val onItemClicked: (Job) -> Unit
) : RecyclerView.Adapter<JobAdapter.JobViewHolder>() {

    class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvJobCardTitle)
        val tvCompany: TextView = itemView.findViewById(R.id.tvJobCardCompany)
        val tvLocation: TextView = itemView.findViewById(R.id.tvJobCardLocation)
        val tvSalary: TextView = itemView.findViewById(R.id.tvJobCardSalary)
        val tvType: TextView = itemView.findViewById(R.id.tvJobCardType)
        val btnApply: Button = itemView.findViewById(R.id.btnJobCardApply)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_job_card, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobs[position]
        holder.tvTitle.text = job.title
        holder.tvCompany.text = job.company
        holder.tvLocation.text = job.location
        holder.tvSalary.text = job.salary
        holder.tvType.text = job.type

        holder.btnApply.setOnClickListener {
            onApplyClicked(job)
        }

        holder.itemView.setOnClickListener {
            onItemClicked(job)
        }
    }

    override fun getItemCount(): Int = jobs.size

    fun updateData(newJobs: List<Job>) {
        this.jobs = newJobs
        notifyDataSetChanged()
    }
}
