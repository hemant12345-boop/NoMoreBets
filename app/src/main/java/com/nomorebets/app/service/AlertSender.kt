package com.nomorebets.app.service

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.nomorebets.app.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object AlertSender {

    private val db = FirebaseDatabase.getInstance()

    fun sendGamblingAlert(context: Context, userName: String, partnerTokensJson: String) {
        val tokens = parseTokens(partnerTokensJson)
        tokens.forEach { token ->
            writeAlert(
                partnerToken = token,
                type = "gambling",
                title = "⚠️ Gambling Alert",
                body = "$userName just opened a gambling app"
            )
        }
    }

    fun sendUninstallAlert(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = UserPreferences(context)
            val userName = prefs.userName.first().ifEmpty { "Your friend" }
            val partnerTokens = prefs.partnerTokens.first()
            val tokens = parseTokens(partnerTokens)
            tokens.forEach { token ->
                writeAlert(
                    partnerToken = token,
                    type = "uninstall",
                    title = "🚨 Uninstall Alert",
                    body = "$userName may be uninstalling NoMoreBets"
                )
            }
        }
    }

    fun sendMilestoneAlert(context: Context, userName: String, partnerTokensJson: String, days: Int) {
        val tokens = parseTokens(partnerTokensJson)
        tokens.forEach { token ->
            writeAlert(
                partnerToken = token,
                type = "milestone",
                title = "🎉 Milestone Reached!",
                body = "$userName just hit $days days gambling-free!"
            )
        }
    }

    fun sendSOSAlert(context: Context, userName: String, partnerTokensJson: String) {
        val tokens = parseTokens(partnerTokensJson)
        tokens.forEach { token ->
            writeAlert(
                partnerToken = token,
                type = "sos",
                title = "🆘 SOS Alert",
                body = "$userName needs support right now"
            )
        }
    }

    private fun writeAlert(partnerToken: String, type: String, title: String, body: String) {
        val sanitizedToken = sanitizeToken(partnerToken)
        val alertData = mapOf(
            "type" to type,
            "title" to title,
            "body" to body,
            "timestamp" to System.currentTimeMillis()
        )
        db.getReference("alerts")
            .child(sanitizedToken)
            .child("latest")
            .setValue(alertData)
            .addOnFailureListener { e ->
                android.util.Log.e("AlertSender", "Failed to write alert: ${e.message}")
            }
    }

    private fun sanitizeToken(token: String): String {
        return token
            .replace(".", "_")
            .replace("#", "_")
            .replace("$", "_")
            .replace("[", "_")
            .replace("]", "_")
    }

    private fun parseTokens(json: String): List<String> {
        if (json.isEmpty()) return emptyList()
        return json.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}