package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AIService
import com.example.data.i18n.AppLanguage
import com.example.data.local.AppDatabase
import com.example.data.local.entities.*
import com.example.data.network.ConnectivityObserver
import com.example.data.network.NetworkConnectivityObserver
import com.example.data.repository.*
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

enum class Screen {
    SPLASH,
    AUTH_WELCOME,
    HOME,
    SUBJECTS,
    SUBJECT_DETAIL,
    AI_TUTOR,
    SMART_NOTES,
    NOTE_DETAIL,
    QUIZ,
    QUIZ_RUNNER,
    QUIZ_RESULT,
    STUDY_PLANS,
    PLAN_DETAIL,
    PROGRESS,
    SETTINGS
}

data class QuizRunnerState(
    val quiz: QuizEntity? = null,
    val questions: List<QuizQuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val userAnswers: MutableMap<Int, Int> = mutableMapOf(), // questionIndex -> selectedOptionIndex
    val isSubmitted: Boolean = false,
    val scorePercentage: Int = 0,
    val correctCount: Int = 0,
    val timeSpentSeconds: Int = 0,
    val startTimeMillis: Long = 0L
)

data class FileUploadState(
    val isModalOpen: Boolean = false,
    val fileName: String? = null,
    val fileSizeKb: Int = 0,
    val fileContentText: String? = null,
    val isUploading: Boolean = false,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val userRepository = UserRepository(db.userDao())
    val notesRepository = NotesRepository(db.noteDao())
    val quizRepository = QuizRepository(db.quizDao())
    val studyPlanRepository = StudyPlanRepository(db.studyPlanDao())
    val progressRepository = ProgressRepository(db.progressDao())
    val chatRepository = ChatRepository(db.chatDao())
    val aiService = AIService()

    // Network Connectivity Observer Service
    private val connectivityObserver = NetworkConnectivityObserver(application)

    val networkStatus: StateFlow<ConnectivityObserver.Status> = connectivityObserver.observe()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = if (connectivityObserver.isCurrentlyConnected()) ConnectivityObserver.Status.Available else ConnectivityObserver.Status.Unavailable
        )

    val isOffline: StateFlow<Boolean> = networkStatus.map { status ->
        status != ConnectivityObserver.Status.Available
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = !connectivityObserver.isCurrentlyConnected()
    )

    // Navigation State
    private val _currentScreen = MutableStateFlow(Screen.SPLASH)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // SharedPreferences for persistent settings
    private val prefs = application.getSharedPreferences("studyflow_settings_prefs", Context.MODE_PRIVATE)

    // Language & Theme Settings
    private val _currentLanguage = MutableStateFlow(
        try {
            AppLanguage.fromCode(prefs.getString("app_language", "en") ?: "en")
        } catch (e: Exception) {
            AppLanguage.ENGLISH
        }
    )
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _themeMode = MutableStateFlow(
        when (prefs.getString("theme_mode", "DARK")) {
            "SYSTEM" -> ThemeMode.SYSTEM
            "LIGHT" -> ThemeMode.LIGHT
            else -> ThemeMode.DARK
        }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _isDarkTheme = MutableStateFlow<Boolean?>(
        when (_themeMode.value) {
            ThemeMode.SYSTEM -> null
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
    )
    val isDarkTheme: StateFlow<Boolean?> = _isDarkTheme.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    // Current User
    val userState: StateFlow<UserEntity?> = userRepository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Notes
    val notesList: StateFlow<List<SmartNoteEntity>> = notesRepository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedNote = MutableStateFlow<SmartNoteEntity?>(null)
    val selectedNote: StateFlow<SmartNoteEntity?> = _selectedNote.asStateFlow()

    // Quizzes & Attempts
    val quizzesList: StateFlow<List<QuizEntity>> = quizRepository.allQuizzes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttemptsList: StateFlow<List<QuizAttemptEntity>> = quizRepository.allAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _quizRunnerState = MutableStateFlow(QuizRunnerState())
    val quizRunnerState: StateFlow<QuizRunnerState> = _quizRunnerState.asStateFlow()

    // Study Plans
    val studyPlansList: StateFlow<List<StudyPlanEntity>> = studyPlanRepository.allPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPlan = MutableStateFlow<StudyPlanEntity?>(null)
    val selectedPlan: StateFlow<StudyPlanEntity?> = _selectedPlan.asStateFlow()

    private val _selectedPlanTasks = MutableStateFlow<List<StudyPlanTaskEntity>>(emptyList())
    val selectedPlanTasks: StateFlow<List<StudyPlanTaskEntity>> = _selectedPlanTasks.asStateFlow()

    // Progress & Sessions
    val studySessionsList: StateFlow<List<StudySessionEntity>> = progressRepository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalStudyMinutes: StateFlow<Int?> = progressRepository.totalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedLessonsCount: StateFlow<Int> = progressRepository.completedLessons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // AI Chat
    val chatMessages: StateFlow<List<ChatMessageEntity>> = chatRepository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _isLoadingContent = MutableStateFlow(false)
    val isLoadingContent: StateFlow<Boolean> = _isLoadingContent.asStateFlow()

    fun triggerContentRefresh() {
        viewModelScope.launch {
            _isLoadingContent.value = true
            kotlinx.coroutines.delay(1500)
            _isLoadingContent.value = false
        }
    }

    private val _tutorSubject = MutableStateFlow("Mathematics")
    val tutorSubject: StateFlow<String> = _tutorSubject.asStateFlow()

    private val _tutorDifficulty = MutableStateFlow("Intermediate")
    val tutorDifficulty: StateFlow<String> = _tutorDifficulty.asStateFlow()

    // Selected Subject for detail view
    private val _selectedSubject = MutableStateFlow("Mathematics")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    private val _selectedTopic = MutableStateFlow("Algebra")
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    // File Upload State
    private val _fileUploadState = MutableStateFlow(FileUploadState())
    val fileUploadState: StateFlow<FileUploadState> = _fileUploadState.asStateFlow()

    // Global Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        // Pre-populate initial dummy session data or starter notes if empty
        viewModelScope.launch {
            val existingUser = userRepository.getUser()
            if (existingUser != null) {
                // If user exists, skip splash/auth directly to HOME
                _currentScreen.value = Screen.HOME
            }
        }
    }

    // Navigation Actions
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectSubject(subject: String, topic: String = "Overview") {
        _selectedSubject.value = subject
        _selectedTopic.value = topic
        _currentScreen.value = Screen.SUBJECT_DETAIL
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        prefs.edit().putString("app_language", language.code).apply()
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        _isDarkTheme.value = when (mode) {
            ThemeMode.SYSTEM -> null
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun setThemeMode(dark: Boolean?) {
        val mode = when (dark) {
            null -> ThemeMode.SYSTEM
            true -> ThemeMode.DARK
            false -> ThemeMode.LIGHT
        }
        setThemeMode(mode)
    }

    fun toggleSound(enabled: Boolean) {
        _soundEnabled.value = enabled
    }

    fun toggleNotifications(enabled: Boolean) {
        _notificationsEnabled.value = enabled
    }

    // User Auth Actions
    fun createAccount(
        fullName: String,
        email: String,
        language: String,
        learningLevel: String,
        favoriteSubjects: String,
        studyGoals: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            val user = UserEntity(
                fullName = fullName.ifBlank { "Learner" },
                email = email.ifBlank { "learner@studyflow.ai" },
                preferredLanguage = language,
                learningLevel = learningLevel,
                favoriteSubjects = favoriteSubjects,
                studyGoals = studyGoals,
                profilePhotoUri = photoUri,
                isGuest = false
            )
            userRepository.saveUser(user)
            _currentScreen.value = Screen.HOME
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            val guestUser = UserEntity(
                id = "guest_user",
                fullName = "Guest Learner",
                email = "guest@studyflow.ai",
                isGuest = true
            )
            userRepository.saveUser(guestUser)
            _currentScreen.value = Screen.HOME
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.clearUser()
            chatRepository.clearChat()
            _currentScreen.value = Screen.AUTH_WELCOME
        }
    }

    // AI Tutor Actions
    fun setTutorSubject(subject: String) {
        _tutorSubject.value = subject
    }

    fun setTutorDifficulty(difficulty: String) {
        _tutorDifficulty.value = difficulty
    }

    fun sendTutorMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            // Save User Message
            val userMsg = ChatMessageEntity(
                sender = "USER",
                text = text,
                subject = _tutorSubject.value,
                difficulty = _tutorDifficulty.value
            )
            chatRepository.addMessage(userMsg)

            _isAiThinking.value = true

            // Fetch History
            val currentHistory = chatMessages.value.map { Pair(it.sender, it.text) }

            val responseText = aiService.generateTutorResponse(
                prompt = text,
                subject = _tutorSubject.value,
                difficulty = _tutorDifficulty.value,
                history = currentHistory
            )

            val aiMsg = ChatMessageEntity(
                sender = "AI",
                text = responseText,
                subject = _tutorSubject.value,
                difficulty = _tutorDifficulty.value
            )
            chatRepository.addMessage(aiMsg)
            _isAiThinking.value = false

            // Log Study Session
            progressRepository.logSession(
                StudySessionEntity(
                    subject = _tutorSubject.value,
                    durationMinutes = 5,
                    activityType = "TUTOR"
                )
            )
        }
    }

    fun clearTutorChat() {
        viewModelScope.launch {
            chatRepository.clearChat()
        }
    }

    // Smart Notes Actions
    fun createManualNote(title: String, content: String, subject: String, topic: String) {
        viewModelScope.launch {
            val note = SmartNoteEntity(
                title = title.ifBlank { "Untitled Note" },
                content = content,
                subject = subject,
                topic = topic,
                isAiGenerated = false
            )
            notesRepository.insertNote(note)
            progressRepository.logSession(
                StudySessionEntity(subject = subject, durationMinutes = 10, activityType = "NOTES")
            )
        }
    }

    fun generateNoteFromAi(subject: String, topic: String, content: String) {
        viewModelScope.launch {
            _isAiThinking.value = true
            val summaryResult = aiService.generateSummary(content)
            val title = summaryResult["title"] as? String ?: "$topic Summary"
            val summaryText = summaryResult["summary"] as? String ?: content

            val note = SmartNoteEntity(
                title = title,
                content = summaryText,
                subject = subject,
                topic = topic,
                isAiGenerated = true
            )
            notesRepository.insertNote(note)
            _isAiThinking.value = false

            progressRepository.logSession(
                StudySessionEntity(subject = subject, durationMinutes = 15, activityType = "NOTES")
            )
        }
    }

    fun selectNote(note: SmartNoteEntity) {
        _selectedNote.value = note
        _currentScreen.value = Screen.NOTE_DETAIL
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            notesRepository.deleteNote(id)
            if (_selectedNote.value?.id == id) {
                _selectedNote.value = null
                _currentScreen.value = Screen.SMART_NOTES
            }
        }
    }

    // File Upload & Processing
    fun openFileUploadModal() {
        _fileUploadState.value = FileUploadState(isModalOpen = true)
    }

    fun closeFileUploadModal() {
        _fileUploadState.value = FileUploadState(isModalOpen = false)
    }

    fun processUploadedFile(fileName: String, contentText: String) {
        viewModelScope.launch {
            _fileUploadState.value = _fileUploadState.value.copy(
                fileName = fileName,
                fileContentText = contentText,
                isUploading = false,
                isProcessing = true
            )

            // Generate AI Summary & Smart Note from file
            val summaryResult = aiService.generateSummary(contentText)
            val title = summaryResult["title"] as? String ?: "Note from $fileName"
            val summaryText = summaryResult["summary"] as? String ?: contentText

            val note = SmartNoteEntity(
                title = title,
                content = summaryText,
                subject = _tutorSubject.value,
                topic = "Uploaded Material",
                isAiGenerated = true
            )
            notesRepository.insertNote(note)

            _fileUploadState.value = _fileUploadState.value.copy(
                isProcessing = false,
                successMessage = "Successfully processed '$fileName' into a Smart Note!"
            )
        }
    }

    // Quiz Actions
    fun generateAndStartQuiz(subject: String, topic: String, difficulty: String, questionCount: Int) {
        viewModelScope.launch {
            _isAiThinking.value = true

            val rawQuestions = aiService.generateQuiz(subject, topic, difficulty, questionCount)
            val quiz = QuizEntity(
                title = "$subject: $topic",
                subject = subject,
                topic = topic,
                difficulty = difficulty,
                questionCount = rawQuestions.size
            )

            val questionEntities = rawQuestions.map { qMap ->
                val opts = qMap["options"] as List<String>
                val optsJson = JSONArray(opts).toString()
                QuizQuestionEntity(
                    quizId = 0, // Will be set in repository
                    questionText = qMap["question"] as String,
                    optionsJson = optsJson,
                    correctIndex = qMap["correctIndex"] as Int,
                    explanation = qMap["explanation"] as String
                )
            }

            val quizId = quizRepository.saveQuizWithQuestions(quiz, questionEntities)
            val savedQuiz = quiz.copy(id = quizId)
            val loadedQuestions = quizRepository.getQuestionsForQuiz(quizId)

            _quizRunnerState.value = QuizRunnerState(
                quiz = savedQuiz,
                questions = loadedQuestions,
                currentIndex = 0,
                selectedOptionIndex = null,
                userAnswers = mutableMapOf(),
                isSubmitted = false,
                startTimeMillis = System.currentTimeMillis()
            )

            _isAiThinking.value = false
            _currentScreen.value = Screen.QUIZ_RUNNER
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val current = _quizRunnerState.value
        val newAnswers = current.userAnswers.toMutableMap()
        newAnswers[current.currentIndex] = optionIndex
        _quizRunnerState.value = current.copy(
            selectedOptionIndex = optionIndex,
            userAnswers = newAnswers
        )
    }

    fun nextQuizQuestion() {
        val current = _quizRunnerState.value
        if (current.currentIndex < current.questions.size - 1) {
            val nextIdx = current.currentIndex + 1
            _quizRunnerState.value = current.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = current.userAnswers[nextIdx]
            )
        }
    }

    fun previousQuizQuestion() {
        val current = _quizRunnerState.value
        if (current.currentIndex > 0) {
            val prevIdx = current.currentIndex - 1
            _quizRunnerState.value = current.copy(
                currentIndex = prevIdx,
                selectedOptionIndex = current.userAnswers[prevIdx]
            )
        }
    }

    fun submitQuiz() {
        val current = _quizRunnerState.value
        if (current.quiz == null || current.questions.isEmpty()) return

        var correctCount = 0
        current.questions.forEachIndexed { index, question ->
            val userAns = current.userAnswers[index]
            if (userAns != null && userAns == question.correctIndex) {
                correctCount++
            }
        }

        val total = current.questions.size
        val percentage = if (total > 0) (correctCount * 100) / total else 0
        val timeSpent = ((System.currentTimeMillis() - current.startTimeMillis) / 1000).toInt()

        val attempt = QuizAttemptEntity(
            quizId = current.quiz.id,
            quizTitle = current.quiz.title,
            scorePercentage = percentage,
            totalQuestions = total,
            correctCount = correctCount,
            timeSpentSeconds = timeSpent
        )

        viewModelScope.launch {
            quizRepository.recordAttempt(attempt)
            progressRepository.logSession(
                StudySessionEntity(
                    subject = current.quiz.subject,
                    durationMinutes = (timeSpent / 60).coerceAtLeast(1),
                    activityType = "QUIZ",
                    quizScore = percentage
                )
            )
        }

        _quizRunnerState.value = current.copy(
            isSubmitted = true,
            scorePercentage = percentage,
            correctCount = correctCount,
            timeSpentSeconds = timeSpent
        )

        _currentScreen.value = Screen.QUIZ_RESULT
    }

    // Study Plan Actions
    fun createStudyPlan(subject: String, goal: String, currentLevel: String, days: Int, dailyMinutes: Int) {
        viewModelScope.launch {
            _isAiThinking.value = true

            val plan = StudyPlanEntity(
                subject = subject,
                goal = goal,
                targetDate = "$days Days Challenge",
                currentLevel = currentLevel,
                dailyMinutes = dailyMinutes,
                totalDays = days
            )

            val rawTasks = aiService.generateStudyPlan(subject, goal, currentLevel, days, dailyMinutes)
            val taskEntities = rawTasks.map { tMap ->
                StudyPlanTaskEntity(
                    planId = 0,
                    dayNumber = tMap["dayNumber"] as Int,
                    topic = tMap["topic"] as String,
                    activityDescription = tMap["activity"] as String,
                    objective = tMap["objective"] as String,
                    estimatedMinutes = tMap["estimatedMinutes"] as Int,
                    status = "NOT_STARTED"
                )
            }

            val planId = studyPlanRepository.savePlanWithTasks(plan, taskEntities)
            val savedPlan = plan.copy(id = planId)

            _selectedPlan.value = savedPlan
            _isAiThinking.value = false

            loadPlanTasks(planId)
            _currentScreen.value = Screen.PLAN_DETAIL
        }
    }

    fun selectStudyPlan(plan: StudyPlanEntity) {
        _selectedPlan.value = plan
        loadPlanTasks(plan.id)
        _currentScreen.value = Screen.PLAN_DETAIL
    }

    private fun loadPlanTasks(planId: Long) {
        viewModelScope.launch {
            studyPlanRepository.getTasksForPlan(planId).collect { tasks ->
                _selectedPlanTasks.value = tasks
            }
        }
    }

    fun updateTaskStatus(taskId: Long, newStatus: String) {
        viewModelScope.launch {
            studyPlanRepository.updateTaskStatus(taskId, newStatus)
            if (newStatus == "COMPLETED") {
                // Log progress session dynamically!
                val plan = _selectedPlan.value
                progressRepository.logSession(
                    StudySessionEntity(
                        subject = plan?.subject ?: "Study Plan",
                        durationMinutes = plan?.dailyMinutes ?: 30,
                        activityType = "LESSON"
                    )
                )
            }
        }
    }

    fun deleteStudyPlan(planId: Long) {
        viewModelScope.launch {
            studyPlanRepository.deletePlan(planId)
            if (_selectedPlan.value?.id == planId) {
                _selectedPlan.value = null
                _currentScreen.value = Screen.STUDY_PLANS
            }
        }
    }
}
