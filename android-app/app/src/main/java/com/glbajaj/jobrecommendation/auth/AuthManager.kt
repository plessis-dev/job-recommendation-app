package com.glbajaj.jobrecommendation.auth

import com.google.firebase.auth.FirebaseAuth

/**
 * Authentication module handling user sign-in, registration, and password recovery
 * via Firebase Authentication (Section 4.3.1 of Mini Project Report).
 */
object AuthManager {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    /**
     * Exact function from Section 4.3.1 of the Report
     */
    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            onResult(false, "Please fill in all fields")
            return
        }
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else onResult(false, task.exception?.message)
            }
    }

    /**
     * User registration (FR-01 & Table 5.1 TC-01, TC-02)
     */
    fun register(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            onResult(false, "Please fill in all fields")
            return
        }
        if (!email.contains("@")) {
            onResult(false, "Invalid email address format")
            return
        }
        if (password.length < 6) {
            onResult(false, "Password must be at least 6 characters")
            return
        }

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else onResult(false, task.exception?.message)
            }
    }

    /**
     * Password recovery link sent via email (FR-03 & Table 5.1 TC-05)
     */
    fun resetPassword(email: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank() || !email.contains("@")) {
            onResult(false, "Please enter a valid email address")
            return
        }
        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, "Password reset email sent")
                else onResult(false, task.exception?.message)
            }
    }

    fun logout() {
        auth.signOut()
    }

    fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun currentUserEmail(): String? {
        return auth.currentUser?.email
    }
}
