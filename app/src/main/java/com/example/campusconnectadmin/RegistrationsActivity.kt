package com.example.campusconnectadmin

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.campusconnectadmin.model.FirebaseRepository
import com.google.firebase.database.*

class RegistrationsActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: UserAdapter
    private val userList = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registrations)

        val eventId = intent.getStringExtra("EVENT_ID")
        val eventTitle = intent.getStringExtra("EVENT_TITLE")

        findViewById<TextView>(R.id.txtEventTitle).text = eventTitle ?: "Registrations"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        recycler = findViewById(R.id.recyclerRegistrations)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = UserAdapter(userList)
        recycler.adapter = adapter

        if (!eventId.isNullOrEmpty()) {
            fetchRegistrations(eventId)
        }
    }

    private fun fetchRegistrations(eventId: String) {
        val db = FirebaseRepository.getDatabase()
        val regRef = db.getReference("Registrations").orderByChild("eventId").equalTo(eventId)
        val userRef = db.getReference("Users")

        regRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                userList.clear()
                if (!snapshot.exists()) {
                    adapter.notifyDataSetChanged()
                    return
                }

                for (regSnapshot in snapshot.children) {
                    val studentId = regSnapshot.child("studentId").value?.toString()
                    val fullName = regSnapshot.child("fullName").value?.toString()
                    val email = regSnapshot.child("email").value?.toString()
                    val phone = regSnapshot.child("phone").value?.toString()
                    val course = regSnapshot.child("course").value?.toString()
                    val semester = regSnapshot.child("semester").value?.toString()

                    val regUser = User(
                        uid = studentId ?: "",
                        fullName = fullName,
                        email = email,
                        mobile = phone,
                        branch = course,
                        year = semester
                    )
                    val index = userList.size
                    userList.add(regUser)

                    if (!studentId.isNullOrEmpty()) {
                        userRef.child(studentId).child("profileImageUrl").get()
                            .addOnSuccessListener { imgSnap ->
                                val url = imgSnap.value?.toString()
                                if (!url.isNullOrEmpty() && index < userList.size) {
                                    userList[index].profileImageUrl = url
                                    adapter.notifyItemChanged(index)
                                }
                            }
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
