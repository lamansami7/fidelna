package com.lamansami7.fidelna

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF173F35)
private val ForestLight = Color(0xFF245B4A)
private val Cream = Color(0xFFFAF7EF)
private val Gold = Color(0xFFE5B85C)
private val Ink = Color(0xFF202923)
private val Muted = Color(0xFF758078)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FidelnaApp()
            }
        }
    }
}

@Composable
private fun FidelnaApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val items = listOf(
                    "Home" to Icons.Filled.Home,
                    "Learn" to Icons.Filled.AutoStories,
                    "Explore" to Icons.Filled.Explore,
                    "Awards" to Icons.Filled.EmojiEvents
                )
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.second, contentDescription = item.first) },
                        label = { Text(item.first) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(22.dp))
            Header()
            Spacer(Modifier.height(28.dp))
            WelcomeBlock()
            Spacer(Modifier.height(22.dp))
            DailyProgress()
            Spacer(Modifier.height(26.dp))
            SectionTitle("Continue learning", "See all")
            Spacer(Modifier.height(14.dp))
            LessonCard()
            Spacer(Modifier.height(26.dp))
            SectionTitle("Explore Tigrinya", "View all")
            Spacer(Modifier.height(14.dp))
            ExploreCards()
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(15.dp), color = Forest, modifier = Modifier.size(48.dp)) {
            BoxCenter {
                Text("ፊ", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(start = 11.dp)) {
            Text("FIDELNA", color = Forest, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            Text("Your Tigrinya journey", color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.weight(1f))
        Surface(color = Color.White, shape = CircleShape) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFFE58B42), modifier = Modifier.size(18.dp))
                Text(" 1 day", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun WelcomeBlock() {
    Text("SELAM!", color = ForestLight, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    Spacer(Modifier.height(7.dp))
    Text("Your next chapter
starts with ፊ", color = Ink, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("A little Tigrinya every day goes a long way.", color = Muted, fontSize = 14.sp)
}

@Composable
private fun DailyProgress() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Forest),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("DAILY GOAL", color = Color(0xFFBFD3C8), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("You're building a habit", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = Color(0xFF315D4E), shape = CircleShape) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Gold, modifier = Modifier.padding(11.dp).size(23.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("0", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(" / 10 minutes", color = Color(0xFFBFD3C8), fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp, bottom = 5.dp))
            }
            Spacer(Modifier.height(10.dp))
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF426B5D))
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(action, color = ForestLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LessonCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Color(0xFFF4EBD7), shape = RoundedCornerShape(17.dp), modifier = Modifier.size(66.dp)) {
                BoxCenter {
                    Text("ሀ", color = Forest, fontSize = 37.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text("LESSON 01 · THE FIDEL", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(5.dp))
                Text("Meet the first letters", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("5 min · Beginner", color = Muted, fontSize = 11.sp)
            }
            Surface(color = Forest, shape = CircleShape) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Start lesson", tint = Color.White, modifier = Modifier.padding(9.dp).size(22.dp))
            }
        }
    }
}

@Composable
private fun ExploreCards() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ExploreCard("Listen", "Train your ear", Icons.Filled.Headphones, Color(0xFFE9F0E9), Modifier.weight(1f))
        ExploreCard("Read", "Build fluency", Icons.Filled.AutoStories, Color(0xFFF4EBD7), Modifier.weight(1f))
    }
}

@Composable
private fun ExploreCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Surface(color = tint, shape = RoundedCornerShape(13.dp)) {
                Icon(icon, contentDescription = null, tint = Forest, modifier = Modifier.padding(10.dp).size(22.dp))
            }
            Spacer(Modifier.height(13.dp))
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BoxCenter(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) { content() }
}
