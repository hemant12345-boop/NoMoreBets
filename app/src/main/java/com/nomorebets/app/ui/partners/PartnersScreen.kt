package com.nomorebets.app.ui.partners

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nomorebets.app.partner.Partner
import com.nomorebets.app.partner.PartnerViewModel

private val Orange = Color(0xFFE65100)
private val OrangeSurface = Color(0xFFFFF8F0)
private val OrangeLight = Color(0xFFFFF3E0)

@Composable
fun PartnersScreen(
    onBack: () -> Unit,
    viewModel: PartnerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Show success dialog when partner just connected
    if (uiState.partnerJustConnected != null) {
        PartnerConnectedDialog(
            partnerName = uiState.partnerJustConnected!!.name,
            onDismiss = { viewModel.clearSuccessState() }
        )
    }

    // Show error snackbar
    if (uiState.error != null) {
        LaunchedEffect(uiState.error) {
            // error is shown inline
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrangeSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ─── Top Bar ─────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Orange
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "accountability partners",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ─── Error message ────────────────────────────────────
                if (uiState.error != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.error!!,
                                fontSize = 14.sp,
                                color = Color(0xFFC62828),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.clearError() },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = Color(0xFFC62828)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // ─── Partner count indicator ──────────────────────────
                PartnerCountCard(count = uiState.partners.size, max = 5)

                Spacer(modifier = Modifier.height(24.dp))

                // ─── Invite button / Waiting state ────────────────────
                when {
                    uiState.isWaitingForPartner -> {
                        WaitingForPartnerCard(
                            inviteLink = uiState.inviteLink ?: "",
                            onShare = { link ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "I want you to be my accountability partner on NoMoreBets.\n\nTap to connect:\n$link\n\n(You'll need the NoMoreBets app installed)"
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Invite via")
                                )
                            },
                            onCancel = { viewModel.cancelPendingInvite() }
                        )
                    }

                    uiState.partners.size < 5 -> {
                        InviteButton(
                            isLoading = uiState.isLoading,
                            onClick = { viewModel.generateInviteLink() }
                        )
                    }

                    else -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = OrangeLight)
                        ) {
                            Text(
                                text = "✅  you've reached the maximum of 5 partners",
                                modifier = Modifier.padding(16.dp),
                                fontSize = 14.sp,
                                color = Orange,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // ─── Partners list ────────────────────────────────────
                if (uiState.partners.isEmpty() && !uiState.isWaitingForPartner) {
                    EmptyPartnersHint()
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "your partners",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        uiState.partners.forEach { partner ->
                            PartnerCard(
                                partner = partner,
                                onRemove = { viewModel.removePartner(partner.id) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // ─── Privacy note ─────────────────────────────────────
                PrivacyNote()

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// ─── PARTNER COUNT CARD ───────────────────────────────────────────────────────

@Composable
fun PartnerCountCard(count: Int, max: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Partner dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(max) { index ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (index < count) Orange else Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < count) {
                            Text("👤", fontSize = 14.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$count / $max",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Orange
            )
        }
    }
}

// ─── INVITE BUTTON ────────────────────────────────────────────────────────────

@Composable
fun InviteButton(isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange),
        enabled = !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = "➕  invite a partner",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ─── WAITING FOR PARTNER CARD ─────────────────────────────────────────────────

@Composable
fun WaitingForPartnerCard(
    inviteLink: String,
    onShare: (String) -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated waiting indicator
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = Orange,
                strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "waiting for your partner...",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "share the link below with someone you trust. they'll tap it to connect.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Link box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(OrangeLight)
                    .padding(12.dp)
            ) {
                Text(
                    text = inviteLink,
                    fontSize = 13.sp,
                    color = Orange,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Share button
            Button(
                onClick = { onShare(inviteLink) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text(
                    text = "📤  share invite link",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cancel
            TextButton(onClick = onCancel) {
                Text(
                    text = "cancel",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

// ─── PARTNER CARD ─────────────────────────────────────────────────────────────

@Composable
fun PartnerCard(partner: Partner, onRemove: () -> Unit) {
    var showConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(OrangeLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Orange,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = partner.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = "watching over you 👀",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            if (showConfirm) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showConfirm = false }) {
                        Text("keep", color = Color.Gray, fontSize = 13.sp)
                    }
                    TextButton(onClick = onRemove) {
                        Text("remove", color = Color(0xFFC62828), fontSize = 13.sp)
                    }
                }
            } else {
                IconButton(
                    onClick = { showConfirm = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Remove partner",
                        tint = Color(0xFFBBBBBB),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ─── EMPTY STATE ──────────────────────────────────────────────────────────────

@Composable
fun EmptyPartnersHint() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("👥", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "no partners yet",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "invite someone you trust — a friend, family member, or sponsor. they'll be notified if you slip.",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

// ─── PRIVACY NOTE ─────────────────────────────────────────────────────────────

@Composable
fun PrivacyNote() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = OrangeLight)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text("🔒", fontSize = 16.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "100% private. partner connections use anonymous device tokens only. no names, emails or phone numbers are stored on any server.",
                fontSize = 13.sp,
                color = Color(0xFF5D4037),
                lineHeight = 20.sp
            )
        }
    }
}

// ─── PARTNER CONNECTED DIALOG ─────────────────────────────────────────────────

@Composable
fun PartnerConnectedDialog(partnerName: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🤝", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$partnerName is now watching over you",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Orange,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "they'll be alerted if a gambling app is opened or if you uninstall NoMoreBets.",
                    fontSize = 15.sp,
                    color = Color(0xFF444444),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange)
                ) {
                    Text("let's go 💪", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}