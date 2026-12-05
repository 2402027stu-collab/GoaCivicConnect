
package com.example.gcc

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

data class Complaint(
    val title: String = "",
    val department: String = "",
    val category: String = "",
    val location: String = "",
    val status: String = "",
    val imageUrl: String = ""
)

class ComplaintAdapter(
    private val complaintList: List<Complaint>
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    class ComplaintViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val title: TextView =
            itemView.findViewById(R.id.txtComplaintTitle)

        val departmentCategory: TextView =
            itemView.findViewById(R.id.txtDepartmentCategory)

        val location: TextView =
            itemView.findViewById(R.id.txtComplaintLocation)

        val status: TextView =
            itemView.findViewById(R.id.txtComplaintStatus)

        val photo: ImageView =
            itemView.findViewById(R.id.imgComplaintPhoto)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ComplaintViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_complaint, parent, false)

        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ComplaintViewHolder,
        position: Int
    ) {
        val complaint = complaintList[position]

        holder.title.text = complaint.title

        holder.departmentCategory.text =
            "${complaint.department} • ${complaint.category}"

        holder.location.text = "Location: ${complaint.location}"

        holder.status.text = complaint.status

        if (complaint.imageUrl.isNotBlank()) {
            holder.photo.visibility = View.VISIBLE

            Glide.with(holder.itemView.context)
                .load(complaint.imageUrl)
                .centerCrop()
                .into(holder.photo)
        } else {
            holder.photo.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return complaintList.size
    }
}
