package com.nomorebets.app.partner

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.partnerDataStore by preferencesDataStore(name = "partners")

/**
 * Stores and retrieves the list of accountability partners locally using DataStore.
 * Nothing here ever leaves the device. Partner FCM tokens are stored in plain text
 * in the app's private data — they are not sensitive personal data, just anonymous
 * device addresses.
 *
 * Max 5 partners enforced at this layer.
 */
@Singleton
class PartnerRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val PARTNERS_KEY = stringPreferencesKey("partners_json")
        const val MAX_PARTNERS = 5
    }

    private val json = Json { ignoreUnknownKeys = true }

    /** Emits the current partner list, updating on every change. */
    val partners: Flow<List<Partner>> = context.partnerDataStore.data.map { prefs ->
        val raw = prefs[PARTNERS_KEY] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<Partner>>(raw) }.getOrElse { emptyList() }
    }

    /**
     * Adds a new partner. Returns false if the partner limit has been reached
     * or if this FCM token is already in the list.
     */
    suspend fun addPartner(name: String, fcmToken: String): Boolean {
        var added = false
        context.partnerDataStore.edit { prefs ->
            val current = decode(prefs[PARTNERS_KEY])

            // Reject duplicates and enforce limit
            if (current.size >= MAX_PARTNERS) return@edit
            if (current.any { it.fcmToken == fcmToken }) return@edit

            val updated = current + Partner(
                id = UUID.randomUUID().toString(),
                name = name,
                fcmToken = fcmToken,
                addedAt = System.currentTimeMillis()
            )
            prefs[PARTNERS_KEY] = json.encodeToString(updated)
            added = true
        }
        return added
    }

    /**
     * Removes a partner by their local ID.
     */
    suspend fun removePartner(partnerId: String) {
        context.partnerDataStore.edit { prefs ->
            val current = decode(prefs[PARTNERS_KEY])
            prefs[PARTNERS_KEY] = json.encodeToString(
                current.filter { it.id != partnerId }
            )
        }
    }

    /**
     * Returns a one-shot snapshot of all partner FCM tokens.
     * Used by the alert system to know who to notify.
     */
    suspend fun getPartnerTokens(): List<String> {
        var tokens = emptyList<String>()
        context.partnerDataStore.data.map { prefs ->
            decode(prefs[PARTNERS_KEY]).map { it.fcmToken }
        }.collect {
            tokens = it
            // collect only the first emission for a one-shot read
            return@collect
        }
        return tokens
    }

    private fun decode(raw: String?): List<Partner> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<Partner>>(raw)
        }.getOrElse { emptyList() }
    }
}