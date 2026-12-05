
package com.example.gcc

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

data class AdminComplaint(
    val id: String,
    val title: String,
    val department: String,
    val category: String,
    val location: String,
    val status: String,
    val imageUrl: String
)

class AdminComplaintAdapter(
    private val complaints: MutableList<AdminComplaint>
) : RecyclerView.Adapter<AdminComplaintAdapter.ViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtAdminTitle)
        val details: TextView = view.findViewById(R.id.txtAdminDetails)
        val location: TextView = view.findViewById(R.id.txtAdminLocation)
        val status: TextView = view.findViewById(R.id.txtCurrentStatus)
        val photo: ImageView = view.findViewById(R.id.imgAdminComplaint)
        val spinner: Spinner = view.findViewById(R.id.spinnerAdminStatus)
        val updateButton: Button = view.findViewById(R.id.btnUpdateStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_complaint, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val complaint = complaints[position]

        holder.title.text = complaint.title
        holder.details.text = "${complaint.department} • ${complaint.category}"
        holder.location.text = "Location: ${complaint.location}"
        holder.status.text = "Current Status: ${complaint.status}"

        if (complaint.imageUrl.isNotBlank()) {
            holder.photo.visibility = View.VISIBLE

            Glide.with(holder.itemView.context)
                .load(complaint.imageUrl)
                .centerCrop()
                .into(holder.photo)
        } else {
            holder.photo.visibility = View.GONE
        }

        val statuses = listOf(
            "Pending",
            "In Progress",
            "Resolved",
            "Rejected"
        )

        holder.spinner.adapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_spinner_dropdown_item,
            statuses
        )

        holder.spinner.setSelection(
            statuses.indexOf(complaint.status).coerceAtLeast(0)
        )

        holder.updateButton.setOnClickListener {

            val newStatus = holder.spinner.selectedItem.toString()

            if (newStatus == complaint.status) {
                Toast.makeText(
                    holder.itemView.context,
                    "Status is already $newStatus",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            holder.updateButton.isEnabled = false

            db.collection("complaints")
                .document(complaint.id)
                .update("status", newStatus)
                .addOnSuccessListener {

                    val index = holder.bindingAdapterPosition

                    if (index != RecyclerView.NO_POSITION) {
                        complaints[index] = complaint.copy(status = newStatus)
                        notifyItemChanged(index)
                    }

                    // Find the citizen who submitted the complaint
                    db.collection("complaints")
                        .document(complaint.id)
                        .get()
                        .addOnSuccessListener { document ->

                            val citizenUid = document.getString("uid")

                            if (citizenUid.isNullOrBlank()) {
                                holder.updateButton.isEnabled = true

                                Toast.makeText(
                                    holder.itemView.context,
                                    "Status updated, but citizen UID was not found.",
                                    Toast.LENGTH_LONG
                                ).show()

                                return@addOnSuccessListener
                            }

                            // Create notification for the citizen
                            val notification = hashMapOf(
                                "uid" to citizenUid,
                                "title" to "Complaint Status Updated",
                                "message" to "Your complaint '${complaint.title}' is now $newStatus.",
                                "complaintId" to complaint.id,
                                "status" to newStatus,
                                "createdAt" to FieldValue.serverTimestamp()
                            )

                            db.collection("notifications")
                                .add(notification)
                                .addOnSuccessListener {

                                    holder.updateButton.isEnabled = true

                                    Toast.makeText(
                                        holder.itemView.context,
                                        "Status updated and notification sent!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .addOnFailureListener { exception ->

                                    holder.updateButton.isEnabled = true

                                    Toast.makeText(
                                        holder.itemView.context,
                                        "Status updated, but notification failed: ${exception.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                        .addOnFailureListener { exception ->

                            holder.updateButton.isEnabled = true

                            Toast.makeText(
                                holder.itemView.context,
                                "Status updated, but could not find citizen: ${exception.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
                .addOnFailureListener { exception ->

                    holder.updateButton.isEnabled = true

                    Toast.makeText(
                        holder.itemView.context,
                        "Update failed: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    override fun getItemCount(): Int = complaints.size
}
