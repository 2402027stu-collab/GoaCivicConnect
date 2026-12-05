
package com.example.gcc

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    private lateinit var txtTotal: TextView
    private lateinit var txtPending: TextView
    private lateinit var txtProgress: TextView
    private lateinit var txtResolved: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        db = FirebaseFirestore.getInstance()

        txtTotal = findViewById(R.id.txtTotal)
        txtPending = findViewById(R.id.txtPending)
        txtProgress = findViewById(R.id.txtProgress)
        txtResolved = findViewById(R.id.txtResolved)
        progressBar = findViewById(R.id.progressDashboard)

        loadDashboardData()
    }

    private fun loadDashboardData() {

        progressBar.visibility = View.VISIBLE

        db.collection("complaints")
            .get()
            .addOnSuccessListener { documents ->

                val total = documents.size()

                val pending = documents.count {
                    it.getString("status") == "Pending"
                }

                val inProgress = documents.count {
                    it.getString("status") == "In Progress"
                }

                val resolved = documents.count {
                    it.getString("status") == "Resolved"
                }

                txtTotal.text = total.toString()
                txtPending.text = pending.toString()
                txtProgress.text = inProgress.toString()
                txtResolved.text = resolved.toString()

                progressBar.visibility = View.GONE
            }
            .addOnFailureListener {

                progressBar.visibility = View.GONE

                txtTotal.text = "Error"
                txtPending.text = "Error"
                txtProgress.text = "Error"
                txtResolved.text = "Error"
            }
    }
}
