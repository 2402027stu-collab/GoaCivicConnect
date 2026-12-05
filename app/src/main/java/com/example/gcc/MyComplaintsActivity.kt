
package com.example.gcc

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyComplaintsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var recyclerComplaints: RecyclerView
    private lateinit var progressComplaints: ProgressBar
    private lateinit var txtEmptyComplaints: TextView

    private val complaintList = mutableListOf<Complaint>()
    private lateinit var complaintAdapter: ComplaintAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_complaints)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        recyclerComplaints =
            findViewById(R.id.recyclerComplaints)

        progressComplaints =
            findViewById(R.id.progressComplaints)

        txtEmptyComplaints =
            findViewById(R.id.txtEmptyComplaints)

        recyclerComplaints.layoutManager =
            LinearLayoutManager(this)

        complaintAdapter = ComplaintAdapter(complaintList)
        recyclerComplaints.adapter = complaintAdapter

        loadComplaints()
    }

    private fun loadComplaints() {

        val currentUser = auth.currentUser

        if (currentUser == null) {
            Toast.makeText(
                this,
                "Please log in to view your complaints.",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        progressComplaints.visibility = View.VISIBLE
        txtEmptyComplaints.visibility = View.GONE

        db.collection("complaints")
            .whereEqualTo("uid", currentUser.uid)
            .get()
            .addOnSuccessListener { documents ->

                complaintList.clear()

                for (document in documents) {

                    val complaint = Complaint(
                        title = document.getString("title") ?: "",
                        department = document.getString("department") ?: "",
                        category = document.getString("category") ?: "",
                        location = document.getString("location") ?: "",
                        status = document.getString("status") ?: "Pending",
                        imageUrl = document.getString("imageUrl") ?: ""
                    )

                    complaintList.add(complaint)
                }

                complaintAdapter.notifyDataSetChanged()

                progressComplaints.visibility = View.GONE

                if (complaintList.isEmpty()) {
                    txtEmptyComplaints.visibility = View.VISIBLE
                } else {
                    txtEmptyComplaints.visibility = View.GONE
                }
            }
            .addOnFailureListener { exception ->

                progressComplaints.visibility = View.GONE

                Toast.makeText(
                    this,
                    "Unable to load complaints: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
