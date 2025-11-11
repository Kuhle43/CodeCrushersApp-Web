package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import androidx.core.content.ContextCompat // Needed for color resource lookup



class BookingAdapter(private val bookingList: ArrayList<Booking>) :
    RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    // 2. ViewHolder Class: Holds the view references for one item
    inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val bookingId: TextView = itemView.findViewById(R.id.text_booking_id)
        val serviceType: TextView = itemView.findViewById(R.id.text_service_type)
        val customerName: TextView = itemView.findViewById(R.id.text_customer_name)
        val status: TextView = itemView.findViewById(R.id.text_status)
        val dateRequested: TextView = itemView.findViewById(R.id.text_date_requested)

        // Function to update the status text color based on its value
        fun bindStatusColor(statusValue: String) {
            val colorResId = when (statusValue) {
                "Pending" -> android.R.color.holo_orange_dark
                "Assigned" -> android.R.color.holo_blue_dark
                "Completed" -> android.R.color.holo_green_dark
                "Cancelled" -> android.R.color.holo_red_dark
                else -> android.R.color.black
            }
            // Use ContextCompat to safely get the color from resources
            status.setTextColor(ContextCompat.getColor(itemView.context, colorResId))
        }
    }

    // 3. onCreateViewHolder: Inflates the item layout XML
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    // 4. onBindViewHolder: Binds the data to the views in the ViewHolder
    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val currentBooking = bookingList[position]

        holder.bookingId.text = "Booking ID: ${currentBooking.id}"
        holder.serviceType.text = currentBooking.serviceType
        holder.customerName.text = "Customer: ${currentBooking.customerName}"
        holder.dateRequested.text = "Requested: ${currentBooking.dateRequested}"
        holder.status.text = currentBooking.status

        // Apply dynamic color change to the status text
        holder.bindStatusColor(currentBooking.status)

        // OPTIONAL: Set up an item click listener here if needed
        holder.itemView.setOnClickListener {
            // Example: Toast the ID when clicked
            Toast.makeText(holder.itemView.context, "Details for ${currentBooking.id}", Toast.LENGTH_SHORT).show()
        }
    }

    // 5. getItemCount: Returns the size of the list
    override fun getItemCount() = bookingList.size
}