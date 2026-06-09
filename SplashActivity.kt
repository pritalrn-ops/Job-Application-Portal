package com.example.jobportal

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.jobportal.databinding.ActivitySplashBinding

/**
 * Demonstrates:
 *  - Android Activity Life Cycle (all callbacks logged)
 *  - Android Animation (fade_in on the whole layout)
 *  - Custom Canvas drawing (CustomCanvasView)
 *  - Explicit Intent to navigate to MainActivity
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val TAG = "SplashActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")          // Activity Lifecycle log

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animation: fade_in on the entire splash layout
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.splashLayout.startAnimation(fadeIn)

        // Explicit Intent: navigate to MainActivity after 2 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            // slide_in_right transition on the new activity
            overridePendingTransition(R.anim.slide_in_right, android.R.anim.fade_out)
            finish()
        }, 2500)
    }

    override fun onStart()   { super.onStart();   Log.d(TAG, "onStart called") }
    override fun onResume()  { super.onResume();  Log.d(TAG, "onResume called") }
    override fun onPause()   { super.onPause();   Log.d(TAG, "onPause called") }
    override fun onStop()    { super.onStop();    Log.d(TAG, "onStop called") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy called") }
}
