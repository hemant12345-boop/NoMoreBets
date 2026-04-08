package com.nomorebets.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nomorebets.app.MainActivity
import com.nomorebets.app.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoMoreBetsMessagingService : FirebaseMessagingService() {

    private val db = FirebaseDatabase.getInstance()
    private var alertListener: ValueEventListener? = null
    private var listeningSince = System.currentTimeMillis()

    override fun onCreate() {
        super.onCreate()
        startListeningForAlerts()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopListeningForAlerts()
    }

    /**
     * Starts listening on Firebase for incoming alerts sent to this device's FCM token.
     * When a partner writes an alert to alerts/{myToken}/latest, we show a notification.
     */
    private fun startListeningForAlerts() {
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = UserPreferences(applicationContext)
            val myToken = prefs.fcmToken.first().ifEmpty { return@launch }
            val sanitizedToken = sanitizeToken(myToken)

            val alertRef = db.getReference("alerts")
                .child(sanitizedToken)
                .child("latest")

            alertListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) return

                    val timestamp = snapshot.child("timestamp")
                        .getValue(Long::class.java) ?: 0L

                    // Only show alerts that arrived after we started listening
                    // This prevents re-showing old alerts on restart
                    if (timestamp < listeningSince) return

                    val title = snapshot.child("title")
                        .getValue(String::class.java) ?: "NoMoreBets"
                    val body = snapshot.child("body")
                        .getValue(String::class.java) ?: ""

                    if (title.isNotBlank() && body.isNotBlank()) {
                        showNotification(title, body)
                        // Delete alert after showing so it doesn't re-trigger
                        alertRef.removeValue()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    android.util.Log.e("MessagingService", "Alert listener cancelled: ${error.message}")
                }
            }

            alertRef.addValueEventListener(alertListener!!)
        }
    }

    private fun stopListeningForAlerts() {
        alertListener?.let {
            CoroutineScope(Dispatchers.IO).launch {
                val prefs = UserPreferences(applicationContext)
                val myToken = prefs.fcmToken.first().ifEmpty { return@launch }
                val sanitizedToken = sanitizeToken(myToken)
                db.getReference("alerts")
                    .child(sanitizedToken)
                    .child("latest")
                    .removeEventListener(it)
            }
        }
    }

    // ─── FCM token refresh ────────────────────────────────────────────────────

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = UserPreferences(applicationContext)
            prefs.setFcmToken(token)
            // Restart listener with new token
            stopListeningForAlerts()
            listeningSince = System.currentTimeMillis()
            startListeningForAlerts()
        }
    }

    // ─── FCM push notifications (fallback for when app is in background) ──────

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "NoMoreBets"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        if (body.isNotBlank()) showNotification(title, body)
    }

    // ─── Show local notification ──────────────────────────────────────────────

    private fun showNotification(title: String, body: String) {
        val channelId = "partner_alerts"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            channelId,
            "Partner Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts from your accountability partners"
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun sanitizeToken(token: String): String {
        return token
            .replace(".", "_")
            .replace("#", "_")
            .replace("$", "_")
            .replace("[", "_")
            .replace("]", "_")
    }
}