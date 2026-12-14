package com.glbajaj.jobrecommendation.models

import com.google.firebase.database.IgnoreExtraProperties

/**
 * Data model for Recommendations table (Table 5.4 in Project Report).
 * Maps candidate user IDs to suggested job IDs with calculated similarity scores.
 */
@IgnoreExtraProperties
data class Recommendation(
    var recommendationId: String = "",
    var userId: String = "",
    var jobId: String = "",
    var score: Float = 0.0f,
    var matchedSkills: List<String> = emptyList(),
    var job: Job? = null,
    var timestamp: Long = System.currentTimeMillis()
) {
    fun getPercentage(): Int {
        return (score * 100).toInt().coerceIn(0, 100)
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "recommendationId" to recommendationId,
            "userId" to userId,
            "jobId" to jobId,
            "score" to score,
            "matchedSkills" to matchedSkills,
            "timestamp" to timestamp
        )
    }
}
