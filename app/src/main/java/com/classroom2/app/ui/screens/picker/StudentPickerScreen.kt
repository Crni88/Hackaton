package com.classroom2.app.ui.screens.picker

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.classroom2.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentPickerScreen(
    navController: NavHostController,
    viewModel: PickerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Pulsing animation for the selected student
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Spinning animation for the dice icon
    val spinRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinRotation"
    )

    // Animated gradient shift
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientShift"
    )

    // Entry animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        visible = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Random Student Picker") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Display area
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(600)) + scaleIn(tween(600), initialScale = 0.8f)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (uiState.selectedStudent != null)
                                Modifier.scale(pulseScale) else Modifier
                        ),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = if (uiState.isSpinning)
                                        listOf(AccentCoral, AccentAmber)
                                    else if (uiState.selectedStudent != null)
                                        listOf(PrimaryEmerald, AccentSky)
                                    else
                                        listOf(GradientEmeraldStart, GradientAuroraEnd),
                                    start = Offset(gradientOffset, 0f),
                                    end = Offset(gradientOffset + 400f, 400f)
                                ),
                                shape = RoundedCornerShape(28.dp)
                            )
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Avatar circle
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    uiState.isSpinning -> {
                                        val currentStudent = uiState.students.getOrNull(uiState.currentSpinIndex)
                                        Text(
                                            text = currentStudent?.name?.take(2)?.uppercase() ?: "?",
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    uiState.selectedStudent != null -> {
                                        Text(
                                            text = uiState.selectedStudent!!.name.take(2).uppercase(),
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            Icons.Filled.Casino,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Name display
                            val displayName = when {
                                uiState.isSpinning -> uiState.students.getOrNull(uiState.currentSpinIndex)?.name ?: "..."
                                uiState.selectedStudent != null -> uiState.selectedStudent!!.name
                                else -> "Tap to pick!"
                            }

                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            if (uiState.selectedStudent != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uiState.selectedStudent!!.indexNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Pick button with spinning icon during selection
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, delayMillis = 200)) + slideInVertically(tween(400, delayMillis = 200)) { 40 }
            ) {
                Button(
                    onClick = { viewModel.pickRandom() },
                    enabled = !uiState.isSpinning && uiState.students.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentCoral
                    )
                ) {
                    Icon(
                        Icons.Filled.Casino,
                        contentDescription = null,
                        modifier = if (uiState.isSpinning) Modifier.rotate(spinRotation) else Modifier
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        if (uiState.isSpinning) "Picking..." else "Pick Random Student",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Info / seed button
            if (uiState.students.isEmpty()) {
                OutlinedButton(
                    onClick = { viewModel.seedDemoStudents() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PrimaryEmerald
                    )
                ) {
                    Icon(Icons.Filled.GroupAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Demo Students")
                }
            } else {
                Text(
                    text = "${uiState.students.size} students in class",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            if (uiState.selectedStudent != null) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = { viewModel.reset() }) {
                    Text("Reset", color = TextSecondary)
                }
            }
        }
    }
}
