package com.glbajaj.jobrecommendation.jobs

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.glbajaj.jobrecommendation.R

/**
 * Job Details Screen (Table 3.1 & FR-11 in Project Report).
 * Displays full job specs, required eligibility, deadline, and Bookmark/Apply actions.
 */
class JobDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_detail)

        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvCompany = findViewById<TextView>(R.id.tvDetailCompany)
        val tvLocation = findViewById<TextView>(R.id.tvDetailLocation)
        val tvSalary = findViewById<TextView>(R.id.tvDetailSalary)
        val tvEligibility = findViewById<TextView>(R.id.tvDetailEligibility)
        val tvDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val btnApply = findViewById<Button>(R.id.btnDetailApply)
        val btnFavorite = findViewById<Button>(R.id.btnDetailFavorite)

        tvTitle.text = "Computer Engineer"
        tvCompany.text = "Virtusa"
        tvLocation.text = "Colombo / Remote"
        tvSalary.text = "90,000LKR/Month"
        tvEligibility.text = "B.Tech in Computer Science / AIML. Hands-on Java/Kotlin."
        tvDescription.text = "Virtusa is hiring Computer Engineers to participate in end-to-end design and implementation of modern cloud-connected applications."

        btnApply.setOnClickListener {
            Toast.makeText(this, "Application submitted with status: Applied", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnFavorite.setOnClickListener {
            // FR-11: Bookmark vacancy
            Toast.makeText(this, "Job added to Favorites!", Toast.LENGTH_SHORT).show()
        }
    }
}
