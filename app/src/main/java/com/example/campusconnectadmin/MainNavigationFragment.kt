package com.example.campusconnectadmin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainNavigationFragment : Fragment() {

    private lateinit var toolbar: Toolbar
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var btnProfile: ImageView
    private lateinit var toolbarTitle: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_main_navigation, container, false)

        toolbar = view.findViewById(R.id.global_toolbar)
        bottomNavigation = view.findViewById(R.id.bottom_navigation)
        btnProfile = view.findViewById(R.id.btn_toolbar_profile)
        toolbarTitle = view.findViewById(R.id.toolbar_title)

        // Hamburger Click - Open Drawer in Activity
        toolbar.setNavigationOnClickListener {
            (activity as? MainActivity)?.openDrawer()
        }

        // Profile Click - Global
        btnProfile.setOnClickListener {
            loadContentFragment(SettingsFragment(), "Settings")
            clearBottomNavSelection()
        }

        // Bottom Nav Item Selection
        bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment
            val title: String
            when (item.itemId) {
                R.id.nav_dashboard -> { fragment = DashboardFragment(); title = "CampusConnect" }
                R.id.nav_users -> { fragment = UsersFragment(); title = "Students" }
                R.id.nav_skills -> { fragment = SkillsFragment(); title = "Skills" }
                R.id.nav_ideas -> { fragment = IdeasFragment(); title = "Startup Ideas" }
                R.id.nav_events -> { fragment = EventsFragment(); title = "Events" }
                else -> { fragment = DashboardFragment(); title = "CampusConnect" }
            }
            loadContentFragment(fragment, title)
            true
        }

        // Default Fragment
        if (savedInstanceState == null) {
            loadContentFragment(DashboardFragment(), "CampusConnect")
        }

        return view
    }

    fun loadContentFragment(fragment: Fragment, title: String) {
        toolbarTitle.text = title
        childFragmentManager.beginTransaction()
            .replace(R.id.content_frame, fragment)
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .commit()
    }

    private fun clearBottomNavSelection() {
        bottomNavigation.menu.setGroupCheckable(0, true, false)
        for (i in 0 until bottomNavigation.menu.size()) {
            bottomNavigation.menu.getItem(i).isChecked = false
        }
        bottomNavigation.menu.setGroupCheckable(0, true, true)
    }
}