package com.classroom2.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.classroom2.app.navigation.Routes
import com.classroom2.app.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Staggered entry animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Header with role toggle
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { -40 }
            ) {
                HeaderSection(
                    isProfessor = uiState.isProfessor,
                    name = if (uiState.isProfessor) uiState.professorName else uiState.studentName,
                    onToggleRole = { viewModel.toggleRole() }
                )
            }
        }

        // Hero stats card
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(600, delayMillis = 150)) + slideInVertically(tween(600, delayMillis = 150)) { 60 }
            ) {
                HeroStatsCard(uiState = uiState)
            }
        }

        // Section title
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, delayMillis = 300)) + slideInHorizontally(tween(400, delayMillis = 300)) { -30 }
            ) {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Feature cards grid
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, delayMillis = 400))
            ) {
                FeatureCardsGrid(
                    isProfessor = uiState.isProfessor,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
        }
    }
}

@Composable
private fun HeaderSection(
    isProfessor: Boolean,
    name: String,
    onToggleRole: () -> Unit
) {
    // Animate the role chip color
    val chipColor by animateColorAsState(
        targetValue = if (isProfessor) AccentLavender else PrimaryEmerald,
        animationSpec = tween(400),
        label = "chipColor"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Welcome back,",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Text(
                text = name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Role toggle chip with animated color
        Surface(
            onClick = onToggleRole,
            shape = RoundedCornerShape(20.dp),
            color = chipColor.copy(alpha = 0.15f),
            modifier = Modifier.height(40.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isProfessor) Icons.Filled.School else Icons.Filled.Person,
                    contentDescription = null,
                    tint = chipColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isProfessor) "Professor" else "Student",
                    style = MaterialTheme.typography.labelLarge,
                    color = chipColor
                )
            }
        }
    }
}

@Composable
private fun HeroStatsCard(uiState: HomeUiState) {
    // Animated gradient shift
    val infiniteTransition = rememberInfiniteTransition(label = "heroGradient")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientShift"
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
                            GradientEmeraldStart,
                            GradientAuroraEnd,
                            GradientEmeraldEnd
                        ),
                        start = Offset(gradientOffset, 0f),
                        end = Offset(gradientOffset + 500f, 400f)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Today's Overview",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatItem(
                        value = "${uiState.presentToday}/${uiState.totalStudents}",
                        label = "Present",
                        icon = Icons.Filled.Groups
                    )
                    StatItem(
                        value = "${uiState.quizzesCreated}",
                        label = "Quizzes",
                        icon = Icons.Filled.Quiz
                    )
                    StatItem(
                        value = "${uiState.averageScore}%",
                        label = "Avg Score",
                        icon = Icons.Filled.TrendingUp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun FeatureCardsGrid(
    isProfessor: Boolean,
    onNavigate: (String) -> Unit
) {
    val features = if (isProfessor) {
        listOf(
            FeatureItem("QR Attendance", "Generate code", Icons.Filled.QrCode2, PrimaryEmerald, Routes.QR_GENERATOR),
            FeatureItem("Live Quiz", "Create quiz", Icons.Filled.Quiz, AccentCoral, Routes.QUIZ),
            FeatureItem("Pick Student", "Random call", Icons.Filled.Casino, AccentAmber, Routes.STUDENT_PICKER),
            FeatureItem("AI Assistant", "Ask anything", Icons.Filled.AutoAwesome, AccentSky, Routes.AI_ASSISTANT),
            FeatureItem("Leaderboard", "View scores", Icons.Filled.EmojiEvents, AccentLavender, Routes.LEADERBOARD)
        )
    } else {
        listOf(
            FeatureItem("Scan QR", "Mark presence", Icons.Filled.QrCodeScanner, PrimaryEmerald, Routes.QR_SCANNER),
            FeatureItem("Live Quiz", "Answer now", Icons.Filled.Quiz, AccentCoral, Routes.QUIZ),
            FeatureItem("AI Assistant", "Get help", Icons.Filled.AutoAwesome, AccentSky, Routes.AI_ASSISTANT),
            FeatureItem("Leaderboard", "My ranking", Icons.Filled.EmojiEvents, AccentLavender, Routes.LEADERBOARD)
        )
    }

    // Staggered entry for each card row
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        features.chunked(2).forEachIndexed { rowIndex, rowItems ->
            var rowVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(rowIndex * 100L)
                rowVisible = true
            }
            AnimatedVisibility(
                visible = rowVisible,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { 30 }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { feature ->
                        FeatureCard(
                            feature = feature,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(feature.route) }
                        )
                    }
                    // Fill empty space if odd number
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    feature: FeatureItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Press-to-scale animation
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardScale"
    )

    Card(
        modifier = modifier
            .height(140.dp)
            .scale(cardScale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkCard
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon container with glow-like gradient bg
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                feature.color.copy(alpha = 0.25f),
                                feature.color.copy(alpha = 0.08f)
                            ),
                            radius = 80f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = feature.title,
                    tint = feature.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column {
                Text(
                    text = feature.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = feature.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

private data class FeatureItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val route: String
)
