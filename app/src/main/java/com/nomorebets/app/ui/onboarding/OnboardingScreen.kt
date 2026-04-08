package com.nomorebets.app.ui.onboarding

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nomorebets.app.data.UserPreferences
import kotlinx.coroutines.launch

val Orange = Color(0xFFE65100)
val OrangeLight = Color(0xFFFFF3E0)
val DarkBg = Color(0xFF1A1A1A)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var gamblingDuration by remember { mutableStateOf("") }
    var gamblingTypes by remember { mutableStateOf(setOf<String>()) }
    var obstacles by remember { mutableStateOf(setOf<String>()) }
    var commitment by remember { mutableStateOf("") }

    val totalQuestionSteps = 10

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it } + fadeOut()
        },
        label = "onboarding"
    ) { currentStep ->
        when (currentStep) {

            // STORY SCREENS
            0 -> SplashScreen(onTap = { step++ })
            1 -> StoryScreen(
                onTap = { step++ },
                line1 = "gambling doesn't just take your",
                highlight = "money.",
                line2 = "it takes your peace.\nyour relationships.\nyour self-respect."
            )
            2 -> StoryScreen(
                onTap = { step++ },
                line1 = "every time you said",
                highlight = "just one more bet",
                line2 = "you already knew the truth."
            )
            3 -> StoryScreen(
                onTap = { step++ },
                line1 = "the good news?",
                highlight = "you're here.",
                line2 = "and that changes everything."
            )

            // QUESTION SCREENS
            4 -> NameScreen(
                progress = 1f / totalQuestionSteps,
                name = name,
                onNameChange = { name = it },
                onNext = { if (name.isNotBlank()) step++ }
            )
            5 -> SingleChoiceScreen(
                progress = 2f / totalQuestionSteps,
                question = "how long have you been gambling?",
                options = listOf(
                    "Less than 1 year",
                    "1–3 years",
                    "3–5 years",
                    "5+ years"
                ),
                selected = gamblingDuration,
                onSelect = { gamblingDuration = it },
                onNext = { if (gamblingDuration.isNotEmpty()) step++ }
            )
            6 -> MultiChoiceScreen(
                progress = 3f / totalQuestionSteps,
                question = "what type of gambling?",
                subtitle = "choose all that apply",
                options = listOf(
                    "🏆 Sports betting",
                    "🎰 Casino",
                    "🃏 Poker",
                    "🎲 Slots",
                    "🎟 Lottery",
                    "💻 Online gambling",
                    "🤷 Other"
                ),
                selected = gamblingTypes,
                onToggle = {
                    gamblingTypes = if (gamblingTypes.contains(it))
                        gamblingTypes - it else gamblingTypes + it
                },
                onNext = { if (gamblingTypes.isNotEmpty()) step++ }
            )
            7 -> MultiChoiceScreen(
                progress = 4f / totalQuestionSteps,
                question = "what gets in the way of quitting?",
                subtitle = "choose all that apply",
                options = listOf(
                    "⚡ The urge hits suddenly",
                    "😔 I feel bored",
                    "😰 I feel stressed",
                    "👥 People around me gamble",
                    "💔 I don't have support",
                    "🤷 Other"
                ),
                selected = obstacles,
                onToggle = {
                    obstacles = if (obstacles.contains(it))
                        obstacles - it else obstacles + it
                },
                onNext = { if (obstacles.isNotEmpty()) step++ }
            )
            8 -> SingleChoiceScreen(
                progress = 5f / totalQuestionSteps,
                question = "how committed are you to quitting?",
                options = listOf(
                    "🔥 Done with it completely",
                    "💪 Very committed",
                    "🤔 Trying my best",
                    "🌱 Just exploring"
                ),
                selected = commitment,
                onSelect = { commitment = it },
                onNext = { if (commitment.isNotEmpty()) step++ }
            )
            9 -> HonestyScreen(name = name, onTap = { step++ })

            // REFLECTION
            10 -> SummaryScreen(
                name = name,
                gamblingTypes = gamblingTypes,
                obstacles = obstacles,
                commitment = commitment,
                onNext = { step++ }
            )
            11 -> PlanReadyScreen(name = name, onNext = { step++ })

            // PERMISSIONS
            12 -> UsageStatsPermissionScreen(onNext = { step++ })
            13 -> NotificationPermissionScreen(onNext = { step++ })

            // SOCIAL PROOF
            14 -> SocialProofScreen(onNext = { step++ })

            // PAYWALL
            15 -> PaywallScreen(onNext = {
                scope.launch {
                    prefs.setUserName(name.trim())
                    prefs.setGamblingType(gamblingTypes.joinToString(", "))
                    prefs.setStreakStartDate(System.currentTimeMillis())
                    prefs.setTrialStartDate(System.currentTimeMillis())
                    prefs.setOnboardingComplete(true)
                    step++
                }
            })

            // CELEBRATION
            16 -> StreakCelebrationScreen(name = name, onDone = onComplete)
        }
    }
}

// ─── SPLASH ───────────────────────────────────────────────
@Composable
fun SplashScreen(onTap: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Orange)
            .clickable { onTap() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "hey.",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "tap to continue →",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(32.dp)
        )
    }
}

// ─── STORY ────────────────────────────────────────────────
@Composable
fun StoryScreen(onTap: () -> Unit, line1: String, highlight: String, line2: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F5))
            .clickable { onTap() }
            .padding(28.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text(
                text = buildAnnotatedString {
                    append(line1 + " ")
                    withStyle(SpanStyle(color = Orange, fontWeight = FontWeight.Bold)) {
                        append(highlight)
                    }
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                lineHeight = 36.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = line2,
                fontSize = 18.sp,
                color = Color(0xFF444444),
                lineHeight = 28.sp
            )
        }
        Text(
            text = "tap to continue →",
            color = Orange,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 8.dp)
        )
    }
}

// ─── PROGRESS BAR ─────────────────────────────────────────
@Composable
fun ProgressBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(Color(0xFFE0E0E0), RoundedCornerShape(2.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(4.dp)
                .background(Orange, RoundedCornerShape(2.dp))
        )
    }
}

// ─── NAME SCREEN ──────────────────────────────────────────
@Composable
fun NameScreen(progress: Float, name: String, onNameChange: (String) -> Unit, onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F5))
            .padding(24.dp)
    ) {
        ProgressBar(progress)
        Spacer(modifier = Modifier.height(40.dp))
        Text("first things first", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "what should we call you?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text("your first name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onNext,
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange,
                disabledContainerColor = Orange.copy(alpha = 0.4f)
            )
        ) {
            Text("continue", fontSize = 16.sp, color = Color.White)
        }
    }
}

// ─── SINGLE CHOICE ────────────────────────────────────────
@Composable
fun SingleChoiceScreen(
    progress: Float,
    question: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp)
    ) {
        ProgressBar(progress)
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            question,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            lineHeight = 34.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        options.forEach { option ->
            val isSelected = selected == option
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onSelect(option) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Orange else Color.White
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(18.dp),
                    fontSize = 16.sp,
                    color = if (isSelected) Color.White else Color(0xFF1A1A1A)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onNext,
            enabled = selected.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange,
                disabledContainerColor = Orange.copy(alpha = 0.4f)
            )
        ) {
            Text("continue", fontSize = 16.sp, color = Color.White)
        }
    }
}

// ─── MULTI CHOICE ─────────────────────────────────────────
@Composable
fun MultiChoiceScreen(
    progress: Float,
    question: String,
    subtitle: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        ProgressBar(progress)
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            question,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            lineHeight = 34.sp
        )
        Text(subtitle, fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(20.dp))
        options.forEach { option ->
            val isSelected = selected.contains(option)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { onToggle(option) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Orange else Color.White
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(18.dp),
                    fontSize = 16.sp,
                    color = if (isSelected) Color.White else Color(0xFF1A1A1A)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onNext,
            enabled = selected.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange,
                disabledContainerColor = Orange.copy(alpha = 0.4f)
            )
        ) {
            Text("continue", fontSize = 16.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ─── HONESTY SCREEN ───────────────────────────────────────
@Composable
fun HonestyScreen(name: String, onTap: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F5))
            .clickable { onTap() }
            .padding(28.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text("🕊️", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                buildAnnotatedString {
                    append("thank you for your ")
                    withStyle(SpanStyle(color = Orange, fontWeight = FontWeight.Bold)) {
                        append("honesty")
                    }
                    append(", ${name.lowercase()}.")
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                lineHeight = 36.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "admitting you have a problem is the hardest part.\nyou just did it.",
                fontSize = 18.sp,
                color = Color(0xFF444444),
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "you are not alone in this.",
                fontSize = 18.sp,
                color = Color(0xFF444444),
                lineHeight = 28.sp
            )
        }
        Text(
            text = "tap to continue →",
            color = Orange,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 8.dp)
        )
    }
}

// ─── SUMMARY SCREEN ───────────────────────────────────────
@Composable
fun SummaryScreen(
    name: String,
    gamblingTypes: Set<String>,
    obstacles: Set<String>,
    commitment: String,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Orange)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            "thanks, ${name.lowercase()}.",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            "based on what you've shared, let's look at your journey together.",
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.85f),
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(28.dp))
        SummaryCard(
            label = "what you're fighting",
            content = gamblingTypes.joinToString(", ").ifEmpty { "gambling" }
        )
        Spacer(modifier = Modifier.height(12.dp))
        SummaryCard(
            label = "what gets in the way",
            content = obstacles.take(2).joinToString(", ").ifEmpty { "various triggers" }
        )
        Spacer(modifier = Modifier.height(12.dp))
        SummaryCard(
            label = "your commitment",
            content = commitment.ifEmpty { "ready to change" }
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "even with all of this — you showed up.\nthat's what matters.",
            fontSize = 16.sp,
            color = Color.White,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Text("continue", fontSize = 16.sp, color = Orange)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun SummaryCard(label: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 12.sp, color = Orange, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(content, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
        }
    }
}

// ─── PLAN READY ───────────────────────────────────────────
@Composable
fun PlanReadyScreen(name: String, onNext: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Orange)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 36.sp, color = Orange)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "alright ${name.lowercase()},\nyour protection plan\nis ready.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )
        }
        Button(
            onClick = onNext,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Text("see my plan", fontSize = 16.sp, color = Orange)
        }
    }
}

// ─── PERMISSION SCREEN (base) ─────────────────────────────
@Composable
fun PermissionScreen(
    title: String,
    description: String,
    buttonText: String,
    onAllow: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F5))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Text("🔒", fontSize = 56.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            description,
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onAllow,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text(buttonText, fontSize = 16.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onSkip) {
            Text("skip for now", color = Color.Gray, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ─── USAGE STATS PERMISSION ───────────────────────────────
@Composable
fun UsageStatsPermissionScreen(onNext: () -> Unit) {
    val context = LocalContext.current
    PermissionScreen(
        title = "allow app detection",
        description = "this lets NoMoreBets detect gambling apps in the background.\nwe never read your screen content or track anything personal.",
        buttonText = "allow & continue",
        onAllow = {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            onNext()
        },
        onSkip = onNext
    )
}

// ─── NOTIFICATION PERMISSION ──────────────────────────────
@Composable
fun NotificationPermissionScreen(onNext: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { onNext() }

    PermissionScreen(
        title = "allow notifications",
        description = "we use this to alert your partners instantly when it matters most.\nyour partners are your safety net.",
        buttonText = "allow notifications",
        onAllow = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onNext()
            }
        },
        onSkip = onNext
    )
}


// ─── SOCIAL PROOF ─────────────────────────────────────────
@Composable
fun SocialProofScreen(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F5))
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            buildAnnotatedString {
                append("NoMoreBets was built for people ")
                withStyle(SpanStyle(color = Orange, fontWeight = FontWeight.Bold)) {
                    append("like you.")
                }
            },
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            lineHeight = 34.sp
        )
        Text("real stories from people who chose freedom.", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(28.dp))
        TestimonialCard(
            title = "LIFE CHANGING.",
            body = "I tried everything. This is the only app that actually stopped me. My partner gets the alerts and that accountability is everything."
        )
        Spacer(modifier = Modifier.height(12.dp))
        TestimonialCard(
            title = "FINALLY!!",
            body = "90 days clean. I never thought I'd say that. The SOS button saved me three times in the first week alone."
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text("join NoMoreBets 🔒", fontSize = 16.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun TestimonialCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("★★★★★", color = Orange, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A1A1A))
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, fontSize = 14.sp, color = Color(0xFF444444), lineHeight = 22.sp)
        }
    }
}

// ─── PAYWALL ──────────────────────────────────────────────
@Composable
fun PaywallScreen(onNext: () -> Unit) {
    var selectedPlan by remember { mutableStateOf("annual") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Orange)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Orange),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text("🔒", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "quit gambling.\nfor good.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    "your partners are watching.\nyou are not alone.",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlanCard(
                        modifier = Modifier.weight(1f),
                        title = "weekly",
                        price = "$2.99/week",
                        isSelected = selectedPlan == "weekly",
                        badge = null,
                        onClick = { selectedPlan = "weekly" }
                    )
                    PlanCard(
                        modifier = Modifier.weight(1f),
                        title = "annual",
                        price = "$29.99/year",
                        isSelected = selectedPlan == "annual",
                        badge = "3 day free trial",
                        onClick = { selectedPlan = "annual" }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                PlanCard(
                    modifier = Modifier.fillMaxWidth(),
                    title = "lifetime",
                    price = "$49.99 once",
                    isSelected = selectedPlan == "lifetime",
                    badge = null,
                    onClick = { selectedPlan = "lifetime" }
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A))
                ) {
                    Text(
                        if (selectedPlan == "annual") "start my 3-day free trial"
                        else "get started",
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "✓ no commitment — cancel anytime",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PlanCard(
    modifier: Modifier,
    title: String,
    price: String,
    isSelected: Boolean,
    badge: String?,
    onClick: () -> Unit
) {
    Box(modifier = modifier) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            border = if (isSelected) BorderStroke(2.dp, Orange) else BorderStroke(1.dp, Color(0xFFE0E0E0)),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) Color(0xFFFFF3E0) else Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (badge != null) Spacer(modifier = Modifier.height(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A1A1A))
                Spacer(modifier = Modifier.height(4.dp))
                Text(price, fontSize = 13.sp, color = Color.Gray)
            }
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-12).dp)
                    .background(Orange, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(badge, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─── STREAK CELEBRATION ───────────────────────────────────
@Composable
fun StreakCelebrationScreen(name: String, onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🔥", fontSize = 72.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("1", fontSize = 80.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("day streak", fontSize = 20.sp, color = Color.White.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "your journey starts now, ${name.lowercase()}.",
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("su", "mo", "tu", "we", "th", "fr", "sa").forEachIndexed { index, day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(day, fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (index == 0) Orange else Color(0xFF333333)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index == 0) Text(
                            "1",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text("let's go 🔒", fontSize = 16.sp, color = Color.White)
        }
    }
}