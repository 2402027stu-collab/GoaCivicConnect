
package com.example.gcc

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminComplaintsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyText: TextView

    private val complaintList = mutableListOf<AdminComplaint>()
    private lateinit var adapter: AdminComplaintAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_complaints)

        db = FirebaseFirestore.getInstance()

        recyclerView = findViewById(R.id.recyclerAdminComplaints)
        progressBar = findViewById(R.id.progressAdminComplaints)
        emptyText = findViewById(R.id.txtAdminEmpty)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = AdminComplaintAdapter(complaintList)
        recyclerView.adapter = adapter

        loadAllComplaints()
    }

    private fun loadAllComplaints() {

        progressBar.visibility = View.VISIBLE
        emptyText.visibility = View.GONE

        db.collection("complaints")
            .get()
            .addOnSuccessListener { documents ->

                complaintList.clear()

                for (document in documents) {

                    val complaint = AdminComplaint(
                        id = document.id,
                        title = document.getString("title") ?: "",
                        department = document.getString("department") ?: "",
                        category = document.getString("category") ?: "",
                        location = document.getString("location") ?: "",
                        status = document.getString("status") ?: "Pending",
                        imageUrl = document.getString("imageUrl") ?: ""
                    )

                    complaintList.add(complaint)
                }

                adapter.notifyDataSetChanged()
                progressBar.visibility = View.GONE

                emptyText.visibility =
                    if (complaintList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener { exception ->

                progressBar.visibility = View.GONE

                Toast.makeText(
                    this,
                    "Failed to load complaints: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
