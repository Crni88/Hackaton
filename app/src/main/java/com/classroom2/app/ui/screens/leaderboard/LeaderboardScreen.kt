package com.classroom2.app.ui.screens.leaderboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.classroom2.app.data.local.entity.Student
import com.classroom2.app.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    navController: NavHostController,
    viewModel: LeaderboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Entry animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Top 3 podium
            if (uiState.students.size >= 3) {
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(600)) + scaleIn(tween(600), initialScale = 0.85f)
                    ) {
                        PodiumSection(
                            first = uiState.students[0],
                            second = uiState.students[1],
                            third = uiState.students[2]
                        )
                    }
                }
            }

            // Header
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400, delayMillis = 200)) + slideInHorizontally(tween(400, delayMillis = 200)) { -20 }
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("All Rankings", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "${uiState.totalStudents} students",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Full list with staggered entry
            itemsIndexed(uiState.students) { index, student ->
                var rowVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(300L + index * 60L)
                    rowVisible = true
                }
                AnimatedVisibility(
                    visible = rowVisible,
                    enter = fadeIn(tween(300)) + slideInHorizontally(tween(300)) { 30 }
                ) {
                    LeaderboardRow(rank = index + 1, student = student)
                }
            }

            if (uiState.students.isEmpty()) {
                item {
                    // Floating empty icon
                    val infiniteTransition = rememberInfiniteTransition(label = "emptyFloat")
                    val floatY by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 10f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(2000, easing = EaseInOutSine),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "floatY"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(80.dp)
                                    .offset(y = floatY.dp),
                                tint = TextTertiary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No students yet", style = MaterialTheme.typography.titleLarge, color = TextSecondary)
                            Text("Points are earned through attendance and quizzes", color = TextTertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumSection(first: Student, second: Student, third: Student) {
    // Animated shimmer on podium
    val infiniteTransition = rememberInfiniteTransition(label = "podiumShimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerOffset"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFD700).copy(alpha = 0.15f),
                            PrimaryEmerald.copy(alpha = 0.12f),
                            AccentLavender.copy(alpha = 0.10f)
                        ),
                        start = Offset(shimmerOffset, 0f),
                        end = Offset(shimmerOffset + 400f, 300f)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // 2nd place
                PodiumItem(student = second, rank = 2, height = 90.dp, color = Color(0xFFC0C0C0))
                // 1st place
                PodiumItem(student = first, rank = 1, height = 120.dp, color = Color(0xFFFFD700))
                // 3rd place
                PodiumItem(student = third, rank = 3, height = 70.dp, color = Color(0xFFCD7F32))
            }
        }
    }
}

@Composable
private fun PodiumItem(
    student: Student,
    rank: Int,
    height: androidx.compose.ui.unit.Dp,
    color: Color
) {
    // Scale animation for rank 1
    val animatedScale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        delay(if (rank == 1) 200L else if (rank == 2) 400L else 600L)
        animatedScale.animateTo(
            1f,
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.scale(animatedScale.value)
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(if (rank == 1) 56.dp else 44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = student.name.take(2).uppercase(),
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = if (rank == 1) 18.sp else 14.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = student.name.split(" ").first(),
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${student.totalPoints} pts",
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        Spacer(modifier = Modifier.height(4.dp))
        // Podium bar
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(height)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(color.copy(alpha = 0.3f)),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "#$rank",
                modifier = Modifier.padding(top = 8.dp),
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, student: Student) {
    val medalColor = when (rank) {
        1 -> Color(0xFFFFD700)
        2 -> Color(0xFFC0C0C0)
        3 -> Color(0xFFCD7F32)
        else -> null
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rank
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        medalColor?.copy(alpha = 0.2f) ?: DarkSurfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (medalColor != null) {
                    Icon(
                        Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = medalColor,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = "$rank",
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            // Name & index
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${student.attendanceCount} classes • ${student.quizzesTaken} quizzes",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            // Points
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${student.totalPoints}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryEmerald,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
