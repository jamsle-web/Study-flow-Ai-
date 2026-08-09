package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.AppTranslations
import com.example.ui.viewmodel.Screen

data class NavItem(
    val screen: Screen,
    val titleKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val mainNavItems = listOf(
    NavItem(Screen.HOME, "home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem(Screen.SUBJECTS, "subjects", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavItem(Screen.AI_TUTOR, "ai_tutor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItem(Screen.SMART_NOTES, "smart_notes", Icons.Filled.EditNote, Icons.Outlined.EditNote),
    NavItem(Screen.QUIZ, "quizzes", Icons.Filled.Quiz, Icons.Outlined.Quiz),
    NavItem(Screen.STUDY_PLANS, "study_plans", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavItem(Screen.PROGRESS, "progress", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavItem(Screen.SETTINGS, "settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

val mobileBottomNavItems = listOf(
    NavItem(Screen.HOME, "home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem(Screen.SUBJECTS, "subjects", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavItem(Screen.AI_TUTOR, "ai_tutor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItem(Screen.PROGRESS, "progress", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavItem(Screen.SETTINGS, "settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun StudyFlowBottomBar(
    currentScreen: Screen,
    language: AppLanguage,
    onNavigate: (Screen) -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            mobileBottomNavItems.forEach { item ->
                val isSelected = currentScreen == item.screen
                val label = AppTranslations.getString(item.titleKey, language)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else androidx.compose.ui.graphics.Color.Transparent
                        )
                        .clickable { onNavigate(item.screen) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("nav_${item.titleKey}")
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StudyFlowSideNavRail(
    currentScreen: Screen,
    language: AppLanguage,
    onNavigate: (Screen) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "StudyFlow Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = "StudyFlow AI",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    ) {
        mainNavItems.forEach { item ->
            val isSelected = currentScreen == item.screen
            val label = AppTranslations.getString(item.titleKey, language)

            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = { Text(text = label, fontSize = 10.sp) },
                modifier = Modifier.testTag("rail_nav_${item.titleKey}")
            )
        }
    }
}
