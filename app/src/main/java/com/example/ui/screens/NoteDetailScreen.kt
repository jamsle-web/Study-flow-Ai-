package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import com.example.utils.PdfExporter

@Composable
fun NoteDetailScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val note by viewModel.selectedNote.collectAsState()
    val isThinking by viewModel.isAiThinking.collectAsState()

    var showFlashcardMode by remember { mutableStateOf(false) }
    var currentFlashcardIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    if (note == null) {
        viewModel.navigateTo(Screen.SMART_NOTES)
        return
    }

    val currentNote = note!!

    val flashcards = listOf(
        Pair("What is the central concept of ${currentNote.topic}?", currentNote.content.take(120) + "..."),
        Pair("How is this applied in problem solving?", "By identifying given variables and following structured analytical steps."),
        Pair("What is a key memory tip for this concept?", "Focus on core equations and definitions before testing recall.")
    )

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        label = "cardFlip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { viewModel.navigateTo(Screen.SMART_NOTES) }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = currentNote.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val pdfFile = PdfExporter.generateNotePdf(context, currentNote)
                    if (pdfFile != null) {
                        PdfExporter.sharePdf(context, pdfFile)
                    } else {
                        Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.testTag("export_note_pdf_btn")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(
                onClick = { viewModel.deleteNote(currentNote.id) },
                modifier = Modifier.testTag("delete_detail_note_btn")
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Tools Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showFlashcardMode = !showFlashcardMode },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("toggle_flashcards_btn")
            ) {
                Icon(Icons.Filled.Style, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showFlashcardMode) "Reader Mode" else "Flashcards", fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = {
                    viewModel.generateAndStartQuiz(
                        subject = currentNote.subject,
                        topic = currentNote.topic,
                        difficulty = "Intermediate",
                        questionCount = 3
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_from_note_btn")
            ) {
                Icon(Icons.Filled.Quiz, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Quiz", fontSize = 12.sp)
            }

            FilledTonalButton(
                onClick = {
                    val pdfFile = PdfExporter.generateNotePdf(context, currentNote)
                    if (pdfFile != null) {
                        PdfExporter.sharePdf(context, pdfFile)
                    } else {
                        Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("export_pdf_toolbar_btn")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export PDF", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (showFlashcardMode) {
            // Interactive Flippable Flashcard
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { isFlipped = !isFlipped }
                    .testTag("interactive_flashcard")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    val currentCard = flashcards[currentFlashcardIndex]
                    if (rotation < 90f) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("QUESTION (Tap to flip)", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(currentCard.first, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                            Text("ANSWER", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(currentCard.second, fontSize = 15.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    enabled = currentFlashcardIndex > 0,
                    onClick = {
                        isFlipped = false
                        currentFlashcardIndex--
                    }
                ) {
                    Text("Previous")
                }

                Text("Card ${currentFlashcardIndex + 1} of ${flashcards.size}", fontSize = 14.sp)

                Button(
                    enabled = currentFlashcardIndex < flashcards.size - 1,
                    onClick = {
                        isFlipped = false
                        currentFlashcardIndex++
                    }
                ) {
                    Text("Next")
                }
            }
        } else {
            // Clean Note Reader View
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SuggestionChip(onClick = {}, label = { Text(currentNote.subject) })
                        SuggestionChip(onClick = {}, label = { Text(currentNote.topic) })
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentNote.content,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
