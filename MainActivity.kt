package com.example.jobportal

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.jobportal.databinding.ActivityMainBinding

/**
 * Demonstrates:
 *  - Activity Lifecycle
 *  - Android Fragments (hosts HomeFragment, AppliedFragment, ProfileFragment)
 *  - BottomNavigationView for tab switching
 *  - Starting JobNotificationService (Android Services)
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val TAG = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home    -> { loadFragment(HomeFragment());    true }
                R.id.nav_applied -> { loadFragment(AppliedFragment()); true }
                R.id.nav_profile -> { loadFragment(ProfileFragment()); true }
                else             -> false
            }
        }

        // Start the background service (Cycle-1: Android Services)
        startService(Intent(this, JobNotificationService::class.java))
    }

    private fun loadFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_right, android.R.anim.fade_out)
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    override fun onStart()   { super.onStart();   Log.d(TAG, "onStart") }
    override fun onResume()  { super.onResume();  Log.d(TAG, "onResume") }
    override fun onPause()   { super.onPause();   Log.d(TAG, "onPause") }
    override fun onStop()    { super.onStop();    Log.d(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }
}
