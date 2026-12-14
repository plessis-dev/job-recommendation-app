package com.glbajaj.jobrecommendation.profile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.glbajaj.jobrecommendation.R
import com.glbajaj.jobrecommendation.auth.AuthManager
import com.glbajaj.jobrecommendation.database.FirebaseRealtimeHelper
import com.glbajaj.jobrecommendation.models.Preferences
import com.glbajaj.jobrecommendation.models.User

/**
 * Profile Management Screen (FR-04, FR-05, Section 4.3.2, Table 5.1 TC-06, TC-07).
 * Allows users to manage skills, desired roles, experience, location, and salary expectations.
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etSkills: EditText
    private lateinit var etExperience: EditText
    private lateinit var etDesiredRoles: EditText
    private lateinit var etLocation: EditText
    private lateinit var etSalary: EditText
    private lateinit var btnSaveProfile: Button

    private val dbHelper = FirebaseRealtimeHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        etName = findViewById(R.id.etProfileName)
        etSkills = findViewById(R.id.etProfileSkills)
        etExperience = findViewById(R.id.etProfileExperience)
        etDesiredRoles = findViewById(R.id.etProfileDesiredRoles)
        etLocation = findViewById(R.id.etProfileLocation)
        etSalary = findViewById(R.id.etProfileSalary)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)

        btnSaveProfile.setOnClickListener {
            saveUserProfile()
        }
    }

    private fun saveUserProfile() {
        val name = etName.text.toString().trim()
        val skillsRaw = etSkills.text.toString().trim()
        val expStr = etExperience.text.toString().trim()
        val rolesRaw = etDesiredRoles.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val salary = etSalary.text.toString().trim()

        // Validation check (Table 5.1 TC-06: Save profile with mandatory fields empty)
        if (name.isEmpty() || skillsRaw.isEmpty()) {
            Toast.makeText(this, "Validation Error: Name and skills cannot be blank", Toast.LENGTH_LONG).show()
            return
        }

        val experience = expStr.toIntOrNull() ?: 0
        val skillsList = skillsRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val rolesList = rolesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        val uid = AuthManager.currentUserId() ?: "u_1001"
        val user = User(
            userId = uid,
            name = name,
            email = AuthManager.currentUserEmail() ?: "user@glbajaj.ac.in",
            skills = skillsList,
            preferences = Preferences(
                location = if (location.isNotEmpty()) location else "Delhi NCR",
                type = "Full-time",
                expectedSalary = salary,
                experience = experience,
                desiredRoles = rolesList
            )
        )

        // Save to Firebase Realtime Database
        dbHelper.updateUserProfile(user) { success, err ->
            if (success) {
                // TC-07: Profile is updated and recommendations are refreshed
                Toast.makeText(this, "Profile saved! Recommendations refreshed.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error saving profile: $err", Toast.LENGTH_LONG).show()
            }
        }
    }
}
