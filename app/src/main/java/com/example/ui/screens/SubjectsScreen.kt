package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SubjectCardListSkeleton
import com.example.ui.components.SubjectItemCard
import com.example.ui.viewmodel.MainViewModel

data class SubjectCategory(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val topics: List<String>
)

val allSubjectsList = listOf(
    SubjectCategory(
        name = "Mathematics",
        icon = Icons.Filled.Functions,
        color = Color(0xFF4F46E5),
        topics = listOf("Algebra", "Geometry", "Calculus", "Statistics", "Probability", "Arithmetic", "Trigonometry")
    ),
    SubjectCategory(
        name = "Biology",
        icon = Icons.Filled.Park,
        color = Color(0xFF0D9488),
        topics = listOf("Cell Biology", "Genetics", "Human Biology", "Ecology", "Microbiology", "Evolution")
    ),
    SubjectCategory(
        name = "Agriculture",
        icon = Icons.Filled.Agriculture,
        color = Color(0xFFD97706),
        topics = listOf("Agronomy", "Soil Science", "Crop Production", "Irrigation", "Agricultural Economics", "Plant Science")
    ),
    SubjectCategory(
        name = "Physics",
        icon = Icons.Filled.Bolt,
        color = Color(0xFFE11D48),
        topics = listOf("Mechanics", "Thermodynamics", "Electromagnetism", "Optics", "Quantum Physics", "Waves")
    ),
    SubjectCategory(
        name = "Chemistry",
        icon = Icons.Filled.Science,
        color = Color(0xFF7C3AED),
        topics = listOf("Organic Chemistry", "Inorganic Chemistry", "Physical Chemistry", "Biochemistry", "Stoichiometry")
    ),
    SubjectCategory(
        name = "Computer Science",
        icon = Icons.Filled.Code,
        color = Color(0xFF2563EB),
        topics = listOf("Programming Principles", "Data Structures", "Algorithms", "Database Systems", "Software Engineering")
    ),
    SubjectCategory(
        name = "History",
        icon = Icons.Filled.HistoryEdu,
        color = Color(0xFFB45309),
        topics = listOf("World History", "Ancient Civilizations", "Modern World", "Historiography")
    ),
    SubjectCategory(
        name = "Geography",
        icon = Icons.Filled.Public,
        color = Color(0xFF059669),
        topics = listOf("Physical Geography", "Human Geography", "Cartography", "Climatology")
    ),
    SubjectCategory(
        name = "Economics",
        icon = Icons.Filled.TrendingUp,
        color = Color(0xFF0891B2),
        topics = listOf("Microeconomics", "Macroeconomics", "International Trade", "Financial Markets")
    ),
    SubjectCategory(
        name = "Literature",
        icon = Icons.Filled.MenuBook,
        color = Color(0xFFC026D3),
        topics = listOf("Literary Analysis", "Poetry", "World Classics", "Grammar & Composition")
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsScreen(viewModel: MainViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectCategory by remember { mutableStateOf<SubjectCategory?>(null) }
    val isLoadingContent by viewModel.isLoadingContent.collectAsState()

    val filteredSubjects = allSubjectsList.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.topics.any { topic -> topic.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Explore Subjects & Topics",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search topics like 'Photosynthesis', 'Algebra'...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("subject_search_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoadingContent) {
            SubjectCardListSkeleton(count = 5)
        } else if (selectedSubjectCategory == null) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(filteredSubjects) { subj ->
                    SubjectItemCard(
                        subjectName = subj.name,
                        topicsCount = subj.topics.size,
                        icon = subj.icon,
                        color = subj.color,
                        onClick = { selectedSubjectCategory = subj }
                    )
                }
            }
        } else {
            // Selected Subject Detail with Topics list
            val subj = selectedSubjectCategory!!
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedSubjectCategory = null }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = subj.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Available Learning Topics",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(subj.topics) { topic ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectSubject(subj.name, topic)
                                viewModel.setTutorSubject(subj.name)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = subj.color
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = topic,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    viewModel.setTutorSubject(subj.name)
                                    viewModel.sendTutorMessage("Explain $topic in detail.")
                                    viewModel.navigateTo(com.example.ui.viewmodel.Screen.AI_TUTOR)
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("study_topic_${topic.replace(" ", "_")}")
                            ) {
                                Text("Ask Tutor", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
