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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NoteListSkeleton
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.ExportService
import com.example.utils.PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartNotesScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val notesList by viewModel.notesList.collectAsState()
    val isThinking by viewModel.isAiThinking.collectAsState()
    val isLoadingContent by viewModel.isLoadingContent.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var noteSubject by remember { mutableStateOf("Mathematics") }
    var noteTopic by remember { mutableStateOf("Algebra") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val pdfFile = ExportService.exportNotesToPdf(context, notesList)
            if (pdfFile != null) {
                ExportService.openOrSharePdf(context, pdfFile)
            }
        } else {
            Toast.makeText(context, "Permission required to export PDF files", Toast.LENGTH_SHORT).show()
        }
    }

    val triggerExport = {
        if (notesList.isEmpty()) {
            Toast.makeText(context, "No notes available to export", Toast.LENGTH_SHORT).show()
        } else {
            if (ExportService.hasStoragePermission(context)) {
                val pdfFile = ExportService.exportNotesToPdf(context, notesList)
                if (pdfFile != null) {
                    Toast.makeText(context, "Exporting Smart Notes to PDF...", Toast.LENGTH_SHORT).show()
                    ExportService.openOrSharePdf(context, pdfFile)
                }
            } else {
                if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.S_V2) {
                    permissionLauncher.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                } else {
                    val pdfFile = ExportService.exportNotesToPdf(context, notesList)
                    if (pdfFile != null) {
                        ExportService.openOrSharePdf(context, pdfFile)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Smart Notes",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = triggerExport,
                    modifier = Modifier.testTag("download_notes_pdf_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = "Download as PDF",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("create_note_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Note")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoadingContent || isThinking) {
            NoteListSkeleton(count = 3)
        } else if (notesList.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.EditNote,
                title = "No Smart Notes Yet",
                description = "Create a note manually or upload study material to let AI summarize it for you.",
                actionButtonText = "Create Note",
                onActionClick = { showCreateDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(notesList) { note ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectNote(note) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (note.isAiGenerated) Icons.Filled.AutoAwesome else Icons.Filled.NoteAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = note.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val pdfFile = PdfExporter.generateNotePdf(context, note)
                                            if (pdfFile != null) {
                                                PdfExporter.sharePdf(context, pdfFile)
                                            } else {
                                                Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.testTag("export_note_pdf_${note.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PictureAsPdf,
                                            contentDescription = "Export PDF",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteNote(note.id) },
                                        modifier = Modifier.testTag("delete_note_${note.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete Note",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = note.content,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(note.subject, fontSize = 10.sp) }
                                )
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(note.topic, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Note Dialog
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Smart Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Note Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteSubject,
                        onValueChange = { noteSubject = it },
                        label = { Text("Subject (e.g. Mathematics)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteTopic,
                        onValueChange = { noteTopic = it },
                        label = { Text("Topic (e.g. Algebra)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("Content / Notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteContent.isNotBlank()) {
                            viewModel.createManualNote(
                                title = noteTitle,
                                content = noteContent,
                                subject = noteSubject,
                                topic = noteTopic
                            )
                            showCreateDialog = false
                            noteTitle = ""
                            noteContent = ""
                        }
                    },
                    modifier = Modifier.testTag("save_note_btn")
                ) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
