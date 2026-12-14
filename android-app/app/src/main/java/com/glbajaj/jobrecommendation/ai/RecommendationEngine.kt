package com.glbajaj.jobrecommendation.ai

import com.glbajaj.jobrecommendation.models.Job
import com.glbajaj.jobrecommendation.models.Profile
import com.glbajaj.jobrecommendation.models.Recommendation
import java.util.UUID

/**
 * Core AI Recommendation Engine implementing content-based cosine filtering,
 * hybrid activity weighting, and cold-start fallback.
 * (Section 3.4 & 4.3.4 of Mini Project Report)
 */
class RecommendationEngine(
    private val w1: Double = 0.50, // Skill similarity weight
    private val w2: Double = 0.20, // Role match weight
    private val w3: Double = 0.15, // Location match weight
    private val w4: Double = 0.10, // Salary match weight
    private val w5: Double = 0.05  // Activity boost weight
) {

    /**
     * Recommends Top N jobs for a user profile based on multi-factor scoring.
     */
    fun recommend(
        profile: Profile,
        availableJobs: List<Job>,
        appliedJobIds: Set<String> = emptySet(),
        limit: Int = 10
    ): List<Recommendation> {
        val results = mutableListOf<Recommendation>()

        // Cold-start condition (Section 3.4.2 & Table 5.1 TC-11)
        val isColdStart = profile.skills.isEmpty()

        val uSkillVec = if (!isColdStart) VectorBuilder.buildProfileSkillVector(profile) else emptyMap()

        for (job in availableJobs) {
            // Exclude closed or unapproved jobs
            if (!job.isOpen()) continue

            // Exclude jobs user has already applied for (Pseudo-code line 5)
            if (appliedJobIds.contains(job.jobId)) continue

            if (isColdStart) {
                // Return popular or recent vacancies with a default score and prompt flag
                results.add(
                    Recommendation(
                        recommendationId = "rec_" + UUID.randomUUID().toString().substring(0, 8),
                        userId = profile.userId,
                        jobId = job.jobId,
                        score = 0.65f,
                        matchedSkills = emptyList(),
                        job = job
                    )
                )
                continue
            }

            val jSkillVec = VectorBuilder.buildJobSkillVector(job)

            // Factor 1: Cosine Skill Similarity
            val s1 = SimilarityScorer.cosine(uSkillVec, jSkillVec)

            // Factor 2: Role Match
            val s2 = SimilarityScorer.roleMatch(profile.desiredRoles, job.title)

            // Factor 3: Location Match
            val s3 = SimilarityScorer.locationMatch(profile.location, job.location)

            // Factor 4: Salary Match
            val s4 = SimilarityScorer.salaryMatch(profile.expectedSalary, job.salary)

            // Factor 5: Activity Boost (views, bookmarks)
            val s5 = SimilarityScorer.activityBoost(profile.history, job.jobId)

            // Final Composite Score formula:
            val totalScore = (w1 * s1) + (w2 * s2) + (w3 * s3) + (w4 * s4) + (w5 * s5)

            // Find overlapping skills to display in the UI card
            val matchedSkills = profile.skills.filter { userSkill ->
                val u = userSkill.trim().lowercase()
                job.skills.any { it.trim().lowercase() == u } ||
                        job.description.lowercase().contains(u) ||
                        job.title.lowercase().contains(u)
            }

            results.add(
                Recommendation(
                    recommendationId = "rec_" + UUID.randomUUID().toString().substring(0, 8),
                    userId = profile.userId,
                    jobId = job.jobId,
                    score = totalScore.toFloat(),
                    matchedSkills = matchedSkills,
                    job = job
                )
            )
        }

        // Sort descending by score
        results.sortByDescending { it.score }

        return if (limit > 0 && results.size > limit) results.subList(0, limit) else results
    }
}
