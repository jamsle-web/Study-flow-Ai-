package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import org.json.JSONArray

@Composable
fun QuizResultScreen(viewModel: MainViewModel) {
    val state by viewModel.quizRunnerState.collectAsState()

    val total = state.questions.size
    val correct = state.correctCount
    val percentage = state.scorePercentage

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Results Banner Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (percentage >= 70) Color(0xFF065F46) else Color(0xFF991B1B)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = if (percentage >= 70) Icons.Filled.EmojiEvents else Icons.Filled.Replay,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (percentage >= 70) "Great Job! Quiz Passed 🎉" else "Keep Practicing! 💪",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "$percentage% Score • $correct of $total Correct",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = {
                                if (state.quiz != null) {
                                    viewModel.generateAndStartQuiz(
                                        state.quiz!!.subject,
                                        state.quiz!!.topic,
                                        state.quiz!!.difficulty,
                                        total
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            modifier = Modifier.testTag("retry_quiz_btn")
                        ) {
                            Text("Retry Quiz", color = Color.Black)
                        }

                        OutlinedButton(
                            onClick = { viewModel.navigateTo(Screen.QUIZ) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Detailed Answer Review & AI Explanations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        itemsIndexed(state.questions) { index, question ->
            val userAns = state.userAnswers[index]
            val isCorrect = userAns != null && userAns == question.correctIndex

            val optsList = remember(question) {
                val list = mutableListOf<String>()
                try {
                    val arr = JSONArray(question.optionsJson)
                    for (i in 0 until arr.length()) list.add(arr.getString(i))
                } catch (e: Exception) {
                    list.add("Option A")
                    list.add("Option B")
                }
                list
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Q${index + 1}. ${question.questionText}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = null,
                            tint = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    optsList.forEachIndexed { optIdx, optText ->
                        val isUserPick = userAns == optIdx
                        val isRightPick = question.correctIndex == optIdx

                        val bg = when {
                            isRightPick -> Color(0xFF005049)
                            isUserPick && !isRightPick -> Color(0xFF4A1E20)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }

                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "${if (isRightPick) "✓ " else if (isUserPick) "✗ " else "  "}$optText",
                                fontSize = 13.sp,
                                fontWeight = if (isRightPick || isUserPick) FontWeight.Bold else FontWeight.Normal,
                                color = if (isRightPick) Color(0xFFA7F3D0) else if (isUserPick) Color(0xFFFECDD3) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "💡 AI Explanation: ${question.explanation}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
