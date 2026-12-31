package com.example.campusconnectadmin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.campusconnectadmin.model.FirebaseRepository

class NotificationFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_notification, container, false)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etMsg = view.findViewById<EditText>(R.id.etMessage)
        val btnSend = view.findViewById<Button>(R.id.btnSend)

        btnSend.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val body = etMsg.text.toString().trim()

            if (title.isEmpty() || body.isEmpty()) {
                Toast.makeText(context, "Please enter title and message", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSend.isEnabled = false
            val db = FirebaseRepository.getDatabase()
            val usersRef = db.getReference("Users")
            val notificationsRef = db.getReference("Notifications")
            val timestamp = System.currentTimeMillis()

            usersRef.get().addOnSuccessListener { snapshot ->
                val updates = HashMap<String, Any>()
                var count = 0

                for (userSnap in snapshot.children) {
                    val uid = userSnap.key ?: continue
                    val notifId = notificationsRef.child(uid).push().key ?: continue
                    val notifData = mapOf(
                        "id" to notifId,
                        "userId" to uid,
                        "title" to title,
                        "body" to body,
                        "type" to "admin",
                        "timestamp" to timestamp,
                        "isRead" to false
                    )
                    updates["$uid/$notifId"] = notifData
                    count++
                }

                if (updates.isEmpty()) {
                    btnSend.isEnabled = true
                    Toast.makeText(context, "No users found to notify", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                notificationsRef.updateChildren(updates)
                    .addOnSuccessListener {
                        if (!isAdded) return@addOnSuccessListener
                        btnSend.isEnabled = true
                        etTitle.text.clear()
                        etMsg.text.clear()
                        Toast.makeText(context, "Notification sent to $count students!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        if (!isAdded) return@addOnFailureListener
                        btnSend.isEnabled = true
                        Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }.addOnFailureListener { e ->
                if (!isAdded) return@addOnFailureListener
                btnSend.isEnabled = true
                Toast.makeText(context, "Error loading users: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}
