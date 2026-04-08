package com.nomorebets.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val USER_NAME = stringPreferencesKey("user_name")
        val GAMBLING_TYPE = stringPreferencesKey("gambling_type")
        val STREAK_START_DATE = longPreferencesKey("streak_start_date")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val PARTNER_TOKENS = stringPreferencesKey("partner_tokens")
        val TRIAL_START_DATE = longPreferencesKey("trial_start_date")
        val IS_SUBSCRIBED = booleanPreferencesKey("is_subscribed")
        val SUBSCRIPTION_TYPE = stringPreferencesKey("subscription_type")
    }

    // Onboarding
    val isOnboardingComplete: Flow<Boolean> = context.dataStore.data
        .map { it[ONBOARDING_COMPLETE] ?: false }

    val userName: Flow<String> = context.dataStore.data
        .map { it[USER_NAME] ?: "" }

    val gamblingType: Flow<String> = context.dataStore.data
        .map { it[GAMBLING_TYPE] ?: "" }

    // Streak
    val streakStartDate: Flow<Long> = context.dataStore.data
        .map { it[STREAK_START_DATE] ?: 0L }

    // FCM & Partners
    val fcmToken: Flow<String> = context.dataStore.data
        .map { it[FCM_TOKEN] ?: "" }

    val partnerTokens: Flow<String> = context.dataStore.data
        .map { it[PARTNER_TOKENS] ?: "" }

    // Subscription
    val trialStartDate: Flow<Long> = context.dataStore.data
        .map { it[TRIAL_START_DATE] ?: 0L }

    val isSubscribed: Flow<Boolean> = context.dataStore.data
        .map { it[IS_SUBSCRIBED] ?: false }

    val subscriptionType: Flow<String> = context.dataStore.data
        .map { it[SUBSCRIPTION_TYPE] ?: "" }

    // Setters
    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun setGamblingType(type: String) {
        context.dataStore.edit { it[GAMBLING_TYPE] = type }
    }

    suspend fun setStreakStartDate(date: Long) {
        context.dataStore.edit { it[STREAK_START_DATE] = date }
    }

    suspend fun setFcmToken(token: String) {
        context.dataStore.edit { it[FCM_TOKEN] = token }
    }

    suspend fun setPartnerTokens(tokens: String) {
        context.dataStore.edit { it[PARTNER_TOKENS] = tokens }
    }

    suspend fun setTrialStartDate(date: Long) {
        context.dataStore.edit { it[TRIAL_START_DATE] = date }
    }

    suspend fun setSubscribed(subscribed: Boolean) {
        context.dataStore.edit { it[IS_SUBSCRIBED] = subscribed }
    }

    suspend fun setSubscriptionType(type: String) {
        context.dataStore.edit { it[SUBSCRIPTION_TYPE] = type }
    }

    suspend fun resetStreak() {
        context.dataStore.edit { it[STREAK_START_DATE] = System.currentTimeMillis() }
    }

    suspend fun getUserName(): String {
        return context.dataStore.data.map { it[USER_NAME] ?: "" }.first()
    }
}