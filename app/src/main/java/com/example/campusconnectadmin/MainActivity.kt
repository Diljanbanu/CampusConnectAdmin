package com.example.campusconnectadmin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)

        if (savedInstanceState == null) {
            // Load the unified navigation fragment
            supportFragmentManager.beginTransaction()
                .replace(R.id.main_nav_host, MainNavigationFragment())
                .commit()
        }

        setupDrawer()
    }

    private fun setupDrawer() {
        navigationView.setNavigationItemSelectedListener { item ->
            // Side nav actions
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    fun openDrawer() {
        drawerLayout.openDrawer(GravityCompat.START)
    }

    fun openProfile() {
        val navFragment = supportFragmentManager.findFragmentById(R.id.main_nav_host) as? MainNavigationFragment
        navFragment?.loadContentFragment(SettingsFragment(), "Settings")
    }

    fun loadFragment(fragment: Fragment) {
        val navFragment = supportFragmentManager.findFragmentById(R.id.main_nav_host) as? MainNavigationFragment
        if (navFragment != null) {
            // If using MainNavigationFragment, route through it
            val title = when (fragment) {
                is DashboardFragment -> "CampusConnect"
                is UsersFragment -> "Students"
                is SkillsFragment -> "Skills"
                is IdeasFragment -> "Startup Ideas"
                is EventsFragment -> "Events"
                is SettingsFragment -> "Settings"
                else -> "CampusConnect"
            }
            navFragment.loadContentFragment(fragment, title)
        } else {
            // Fallback for direct loading
            supportFragmentManager.beginTransaction()
                .replace(R.id.main_nav_host, fragment)
                .commit()
        }
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}