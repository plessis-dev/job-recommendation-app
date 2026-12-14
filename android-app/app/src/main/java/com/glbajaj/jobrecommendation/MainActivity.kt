package com.glbajaj.jobrecommendation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.glbajaj.jobrecommendation.ai.RecommendationEngine
import com.glbajaj.jobrecommendation.auth.LoginActivity
import com.glbajaj.jobrecommendation.chatbot.CareerChatbotActivity
import com.glbajaj.jobrecommendation.jobs.JobListingActivity
import com.glbajaj.jobrecommendation.models.Job
import com.glbajaj.jobrecommendation.models.Profile
import com.glbajaj.jobrecommendation.profile.ProfileActivity

/**
 * Main Home Activity (Table 3.1 & Section 3.5 of Mini Project Report).
 * Presents AI-ranked job cards, match percentage scores, and primary navigation tabs.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView
    private lateinit var btnNavJobs: Button
    private lateinit var btnNavProfile: Button
    private lateinit var btnNavChatbot: Button
    private lateinit var btnLogout: Button
    private val recommender = RecommendationEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvWelcome = findViewById(R.id.tvHomeWelcome)
        btnNavJobs = findViewById(R.id.btnNavJobs)
        btnNavProfile = findViewById(R.id.btnNavProfile)
        btnNavChatbot = findViewById(R.id.btnNavChatbot)
        btnLogout = findViewById(R.id.btnLogout)

        tvWelcome.text = "Welcome to Job Recommendation App\nG.L. Bajaj Institute of Technology & Management"

        btnNavJobs.setOnClickListener {
            startActivity(Intent(this, JobListingActivity::class.java))
        }

        btnNavProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        btnNavChatbot.setOnClickListener {
            startActivity(Intent(this, CareerChatbotActivity::class.java))
        }

        btnLogout.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
