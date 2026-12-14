package com.glbajaj.jobrecommendation.models

import com.google.firebase.database.IgnoreExtraProperties

/**
 * Data model for Users table (Table 5.2 in Project Report).
 * Stores user account credentials, role, profile references, and timestamps.
 */
@IgnoreExtraProperties
data class User(
    var userId: String = "",
    var name: String = "",
    var email: String = "",
    var admNo: String? = null,
    var role: String = "job_seeker", // "job_seeker", "company", "admin"
    var company: String? = null,
    var skills: List<String> = emptyList(),
    var preferences: Preferences = Preferences(),
    var bio: String = "",
    var createdAt: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "name" to name,
            "email" to email,
            "admNo" to admNo,
            "role" to role,
            "company" to company,
            "skills" to skills,
            "preferences" to preferences.toMap(),
            "bio" to bio,
            "createdAt" to createdAt
        )
    }
}

data class Preferences(
    var location: String = "Delhi NCR",
    var type: String = "Full-time",
    var expectedSalary: String = "",
    var experience: Int = 0,
    var desiredRoles: List<String> = emptyList()
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "location" to location,
            "type" to type,
            "expectedSalary" to expectedSalary,
            "experience" to experience,
            "desiredRoles" to desiredRoles
        )
    }
}
