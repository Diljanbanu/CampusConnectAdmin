package com.example.campusconnectadmin

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.campusconnectadmin.model.FirebaseRepository
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SkillsFragment : Fragment() {

    private val list = mutableListOf<Skill>()
    private lateinit var adapter: SkillAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_skills, container, false)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerSkills)
        val btnProfile = view.findViewById<ImageView>(R.id.btnProfile)

        btnProfile?.setOnClickListener {
            (activity as? MainActivity)?.openProfile()
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = SkillAdapter(list)
        recycler.adapter = adapter

        val db = FirebaseRepository.getReference("Skills")
        val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return

                try {
                    list.clear()
                    for (data in snapshot.children) {
                        val rawTimestamp = data.child("timestamp").value
                        val formattedTime = when (rawTimestamp) {
                            is Long -> dateFormat.format(Date(rawTimestamp))
                            is Number -> dateFormat.format(Date(rawTimestamp.toLong()))
                            is String -> rawTimestamp.ifEmpty { "Recently" }
                            else -> "Recently"
                        }

                        val skill = Skill(
                            skillId = data.key,
                            name = data.child("skillName").value?.toString()
                                ?: data.child("skill").value?.toString()
                                ?: data.child("name").value?.toString()
                                ?: data.child("title").value?.toString()
                                ?: "No Name",
                            category = data.child("category").value?.toString() ?: "Offering",
                            studentName = data.child("studentName").value?.toString()
                                ?: data.child("userName").value?.toString()
                                ?: "Anonymous",
                            timestamp = formattedTime,
                            studentId = data.child("studentId").value?.toString() ?: "",
                            status = data.child("status").value?.toString() ?: "pending"
                        )
                        list.add(skill)
                    }
                    list.reverse()
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    Log.e("SkillsFragment", "Error mapping data: ${e.message}")
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        return view
    }
}
