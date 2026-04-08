package com.nomorebets.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.database.FirebaseDatabase
import com.nomorebets.app.data.UserPreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

class HeartbeatService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        const val CHANNEL_ID = "heartbeat_channel"
        const val NOTIFICATION_ID = 2
        const val HEARTBEAT_INTERVAL = 12 * 60 * 60 * 1000L // 12 hours in ms
        const val STALE_THRESHOLD = 24 * 60 * 60 * 1000L   // 24 hours in ms
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        startHeartbeat()
    }

    private fun startHeartbeat() {
        serviceScope.launch {
            while (isActive) {
                sendHeartbeat()
                checkPartnersHeartbeat()
                delay(HEARTBEAT_INTERVAL)
            }
        }
    }

    private suspend fun sendHeartbeat() {
        try {
            val prefs = UserPreferences(applicationContext)
            val token = prefs.fcmToken.first().ifEmpty { return }
            val userName = prefs.userName.first()

            val db = FirebaseDatabase.getInstance()
            val ref = db.getReference("heartbeats").child(sanitizeToken(token))
            ref.setValue(
                mapOf(
                    "lastSeen" to System.currentTimeMillis(),
                    "userName" to userName,
                    "active" to true
                )
            ).await()
        } catch (e: Exception) {
            android.util.Log.e("HeartbeatService", "Failed to send heartbeat: ${e.message}")
        }
    }

    private suspend fun checkPartnersHeartbeat() {
        try {
            val prefs = UserPreferences(applicationContext)
            val partnerTokens = prefs.partnerTokens.first()
            val userName = prefs.userName.first()

            if (partnerTokens.isEmpty()) return

            val tokens = partnerTokens.split(",").filter { it.isNotBlank() }
            val db = FirebaseDatabase.getInstance()
            val now = System.currentTimeMillis()

            tokens.forEach { token ->
                val ref = db.getReference("heartbeats").child(sanitizeToken(token))
                val snapshot = ref.get().await()

                if (snapshot.exists()) {
                    val lastSeen = snapshot.child("lastSeen").getValue(Long::class.java) ?: 0L
                    val partnerName = snapshot.child("userName").getValue(String::class.java) ?: "Your partner"

                    if (now - lastSeen > STALE_THRESHOLD) {
                        // Partner hasn't been active for 24 hours — alert user
                        showLocalNotification(
                            title = "⚠️ Partner inactive",
                            body = "$partnerName hasn't opened NoMoreBets in over 24 hours"
                        )
                    }
                } else {
                    // No heartbeat found — partner may have uninstalled
                    showLocalNotification(
                        title = "🚨 Partner may have uninstalled",
                        body = "One of your accountability partners may have removed NoMoreBets"
                    )
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("HeartbeatService", "Failed to check partners: ${e.message}")
        }
    }

    private fun showLocalNotification(title: String, body: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(this, "partner_alerts")
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun sanitizeToken(token: String): String {
        return token.replace(".", "_")
            .replace("#", "_")
            .replace("$", "_")
            .replace("[", "_")
            .replace("]", "_")
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Heartbeat",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Keeps NoMoreBets running in the background" }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("NoMoreBets")
        .setContentText("Monitoring active")
        .setSmallIcon(android.R.drawable.ic_lock_lock)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}