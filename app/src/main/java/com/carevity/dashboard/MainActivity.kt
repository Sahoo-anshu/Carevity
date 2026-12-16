package com.carevity.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Obsidian = Color(0xFF11161A)
private val Surface = Color(0xFF1A2026)
private val Border = Color(0xFF2E3742)
private val OnSurface = Color(0xFFF1F5F9)
private val Secondary = Color(0xFFFB923C)
private val Muted = Color(0xFF94A3B8)
private val NavSurface = Color(0xFF1A2026)
private val VoiceOrb = Color(0xFF202326)
private val Primary = Color(0xFF2DD4BF)
private val OnPrimary = Color(0xFF042F2E)
private val PrimaryContainer = Color(0xFF134E4A)
private const val CURRENT_USER_NAME = "Alex"

private enum class Destination(
    val label: String,
) {
    Twin("Twin"),
    Coach("Coach"),
    AI("AI"),
    Squad("Squad"),
    Scorecard("Scorecard"),
}

private enum class ChallengeCategory(
    val label: String,
) {
    Daily("Daily Micro"),
    ThirtyDay("30-Day Quests"),
    Squad("Squad Quests"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CareVityDashboard()
        }
    }
}

@Composable
fun CareVityDashboard() {
    var selectedDestination by remember {
        mutableStateOf(Destination.Twin)
    }

    Scaffold(
        containerColor = Obsidian,
        bottomBar = {
            CareVityNavigationBar(
                selectedDestination = selectedDestination,
                onDestinationSelected = { selectedDestination = it },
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
                Destination.Twin -> TwinDashboard()
                Destination.AI -> AiCoachDashboard()
                else -> BlankDestination()
            }
        }
    }
}

@Composable
private fun AiCoachDashboard() {
    var selectedLanguage by remember { mutableStateOf("English") }
    var isPreviewing by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf<String?>(null) }
    var coachReply by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isPreviewing, selectedLanguage) {
        if (isPreviewing) {
            delay(1_600)
            val demoTurn = voiceDemoTurn(selectedLanguage)
            transcript = demoTurn.first
            coachReply = demoTurn.second
            isPreviewing = false
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 390.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 32.dp),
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
                Text(
                    text = "AI Voice Coach",
                    color = OnSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "MULTILINGUAL",
                    color = Secondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("English", "हिन्दी", "Hinglish").forEach { language ->
                    VoiceLanguageChip(
                        text = language,
                        selected = language == selectedLanguage,
                        onClick = { selectedLanguage = language },
                    )
                }
            }

            VoiceCoachPanel(
                isPreviewing = isPreviewing,
                transcript = transcript,
                coachReply = coachReply,
                onMicClick = {
                    if (isPreviewing) {
                        isPreviewing = false
                    } else {
                        transcript = null
                        coachReply = null
                        isPreviewing = true
                    }
                },
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "TRY ASKING",
                    color = Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VoicePromptChip("Log my water") {
                        isPreviewing = false
                        transcript = "Log my water"
                        coachReply = promptDemoReply("Log my water", selectedLanguage)
                    }
                    VoicePromptChip("I'm feeling tired") {
                        isPreviewing = false
                        transcript = "I'm feeling tired"
                        coachReply = promptDemoReply("I'm feeling tired", selectedLanguage)
                    }
                }
            }
        }
    }
}

private fun voiceDemoTurn(language: String): Pair<String, String> = when (language) {
    "हिन्दी" -> Pair(
        "आज सुबह बहुत व्यस्त थी और ऊर्जा कम लग रही है।",
        "5 मिनट का स्ट्रेच ब्रेक लें और एक गिलास पानी पिएँ। आज के लक्ष्य हल्के रखेंगे।",
    )
    "Hinglish" -> Pair(
        "Aaj morning bahut busy thi aur energy low lag rahi hai.",
        "5-minute stretch break lo aur ek glass paani piyo. Aaj goals ko manageable rakhte hain.",
    )
    else -> Pair(
        "I had a busy morning and feel low on energy.",
        "Try a short stretch break and a glass of water. We'll keep today's goals manageable.",
    )
}

private fun promptDemoReply(prompt: String, language: String): String = when (language) {
    "हिन्दी" -> if (prompt == "Log my water") {
        "पानी पीने का अच्छा रिमाइंडर। दिनभर थोड़ा-थोड़ा पानी पीते रहें।"
    } else {
        "थोड़ा स्ट्रेच करें और पानी पिएँ। आज अपने लक्ष्य आराम से पूरे करें।"
    }
    "Hinglish" -> if (prompt == "Log my water") {
        "Paani peene ka achha reminder. Din bhar thoda-thoda paani peete raho."
    } else {
        "Thoda stretch karo aur paani piyo. Aaj goals ko manageable rakhte hain."
    }
    else -> if (prompt == "Log my water") {
        "Good hydration reminder. Keep sipping water through the day."
    } else {
        "Try a short stretch and a glass of water. Keep today's goals manageable."
    }
}

@Composable
private fun ChallengeHubContent(
    modifier: Modifier = Modifier,
    showAllCategories: Boolean = false,
) {
    var selectedCategory by remember {
        mutableStateOf(ChallengeCategory.Daily)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Challenges Hub",
                color = OnSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Stack daily micro-wins, 30-day Twin quests, and squad multipliers.",
                color = Muted,
                fontSize = 14.sp,
            )
        }

        if (showAllCategories) {
            DailyChallenges()
            ThirtyDayChallenges()
            SquadChallenges()
        } else {
            ChallengeTabs(
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it },
            )

            when (selectedCategory) {
                ChallengeCategory.Daily -> DailyChallenges()
                ChallengeCategory.ThirtyDay -> ThirtyDayChallenges()
                ChallengeCategory.Squad -> SquadChallenges()
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ChallengeTabs(
            selectedCategory: ChallengeCategory,
            onCategorySelected: (ChallengeCategory) -> Unit,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Obsidian, RoundedCornerShape(8.dp))
                    .border(1.dp, Border, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ChallengeCategory.entries.forEach { category ->
                    val selected = category == selectedCategory

                    Box(
                        modifier = Modifier
                            .weight(1f)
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
                            .clickable { onCategorySelected(category) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = category.label,
                            color = if (selected) Primary else Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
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
private fun TwinDashboard() {
    Column(
        modifier = Modifier
            .widthIn(max = 390.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 32.dp),
    ) {
        DashboardHeader()

        Spacer(modifier = Modifier.height(36.dp))

        TwinHeroCard(
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        HabitPillarsSection(
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        ChallengeHubContent(
            modifier = Modifier.padding(horizontal = 16.dp),
            showAllCategories = true,
        )
    }
}

@Composable
private fun TwinHeroCard(modifier: Modifier = Modifier) {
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
                        text = "$CURRENT_USER_NAME's Digital Twin",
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
private fun VoiceLanguageChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (selected) Primary else Surface,
                shape = RoundedCornerShape(999.dp),
            )
            .border(
                width = 1.dp,
                color = if (selected) Primary else Border,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) OnPrimary else OnSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun VoiceCoachPanel(
    isPreviewing: Boolean,
    transcript: String?,
    coachReply: String?,
    onMicClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .background(PrimaryContainer, RoundedCornerShape(999.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = when {
                    isPreviewing -> "PREVIEWING DEMO"
                    coachReply != null -> "DEMO REPLY READY"
                    else -> "FRONTEND DEMO"
                },
                color = Primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Box(
            modifier = Modifier
                .size(156.dp)
                .background(VoiceOrb, CircleShape)
                .border(
                    width = if (isPreviewing) 3.dp else 0.dp,
                    color = Primary,
                    shape = CircleShape,
                )
                .clickable(onClick = onMicClick),
            contentAlignment = Alignment.Center,
        ) {
            VoiceMicIcon()
        }

        Text(
            text = "How can I help today?",
            color = OnSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = when {
                isPreviewing -> "Generating a sample coach reply…"
                transcript != null -> "Demo only · no audio was recorded."
                else -> "Tap the mic to preview a conversation. No audio is recorded."
            },
            color = Muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )

        if (transcript != null && coachReply != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Obsidian, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "YOU",
                    color = Primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = transcript,
                    color = OnSurface,
                    fontSize = 13.sp,
                )
                Text(
                    text = "CARE VITY COACH · DEMO",
                    color = Secondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = coachReply,
                    color = Muted,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun VoiceMicIcon() {
    Canvas(modifier = Modifier.size(112.dp)) {
        drawVoiceMic(OnSurface)
    }
}

private fun DrawScope.drawVoiceMic(color: Color) {
    val scale = size.minDimension / 24f
    val stroke = 1.4f * scale
    val micBody = Path().apply {
        moveTo(12f * scale, 2f * scale)
        quadraticTo(8.5f * scale, 2f * scale, 8.5f * scale, 5.5f * scale)
        lineTo(8.5f * scale, 12f * scale)
        quadraticTo(8.5f * scale, 15.5f * scale, 12f * scale, 15.5f * scale)
        quadraticTo(15.5f * scale, 15.5f * scale, 15.5f * scale, 12f * scale)
        lineTo(15.5f * scale, 5.5f * scale)
        quadraticTo(15.5f * scale, 2f * scale, 12f * scale, 2f * scale)
        close()
    }
    drawPath(
        path = micBody,
        color = color,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    val micStand = Path().apply {
        moveTo(5f * scale, 10f * scale)
        lineTo(5f * scale, 12f * scale)
        quadraticTo(5f * scale, 18.5f * scale, 12f * scale, 18.5f * scale)
        quadraticTo(19f * scale, 18.5f * scale, 19f * scale, 12f * scale)
        lineTo(19f * scale, 10f * scale)
        moveTo(12f * scale, 18.5f * scale)
        lineTo(12f * scale, 22f * scale)
        moveTo(8f * scale, 22f * scale)
        lineTo(16f * scale, 22f * scale)
    }
    drawPath(
        path = micStand,
        color = color,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
}

@Composable
private fun VoicePromptChip(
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
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = Border,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            },
        containerColor = NavSurface,
        contentColor = OnSurface,
    ) {
        Destination.entries.forEach { destination ->
            val selected = destination == selectedDestination

            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationSelected(destination) },
                icon = {
                    NavigationIcon(
                        destination = destination,
                        color = if (selected) Primary else Muted,
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary,
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted,
                    indicatorColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun NavigationIcon(
    destination: Destination,
    color: Color,
) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val scale = size.minDimension / 24f
        val stroke = 2.2f * scale

        fun point(x: Float, y: Float) = Offset(x * scale, y * scale)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                color = color,
                start = point(x1, y1),
                end = point(x2, y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }

        when (destination) {
            Destination.Twin -> {
                drawCircle(color, radius = 2.1f * scale, center = point(12f, 4.5f))
                line(12f, 8f, 12f, 17f)
                line(5f, 9f, 19f, 9f)
                line(5f, 7.5f, 5f, 10.5f)
                line(19f, 7.5f, 19f, 10.5f)
                line(12f, 17f, 7.5f, 22f)
                line(12f, 17f, 16.5f, 22f)
            }

            Destination.Coach -> {
                line(4f, 10f, 4f, 14f)
                line(8f, 7f, 8f, 17f)
                line(12f, 4f, 12f, 20f)
                line(16f, 8f, 16f, 16f)
                line(20f, 10f, 20f, 14f)
            }

            Destination.AI -> {
                drawCircle(
                    color = VoiceOrb,
                    radius = size.minDimension / 2f,
                    center = point(12f, 12f),
                )
                drawVoiceMic(OnSurface)
            }

            Destination.Squad -> {
                drawCircle(color, radius = 2f * scale, center = point(12f, 5.5f))
                drawCircle(color, radius = 1.7f * scale, center = point(5f, 8f))
                drawCircle(color, radius = 1.7f * scale, center = point(19f, 8f))
                line(8f, 12f, 10f, 10f)
                line(10f, 10f, 14f, 10f)
                line(14f, 10f, 16f, 12f)
                line(8f, 12f, 8f, 18f)
                line(16f, 12f, 16f, 18f)
                line(8f, 18f, 16f, 18f)
                line(2.5f, 17f, 5.5f, 17f)
                line(18.5f, 17f, 21.5f, 17f)
                line(5f, 13f, 6.5f, 12f)
                line(19f, 13f, 17.5f, 12f)
            }

            Destination.Scorecard -> {
                line(4f, 19f, 9f, 14f)
                line(9f, 14f, 13f, 16f)
                line(13f, 16f, 20f, 8f)
                line(16.5f, 8f, 20f, 8f)
                line(20f, 8f, 20f, 11.5f)
                line(6f, 7f, 6f, 11f)
                line(4f, 9f, 8f, 9f)
                line(18f, 3f, 18f, 6f)
                line(16.5f, 4.5f, 19.5f, 4.5f)
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .offset(y = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.padding(start = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Primary, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                ShieldMark()
            }
            Text(
                text = "CareVity",
                color = OnSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        Row(
            modifier = Modifier.padding(end = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderChip(
                modifier = Modifier.width(90.dp),
                icon = "🔥",
                text = "18d",
                containerColor = Surface,
                contentColor = Secondary,
                bordered = true,
            )
            HeaderChip(
                modifier = Modifier.width(112.dp),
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
private fun ShieldMark() {
    Canvas(modifier = Modifier.size(28.dp)) {
        val shield = Path().apply {
            moveTo(size.width * 0.50f, size.height * 0.08f)
            cubicTo(
                size.width * 0.38f,
                size.height * 0.18f,
                size.width * 0.22f,
                size.height * 0.18f,
                size.width * 0.12f,
                size.height * 0.22f,
            )
            lineTo(size.width * 0.12f, size.height * 0.48f)
            cubicTo(
                size.width * 0.12f,
                size.height * 0.72f,
                size.width * 0.28f,
                size.height * 0.88f,
                size.width * 0.50f,
                size.height * 0.96f,
            )
            cubicTo(
                size.width * 0.72f,
                size.height * 0.88f,
                size.width * 0.88f,
                size.height * 0.72f,
                size.width * 0.88f,
                size.height * 0.48f,
            )
            lineTo(size.width * 0.88f, size.height * 0.22f)
            cubicTo(
                size.width * 0.78f,
                size.height * 0.18f,
                size.width * 0.62f,
                size.height * 0.18f,
                size.width * 0.50f,
                size.height * 0.08f,
            )
            close()
        }

        drawPath(shield, OnPrimary)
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
                HabitCard(modifier = Modifier.weight(1f))
                HabitCard(modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HabitCard(modifier = Modifier.weight(1f))
                HabitCard(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HabitCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(124.dp)
            .border(
                width = 1.dp,
                color = Border,
                shape = RoundedCornerShape(12.dp),
            )
            .background(
                color = Surface,
                shape = RoundedCornerShape(12.dp),
            ),
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CareVityDashboardPreview() {
    CareVityDashboard()
}
