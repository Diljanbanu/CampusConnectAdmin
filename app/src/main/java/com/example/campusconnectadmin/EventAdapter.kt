package com.example.campusconnectadmin

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.campusconnectadmin.model.FirebaseRepository

class EventAdapter(private val list: List<Event>) :
    RecyclerView.Adapter<EventAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtTitle)
        val category: TextView = view.findViewById(R.id.txtCategory)
        val date: TextView = view.findViewById(R.id.txtDate)
        val time: TextView = view.findViewById(R.id.txtTime)
        val location: TextView = view.findViewById(R.id.txtLocation)
        val imgEvent: ImageView = view.findViewById(R.id.imgEvent)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
        val btnEdit: ImageView = view.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val event = list[position]
        val eventId = event.resolvedId

        holder.title.text = event.title
        holder.category.text = event.category?.uppercase()
        holder.date.text = event.date
        holder.time.text = event.time
        holder.location.text = event.resolvedLocation

        val img = event.imageUrl
        if (img.isNullOrEmpty()) {
            holder.imgEvent.setImageResource(android.R.drawable.ic_menu_gallery)
        } else if (img.startsWith("http://") || img.startsWith("https://")) {
            Glide.with(holder.itemView.context)
                .load(img)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.imgEvent)
        } else {
            try {
                val decoded = Base64.decode(img, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                if (bitmap != null) {
                    holder.imgEvent.setImageBitmap(bitmap)
                } else {
                    holder.imgEvent.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } catch (_: Exception) {
                holder.imgEvent.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }

        holder.itemView.setOnClickListener {
            if (!eventId.isNullOrEmpty()) {
                val intent = Intent(holder.itemView.context, RegistrationsActivity::class.java)
                intent.putExtra("EVENT_ID", eventId)
                intent.putExtra("EVENT_TITLE", event.title)
                holder.itemView.context.startActivity(intent)
            }
        }

        holder.btnEdit.setOnClickListener {
            val intent = Intent(holder.itemView.context, AddEventActivity::class.java)
            intent.putExtra("EVENT_ID", eventId)
            intent.putExtra("TITLE", event.title)
            intent.putExtra("DATE", event.date)
            intent.putExtra("TIME", event.time)
            intent.putExtra("LOCATION", event.resolvedLocation)
            intent.putExtra("CATEGORY", event.category)
            intent.putExtra("DESC", event.description)
            intent.putExtra("IMAGE", event.imageUrl)
            holder.itemView.context.startActivity(intent)
        }

        holder.btnDelete.setOnClickListener {
            eventId?.let { id ->
                FirebaseRepository.getReference("Events")
                    .child(id)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(holder.itemView.context, "Event Deleted", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun getItemCount() = list.size
}
