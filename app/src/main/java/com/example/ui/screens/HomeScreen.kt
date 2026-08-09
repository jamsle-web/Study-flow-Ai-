package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.AppTranslations
import com.example.ui.components.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val user by viewModel.userState.collectAsState()
    val totalStudyMinutes by viewModel.totalStudyMinutes.collectAsState()
    val completedLessons by viewModel.completedLessonsCount.collectAsState()
    val notesList by viewModel.notesList.collectAsState()
    val studyPlansList by viewModel.studyPlansList.collectAsState()
    val quizzesList by viewModel.quizzesList.collectAsState()
    val fileUploadState by viewModel.fileUploadState.collectAsState()
    val isLoadingContent by viewModel.isLoadingContent.collectAsState()

    val userName = user?.fullName ?: "Learner"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Header
        item {
            AppHeader(
                userName = userName,
                greetingKey = "good_morning",
                language = language,
                onProfileClick = { viewModel.navigateTo(Screen.SETTINGS) },
                onSettingsClick = { viewModel.navigateTo(Screen.SETTINGS) }
            )
        }

        // Today's Progress Section with Skeleton State
        item {
            if (isLoadingContent) {
                DashboardProgressSkeletonCard()
            } else {
                ProgressRingCard(
                    studyMinutes = totalStudyMinutes ?: 45,
                    goalMinutes = 180,
                    lessonsCount = completedLessons,
                    quizScoreAvg = 85,
                    streakDays = 7,
                    language = language
                )
            }
        }

        // Quick Action Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick AI Tools",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(
                        onClick = { viewModel.triggerContentRefresh() },
                        modifier = Modifier.testTag("refresh_home_content_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh Content",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ActionCard(
                        title = "AI Tutor",
                        subtitle = "Ask questions & get instant explanations",
                        icon = Icons.Filled.AutoAwesome,
                        gradientColors = listOf(Color(0xFF381E72), Color(0xFF211F26)),
                        onClick = { viewModel.navigateTo(Screen.AI_TUTOR) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ai_tutor_card")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    ActionCard(
                        title = "Smart Notes",
                        subtitle = "AI Summarizer & Flashcards",
                        icon = Icons.Filled.EditNote,
                        gradientColors = listOf(Color(0xFF005049), Color(0xFF211F26)),
                        onClick = { viewModel.navigateTo(Screen.SMART_NOTES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_smart_notes_card")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ActionCard(
                        title = "AI Quiz",
                        subtitle = "Test knowledge with custom quizzes",
                        icon = Icons.Filled.Quiz,
                        gradientColors = listOf(Color(0xFF4A1E20), Color(0xFF211F26)),
                        onClick = { viewModel.navigateTo(Screen.QUIZ) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ai_quiz_card")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    ActionCard(
                        title = "Upload Material",
                        subtitle = "Upload PDF/Docs for AI Analysis",
                        icon = Icons.Filled.CloudUpload,
                        gradientColors = listOf(Color(0xFF4A4458), Color(0xFF2B2930)),
                        onClick = { viewModel.openFileUploadModal() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_upload_material_card")
                    )
                }
            }
        }

        // Recommended for You Section
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = AppTranslations.getString("recommended_for_you", language),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (isLoadingContent) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(3) {
                            SubjectPillSkeleton()
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            RecommendationPillCard(
                                title = "Quadratic Equations",
                                subject = "Mathematics",
                                icon = Icons.Filled.Functions,
                                onClick = {
                                    viewModel.selectSubject("Mathematics", "Algebra")
                                }
                            )
                        }
                        item {
                            RecommendationPillCard(
                                title = "Photosynthesis & Cellular Respiration",
                                subject = "Biology",
                                icon = Icons.Filled.Park,
                                onClick = {
                                    viewModel.selectSubject("Biology", "Cell Biology")
                                }
                            )
                        }
                        item {
                            RecommendationPillCard(
                                title = "Crop Production & Irrigation",
                                subject = "Agriculture",
                                icon = Icons.Filled.Agriculture,
                                onClick = {
                                    viewModel.selectSubject("Agriculture", "Crop Production")
                                }
                            )
                        }
                    }
                }
            }
        }

        // Recent Smart Notes Section
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppTranslations.getString("recent_notes", language),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = { viewModel.navigateTo(Screen.SMART_NOTES) },
                        modifier = Modifier.testTag("see_all_notes_btn")
                    ) {
                        Text("See All")
                    }
                }

                if (isLoadingContent) {
                    NoteListSkeleton(count = 2)
                } else if (notesList.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No notes created yet. Click Smart Notes to create your first AI note!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        notesList.take(3).forEach { note ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectNote(note) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (note.isAiGenerated) Icons.Filled.AutoAwesome else Icons.Filled.NoteAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = note.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${note.subject} • ${note.topic}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // File Upload Dialog
    FileUploadModalDialog(
        isOpen = fileUploadState.isModalOpen,
        isUploading = fileUploadState.isUploading,
        isProcessing = fileUploadState.isProcessing,
        fileName = fileUploadState.fileName,
        successMessage = fileUploadState.successMessage,
        onDismiss = { viewModel.closeFileUploadModal() },
        onFileSelected = { name, content ->
            viewModel.processUploadedFile(name, content)
        }
    )
}

@Composable
fun RecommendationPillCard(
    title: String,
    subject: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subject,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
