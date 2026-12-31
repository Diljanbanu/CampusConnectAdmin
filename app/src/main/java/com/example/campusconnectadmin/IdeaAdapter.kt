package com.example.campusconnectadmin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.campusconnectadmin.model.FirebaseRepository

class IdeaAdapter(private val list: List<Idea>) :
    RecyclerView.Adapter<IdeaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtTitle)
        val desc: TextView = view.findViewById(R.id.txtDesc)
        val student: TextView = view.findViewById(R.id.txtStudent)
        val category: TextView = view.findViewById(R.id.txtCategory)
        val status: TextView = view.findViewById(R.id.txtStatus)
        val approve: Button = view.findViewById(R.id.btnApprove)
        val reject: Button = view.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_idea, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val idea = list[position]

        holder.title.text = idea.title
        holder.desc.text = idea.description

        val displayName = if (idea.studentName.isNullOrEmpty()) "Anonymous" else idea.studentName
        holder.student.text = "By: $displayName"

        holder.category.text = idea.category ?: "Startup"
        holder.status.text = idea.status?.uppercase() ?: "PENDING"

        when (idea.status?.lowercase()) {
            "approved" -> {
                holder.approve.visibility = View.GONE
                holder.reject.text = "Delete"
            }
            "rejected" -> {
                holder.approve.visibility = View.VISIBLE
                holder.approve.text = "Approve Now"
                holder.reject.text = "Delete Permanent"
            }
            else -> {
                holder.approve.visibility = View.VISIBLE
                holder.approve.text = "Approve"
                holder.reject.text = "Reject"
            }
        }

        val ref = FirebaseRepository.getReference("Ideas")

        holder.approve.setOnClickListener {
            val id = idea.resolvedId ?: return@setOnClickListener
            ref.child(id).child("status").setValue("approved").addOnSuccessListener {
                Toast.makeText(holder.itemView.context, "Idea Approved!", Toast.LENGTH_SHORT).show()
            }
        }

        holder.reject.setOnClickListener {
            val id = idea.resolvedId ?: return@setOnClickListener

            if (holder.reject.text == "Reject") {
                ref.child(id).child("status").setValue("rejected").addOnSuccessListener {
                    Toast.makeText(holder.itemView.context, "Idea Rejected", Toast.LENGTH_SHORT).show()
                }
            } else {
                ref.child(id).removeValue().addOnSuccessListener {
                    Toast.makeText(holder.itemView.context, "Idea Deleted", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun getItemCount() = list.size
}
