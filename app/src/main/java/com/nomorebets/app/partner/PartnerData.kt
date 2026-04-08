package com.nomorebets.app.partner

import kotlinx.serialization.Serializable

/**
 * Represents a single accountability partner stored locally on device.
 * No personal data leaves the device — only FCM tokens are exchanged
 * during the pairing handshake, then stored here.
 */
@Serializable
data class Partner(
    val id: String,           // Local UUID — never sent anywhere
    val name: String,         // Partner's chosen display name
    val fcmToken: String,     // Their device token — used to send alerts
    val addedAt: Long         // Epoch ms — for display purposes
)

/**
 * Written to Firebase Realtime DB only during the pairing handshake.
 * Auto-deleted after both sides connect. Never stored long-term.
 */
data class PairingSender(
    val fcmToken: String = "",
    val displayName: String = "",
    val timestamp: Long = 0L
)

data class PairingReceiver(
    val fcmToken: String = "",
    val displayName: String = "",
    val timestamp: Long = 0L
)

/**
 * UI state for the partner management screen.
 */
data class PartnerUiState(
    val partners: List<Partner> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,

    // Invite generation state
    val inviteLink: String? = null,
    val inviteSessionId: String? = null,
    val isWaitingForPartner: Boolean = false,   // Listening for receiver token
    val partnerJustConnected: Partner? = null,  // Triggers success animation

    // Incoming invite state (partner side)
    val incomingInviteFrom: String? = null,     // Sender's display name
    val incomingSessionId: String? = null,
    val isAccepting: Boolean = false
)