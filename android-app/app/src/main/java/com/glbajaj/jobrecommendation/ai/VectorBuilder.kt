package com.glbajaj.jobrecommendation.ai

import com.glbajaj.jobrecommendation.models.Job
import com.glbajaj.jobrecommendation.models.Profile
import java.util.Locale

/**
 * Builds numerical and term-frequency feature vectors for Users and Jobs
 * as detailed in Section 3.4 of the Mini Project Report.
 */
object VectorBuilder {

    /**
     * Builds skill vector from profile. Normalized to unit length.
     */
    fun buildProfileSkillVector(profile: Profile): Map<String, Double> {
        val counts = mutableMapOf<String, Double>()
        for (skill in profile.skills) {
            val token = cleanToken(skill)
            if (token.isNotEmpty()) {
                counts[token] = (counts[token] ?: 0.0) + 1.0
            }
        }
        return normalize(counts)
    }

    /**
     * Builds skill vector from job skills and description tokens.
     */
    fun buildJobSkillVector(job: Job): Map<String, Double> {
        val counts = mutableMapOf<String, Double>()
        for (skill in job.skills) {
            val token = cleanToken(skill)
            if (token.isNotEmpty()) {
                counts[token] = (counts[token] ?: 0.0) + 2.0 // Boost explicitly required skills
            }
        }
        // Also extract from description & title
        val text = "${job.title} ${job.description} ${job.eligibility}".lowercase(Locale.ROOT)
        val candidateKeywords = listOf(
            "java", "kotlin", "python", "android", "machine learning", "deep learning",
            "tensorflow", "pytorch", "sql", "sqlite", "react", "javascript", "node.js",
            "aws", "docker", "kubernetes", "cloud", "devops", "rest apis", "ci/cd",
            "linux", "html", "css", "nlp", "statistics", "data analysis", "tableau"
        )
        for (kw in candidateKeywords) {
            if (text.contains(kw) && !counts.containsKey(kw)) {
                counts[kw] = 1.0
            }
        }
        return normalize(counts)
    }

    fun cleanToken(s: String): String {
        return s.trim().lowercase(Locale.ROOT)
    }

    private fun normalize(map: Map<String, Double>): Map<String, Double> {
        val sumSquares = map.values.sumOf { it * it }
        val mag = Math.sqrt(sumSquares)
        if (mag == 0.0) return map
        val result = mutableMapOf<String, Double>()
        for ((k, v) in map) {
            result[k] = v / mag
        }
        return result
    }
}
