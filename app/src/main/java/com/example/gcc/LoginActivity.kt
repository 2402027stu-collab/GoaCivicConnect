
package com.example.gcc

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var editEmail: EditText
    private lateinit var editPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtRole: TextView
    private lateinit var txtCreateAccount: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val role = intent.getStringExtra("ROLE") ?: "USER"

        editEmail = findViewById(R.id.editEmail)
        editPassword = findViewById(R.id.editPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtRole = findViewById(R.id.txtRole)
        txtCreateAccount = findViewById(R.id.txtCreateAccount)

        txtRole.text = if (role == "ADMIN") {
            "Administrator Login"
        } else {
            "Citizen Login"
        }

        btnLogin.setOnClickListener {

            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString()

            if (email.isEmpty()) {
                editEmail.error = "Enter your email"
                editEmail.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                editPassword.error = "Enter your password"
                editPassword.requestFocus()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "LOGGING IN..."

            // Firebase Authentication
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {

                        val firebaseUser = auth.currentUser

                        if (firebaseUser == null) {
                            showLoginError("Unable to verify account")
                            return@addOnCompleteListener
                        }

                        val uid = firebaseUser.uid

                        // Get user profile from Firestore
                        db.collection("users")
                            .document(uid)
                            .get()
                            .addOnSuccessListener { document ->

                                if (!document.exists()) {
                                    auth.signOut()
                                    showLoginError(
                                        "User profile not found. Please contact support."
                                    )
                                    return@addOnSuccessListener
                                }

                                val savedRole =
                                    document.getString("role") ?: "USER"

                                // Verify selected role
                                if (savedRole != role) {
                                    auth.signOut()
                                    showLoginError(
                                        "You are not registered as this account type."
                                    )
                                    return@addOnSuccessListener
                                }

                                Toast.makeText(
                                    this,
                                    "Login Successful!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                openHome(savedRole)
                            }
                            .addOnFailureListener { exception ->
                                auth.signOut()
                                showLoginError(
                                    "Profile verification failed: ${exception.message}"
                                )
                            }

                    } else {
                        val message =
                            task.exception?.message ?: "Login failed"

                        showLoginError(message)
                    }
                }
        }

        // Create Account
        txtCreateAccount.setOnClickListener {

            val registerIntent = Intent(
                this,
                RegisterActivity::class.java
            )

            registerIntent.putExtra("ROLE", role)
            startActivity(registerIntent)
        }
    }

    private fun showLoginError(message: String) {

        btnLogin.isEnabled = true
        btnLogin.text = "LOGIN"

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun openHome(role: String) {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.putExtra("ROLE", role)

        startActivity(intent)
        finish()
    }
}
