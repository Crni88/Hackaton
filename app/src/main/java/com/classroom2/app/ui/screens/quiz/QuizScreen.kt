package com.classroom2.app.ui.screens.quiz

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.classroom2.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    navController: NavHostController,
    viewModel: QuizViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Create quiz dialog
    if (uiState.showCreateDialog) {
        CreateQuizDialog(
            onDismiss = { viewModel.toggleCreateDialog() },
            onCreate = { title, question, a, b, c, d, correct, time ->
                viewModel.createQuiz(title, question, a, b, c, d, correct, time)
                viewModel.toggleCreateDialog()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Quiz") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Professor: create button
                    IconButton(onClick = { viewModel.toggleCreateDialog() }) {
                        Icon(Icons.Filled.Add, contentDescription = "Create Quiz")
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
                .padding(horizontal = 20.dp)
        ) {
            if (uiState.activeQuiz != null) {
                ActiveQuizContent(uiState = uiState, viewModel = viewModel)
            } else {
                QuizListContent(uiState = uiState, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ActiveQuizContent(uiState: QuizUiState, viewModel: QuizViewModel) {
    val quiz = uiState.activeQuiz ?: return
    val options = listOf(quiz.optionA, quiz.optionB, quiz.optionC, quiz.optionD)
    val optionLabels = listOf("A", "B", "C", "D")
    val optionColors = listOf(AccentCoral, AccentSky, AccentAmber, AccentLavender)

    // Staggered content entry
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Timer
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
            ) {
                TimerBar(
                    timeRemaining = uiState.timeRemaining,
                    totalTime = quiz.timeLimitSeconds
                )
            }
        }

        // Question
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, delayMillis = 100)) + scaleIn(
                    tween(500, delayMillis = 100),
                    initialScale = 0.9f
                )
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        PrimaryEmerald.copy(alpha = 0.05f),
                                        Color.Transparent
                                    )
                                )
                            )
                    ) {
                        Text(
                            text = quiz.question,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }
        }

        // Answer options with staggered entry
        items(options.size) { index ->
            val isSelected = uiState.selectedOption == index
            val isCorrectAnswer = index == quiz.correctOption
            val accentColor = optionColors[index]

            val borderColor = when {
                !uiState.hasAnswered && isSelected -> PrimaryEmerald
                uiState.hasAnswered && isCorrectAnswer -> SuccessGreen
                uiState.hasAnswered && isSelected && !isCorrectAnswer -> ErrorRed
                else -> DarkSurfaceVariant
            }
            val bgColor = when {
                uiState.hasAnswered && isCorrectAnswer -> SuccessGreen.copy(alpha = 0.1f)
                uiState.hasAnswered && isSelected && !isCorrectAnswer -> ErrorRed.copy(alpha = 0.1f)
                isSelected -> PrimaryEmerald.copy(alpha = 0.08f)
                else -> DarkCard
            }

            // Press animation
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val optionScale by animateFloatAsState(
                targetValue = if (isPressed) 0.97f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "optionScale"
            )

            var optionVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(200L + index * 80L)
                optionVisible = true
            }

            AnimatedVisibility(
                visible = optionVisible,
                enter = fadeIn(tween(300)) + slideInHorizontally(tween(300)) { 40 }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(optionScale)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = !uiState.hasAnswered && uiState.isTimerRunning
                        ) {
                            viewModel.submitAnswer(studentId = 1L, selectedOption = index)
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = CardDefaults.outlinedCardBorder().takeIf { false }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.hasAnswered) borderColor.copy(alpha = 0.2f)
                                    else accentColor.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabels[index],
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.hasAnswered) borderColor else accentColor
                            )
                        }
                        Text(
                            text = options[index],
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Result feedback with bounce animation
        if (uiState.hasAnswered) {
            item {
                val resultScale = remember { Animatable(0.5f) }
                LaunchedEffect(Unit) {
                    resultScale.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }

                Card(
                    modifier = Modifier.scale(resultScale.value),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.isCorrect) SuccessGreen.copy(alpha = 0.15f)
                        else ErrorRed.copy(alpha = 0.15f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            if (uiState.isCorrect) Icons.Filled.EmojiEvents else Icons.Filled.Close,
                            contentDescription = null,
                            tint = if (uiState.isCorrect) SuccessGreen else ErrorRed
                        )
                        Column {
                            Text(
                                text = if (uiState.isCorrect) "Correct! 🎉" else "Incorrect",
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.isCorrect) SuccessGreen else ErrorRed
                            )
                            if (uiState.pointsEarned > 0) {
                                Text(
                                    text = "+${uiState.pointsEarned} points",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live results (professor view)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Live Results", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "${uiState.totalAnswers} responses • ${uiState.correctAnswers} correct",
                        color = TextSecondary
                    )
                    if (uiState.totalAnswers > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { uiState.correctAnswers.toFloat() / uiState.totalAnswers },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryEmerald,
                            trackColor = DarkCard
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerBar(timeRemaining: Int, totalTime: Int) {
    val progress = timeRemaining.toFloat() / totalTime
    val color = when {
        progress > 0.5f -> PrimaryEmerald
        progress > 0.25f -> AccentAmber
        else -> ErrorRed
    }

    // Pulsing effect when low on time
    val pulseAlpha = if (progress <= 0.25f) {
        val infiniteTransition = rememberInfiniteTransition(label = "timerPulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(500),
                repeatMode = RepeatMode.Reverse
            ),
            label = "timerAlpha"
        )
        alpha
    } else {
        1f
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(pulseAlpha)
            ) {
                Icon(
                    Icons.Filled.Timer,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "${timeRemaining}s",
                    style = MaterialTheme.typography.titleMedium,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val animatedProgress by animateFloatAsState(progress, tween(300), label = "timerProgress")
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = DarkSurfaceVariant
        )
    }
}

@Composable
private fun QuizListContent(uiState: QuizUiState, viewModel: QuizViewModel) {
    if (uiState.quizzes.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Floating animation for empty state icon
            val infiniteTransition = rememberInfiniteTransition(label = "emptyFloat")
            val floatY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "floatY"
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.Quiz,
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .offset(y = floatY.dp),
                    tint = TextTertiary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No quizzes yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextSecondary
                )
                Text(
                    "Tap + to create your first quiz",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextTertiary
                )
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(uiState.quizzes) { quiz ->
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "quizCardScale"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            viewModel.createQuiz(
                                quiz.title, quiz.question,
                                quiz.optionA, quiz.optionB,
                                quiz.optionC, quiz.optionD,
                                quiz.correctOption, quiz.timeLimitSeconds
                            )
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(quiz.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(quiz.question, color = TextSecondary, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateQuizDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String, Int, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctOption by remember { mutableIntStateOf(0) }

    // Dialog entry animation
    val dialogScale = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) {
        dialogScale.animateTo(
            1f,
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.scale(dialogScale.value),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            LazyColumn(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "Create Quiz",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Question") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2
                    )
                }
                items(4) { index ->
                    val label = listOf("A", "B", "C", "D")[index]
                    val value = listOf(optionA, optionB, optionC, optionD)[index]
                    val accentColor = listOf(AccentCoral, AccentSky, AccentAmber, AccentLavender)[index]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = correctOption == index,
                            onClick = { correctOption = index },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PrimaryEmerald
                            )
                        )
                        OutlinedTextField(
                            value = value,
                            onValueChange = {
                                when (index) {
                                    0 -> optionA = it
                                    1 -> optionB = it
                                    2 -> optionC = it
                                    3 -> optionD = it
                                }
                            },
                            label = { Text("Option $label") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (question.isNotBlank() && optionA.isNotBlank() && optionB.isNotBlank()) {
                                    onCreate(
                                        title.ifBlank { "Quick Quiz" },
                                        question, optionA, optionB,
                                        optionC.ifBlank { "-" },
                                        optionD.ifBlank { "-" },
                                        correctOption, 30
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryEmerald
                            )
                        ) {
                            Text("Launch Quiz")
                        }
                    }
                }
            }
        }
    }
}
