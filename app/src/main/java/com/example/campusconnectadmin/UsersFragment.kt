package com.example.campusconnectadmin

import android.os.Bundle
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

class UsersFragment : Fragment() {

    private val list = mutableListOf<User>()
    private lateinit var adapter: UserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_users, container, false)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerUsers)
        val btnProfile = view.findViewById<ImageView>(R.id.btnProfile)

        btnProfile?.setOnClickListener {
            (activity as? MainActivity)?.openProfile()
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = UserAdapter(list)
        recycler.adapter = adapter

        val db = FirebaseRepository.getReference("Users")

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return
                list.clear()
                for (data in snapshot.children) {
                    val user = data.getValue(User::class.java)
                    user?.let {
                        if (it.uid.isNullOrEmpty()) it.uid = data.key
                        list.add(it)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        return view
    }
}
