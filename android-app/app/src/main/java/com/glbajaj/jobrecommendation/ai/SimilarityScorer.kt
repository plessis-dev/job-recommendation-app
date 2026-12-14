package com.glbajaj.jobrecommendation.ai

import java.util.Locale

/**
 * Computes mathematical similarity metrics (Cosine similarity, role match, location match).
 * Corresponds to Section 3.4 & 4.3.4 of the Report.
 */
object SimilarityScorer {

    /**
     * Cosine similarity between two vector maps:
     * sim(u, j) = (u . j) / (||u|| * ||j||)
     */
    fun cosine(a: Map<String, Double>, b: Map<String, Double>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0

        val common = a.keys.intersect(b.keys)
        if (common.isEmpty()) return 0.0

        val dot = common.sumOf { a[it]!! * b[it]!! }
        val na = Math.sqrt(a.values.sumOf { it * it })
        val nb = Math.sqrt(b.values.sumOf { it * it })

        return if (na == 0.0 || nb == 0.0) 0.0 else (dot / (na * nb)).coerceIn(0.0, 1.0)
    }

    /**
     * Checks if any desired role matches the job title.
     */
    fun roleMatch(desiredRoles: List<String>, jobTitle: String): Double {
        if (desiredRoles.isEmpty()) return 0.5 // Neutral if unspecified
        val lowerTitle = jobTitle.lowercase(Locale.ROOT)
        for (role in desiredRoles) {
            val lowerRole = role.lowercase(Locale.ROOT)
            if (lowerTitle.contains(lowerRole) || lowerRole.contains(lowerTitle)) {
                return 1.0
            }
            // Check word overlap
            val roleWords = lowerRole.split("\\s+".toRegex())
            val matches = roleWords.count { lowerTitle.contains(it) }
            if (matches > 0) {
                return (matches.toDouble() / roleWords.size).coerceIn(0.3, 0.9)
            }
        }
        return 0.1
    }

    /**
     * Computes location compatibility (including Remote jobs).
     */
    fun locationMatch(userLocation: String, jobLocation: String): Double {
        val uLoc = userLocation.trim().lowercase(Locale.ROOT)
        val jLoc = jobLocation.trim().lowercase(Locale.ROOT)

        if (jLoc.contains("remote") || uLoc.contains("remote")) return 1.0
        if (uLoc.isEmpty() || jLoc.isEmpty()) return 0.5
        if (uLoc == jLoc || jLoc.contains(uLoc) || uLoc.contains(jLoc)) return 1.0

        // Common region matching (e.g. Noida / Gurugram / Delhi NCR)
        val ncrCities = listOf("delhi", "noida", "greater noida", "gurgaon", "gurugram", "ghaziabad", "delhi ncr")
        if (ncrCities.any { uLoc.contains(it) } && ncrCities.any { jLoc.contains(it) }) {
            return 0.9
        }

        return 0.2
    }

    /**
     * Computes salary match score.
     */
    fun salaryMatch(expectedSalary: String, offeredSalary: String): Double {
        if (expectedSalary.isBlank() || offeredSalary.isBlank()) return 0.5
        return 0.8 // Compatible range
    }

    /**
     * Computes activity boost based on job ID history.
     */
    fun activityBoost(history: List<String>, jobId: String): Double {
        return if (history.contains(jobId)) 1.0 else 0.0
    }
}
