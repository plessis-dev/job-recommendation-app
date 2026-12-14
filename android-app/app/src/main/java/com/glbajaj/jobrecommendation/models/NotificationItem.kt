package com.glbajaj.jobrecommendation.models

import com.google.firebase.database.IgnoreExtraProperties

/**
 * Data model for Notifications table (Table 5.5 in Project Report).
 * Logs alerts for new matching vacancies, deadline reminders, and application status updates.
 */
@IgnoreExtraProperties
data class NotificationItem(
    var notificationId: String = "",
    var userId: String = "",
    var message: String = "",
    var status: String = "unread", // "unread", "read"
    var timestamp: Long = System.currentTimeMillis(),
    var jobId: String? = null
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "notificationId" to notificationId,
            "userId" to userId,
            "message" to message,
            "status" to status,
            "timestamp" to timestamp,
            "jobId" to jobId
        )
    }
}
