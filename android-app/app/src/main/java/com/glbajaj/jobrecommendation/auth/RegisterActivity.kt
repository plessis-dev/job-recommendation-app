package com.glbajaj.jobrecommendation.auth

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.glbajaj.jobrecommendation.R

/**
 * Registration Screen (FR-01, TC-01 & TC-02 in Table 5.1).
 */
class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login) // Reuses layout or specific register fields

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSubmit = findViewById<Button>(R.id.btnLogin)
        btnSubmit.text = "CREATE ACCOUNT"

        btnSubmit.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            AuthManager.register(email, pass) { success, msg ->
                if (success) {
                    Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this, msg ?: "Registration failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
