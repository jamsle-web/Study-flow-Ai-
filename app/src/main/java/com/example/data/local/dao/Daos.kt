package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun clearUsers()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM smart_notes ORDER BY lastModified DESC")
    fun getAllNotes(): Flow<List<SmartNoteEntity>>

    @Query("SELECT * FROM smart_notes WHERE id = :id")
    suspend fun getNoteById(id: Long): SmartNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: SmartNoteEntity): Long

    @Update
    suspend fun updateNote(note: SmartNoteEntity)

    @Query("DELETE FROM smart_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("DELETE FROM smart_notes")
    suspend fun clearNotes()
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun getAllQuizzes(): Flow<List<QuizEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: QuizEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestionEntity>)

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    suspend fun getQuestionsForQuiz(quizId: Long): List<QuizQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
    fun getAllAttempts(): Flow<List<QuizAttemptEntity>>
}

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM study_plans ORDER BY createdAt DESC")
    fun getAllPlans(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans WHERE id = :planId")
    suspend fun getPlanById(planId: Long): StudyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: StudyPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyPlanTaskEntity>)

    @Query("SELECT * FROM study_plan_tasks WHERE planId = :planId ORDER BY dayNumber ASC")
    fun getTasksForPlan(planId: Long): Flow<List<StudyPlanTaskEntity>>

    @Query("SELECT * FROM study_plan_tasks WHERE planId = :planId ORDER BY dayNumber ASC")
    suspend fun getTasksListForPlan(planId: Long): List<StudyPlanTaskEntity>

    @Query("UPDATE study_plan_tasks SET status = :status WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Long, status: String)

    @Query("DELETE FROM study_plans WHERE id = :id")
    suspend fun deletePlan(id: Long)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM study_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity)

    @Query("SELECT SUM(durationMinutes) FROM study_sessions")
    fun getTotalMinutesFlow(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM study_sessions WHERE activityType = 'LESSON'")
    fun getCompletedLessonsCount(): Flow<Int>
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()
}
