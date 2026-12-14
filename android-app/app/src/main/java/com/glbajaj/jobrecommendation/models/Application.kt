package com.glbajaj.jobrecommendation.models

import com.google.firebase.database.IgnoreExtraProperties

/**
 * Data model for Applications table (Table 5.6 in Project Report).
 * Resolves the many-to-many relationship between Users and Jobs (ER Fig 3.7).
 * Status transitions: Applied -> Under Review -> Shortlisted -> Selected / Rejected.
 */
@IgnoreExtraProperties
data class Application(
    var applicationId: String = "",
    var userId: String = "",
    var jobId: String = "",
    var status: String = "Applied", // Applied, Under Review, Shortlisted, Selected, Rejected
    var appliedOn: Long = System.currentTimeMillis(),
    var note: String = "",
    var job: Job? = null,
    var user: User? = null
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "applicationId" to applicationId,
            "userId" to userId,
            "jobId" to jobId,
            "status" to status,
            "appliedOn" to appliedOn,
            "note" to note
        )
    }
}
