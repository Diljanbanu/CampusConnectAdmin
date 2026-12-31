package com.example.campusconnectadmin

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

class UserAdapter(private val list: List<User>) :
    RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.txtName)
        val details: TextView = view.findViewById(R.id.txtDetails)
        val image: ImageView = view.findViewById(R.id.imgUser)
        val deleteBtn: ImageView = view.findViewById(R.id.btnDeleteUser)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = list[position]

        holder.name.text = user.displayName

        val branch = user.displayBranch
        val year = user.year ?: ""
        val email = user.email ?: ""

        holder.details.text = buildString {
            if (branch.isNotEmpty()) append(branch)
            if (year.isNotEmpty()) append(if (isNotEmpty()) " . $year" else year)
            if (email.isNotEmpty()) {
                if (isNotEmpty()) append("\n")
                append(email)
            }
        }.ifEmpty { "No details provided" }

        val imgUrl = user.displayImageUrl
        if (!imgUrl.isNullOrEmpty()) {
            if (imgUrl.startsWith("http://") || imgUrl.startsWith("https://")) {
                Glide.with(holder.itemView.context)
                    .load(imgUrl)
                    .placeholder(R.drawable.ic_user)
                    .circleCrop()
                    .into(holder.image)
            } else {
                try {
                    val decoded = Base64.decode(imgUrl, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                    if (bitmap != null) {
                        Glide.with(holder.itemView.context)
                            .load(bitmap)
                            .placeholder(R.drawable.ic_user)
                            .circleCrop()
                            .into(holder.image)
                    } else {
                        holder.image.setImageResource(R.drawable.ic_user)
                    }
                } catch (_: Exception) {
                    holder.image.setImageResource(R.drawable.ic_user)
                }
            }
        } else {
            holder.image.setImageResource(R.drawable.ic_user)
        }

        holder.deleteBtn.setOnClickListener {
            val uid = user.uid
            if (!uid.isNullOrEmpty()) {
                FirebaseRepository.getReference("Users")
                    .child(uid)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(holder.itemView.context, "User removed", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun getItemCount() = list.size
}
