package com.glbajaj.jobrecommendation.models

import com.google.firebase.database.IgnoreExtraProperties

/**
 * Data model for Jobs table (Table 5.3 in Project Report).
 * Represents job postings fetched via REST APIs or created by employers/companies.
 */
@IgnoreExtraProperties
data class Job(
    var jobId: String = "",
    var title: String = "",
    var company: String = "",
    var location: String = "",
    var salary: String = "",
    var type: String = "Full-time",
    var industry: String = "Software Engineering",
    var eligibility: String = "",
    var skills: List<String> = emptyList(),
    var experience: String = "0-2 years",
    var description: String = "",
    var deadline: String = "",
    var status: String = "approved", // "pending", "approved", "rejected"
    var postedBy: String = "",
    var createdAt: Long = System.currentTimeMillis()
) {
    fun isOpen(): Boolean {
        return status.equals("approved", ignoreCase = true)
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "jobId" to jobId,
            "title" to title,
            "company" to company,
            "location" to location,
            "salary" to salary,
            "type" to type,
            "industry" to industry,
            "eligibility" to eligibility,
            "skills" to skills,
            "experience" to experience,
            "description" to description,
            "deadline" to deadline,
            "status" to status,
            "postedBy" to postedBy,
            "createdAt" to createdAt
        )
    }
}
