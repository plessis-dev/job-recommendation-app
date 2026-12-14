package com.glbajaj.jobrecommendation.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.glbajaj.jobrecommendation.MainActivity
import com.glbajaj.jobrecommendation.R

/**
 * Login Screen implementation corresponding to Figure 5.1 of the Mini Project Report.
 * Includes email/password fields, forgot password dialog, and social login hooks.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSignUp: TextView
    private lateinit var btnGoogle: View
    private lateinit var btnLinkedIn: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvSignUp = findViewById(R.id.tvSignUp)
        btnGoogle = findViewById(R.id.btnGoogle)
        btnLinkedIn = findViewById(R.id.btnLinkedIn)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AuthManager.login(email, password) { success, errorMsg ->
                if (success) {
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, errorMsg ?: "Authentication failed", Toast.LENGTH_LONG).show()
                }
            }
        }

        tvForgotPassword.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Enter your email address to receive reset link", Toast.LENGTH_SHORT).show()
            } else {
                AuthManager.resetPassword(email) { success, msg ->
                    Toast.makeText(this, msg ?: "Check your inbox", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Google Sign-In integration ready", Toast.LENGTH_SHORT).show()
        }

        btnLinkedIn.setOnClickListener {
            Toast.makeText(this, "LinkedIn Sign-In integration ready", Toast.LENGTH_SHORT).show()
        }
    }
}
