package com.nomorebets.app.ui.sos

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nomorebets.app.data.UserPreferences
import com.nomorebets.app.service.AlertSender
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val Orange = Color(0xFFE65100)

@Composable
fun SosScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    var tab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val userName = prefs.userName.first()
        val tokens = prefs.partnerTokens.first()
        AlertSender.sendSOSAlert(context, userName, tokens)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F0))
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFC62828))
                .padding(16.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text("←", fontSize = 24.sp, color = Color.White)
            }
            Text(
                text = "🆘 SOS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("breathe", "ground", "quotes").forEachIndexed { index, label ->
                FilterChip(
                    selected = tab == index,
                    onClick = { tab = index },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Orange,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Content
        when (tab) {
            0 -> BreathingTab()
            1 -> GroundingTab()
            2 -> QuotesTab()
        }

        // Call partner button
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = {
                scope.launch {
                    val userName = prefs.userName.first()
                    val tokens = prefs.partnerTokens.first()
                    AlertSender.sendSOSAlert(context, userName, tokens)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text("📲 alert my partners now", fontSize = 16.sp, color = Color.White)
        }
    }
}

// ─── BREATHING TAB ────────────────────────────────────────
@Composable
fun BreathingTab() {
    var phase by remember { mutableStateOf("breathe in") }
    var count by remember { mutableIntStateOf(4) }
    var running by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(running) {
        if (running) {
            val phases = listOf(
                "breathe in" to 4,
                "hold" to 7,
                "breathe out" to 8
            )
            while (running) {
                for ((p, duration) in phases) {
                    phase = p
                    for (i in duration downTo 1) {
                        count = i
                        kotlinx.coroutines.delay(1000)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "4-7-8 breathing",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Text(
            "this technique calms your nervous system in under 2 minutes",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Breathing circle
        Box(
            modifier = Modifier
                .size((180 * if (running) scale else 1f).dp)
                .background(
                    if (running) Orange.copy(alpha = 0.15f) else Color(0xFFE0E0E0),
                    shape = androidx.compose.foundation.shape.CircleShape
                )
                .border(3.dp, if (running) Orange else Color(0xFFBDBDBD),
                    shape = androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (running) phase else "tap start",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (running) Orange else Color.Gray,
                    textAlign = TextAlign.Center
                )
                if (running) {
                    Text(
                        text = "$count",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Orange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { running = !running },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (running) Color(0xFF444444) else Orange
            ),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                if (running) "stop" else "start breathing",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}

// ─── GROUNDING TAB ────────────────────────────────────────
@Composable
fun GroundingTab() {
    val steps = listOf(
        "5 things" to "Look around and name 5 things you can SEE right now.",
        "4 things" to "Touch 4 things around you. Notice the texture.",
        "3 things" to "Listen carefully. Name 3 things you can HEAR.",
        "2 things" to "Name 2 things you can SMELL right now.",
        "1 thing" to "What's one thing you can TASTE right now?"
    )

    var currentStep by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "5-4-3-2-1 grounding",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Text(
            "bring yourself back to the present moment",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = steps[currentStep].first,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Orange
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = steps[currentStep].second,
                    fontSize = 17.sp,
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Step dots
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            steps.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            if (index <= currentStep) Orange else Color(0xFFE0E0E0),
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (currentStep < steps.size - 1) {
            Button(
                onClick = { currentStep++ },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text("next →", color = Color.White, fontSize = 16.sp)
            }
        } else {
            Button(
                onClick = { currentStep = 0 },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("done ✓", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}

// ─── QUOTES TAB ───────────────────────────────────────────
@Composable
fun QuotesTab() {
    val quotes = listOf(
        "Every moment you don't gamble is a moment you're winning.",
        "The urge will pass. It always does. Give it 10 minutes.",
        "You are stronger than the bet. You always were.",
        "One day at a time. That's all it takes.",
        "The house always wins — except when you walk away.",
        "Your family is worth more than any jackpot.",
        "Recovery is not a straight line. Keep going anyway.",
        "The best bet you ever made was on yourself.",
        "This urge is not you. It's just a wave. Let it pass.",
        "Every day clean is a day you won.",
        "You didn't come this far to only come this far.",
        "The pain of discipline is nothing compared to the pain of regret."
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        quotes.forEach { quote ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Text(
                    text = "\"$quote\"",
                    modifier = Modifier.padding(20.dp),
                    fontSize = 15.sp,
                    color = Color(0xFF333333),
                    lineHeight = 24.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}