package com.glbajaj.jobrecommendation.models

/**
 * Encapsulates the job seeker's professional attributes for recommendation scoring.
 * (Class Diagram Fig 3.2 and Section 4.3.2)
 */
data class Profile(
    var userId: String = "",
    var name: String = "",
    var skills: List<String> = emptyList(),
    var preferences: Preferences = Preferences(),
    var desiredRoles: List<String> = emptyList(),
    var experience: Int = 0,
    var location: String = "",
    var expectedSalary: String = "",
    var history: List<String> = emptyList() // List of viewed / bookmarked job IDs
) {
    fun skillVector(): Map<String, Double> {
        val vector = mutableMapOf<String, Double>()
        for (skill in skills) {
            val normalized = skill.trim().lowercase()
            if (normalized.isNotEmpty()) {
                vector[normalized] = 1.0
            }
        }
        return vector
    }
}
