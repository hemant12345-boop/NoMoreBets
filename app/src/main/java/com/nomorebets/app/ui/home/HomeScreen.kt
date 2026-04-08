package com.nomorebets.app.ui.home

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.nomorebets.app.data.UserPreferences
import com.nomorebets.app.util.StreakUtils
import com.nomorebets.app.util.Milestone
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val Orange = Color(0xFFE65100)
val OrangeSurface = Color(0xFFFFF8F0)

@Composable
fun HomeScreen(
    onSosClick: () -> Unit,
    onPartnersClick: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    var userName by remember { mutableStateOf("") }
    var streakDays by remember { mutableIntStateOf(0) }
    var streakMessage by remember { mutableStateOf("") }
    var milestone by remember { mutableStateOf<Milestone?>(null) }
    var showMilestone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        userName = prefs.userName.first()
        val startDate = prefs.streakStartDate.first()
        streakDays = StreakUtils.getDaysFromTimestamp(startDate)
        streakMessage = StreakUtils.getStreakMessage(streakDays)
        milestone = StreakUtils.getMilestone(streakDays)
        if (milestone != null) showMilestone = true
    }

    Box(modifier = Modifier.fillMaxSize().background(OrangeSurface)) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Greeting
            Text(
                text = "hey, ${userName.lowercase()}.",
                fontSize = 20.sp,
                color = Color(0xFF888888)
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Streak Circle
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(Orange),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$streakDays",
                        fontSize = 80.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "days",
                        fontSize = 20.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "gambling-free",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Streak message
            Text(
                text = streakMessage,
                fontSize = 18.sp,
                color = Color(0xFF444444),
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // SOS Button
            Button(
                onClick = onSosClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
            ) {
                Text(
                    text = "🆘  I need help right now",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Partners Button
            OutlinedButton(
                onClick = onPartnersClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, Orange)
            ) {
                Text(
                    text = "👥  accountability partners",
                    fontSize = 16.sp,
                    color = Orange
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Milestone badges
            MilestoneBadges(streakDays = streakDays)

            Spacer(modifier = Modifier.height(32.dp))

            // Quote of the day
            QuoteCard()

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Milestone popup
        if (showMilestone && milestone != null) {
            MilestonePopup(
                milestone = milestone!!,
                onDismiss = { showMilestone = false }
            )
        }
    }
}

// ─── MILESTONE BADGES ─────────────────────────────────────
@Composable
fun MilestoneBadges(streakDays: Int) {
    val milestones = listOf(1, 3, 7, 14, 30, 60, 90, 180, 365)
    val labels = listOf("1d", "3d", "1w", "2w", "1mo", "2mo", "3mo", "6mo", "1yr")

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "milestones",
            fontSize = 14.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            milestones.forEachIndexed { index, days ->
                val achieved = streakDays >= days
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (achieved) Orange else Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (achieved) "✓" else "·",
                            fontSize = 14.sp,
                            color = if (achieved) Color.White else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = labels[index],
                        fontSize = 10.sp,
                        color = if (achieved) Orange else Color.Gray
                    )
                }
            }
        }
    }
}

// ─── QUOTE CARD ───────────────────────────────────────────
@Composable
fun QuoteCard() {
    val quotes = listOf(
        "Every moment you don't gamble is a moment you're winning.",
        "The urge will pass. It always does.",
        "You are stronger than the bet.",
        "One day at a time. That's all it takes.",
        "The house always wins — except when you walk away.",
        "Your family is worth more than any jackpot.",
        "Recovery is not a straight line. Keep going.",
        "The best bet you ever made was on yourself."
    )
    val quote = remember { quotes.random() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "💬",
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"$quote\"",
                fontSize = 16.sp,
                color = Color(0xFF333333),
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─── MILESTONE POPUP ──────────────────────────────────────
@Composable
fun MilestonePopup(milestone: Milestone, onDismiss: () -> Unit) {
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
                Text("🎉", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = milestone.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Orange,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = milestone.message,
                    fontSize = 16.sp,
                    color = Color(0xFF444444),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange)
                ) {
                    Text("keep going 🔥", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}