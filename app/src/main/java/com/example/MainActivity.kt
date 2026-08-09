package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.example.ui.components.NetworkConnectivityBar
import com.example.ui.components.StudyFlowBottomBar
import com.example.ui.components.StudyFlowSideNavRail
import com.example.ui.screens.*
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemeProvider
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val currentScreen by viewModel.currentScreen.collectAsState()
            val currentLanguage by viewModel.currentLanguage.collectAsState()
            val themeMode by viewModel.themeMode.collectAsState()
            val isOffline by viewModel.isOffline.collectAsState()
            val networkStatus by viewModel.networkStatus.collectAsState()

            val configuration = LocalConfiguration.current
            val isWideScreen = configuration.screenWidthDp >= 600

            ThemeProvider(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (currentScreen == Screen.SPLASH || currentScreen == Screen.AUTH_WELCOME) {
                        // Full Screen Without Nav Bars
                        when (currentScreen) {
                            Screen.SPLASH -> SplashScreen(viewModel)
                            Screen.AUTH_WELCOME -> AuthWelcomeScreen(viewModel)
                            else -> SplashScreen(viewModel)
                        }
                    } else {
                        // Responsive Layout: Tablet/Desktop Navigation Rail vs Mobile Bottom Bar
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (isWideScreen) {
                                StudyFlowSideNavRail(
                                    currentScreen = currentScreen,
                                    language = currentLanguage,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                            }

                            Scaffold(
                                bottomBar = {
                                    if (!isWideScreen) {
                                        StudyFlowBottomBar(
                                            currentScreen = currentScreen,
                                            language = currentLanguage,
                                            onNavigate = { viewModel.navigateTo(it) }
                                        )
                                    }
                                },
                                contentWindowInsets = WindowInsets.safeDrawing
                            ) { innerPadding ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    NetworkConnectivityBar(
                                        isOffline = isOffline,
                                        networkStatus = networkStatus
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .weight(1f)
                                    ) {
                                        AnimatedContent(
                                        targetState = currentScreen,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "screenTransition"
                                    ) { target ->
                                        when (target) {
                                            Screen.HOME -> HomeScreen(viewModel)
                                            Screen.SUBJECTS -> SubjectsScreen(viewModel)
                                            Screen.SUBJECT_DETAIL -> SubjectsScreen(viewModel)
                                            Screen.AI_TUTOR -> AITutorScreen(viewModel)
                                            Screen.SMART_NOTES -> SmartNotesScreen(viewModel)
                                            Screen.NOTE_DETAIL -> NoteDetailScreen(viewModel)
                                            Screen.QUIZ -> QuizScreen(viewModel)
                                            Screen.QUIZ_RUNNER -> QuizRunnerScreen(viewModel)
                                            Screen.QUIZ_RESULT -> QuizResultScreen(viewModel)
                                            Screen.STUDY_PLANS -> StudyPlanScreen(viewModel)
                                            Screen.PLAN_DETAIL -> PlanDetailScreen(viewModel)
                                            Screen.PROGRESS -> ProgressAnalyticsScreen(viewModel)
                                            Screen.SETTINGS -> SettingsScreen(viewModel)
                                            else -> HomeScreen(viewModel)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}
