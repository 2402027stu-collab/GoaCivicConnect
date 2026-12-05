
package com.example.gcc

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationAdapter(
    private val notifications: List<NotificationItem>
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val title: TextView =
            itemView.findViewById(R.id.txtNotificationTitle)

        val message: TextView =
            itemView.findViewById(R.id.txtNotificationMessage)

        val date: TextView =
            itemView.findViewById(R.id.txtNotificationDate)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)

        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: NotificationViewHolder,
        position: Int
    ) {
        val item = notifications[position]

        holder.title.text = item.title
        holder.message.text = item.message

        holder.date.text = if (item.createdAt > 0L) {
            SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            ).format(Date(item.createdAt))
        } else {
            "Recently"
        }
    }

    override fun getItemCount(): Int {
        return notifications.size
    }
}
