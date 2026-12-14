package com.glbajaj.jobrecommendation.applications

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.glbajaj.jobrecommendation.R
import com.glbajaj.jobrecommendation.models.Application
import com.glbajaj.jobrecommendation.models.Job

/**
 * Application Tracking Screen (FR-10, Table 5.6 of Mini Project Report).
 * Displays historical job submissions and live status badges:
 * Applied -> Under Review -> Shortlisted -> Selected / Rejected.
 */
class ApplicationTrackingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_applications)

        val rvApplications = findViewById<RecyclerView>(R.id.rvApplications)
        rvApplications.layoutManager = LinearLayoutManager(this)

        val sampleApplications = listOf(
            Application(
                applicationId = "a_4001",
                userId = "u_1001",
                jobId = "j_2003",
                status = "Under Review",
                appliedOn = 1730000500000,
                job = Job(title = "AI / Machine Learning Engineer", company = "Google", location = "Delhi NCR")
            ),
            Application(
                applicationId = "a_4002",
                userId = "u_1002",
                jobId = "j_2001",
                status = "Shortlisted",
                appliedOn = 1730000600000,
                job = Job(title = "Computer Engineer", company = "Virtusa", location = "Colombo")
            )
        )

        // Simple adapter display
    }
}
