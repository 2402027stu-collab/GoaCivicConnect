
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
import com.google.firebase.firestore.Query

class NotificationsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var progress: ProgressBar
    private lateinit var emptyText: TextView
    private lateinit var recycler: RecyclerView

    private val notificationList = mutableListOf<NotificationItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        progress = findViewById(R.id.progressNotifications)
        emptyText = findViewById(R.id.txtNoNotifications)
        recycler = findViewById(R.id.recyclerNotifications)

        recycler.layoutManager = LinearLayoutManager(this)

        loadNotifications()
    }

    private fun loadNotifications() {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        progress.visibility = View.VISIBLE
        emptyText.visibility = View.GONE

        db.collection("notifications")
            .whereEqualTo("uid", userId)
            .get()
            .addOnSuccessListener { documents ->

                notificationList.clear()

                for (document in documents) {
                    val item = NotificationItem(
                        id = document.id,
                        title = document.getString("title") ?: "",
                        message = document.getString("message") ?: "",
                        createdAt = document.getTimestamp("createdAt")
                            ?.toDate()?.time ?: 0L
                    )

                    notificationList.add(item)
                }

                notificationList.sortByDescending { it.createdAt }

                recycler.adapter = NotificationAdapter(notificationList)

                progress.visibility = View.GONE
                emptyText.visibility =
                    if (notificationList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener { error ->

                progress.visibility = View.GONE

                Toast.makeText(
                    this,
                    "Failed to load notifications: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
