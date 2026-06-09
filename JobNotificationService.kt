package com.example.jobportal

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

/**
 * Demonstrates: Android Services (Cycle-1)
 *
 * This is a Started Service that runs in the background.
 * In a real app this could poll a server for new job notifications.
 * Here we just log lifecycle events to show Service behaviour.
 */
class JobNotificationService : Service() {

    private val TAG = "JobNotificationService"

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate: background job monitoring started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand: checking for new jobs…")
        // In a real app: launch a coroutine here to poll the server
        // For demo: we just log and return START_STICKY so Android restarts if killed
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null   // Not a bound service

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy: job monitoring stopped")
    }
}
