package com.carevity.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import android.speech.RecognizerIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal var Obsidian by mutableStateOf(Color(0xFF11161A))
internal var Surface by mutableStateOf(Color(0xFF1A2026))
internal var Border by mutableStateOf(Color(0xFF2E3742))
internal var OnSurface by mutableStateOf(Color(0xFFF1F5F9))
internal var Secondary by mutableStateOf(Color(0xFFFB923C))
internal var Muted by mutableStateOf(Color(0xFF94A3B8))
private var NavSurface by mutableStateOf(Color(0xFF1A2026))
private var SurfaceLow by mutableStateOf(Color(0xFF222930))
internal var Primary by mutableStateOf(Color(0xFF2DD4BF))
internal var OnPrimary by mutableStateOf(Color(0xFF042F2E))
internal var PrimaryContainer by mutableStateOf(Color(0xFF134E4A))

internal fun applyAppTheme(isLight: Boolean) {
    if (isLight) {
        Obsidian = Color(0xFFFFFFFF)
        Surface = Color(0xFFF8FAFC)
        Border = Color(0xFFCBD5E1)
        OnSurface = Color(0xFF172033)
        Secondary = Color(0xFF064E3B)
        Muted = Color(0xFF526078)
        NavSurface = Color(0xFFFFFFFF)
        SurfaceLow = Color(0xFFEFF4FA)
        Primary = Color(0xFF064E3B)
        OnPrimary = Color(0xFFFFFFFF)
        PrimaryContainer = Color(0xFF2DD4BF)
        SurfaceLowField = Color(0xFFF8FAFC)
        ProgressTrack = Color(0xFFDCE5F0)
    } else {
        Obsidian = Color(0xFF11161A)
        Surface = Color(0xFF1A2026)
        Border = Color(0xFF2E3742)
        OnSurface = Color(0xFFF1F5F9)
        Secondary = Color(0xFFFB923C)
        Muted = Color(0xFF94A3B8)
        NavSurface = Color(0xFF1A2026)
        SurfaceLow = Color(0xFF222930)
        Primary = Color(0xFF2DD4BF)
        OnPrimary = Color(0xFF042F2E)
        PrimaryContainer = Color(0xFF134E4A)
        SurfaceLowField = Color(0xFF222930)
        ProgressTrack = Color(0xFF303A44)
    }
}
internal const val DEFAULT_USER_NAME = "Alex"
internal const val DEFAULT_USER_GOAL = "Energy & Focus"
internal const val DEFAULT_USER_BMI = "22.4"

private enum class Destination(
    val label: String,
) {
    Twin("Twin"),
    Coach("Coach"),
    Squad("Squad"),
    Scorecard("Profile"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CareVityApp()
        }
    }
}

@Composable
fun CareVityDashboard(
    userName: String = DEFAULT_USER_NAME,
    userGoal: String = DEFAULT_USER_GOAL,
    userBmi: String = DEFAULT_USER_BMI,
    isLightTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    onSignOut: () -> Unit = {},
) {
    var selectedDestination by remember {
        mutableStateOf(Destination.Twin)
    }

    Scaffold(
        containerColor = Obsidian,
        bottomBar = {
            CareVityNavigationBar(
                selectedDestination = selectedDestination,
                onDestinationSelected = { selectedDestination = it },
                userName = userName,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Obsidian),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (selectedDestination) {
                Destination.Twin -> TwinDashboard(userName = userName)
                Destination.Coach -> AiCoachDashboard()
                Destination.Squad -> SquadDashboard(userName = userName)
                Destination.Scorecard -> ScorecardDashboard(
                    userName = userName,
                    userGoal = userGoal,
                    userBmi = userBmi,
                    isLightTheme = isLightTheme,
                    onThemeChanged = onThemeChanged,
                    onSignOut = onSignOut,
                )
                else -> BlankDestination()
            }
        }
    }
}

@Composable
private fun AiCoachDashboard() {
    var draft by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }

    fun sendMessage(message: String = draft) {
        val cleanMessage = message.trim()
        if (cleanMessage.isEmpty()) return
        messages.add(ChatMessage(text = cleanMessage, fromUser = true))
        messages.add(ChatMessage(text = chatCoachReply(cleanMessage), fromUser = false))
        draft = ""
    }

    Column(
        modifier = Modifier
            .widthIn(max = 390.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp),
    ) {
        DashboardHeader()
        Spacer(modifier = Modifier.height(36.dp))
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("AI Chat Coach", color = OnSurface, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("WELLNESS GUIDE", color = Secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
                    .background(Surface, RoundedCornerShape(16.dp))
                    .border(1.dp, Border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (messages.isEmpty()) {
                    Text(
                        text = "Hi! I'm your wellness coach. What would you like help with today?",
                        color = Muted,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(Obsidian, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                    )
                    Text("Try asking", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChatSuggestionChip("Help me sleep") { sendMessage("Help me sleep better") }
                        ChatSuggestionChip("I feel tired") { sendMessage("I feel tired") }
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        messages.forEach { message -> ChatMessageBubble(message) }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Obsidian, RoundedCornerShape(12.dp))
                        .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Message your coach", color = Muted) },
                        maxLines = 3,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = OnSurface,
                            unfocusedTextColor = OnSurface,
                            cursorColor = Primary,
                        ),
                    )
                    Button(onClick = { sendMessage() }, enabled = draft.isNotBlank()) {
                        Text("Send")
                    }
                }
            }
        }
    }
}

private data class ChatMessage(val text: String, val fromUser: Boolean)

@Composable
private fun ChatMessageBubble(message: ChatMessage) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.fromUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Text(
            text = message.text,
            color = if (message.fromUser) OnPrimary else OnSurface,
            fontSize = 14.sp,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(if (message.fromUser) Primary else Obsidian, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

private fun chatCoachReply(message: String): String {
    val normalized = message.lowercase()
    return when {
        "sleep" in normalized -> "A steady bedtime can help. Try dimming screens before bed and keeping your wake-up time consistent. What usually makes it hard to wind down?"
        "tired" in normalized || "energy" in normalized -> "Sorry you're feeling low on energy. Try a glass of water and a short stretch, then check in with how you feel."
        "water" in normalized || "drink" in normalized -> "Taking regular small sips can make hydration easier. Would a reminder during your day help?"
        else -> "I'm here to help with your wellness goals. Tell me a little more about what you'd like to work on."
    }
}

private data class SquadMember(
    val name: String,
    val rank: Int,
    val completedHabits: Int,
    val points: String,
    val streakDays: Int? = null,
    val isCurrentUser: Boolean = false,
    val canNudge: Boolean = false,
)

@Composable
private fun SquadDashboard(userName: String = DEFAULT_USER_NAME) {
    val context = LocalContext.current
    val members = listOf(
        SquadMember("Riya Sharma", 1, 4, "1,580 pts", streakDays = 21),
        SquadMember("$userName (You)", 2, 3, "1,420 pts", streakDays = 18, isCurrentUser = true),
        SquadMember("Ananya Verma", 3, 2, "1,290 pts", canNudge = true),
        SquadMember("Kabir Nair", 4, 1, "980 pts", canNudge = true),
    )
    var nudgedMembers by remember { mutableStateOf(emptySet<String>()) }

    Column(
        modifier = Modifier
            .widthIn(max = 390.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        DashboardHeader()

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Primary, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Squad · 4 Members",
                            color = OnPrimary.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Founders & Night Owls",
                            color = OnPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(PrimaryContainer, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "1.5x Boost",
                            color = Primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Text(
                    text = "Everyone needs 3/4 habits today to lock the group streak multiplier.",
                    color = OnPrimary.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Weekly Leaderboard",
                        color = OnSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Mon–Sun",
                        color = Muted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    members.forEach { member ->
                        SquadMemberCard(
                            member = member,
                            isNudged = member.name in nudgedMembers,
                            onNudge = {
                                nudgedMembers = nudgedMembers + member.name
                            },
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Join my squad, Founders & Night Owls, on CareVity AI! Let's build healthier habits together.",
                        )
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Invite a friend"),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Border, RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Surface,
                    contentColor = Primary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Invite Friend to Squad",
                    color = Primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SquadMemberCard(
    member: SquadMember,
    isNudged: Boolean,
    onNudge: () -> Unit,
) {
    val cardBackground = if (member.isCurrentUser) SurfaceLow else Surface
    val cardBorder = if (member.isCurrentUser) Primary else Border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardBackground, RoundedCornerShape(10.dp))
            .border(1.dp, cardBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "#${member.rank}",
            modifier = Modifier.width(22.dp),
            color = when (member.rank) {
                1, 2 -> Primary
                else -> Muted
            },
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(PrimaryContainer, CircleShape)
                .border(1.dp, cardBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = member.name.first().toString(),
                color = Primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = member.name,
                color = if (member.isCurrentUser) Primary else OnSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = if (index < member.completedHabits) Secondary else Border,
                                shape = CircleShape,
                            ),
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "${member.completedHabits}/4 today",
                    color = if (member.isCurrentUser) Muted else Secondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    maxLines = 1,
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = member.points,
                color = if (member.isCurrentUser) Primary else OnSurface,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
            if (member.streakDays != null) {
                Text(
                    text = "${member.streakDays}d streak",
                    color = if (member.isCurrentUser) Secondary else Secondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else if (member.canNudge) {
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isNudged) PrimaryContainer else SurfaceLow,
                            shape = RoundedCornerShape(6.dp),
                        )
                        .border(1.dp, Border, RoundedCornerShape(6.dp))
                        .clickable(enabled = !isNudged, onClick = onNudge)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (isNudged) "Nudged ✓" else "Nudge",
                        color = Primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScorecardDashboard(
    userName: String = DEFAULT_USER_NAME,
    userGoal: String = DEFAULT_USER_GOAL,
    userBmi: String = DEFAULT_USER_BMI,
    isLightTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    onSignOut: () -> Unit = {},
) {
    var showMonthly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .widthIn(max = 390.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        DashboardHeader()

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(12.dp))
                    .border(1.dp, Border, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(PrimaryContainer, CircleShape)
                        .border(1.dp, Border, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = userName.take(1).uppercase(),
                        color = Primary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column {
                    Text(
                        text = userName,
                        color = OnSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "$userGoal · BMI $userBmi",
                        color = Muted,
                        fontSize = 12.sp,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Profile & Progress",
                    color = OnSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier
                        .background(Surface, RoundedCornerShape(8.dp))
                        .border(1.dp, Border, RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ScorecardPeriodTab(
                        text = "Weekly",
                        selected = !showMonthly,
                        onClick = { showMonthly = false },
                    )
                    ScorecardPeriodTab(
                        text = "Monthly",
                        selected = showMonthly,
                        onClick = { showMonthly = true },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ScorecardMetric(
                    modifier = Modifier.weight(1f),
                    label = "Habit Wins",
                    value = if (showMonthly) "62 / 72" else "24 / 28",
                    valueColor = Secondary,
                )
                ScorecardMetric(
                    modifier = Modifier.weight(1f),
                    label = "Avg Sleep",
                    value = if (showMonthly) "7h 12m" else "7h 18m",
                    valueColor = Primary,
                )
                ScorecardMetric(
                    modifier = Modifier.weight(1f),
                    label = "Screen Drop",
                    value = if (showMonthly) "-24%" else "-18%",
                    valueColor = Secondary,
                )
            }

            ScorecardTrendCard(showMonthly = showMonthly)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Sensor & Profile Settings",
                    color = OnSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface, RoundedCornerShape(12.dp))
                        .border(1.dp, Border, RoundedCornerShape(12.dp)),
                ) {
                    ScorecardSettingRow(
                        title = "Phone Motion & Sleep Sync",
                        subtitle = "Zero-wearable passive tracking",
                        trailing = "ON",
                        trailingColor = Primary,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Border),
                    )
                    ScorecardSettingRow(
                        title = "App Theme",
                        subtitle = if (isLightTheme) "White background with teal accents" else "Dark appearance",
                        trailing = if (isLightTheme) "LIGHT" else "DARK",
                        trailingColor = Primary,
                        onClick = { onThemeChanged(!isLightTheme) },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Border),
                    )
                    ScorecardSettingRow(
                        title = "Account Sign Out",
                        subtitle = "Return to sign up / switch account",
                        trailing = "Sign Out",
                        trailingColor = Secondary,
                        iconText = "⇄",
                        onClick = onSignOut,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScorecardPeriodTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (selected) Obsidian else Color.Transparent,
                shape = RoundedCornerShape(6.dp),
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) Border else Color.Transparent,
                shape = RoundedCornerShape(6.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) Primary else Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ScorecardMetric(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color,
) {
    Column(
        modifier = modifier
            .background(Surface, RoundedCornerShape(10.dp))
            .border(1.dp, Border, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            color = Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            color = valueColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun ScorecardTrendCard(showMonthly: Boolean) {
    val energyHeights = if (showMonthly) {
        listOf(0.58f, 0.66f, 0.76f, 0.72f, 0.84f, 0.94f, 0.88f)
    } else {
        listOf(0.60f, 0.67f, 0.80f, 0.75f, 0.83f, 1f, 0.92f)
    }
    val screenHeights = if (showMonthly) {
        listOf(0.78f, 0.68f, 0.62f, 0.54f, 0.50f, 0.42f, 0.34f)
    } else {
        listOf(0.80f, 0.60f, 0.50f, 0.40f, 0.50f, 0.40f, 0.33f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(12.dp))
            .border(1.dp, Border, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Energy vs. Screen Time",
                    color = OnSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Lower night screen time boosted energy +24%",
                    color = Muted,
                    fontSize = 11.sp,
                )
            }
            Text(
                text = if (showMonthly) "30d trend" else "7d trend",
                color = Secondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            val days = listOf("M", "T", "W", "T", "F", "S", "S")
            days.forEachIndexed { index, day ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(energyHeights[index])
                                .background(Primary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(screenHeights[index])
                                .background(Secondary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                        )
                    }
                    Text(
                        text = day,
                        color = if (index == 6) Primary else Muted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ScorecardLegend(color = Primary, label = "Energy Score")
            ScorecardLegend(color = Secondary, label = "Screen Time")
        }
    }
}

@Composable
private fun ScorecardLegend(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color, RoundedCornerShape(3.dp)),
        )
        Text(text = label, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun ScorecardSettingRow(
    title: String,
    subtitle: String,
    trailing: String,
    trailingColor: Color,
    iconText: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            )
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(Obsidian, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = iconText ?: if (title.startsWith("Phone")) "◉" else "文",
                color = Primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = OnSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(text = subtitle, color = Muted, fontSize = 11.sp)
        }
        Text(
            text = trailing,
            color = trailingColor,
            fontSize = if (trailing == "›") 24.sp else 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ChallengeHubContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Challenges Hub",
                color = OnSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Stack daily micro-wins, 30-day Twin quests, and squad multipliers.",
                color = Muted,
                fontSize = 14.sp,
            )
        }

        DailyChallenges()
        ThirtyDayChallenges()
        SquadChallenges()

        Spacer(modifier = Modifier.height(12.dp))
    }
}



        @Composable
        private fun DailyChallenges() {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DailyChallengeCard(
                    icon = "💧",
                    title = "Hydration Sprint",
                    subtitle = "Ends in 4h 20m",
                    points = "+75 pts",
                    description = "Hit 2.5 L before 9:00 PM using one-tap water logs.",
                    progressText = "2.0 / 2.5 L",
                    actionLabel = "Log +500ml",
                    primaryAction = true,
                )
                DailyChallengeCard(
                    icon = "⚡",
                    title = "Afternoon Step Burst",
                    subtitle = "24h Micro-Task",
                    points = "+100 pts",
                    description = "Walk 1,500 steps in one continuous 15-minute break.",
                    progressText = "1,160 left",
                    actionLabel = "Start Burst",
                    primaryAction = true,
                )
                DailyChallengeCard(
                    icon = "📵",
                    title = "Screen-Free Wind-Down",
                    subtitle = "Tonight · 11:00 PM",
                    points = "+120 pts",
                    description = "Lock social apps 45 minutes before bed for deeper sleep recovery.",
                    progressText = "Auto-verified",
                    actionLabel = "Remind Me",
                    primaryAction = false,
                )
            }
        }

        @Composable
        private fun DailyChallengeCard(
            icon: String,
            title: String,
            subtitle: String,
            points: String,
            description: String,
            progressText: String,
            actionLabel: String,
            primaryAction: Boolean,
        ) {
            var activated by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Border, RoundedCornerShape(12.dp))
                    .background(Surface, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(text = icon, fontSize = 18.sp)
                        Column {
                            Text(
                                text = title,
                                color = OnSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = subtitle,
                                color = Muted,
                                fontSize = 12.sp,
                            )
                        }
                    }
                    PointsBadge(points = points)
                }

                Text(
                    text = description,
                    color = Muted,
                    fontSize = 14.sp,
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Border),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = progressText,
                            color = if (title == "Hydration Sprint") Secondary else Muted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        ChallengeActionButton(
                            label = if (activated) "Active ✓" else actionLabel,
                            primary = primaryAction,
                            activated = activated,
                            onClick = { activated = true },
                        )
                    }
                }
            }
        }

        @Composable
        private fun ChallengeActionButton(
            label: String,
            primary: Boolean,
            activated: Boolean,
            onClick: () -> Unit,
        ) {
            val container = if (activated) PrimaryContainer else if (primary) Primary else Surface
            val content = if (activated) Primary else if (primary) OnPrimary else Primary

            Box(
                modifier = Modifier
                    .background(container, RoundedCornerShape(8.dp))
                    .border(
                        width = if (primary) 0.dp else 1.dp,
                        color = Border,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .clickable(onClick = onClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = label,
                    color = content,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        @Composable
        private fun PointsBadge(points: String) {
            Box(
                modifier = Modifier
                    .background(PrimaryContainer, RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = points,
                    color = Primary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        @Composable
        private fun ThirtyDayChallenges() {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProgressChallengeCard(
                    title = "30-Day Peak Twin Challenge",
                    subtitle = "Milestone Badge: Gold Aura Twin",
                    points = "+1,000 pts",
                    description = "Hit at least 3 of 4 daily pillars for 30 days to unlock Peak Form.",
                    progress = 0.60f,
                    progressText = "Day 18 / 30 (60%)",
                    status = "On Track",
                    primaryPoints = true,
                )
                ProgressChallengeCard(
                    title = "7-Day Sleep Reset",
                    subtitle = "Milestone Badge: Deep Rest",
                    points = "+350 pts",
                    description = "Log 7+ hours of sleep for 7 consecutive nights.",
                    progress = 0.71f,
                    progressText = "Day 5 / 7 (71%)",
                    status = "2 nights left",
                    primaryPoints = false,
                )
            }
        }

        @Composable
        private fun ProgressChallengeCard(
            title: String,
            subtitle: String,
            points: String,
            description: String,
            progress: Float,
            progressText: String,
            status: String,
            primaryPoints: Boolean,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Border, RoundedCornerShape(12.dp))
                    .background(Surface, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            color = OnSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = subtitle,
                            color = if (title.startsWith("30-Day")) Secondary else Muted,
                            fontSize = 12.sp,
                        )
                    }
                    PointsBadge(points = points)
                }

                Text(text = description, color = Muted, fontSize = 14.sp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(Obsidian, RoundedCornerShape(999.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(if (primaryPoints) Secondary else Primary, RoundedCornerShape(999.dp)),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = progressText,
                        color = OnSurface,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = status,
                        color = if (status == "On Track") Secondary else Primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        @Composable
        private fun SquadChallenges() {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Border, RoundedCornerShape(12.dp))
                        .background(Surface, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Founders 100k Step Relay",
                                color = OnSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Cooperative · 1.5x Streak Multiplier",
                                color = Secondary,
                                fontSize = 12.sp,
                            )
                        }
                        PointsBadge(points = "1.5x")
                    }

                    Text(
                        text = "Alex, Riya, Kabir & Ananya combined steps this week.",
                        color = Muted,
                        fontSize = 14.sp,
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Obsidian, RoundedCornerShape(999.dp)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.824f)
                                .fillMaxHeight()
                                .background(Secondary, RoundedCornerShape(999.dp)),
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Border),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "82,400 / 100k steps",
                                color = OnSurface,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Open Squad",
                                color = Primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

@Composable
private fun TwinDashboard(userName: String = DEFAULT_USER_NAME) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 390.dp)
            .fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 8.dp, bottom = 20.dp),
    ) {
        item { DashboardHeader() }
        item { Spacer(modifier = Modifier.height(36.dp)) }
        item {
            TwinHeroCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                userName = userName,
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item { TwinVoiceCoachCard(modifier = Modifier.padding(horizontal = 16.dp)) }
        item { Spacer(modifier = Modifier.height(28.dp)) }
        item { HabitPillarsSection(modifier = Modifier.padding(horizontal = 16.dp)) }
        item { Spacer(modifier = Modifier.height(28.dp)) }
        item { ChallengeHubContent(modifier = Modifier.padding(horizontal = 16.dp)) }
    }
}

@Composable
private fun TwinVoiceCoachCard(modifier: Modifier = Modifier) {
    var spokenQuestion by remember { mutableStateOf<String?>(null) }
    var coachAnswer by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val recognizedText = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
        if (result.resultCode == android.app.Activity.RESULT_OK && !recognizedText.isNullOrBlank()) {
            spokenQuestion = recognizedText
            coachAnswer = chatCoachReply(recognizedText)
            statusMessage = null
        } else {
            statusMessage = "I didn't catch that. Tap the mic and try again."
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("AI Voice Coach", color = OnSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Ask anything about your wellness", color = Muted, fontSize = 13.sp)
            }
            Button(
                onClick = {
                    spokenQuestion = null
                    coachAnswer = null
                    statusMessage = null
                    val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask your AI wellness coach")
                    }
                    try {
                        speechLauncher.launch(speechIntent)
                    } catch (_: android.content.ActivityNotFoundException) {
                        statusMessage = "Speech recognition isn't available on this device."
                    }
                },
                shape = CircleShape,
                modifier = Modifier.size(54.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
            ) {
                Icon(Icons.Filled.Mic, contentDescription = "Ask the voice coach")
            }
        }

        statusMessage?.let { Text(it, color = Secondary, fontSize = 13.sp) }
        if (spokenQuestion != null && coachAnswer != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Obsidian, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("YOU ASKED", color = Primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(spokenQuestion.orEmpty(), color = OnSurface, fontSize = 14.sp)
                Text("AI COACH", color = Secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(coachAnswer.orEmpty(), color = Muted, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun TwinHeroCard(
    modifier: Modifier = Modifier,
    userName: String = DEFAULT_USER_NAME,
) {
        var showToday by remember { mutableStateOf(true) }

        Column(
            modifier = modifier
                .fillMaxWidth()
                .border(1.dp, Border, RoundedCornerShape(12.dp))
                .background(Surface, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text(
                        text = "$userName's Digital Twin",
                        color = OnSurface,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (showToday) {
                            "Day 18 of 30 · Peak-Form Trajectory"
                        } else {
                            "Day 1 Baseline · Low-Energy Start"
                        },
                        color = Secondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Primary, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = if (showToday) "Lvl 4" else "Lvl 1",
                        color = OnPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Obsidian, RoundedCornerShape(8.dp))
                    .border(1.dp, Border, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TwinTab(
                    modifier = Modifier.weight(1f),
                    text = "↶ Day 1 Baseline",
                    selected = !showToday,
                    onClick = { showToday = false },
                )
                TwinTab(
                    modifier = Modifier.weight(1f),
                    text = "⚡ Today (Day 18)",
                    selected = showToday,
                    onClick = { showToday = true },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxHeight()
                        .background(Obsidian, RoundedCornerShape(12.dp))
                        .border(1.dp, Border, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "3D Digital Twin Avatar",
                        color = OnSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TwinMetric(
                        modifier = Modifier.weight(1f),
                        label = "Monthly Boost",
                        value = if (showToday) "+24%" else "0%",
                        valueColor = Secondary,
                    )
                    TwinMetric(
                        modifier = Modifier.weight(1f),
                        label = "30d Consistency",
                        value = if (showToday) "86%" else "34%",
                        valueColor = Primary,
                    )
                    TwinMetric(
                        modifier = Modifier.weight(1f),
                        label = "Energy Index",
                        value = if (showToday) "88 / 100" else "52 / 100",
                        valueColor = OnSurface,
                    )
                }
            }

        }
}

@Composable
private fun ChatSuggestionChip(
    text: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(Surface, RoundedCornerShape(999.dp))
            .border(1.dp, Border, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Text(
            text = text,
            color = OnSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun TwinTab(
        modifier: Modifier = Modifier,
        text: String,
        selected: Boolean,
        onClick: () -> Unit,
    ) {
        Box(
            modifier = modifier
                .fillMaxHeight()
                .background(
                    if (selected) Surface else Color.Transparent,
                    RoundedCornerShape(8.dp),
                )
                .border(
                    if (selected) 1.dp else 0.dp,
                    if (selected) Border else Color.Transparent,
                    RoundedCornerShape(8.dp),
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = if (selected) Primary else Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
}

@Composable
private fun TwinMetric(
        modifier: Modifier = Modifier,
        label: String,
        value: String,
        valueColor: Color,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(Obsidian, RoundedCornerShape(8.dp))
                .border(1.dp, Border, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = value,
                color = valueColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
    }
}

@Composable
private fun BlankDestination() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian),
    )
}

@Composable
private fun CareVityNavigationBar(
    selectedDestination: Destination,
    onDestinationSelected: (Destination) -> Unit,
    userName: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(64.dp)
            .background(NavSurface, RoundedCornerShape(999.dp))
            .border(1.dp, Border, RoundedCornerShape(999.dp))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Destination.entries.forEach { destination ->
            val selected = destination == selectedDestination

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onDestinationSelected(destination) }
                    .semantics { contentDescription = destination.label },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(SurfaceLow, CircleShape),
                    )
                }
                if (destination == Destination.Scorecard) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(PrimaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = userName.take(1).uppercase(),
                            color = Primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    NavigationIcon(
                        destination = destination,
                        color = if (selected) OnSurface else Muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun NavigationIcon(
    destination: Destination,
    color: Color,
) {
    val imageVector = when (destination) {
        Destination.Twin -> Icons.Filled.AccessibilityNew
        Destination.Coach -> Icons.Filled.GraphicEq
        Destination.Squad -> Icons.Filled.Groups
        Destination.Scorecard -> Icons.Filled.Insights
    }

    Icon(
        imageVector = imageVector,
        contentDescription = destination.label,
        modifier = Modifier.size(24.dp),
        tint = color,
    )
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = "CareVity AI",
                color = OnSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderChip(
                modifier = Modifier.width(80.dp),
                icon = "🔥",
                text = "18d",
                containerColor = Surface,
                contentColor = Secondary,
                bordered = true,
            )
            HeaderChip(
                modifier = Modifier.width(104.dp),
                icon = null,
                text = "1,420 pts",
                containerColor = PrimaryContainer,
                contentColor = Primary,
                bordered = false,
            )
        }
    }
}

@Composable
private fun HeaderChip(
    modifier: Modifier = Modifier,
    icon: String?,
    text: String,
    containerColor: Color,
    contentColor: Color,
    bordered: Boolean,
) {
    Row(
        modifier = modifier
            .height(34.dp)
            .then(
                if (bordered) {
                    Modifier.border(
                        width = 1.dp,
                        color = Border,
                        shape = RoundedCornerShape(999.dp),
                    )
                } else {
                    Modifier
                },
            )
            .background(containerColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Text(
                text = icon,
                color = contentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = text,
            color = contentColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun HabitPillarsSection(modifier: Modifier = Modifier) {
    var waterLiters by remember { mutableStateOf(2.0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Today's Habit Pillars",
                color = OnSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Sensors Live",
                color = Secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HabitMetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    iconColor = Primary,
                    trackingLabel = "Passive",
                    value = "6,840",
                    detail = "of 8,000 steps",
                    progress = 6840f / 8000f,
                    progressColor = Primary,
                )
                HabitMetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Groups,
                    iconColor = Primary,
                    trackingLabel = "Daily use",
                    value = "1h 50m",
                    detail = "Target 2h",
                    progress = (1f * 60f + 50f) / (2f * 60f),
                    progressColor = Secondary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HabitMetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.WaterDrop,
                    iconColor = Secondary,
                    trackingLabel = null,
                    value = String.format(java.util.Locale.ROOT, "%.1f L", waterLiters),
                    detail = "of 2.5 L goal",
                    progress = (waterLiters / 2.5).toFloat(),
                    progressColor = Secondary,
                    actionLabel = "+250ml",
                    onAction = {
                        if (waterLiters < 3.0) {
                            waterLiters = (waterLiters + 0.25).coerceAtMost(3.0)
                        }
                    },
                )
                HabitMetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Smartphone,
                    iconColor = Secondary,
                    trackingLabel = "-18% wk",
                    value = "3h 40m",
                    detail = "Under 4h limit",
                    progress = (3f * 60f + 40f) / (4f * 60f),
                    progressColor = Secondary,
                    trackingLabelColor = Secondary,
                )
            }
        }
    }
}

@Composable
private fun HabitMetricCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    trackingLabel: String?,
    value: String,
    detail: String,
    progress: Float,
    progressColor: Color,
    actionLabel: String? = null,
    trackingLabelColor: Color = Muted,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .height(148.dp)
            .background(Surface, RoundedCornerShape(10.dp))
            .border(1.dp, Border, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = iconColor,
            )
            when {
                actionLabel != null && onAction != null -> Box(
                    modifier = Modifier
                        .background(PrimaryContainer, RoundedCornerShape(6.dp))
                        .clickable(onClick = onAction)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = actionLabel,
                        color = Primary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                trackingLabel != null -> Text(
                    text = trackingLabel,
                    color = trackingLabelColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                color = OnSurface,
                fontFamily = FontFamily.Monospace,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = detail,
                color = Muted,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(SurfaceLow, RoundedCornerShape(999.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(5.dp)
                    .background(progressColor, RoundedCornerShape(999.dp)),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CareVityDashboardPreview() {
    CareVityDashboard()
}
