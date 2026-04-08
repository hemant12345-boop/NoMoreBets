package com.nomorebets.app.partner

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class PairingManager {

    private val db = FirebaseDatabase.getInstance(
        "https://nomorebets-98475-default-rtdb.asia-southeast1.firebasedatabase.app"
    )
    private val pairingsRef = db.getReference("pairings").also {
        it.keepSynced(true)
    }

    suspend fun startPairingSession(
        sessionId: String,
        myFcmToken: String,
        myName: String
    ) {
        val senderData = mapOf(
            "fcmToken" to myFcmToken,
            "displayName" to myName,
            "timestamp" to System.currentTimeMillis()
        )
        withTimeout(8_000L) {
            pairingsRef
                .child(sessionId)
                .child("sender")
                .setValue(senderData)
                .await()
        }
    }

    fun listenForPartnerAccept(sessionId: String): Flow<PairingReceiver?> = callbackFlow {
        val receiverRef = pairingsRef.child(sessionId).child("receiver")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    trySend(null)
                    return
                }
                val receiver = PairingReceiver(
                    fcmToken = snapshot.child("fcmToken").getValue(String::class.java) ?: "",
                    displayName = snapshot.child("displayName").getValue(String::class.java) ?: "",
                    timestamp = snapshot.child("timestamp").getValue(Long::class.java) ?: 0L
                )
                if (receiver.fcmToken.isNotBlank()) {
                    trySend(receiver)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(null)
            }
        }

        receiverRef.addValueEventListener(listener)
        awaitClose { receiverRef.removeEventListener(listener) }
    }

    suspend fun deleteSession(sessionId: String) {
        withTimeout(8_000L) {
            pairingsRef.child(sessionId).removeValue().await()
        }
    }

    suspend fun readSenderInfo(sessionId: String): PairingSender? {
        val snapshot = withTimeout(8_000L) {
            pairingsRef
                .child(sessionId)
                .child("sender")
                .get()
                .await()
        }

        if (!snapshot.exists()) return null

        val fcmToken = snapshot.child("fcmToken").getValue(String::class.java) ?: return null
        val displayName = snapshot.child("displayName").getValue(String::class.java) ?: ""
        val timestamp = snapshot.child("timestamp").getValue(Long::class.java) ?: 0L

        val ageMs = System.currentTimeMillis() - timestamp
        if (ageMs > 24 * 60 * 60 * 1000L) return null

        return PairingSender(
            fcmToken = fcmToken,
            displayName = displayName,
            timestamp = timestamp
        )
    }

    suspend fun acceptInvite(
        sessionId: String,
        myFcmToken: String,
        myName: String
    ) {
        val receiverData = mapOf(
            "fcmToken" to myFcmToken,
            "displayName" to myName,
            "timestamp" to System.currentTimeMillis()
        )
        withTimeout(8_000L) {
            pairingsRef
                .child(sessionId)
                .child("receiver")
                .setValue(receiverData)
                .await()
        }
    }
}