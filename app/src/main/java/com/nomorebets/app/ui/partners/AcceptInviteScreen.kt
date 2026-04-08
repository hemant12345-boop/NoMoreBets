package com.nomorebets.app.ui.partners

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nomorebets.app.partner.PartnerViewModel

private val Orange = Color(0xFFE65100)
private val OrangeSurface = Color(0xFFFFF8F0)
private val OrangeLight = Color(0xFFFFF3E0)

@Composable
fun AcceptInviteScreen(
    sessionId: String,
    onAccepted: () -> Unit,
    onDeclined: () -> Unit,
    viewModel: PartnerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var partnerName by remember { mutableStateOf("") }

    // Load sender info when screen opens
    LaunchedEffect(sessionId) {
        viewModel.handleIncomingInvite(sessionId)
    }

    // Navigate away when accepted
    LaunchedEffect(uiState.incomingInviteFrom, uiState.incomingSessionId) {
        if (uiState.incomingInviteFrom == null && uiState.incomingSessionId == null && !uiState.isLoading) {
            onAccepted()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrangeSurface),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = Orange)
                    Text(
                        text = "loading invite...",
                        fontSize = 15.sp,
                        color = Color.Gray
                    )
                }
            }

            uiState.error != null -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("❌", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = uiState.error!!,
                            fontSize = 16.sp,
                            color = Color(0xFF444444),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onDeclined,
                            colors = ButtonDefaults.buttonColors(containerColor = Orange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text("go back", color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }

            uiState.incomingInviteFrom != null -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(OrangeLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤝", fontSize = 40.sp)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "${uiState.incomingInviteFrom} wants you as their accountability partner",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A),
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "you'll be notified if they open a gambling app or uninstall NoMoreBets.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // What they'll see card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = OrangeLight)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "as their partner you'll receive alerts when:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Orange
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                listOf(
                                    "🎰  they open a gambling app",
                                    "📱  they uninstall NoMoreBets",
                                    "🏆  they hit a streak milestone"
                                ).forEach { item ->
                                    Text(
                                        text = item,
                                        fontSize = 13.sp,
                                        color = Color(0xFF5D4037),
                                        modifier = Modifier.padding(vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Name input
                        OutlinedTextField(
                            value = partnerName,
                            onValueChange = { partnerName = it },
                            label = { Text("your name (so they know it's you)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Orange,
                                focusedLabelColor = Orange
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Accept button
                        Button(
                            onClick = {
                                viewModel.acceptInvite(
                                    sessionId = uiState.incomingSessionId!!,
                                    partnerName = partnerName.ifBlank { "A friend" }
                                )
                            },
                            enabled = !uiState.isAccepting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Orange)
                        ) {
                            if (uiState.isAccepting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "✅  yes, i'll be their partner",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Decline
                        TextButton(onClick = onDeclined) {
                            Text(
                                text = "no thanks",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}