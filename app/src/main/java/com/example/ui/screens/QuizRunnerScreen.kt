package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import org.json.JSONArray

@Composable
fun QuizRunnerScreen(viewModel: MainViewModel) {
    val state by viewModel.quizRunnerState.collectAsState()

    if (state.questions.isEmpty()) {
        viewModel.navigateTo(Screen.QUIZ)
        return
    }

    val currentQ = state.questions[state.currentIndex]
    val optionsList = remember(currentQ) {
        val list = mutableListOf<String>()
        try {
            val jsonArr = JSONArray(currentQ.optionsJson)
            for (i in 0 until jsonArr.length()) list.add(jsonArr.getString(i))
        } catch (e: Exception) {
            list.add("Option A")
            list.add("Option B")
            list.add("Option C")
            list.add("Option D")
        }
        list
    }

    val total = state.questions.size
    val progress = (state.currentIndex + 1).toFloat() / total.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { viewModel.navigateTo(Screen.QUIZ) }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Exit Quiz")
            }
            Text(
                text = "Question ${state.currentIndex + 1} of $total",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = { viewModel.submitQuiz() },
                modifier = Modifier.testTag("submit_quiz_top_btn")
            ) {
                Text("Submit")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Question Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = currentQ.questionText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Options List
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            optionsList.forEachIndexed { index, option ->
                val isSelected = state.selectedOptionIndex == index
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.selectQuizOption(index) }
                        .testTag("quiz_option_$index")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { viewModel.selectQuizOption(index) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Navigation Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                enabled = state.currentIndex > 0,
                onClick = { viewModel.previousQuizQuestion() },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Previous")
            }

            if (state.currentIndex < total - 1) {
                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("next_quiz_question_btn")
                ) {
                    Text("Next Question")
                }
            } else {
                Button(
                    onClick = { viewModel.submitQuiz() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("final_submit_quiz_btn")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Submit Quiz")
                }
            }
        }
    }
}
