package com.example.data.repository

import com.example.data.local.dao.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    val userFlow: Flow<UserEntity?> = userDao.getUserFlow()

    suspend fun getUser(): UserEntity? = userDao.getUser()

    suspend fun saveUser(user: UserEntity) {
        userDao.insertOrUpdateUser(user)
    }

    suspend fun clearUser() {
        userDao.clearUsers()
    }
}

class NotesRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<SmartNoteEntity>> = noteDao.getAllNotes()

    suspend fun getNoteById(id: Long): SmartNoteEntity? = noteDao.getNoteById(id)

    suspend fun insertNote(note: SmartNoteEntity): Long = noteDao.insertNote(note)

    suspend fun updateNote(note: SmartNoteEntity) = noteDao.updateNote(note)

    suspend fun deleteNote(id: Long) = noteDao.deleteNote(id)
}

class QuizRepository(private val quizDao: QuizDao) {
    val allQuizzes: Flow<List<QuizEntity>> = quizDao.getAllQuizzes()
    val allAttempts: Flow<List<QuizAttemptEntity>> = quizDao.getAllAttempts()

    suspend fun saveQuizWithQuestions(quiz: QuizEntity, questions: List<QuizQuestionEntity>): Long {
        val quizId = quizDao.insertQuiz(quiz)
        val questionsWithId = questions.map { it.copy(quizId = quizId) }
        quizDao.insertQuestions(questionsWithId)
        return quizId
    }

    suspend fun getQuestionsForQuiz(quizId: Long): List<QuizQuestionEntity> {
        return quizDao.getQuestionsForQuiz(quizId)
    }

    suspend fun recordAttempt(attempt: QuizAttemptEntity) {
        quizDao.insertAttempt(attempt)
    }
}

class StudyPlanRepository(private val studyPlanDao: StudyPlanDao) {
    val allPlans: Flow<List<StudyPlanEntity>> = studyPlanDao.getAllPlans()

    suspend fun savePlanWithTasks(plan: StudyPlanEntity, tasks: List<StudyPlanTaskEntity>): Long {
        val planId = studyPlanDao.insertPlan(plan)
        val tasksWithPlanId = tasks.map { it.copy(planId = planId) }
        studyPlanDao.insertTasks(tasksWithPlanId)
        return planId
    }

    fun getTasksForPlan(planId: Long): Flow<List<StudyPlanTaskEntity>> {
        return studyPlanDao.getTasksForPlan(planId)
    }

    suspend fun updateTaskStatus(taskId: Long, status: String) {
        studyPlanDao.updateTaskStatus(taskId, status)
    }

    suspend fun deletePlan(id: Long) {
        studyPlanDao.deletePlan(id)
    }
}

class ProgressRepository(private val progressDao: ProgressDao) {
    val allSessions: Flow<List<StudySessionEntity>> = progressDao.getAllSessions()
    val totalMinutes: Flow<Int?> = progressDao.getTotalMinutesFlow()
    val completedLessons: Flow<Int> = progressDao.getCompletedLessonsCount()

    suspend fun logSession(session: StudySessionEntity) {
        progressDao.insertSession(session)
    }
}

class ChatRepository(private val chatDao: ChatDao) {
    val allMessages: Flow<List<ChatMessageEntity>> = chatDao.getAllMessages()

    suspend fun addMessage(message: ChatMessageEntity) {
        chatDao.insertMessage(message)
    }

    suspend fun clearChat() {
        chatDao.clearChat()
    }
}
