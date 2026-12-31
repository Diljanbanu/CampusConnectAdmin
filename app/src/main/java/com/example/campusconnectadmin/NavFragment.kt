package com.example.campusconnectadmin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class NavFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_nav, container, false)
        val bottomNavigation = view.findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment? = when (item.itemId) {
                R.id.nav_dashboard -> DashboardFragment()
                R.id.nav_users -> UsersFragment()
                R.id.nav_skills -> SkillsFragment()
                R.id.nav_ideas -> IdeasFragment()
                R.id.nav_events -> EventsFragment()
                else -> null
            }
            
            fragment?.let { selectedFragment: Fragment ->
                (activity as? MainActivity)?.loadFragment(selectedFragment)
            }
            true
        }

        return view
    }
}