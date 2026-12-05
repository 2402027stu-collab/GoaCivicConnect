
package com.example.gcc

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Get selected role
        val role = intent.getStringExtra("ROLE")

        // Connect XML views
        val txtWelcome = findViewById<TextView>(R.id.txtWelcome)

        val cardTrack = findViewById<LinearLayout>(R.id.cardTrack)
        val cardDepartment = findViewById<LinearLayout>(R.id.cardDepartment)
        val cardNews = findViewById<LinearLayout>(R.id.cardNews)
        val cardEmergency = findViewById<LinearLayout>(R.id.cardEmergency)

        val btnReport = findViewById<Button>(R.id.btnReport)

        // Notification views
        val txtNotification =
            findViewById<TextView>(R.id.txtNotification)

        val navNotifications =
            findViewById<TextView>(R.id.navNotifications)

        // Show greeting according to role
        if (role == "ADMIN") {
            txtWelcome.text = "Welcome, Admin 👋"
        } else {
            txtWelcome.text = "Hello, Citizen 👋"
        }

        // Report Issue
        btnReport.setOnClickListener {
            val intent = Intent(this, ReportIssueActivity::class.java)
            startActivity(intent)
        }

        // Track Complaint
        cardTrack.setOnClickListener {
            if (role == "ADMIN") {
                startActivity(
                    Intent(this, AdminComplaintsActivity::class.java)
                )
            } else {
                startActivity(
                    Intent(this, MyComplaintsActivity::class.java)
                )
            }
        }

        // Admin Dashboard / Citizen Department Directory
        cardDepartment.setOnClickListener {
            if (role == "ADMIN") {
                startActivity(
                    Intent(this, AdminDashboardActivity::class.java)
                )
            } else {
                Toast.makeText(
                    this,
                    "Department Directory selected",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // News & Announcements
        cardNews.setOnClickListener {
            Toast.makeText(
                this,
                "News & Announcements selected",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Emergency Services
        cardEmergency.setOnClickListener {
            Toast.makeText(
                this,
                "Emergency Services selected",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Open Notifications
        txtNotification.setOnClickListener {
            startActivity(
                Intent(this, NotificationsActivity::class.java)
            )
        }

        // Bottom Navigation - Alerts
        navNotifications.setOnClickListener {
            startActivity(
                Intent(this, NotificationsActivity::class.java)
            )
        }
    }
}
