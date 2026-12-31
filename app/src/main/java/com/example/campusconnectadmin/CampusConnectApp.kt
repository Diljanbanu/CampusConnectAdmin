package com.example.campusconnectadmin

import android.app.Application

class CampusConnectApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Cloudinary initialization removed as per requirement to use Firestore Base64 strings.
    }
}