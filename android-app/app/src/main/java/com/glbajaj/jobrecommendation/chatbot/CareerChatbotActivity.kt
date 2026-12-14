package com.glbajaj.jobrecommendation.chatbot

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.glbajaj.jobrecommendation.R

/**
 * Chatbot Module (FR-13 & Section 4.3.7 in Mini Project Report).
 * Interactive assistant helping users explore jobs, update skills, and prepare for interviews.
 */
class CareerChatbotActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbot)

        val etInput = findViewById<EditText>(R.id.etChatInput)
        val btnSend = findViewById<Button>(R.id.btnChatSend)
        val tvMessages = findViewById<TextView>(R.id.tvChatMessages)

        tvMessages.text = "CareerBot: Hello! I am your AI Job Advisor. Ask me about matched roles, how our algorithm calculates match scores, or tips for your interview.\n\n"

        btnSend.setOnClickListener {
            val query = etInput.text.toString().trim()
            if (query.isNotEmpty()) {
                tvMessages.append("You: $query\n")
                val reply = getBotReply(query)
                tvMessages.append("CareerBot: $reply\n\n")
                etInput.text.clear()
            }
        }
    }

    private fun getBotReply(q: String): String {
        val lower = q.lowercase()
        return when {
            lower.contains("score") || lower.contains("match") || lower.contains("algorithm") ->
                "Our AI model uses Cosine Similarity across skill vectors: score = 0.50*skill + 0.20*role + 0.15*location + 0.10*salary + 0.05*activity. Add more technical skills to your profile to boost your fit!"
            lower.contains("status") || lower.contains("applied") ->
                "You can track your applications in the 'Applications' tab. Current statuses update dynamically from Applied -> Under Review -> Shortlisted -> Selected."
            lower.contains("virtusa") || lower.contains("colombo") ->
                "Virtusa is currently hiring Computer Engineers in Colombo for 90,000 LKR/Month. Check the job listing screen to apply!"
            lower.contains("google") || lower.contains("ai") || lower.contains("machine learning") ->
                "Google has an opening for AI/Machine Learning Engineer in Delhi NCR with a 94% skill match for Python, TensorFlow, and Deep Learning."
            lower.contains("interview") || lower.contains("tips") ->
                "Top tips: 1. Review foundational Data Structures & Algorithms. 2. Prepare examples of your past ML/Android projects. 3. Practice explaining your model trade-offs."
            else ->
                "I can assist you with job recommendations, profile optimization, application tracking, and interview advice. What role are you aiming for?"
        }
    }
}
