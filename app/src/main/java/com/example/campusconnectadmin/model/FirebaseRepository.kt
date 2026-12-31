package com.example.campusconnectadmin.model

import com.google.firebase.database.*

/**
 * Single source of truth for Firebase Realtime Database access in CampusConnect Admin.
 * Uses the same Firebase project (campusconnectdb) and node names as the Student app.
 */
class FirebaseRepository {

    companion object {
        const val DATABASE_URL = "https://campusconnectdb-default-rtdb.firebaseio.com/"

        fun getDatabase(): FirebaseDatabase = FirebaseDatabase.getInstance(DATABASE_URL)

        fun getReference(node: String): DatabaseReference = getDatabase().getReference(node)
    }

    private val database: DatabaseReference = getDatabase().reference

    fun getDashboardCounts(listener: ValueEventListener) {
        database.addValueEventListener(listener)
    }

    fun getEventsRef(): DatabaseReference = database.child("Events")

    fun getSkillsRef(): DatabaseReference = database.child("Skills")

    fun getIdeasRef(): DatabaseReference = database.child("Ideas")

    fun getUsersRef(): DatabaseReference = database.child("Users")

    fun getRegistrationsRef(): DatabaseReference = database.child("Registrations")

    fun getNotificationsRef(): DatabaseReference = database.child("Notifications")

    fun updateStatus(node: String, id: String, status: String, onComplete: (Boolean) -> Unit) {
        database.child(node).child(id).child("status").setValue(status)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun deleteRecord(node: String, id: String, onComplete: (Boolean) -> Unit) {
        database.child(node).child(id).removeValue()
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }
}
