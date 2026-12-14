package com.glbajaj.jobrecommendation.database

import com.glbajaj.jobrecommendation.models.*
import com.google.firebase.database.*

/**
 * Handles communication with Firebase Realtime Database
 * (Section 3.6.5 & Table 4.1 in Project Report).
 */
class FirebaseRealtimeHelper {

    private val dbRef: DatabaseReference = FirebaseDatabase.getInstance().reference

    fun fetchJobs(callback: (List<Job>) -> Unit) {
        dbRef.child("jobs").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val jobs = mutableListOf<Job>()
                for (child in snapshot.children) {
                    val job = child.getValue(Job::class.java)
                    if (job != null) {
                        jobs.add(job)
                    }
                }
                callback(jobs)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList())
            }
        })
    }

    fun submitApplication(application: Application, callback: (Boolean, String?) -> Unit) {
        val key = dbRef.child("applications").push().key ?: application.applicationId
        application.applicationId = key
        dbRef.child("applications").child(key).setValue(application.toMap())
            .addOnSuccessListener { callback(true, null) }
            .addOnFailureListener { e -> callback(false, e.message) }
    }

    fun postJob(job: Job, callback: (Boolean, String?) -> Unit) {
        val key = dbRef.child("jobs").push().key ?: job.jobId
        job.jobId = key
        dbRef.child("jobs").child(key).setValue(job.toMap())
            .addOnSuccessListener { callback(true, null) }
            .addOnFailureListener { e -> callback(false, e.message) }
    }

    fun updateUserProfile(user: User, callback: (Boolean, String?) -> Unit) {
        dbRef.child("users").child(user.userId).setValue(user.toMap())
            .addOnSuccessListener { callback(true, null) }
            .addOnFailureListener { e -> callback(false, e.message) }
    }
}
