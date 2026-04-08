package com.nomorebets.app.partner

import android.net.Uri
import java.security.SecureRandom

/**
 * Handles generation and parsing of partner invite deep links.
 *
 * Link format: nomorebets://invite?s={sessionId}
 *
 * The session ID is a short random code used to look up the pairing
 * handshake in Firebase. It contains NO personal data — just a random
 * key to find the ephemeral FCM token exchange record.
 *
 * Example link: nomorebets://invite?s=X7K2P9
 */
object InviteLinkUtils {

    private const val SCHEME = "nomorebets"
    private const val HOST = "invite"
    private const val PARAM_SESSION = "s"

    // Session IDs are 8 uppercase alphanumeric chars — short enough to
    // share verbally, long enough that guessing is practically impossible.
    private const val SESSION_ID_LENGTH = 8
    private val SESSION_CHARS = ('A'..'Z') + ('0'..'9')

    /**
     * Generates a cryptographically random session ID.
     * Used as the key for the Firebase pairing record.
     */
    fun generateSessionId(): String {
        val random = SecureRandom()
        return (1..SESSION_ID_LENGTH)
            .map { SESSION_CHARS[random.nextInt(SESSION_CHARS.size)] }
            .joinToString("")
    }

    /**
     * Builds the shareable invite link from a session ID.
     * This is what gets sent via WhatsApp / SMS.
     */
    fun buildInviteLink(sessionId: String): String {
        return Uri.Builder()
            .scheme(SCHEME)
            .authority(HOST)
            .appendQueryParameter(PARAM_SESSION, sessionId)
            .build()
            .toString()
    }

    /**
     * Parses an incoming deep link URI and extracts the session ID.
     * Returns null if the URI is not a valid NoMoreBets invite link.
     *
     * Called from MainActivity when the app is opened via a deep link.
     */
    fun parseSessionId(uri: Uri?): String? {
        if (uri == null) return null
        if (uri.scheme != SCHEME) return null
        if (uri.host != HOST) return null
        return uri.getQueryParameter(PARAM_SESSION)
            ?.takeIf { it.isNotBlank() }
    }

    /**
     * Builds a human-readable share message for WhatsApp / SMS.
     * The link is embedded in friendly copy so the partner knows
     * what they're being invited to.
     */
    fun buildShareMessage(userName: String, inviteLink: String): String {
        return """
            $userName wants you to be their accountability partner on NoMoreBets.
            
            Tap the link below to connect:
            $inviteLink
            
            (You'll need the NoMoreBets app installed)
        """.trimIndent()
    }
}