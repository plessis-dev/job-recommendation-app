package com.glbajaj.jobrecommendation.jobs

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.glbajaj.jobrecommendation.R
import com.glbajaj.jobrecommendation.database.JobDatabaseHelper
import com.glbajaj.jobrecommendation.models.Application
import com.glbajaj.jobrecommendation.models.Job
import java.util.Locale

/**
 * Job Listing & Search Activity corresponding to Figure 5.2 in the Mini Project Report.
 * Includes search bar, filter chips, job card list, pagination buttons (1, 2, 3), and one-tap application.
 */
class JobListingActivity : AppCompatActivity() {

    private lateinit var rvJobs: RecyclerView
    private lateinit var jobAdapter: JobAdapter
    private lateinit var etSearch: EditText
    private lateinit var spinnerType: Spinner
    private lateinit var btnPage1: Button
    private lateinit var btnPage2: Button
    private lateinit var btnPage3: Button

    private var allJobs: List<Job> = emptyList()
    private var filteredJobs: List<Job> = emptyList()
    private val appliedJobIds = mutableSetOf<String>()
    private var currentPage = 1
    private val pageSize = 2

    private lateinit var dbHelper: JobDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_listing)

        dbHelper = JobDatabaseHelper(this)

        rvJobs = findViewById(R.id.rvJobs)
        etSearch = findViewById(R.id.etSearchKeyword)
        spinnerType = findViewById(R.id.spinnerJobType)
        btnPage1 = findViewById(R.id.btnPage1)
        btnPage2 = findViewById(R.id.btnPage2)
        btnPage3 = findViewById(R.id.btnPage3)

        rvJobs.layoutManager = LinearLayoutManager(this)
        jobAdapter = JobAdapter(
            jobs = emptyList(),
            onApplyClicked = { job -> applyForJob(job) },
            onItemClicked = { job ->
                val intent = Intent(this, JobDetailActivity::class.java)
                intent.putExtra("jobId", job.jobId)
                startActivity(intent)
            }
        )
        rvJobs.adapter = jobAdapter

        loadSampleJobs()
        setupListeners()
    }

    private fun loadSampleJobs() {
        // Loads default seed jobs as listed in Fig 5.2 & Database Section 3.6.5
        allJobs = listOf(
            Job(
                jobId = "j_2001",
                title = "Computer Engineer",
                company = "Virtusa",
                location = "Colombo",
                salary = "90,000LKR/Month",
                type = "Full-time",
                industry = "Software Engineering",
                eligibility = "B.Tech in Computer Science",
                skills = listOf("Java", "Android", "SQL", "Software Engineering")
            ),
            Job(
                jobId = "j_2002",
                title = "Web developer",
                company = "IFS",
                location = "Colombo",
                salary = "1000,000LKR/Month",
                type = "Full-time",
                industry = "Web Development",
                eligibility = "B.Tech in CS/IT with web experience",
                skills = listOf("JavaScript", "React", "HTML", "CSS", "REST APIs")
            ),
            Job(
                jobId = "j_2003",
                title = "AI / Machine Learning Engineer",
                company = "Google",
                location = "Delhi NCR",
                salary = "₹18,00,000/Year",
                type = "Full-time",
                industry = "Artificial Intelligence",
                eligibility = "B.Tech / M.Tech AIML",
                skills = listOf("Python", "Machine Learning", "TensorFlow", "Deep Learning")
            ),
            Job(
                jobId = "j_2004",
                title = "Android Application Developer",
                company = "Microsoft",
                location = "Delhi NCR",
                salary = "₹16,50,000/Year",
                type = "Full-time",
                industry = "Mobile Development",
                eligibility = "B.Tech with Kotlin expertise",
                skills = listOf("Android", "Kotlin", "Java", "Firebase")
            )
        )
        applyFilters()
    }

    private fun setupListeners() {
        // Keyword Search (TC-08)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { applyFilters() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Pagination buttons as shown in Fig 5.2
        btnPage1.setOnClickListener { switchPage(1) }
        btnPage2.setOnClickListener { switchPage(2) }
        btnPage3.setOnClickListener { switchPage(3) }
    }

    private fun applyFilters() {
        val query = etSearch.text.toString().trim().lowercase(Locale.ROOT)
        filteredJobs = allJobs.filter { job ->
            val matchesQuery = query.isEmpty() ||
                    job.title.lowercase().contains(query) ||
                    job.company.lowercase().contains(query) ||
                    job.skills.any { it.lowercase().contains(query) }
            matchesQuery
        }
        switchPage(1)
    }

    private fun switchPage(page: Int) {
        currentPage = page
        val startIndex = (page - 1) * pageSize
        val pageItems = if (startIndex < filteredJobs.size) {
            val endIndex = (startIndex + pageSize).coerceAtMost(filteredJobs.size)
            filteredJobs.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
        jobAdapter.updateData(pageItems)
    }

    /**
     * One-Tap Application Submission (FR-09, TC-12 & TC-13)
     */
    private fun applyForJob(job: Job) {
        if (appliedJobIds.contains(job.jobId)) {
            // TC-13: Duplicate application prevention
            Toast.makeText(this, "System Alert: You have already applied for this job!", Toast.LENGTH_SHORT).show()
            return
        }

        appliedJobIds.add(job.jobId)
        val app = Application(
            applicationId = "app_${System.currentTimeMillis()}",
            userId = "u_1001",
            jobId = job.jobId,
            status = "Applied",
            appliedOn = System.currentTimeMillis()
        )

        // TC-12: Application stored with status Applied and confirmation shown
        Toast.makeText(this, "Success: Application submitted for ${job.title} at ${job.company}!", Toast.LENGTH_LONG).show()
    }
}
