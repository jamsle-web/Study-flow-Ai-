package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "user_default",
    val fullName: String,
    val email: String,
    val preferredLanguage: String = "en",
    val learningLevel: String = "Intermediate",
    val favoriteSubjects: String = "Mathematics, Biology, Programming",
    val studyGoals: String = "Master core concepts and improve quiz scores",
    val profilePhotoUri: String? = null,
    val isGuest: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "smart_notes")
data class SmartNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val subject: String,
    val topic: String,
    val tags: String = "",
    val isAiGenerated: Boolean = false,
    val summaryBulletsJson: String = "[]",
    val flashcardsJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis(),
    val lastModified: Long = System.currentTimeMillis()
)

@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val topic: String,
    val difficulty: String,
    val questionCount: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: Long,
    val questionText: String,
    val optionsJson: String, // List of string options
    val correctIndex: Int,
    val explanation: String
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: Long,
    val quizTitle: String,
    val scorePercentage: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val timeSpentSeconds: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val goal: String,
    val targetDate: String,
    val currentLevel: String,
    val dailyMinutes: Int,
    val totalDays: Int,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_plan_tasks")
data class StudyPlanTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dayNumber: Int,
    val topic: String,
    val activityDescription: String,
    val objective: String,
    val estimatedMinutes: Int,
    val status: String = "NOT_STARTED" // NOT_STARTED, IN_PROGRESS, COMPLETED
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val durationMinutes: Int,
    val activityType: String, // LESSON, QUIZ, TUTOR, NOTES
    val quizScore: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // USER, AI
    val text: String,
    val subject: String = "General",
    val difficulty: String = "Intermediate",
    val timestamp: Long = System.currentTimeMillis()
)
