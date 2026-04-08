package com.nomorebets.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nomorebets.app.data.UserPreferences
import com.nomorebets.app.partner.InviteLinkUtils
import com.nomorebets.app.service.GamblingDetectionService
import com.nomorebets.app.service.HeartbeatService
import com.nomorebets.app.ui.theme.NoMoreBetsTheme
import com.nomorebets.app.ui.onboarding.OnboardingScreen
import com.nomorebets.app.ui.home.HomeScreen
import com.nomorebets.app.ui.sos.SosScreen
import com.nomorebets.app.ui.partners.PartnersScreen
import com.nomorebets.app.ui.partners.AcceptInviteScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = UserPreferences(this)
        val isOnboardingComplete = runBlocking { prefs.isOnboardingComplete.first() }

        // Check if app was opened via a deep link
        val incomingSessionId = InviteLinkUtils.parseSessionId(intent?.data)

        setContent {
            NoMoreBetsTheme {
                val navController = rememberNavController()

                val startDestination = when {
                    incomingSessionId != null -> "accept_invite/${incomingSessionId}"
                    isOnboardingComplete -> "home"
                    else -> "onboarding"
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable("onboarding") {
                        OnboardingScreen(
                            onComplete = {
                                navController.navigate("home") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            onSosClick = { navController.navigate("sos") },
                            onPartnersClick = { navController.navigate("partners") }
                        )
                    }
                    composable("sos") {
                        SosScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("partners") {
                        PartnersScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("accept_invite/{sessionId}") { backStackEntry ->
                        val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
                        AcceptInviteScreen(
                            sessionId = sessionId,
                            onAccepted = {
                                navController.navigate("home") {
                                    popUpTo("accept_invite/{sessionId}") { inclusive = true }
                                }
                            },
                            onDeclined = {
                                navController.navigate("home") {
                                    popUpTo("accept_invite/{sessionId}") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Start background services
        startForegroundService(Intent(this, GamblingDetectionService::class.java))
        startForegroundService(Intent(this, HeartbeatService::class.java))
    }
}