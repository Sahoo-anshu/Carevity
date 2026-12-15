package com.carevity.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Obsidian = Color(0xFF11161A)
private val Surface = Color(0xFF1A2026)
private val Border = Color(0xFF2E3742)
private val OnSurface = Color(0xFFF1F5F9)
private val Secondary = Color(0xFFFB923C)
private val Muted = Color(0xFF94A3B8)
private val NavSurface = Color(0xFF1A2026)
private val Primary = Color(0xFF2DD4BF)

private enum class Destination(
    val label: String,
    val icon: String,
) {
    Twin("Twin", "♿"),
    Coach("Coach", "≋"),
    Challenges("Challenges", "♛"),
    Squad("Squad", "♟"),
    Scorecard("Scorecard", "↗"),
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
                else -> BlankDestination()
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
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        DashboardHeader()

        Spacer(modifier = Modifier.height(28.dp))

        HabitPillarsSection()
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
        modifier = Modifier.fillMaxWidth(),
        containerColor = NavSurface,
        contentColor = OnSurface,
    ) {
        Destination.entries.forEach { destination ->
            val selected = destination == selectedDestination

            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationSelected(destination) },
                icon = {
                    Text(
                        text = destination.icon,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        fontSize = 12.sp,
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
private fun DashboardHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "CareVity",
            color = OnSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun HabitPillarsSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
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
