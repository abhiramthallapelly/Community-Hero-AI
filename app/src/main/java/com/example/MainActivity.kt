package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.CivicIssueRepository
import com.example.data.GeminiService
import com.example.ui.CommunityHeroViewModel
import com.example.ui.CommunityHeroViewModelFactory
import com.example.ui.UserRole
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthorityDashboardScreen
import com.example.ui.screens.CitizenDashboardScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.theme.MyApplicationTheme

enum class ScreenState {
    LANDING,
    CITIZEN_WORKSPACE,
    AUTHORITY_WORKSPACE,
    ADMIN_WORKSPACE
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize DB + DAO
        val database = AppDatabase.getDatabase(this)
        val dao = database.civicIssueDao()

        // 2. Initialize Respository + Gemini REST client
        val repository = CivicIssueRepository(dao)
        val geminiService = GeminiService()

        // 3. Setup factory for view model injection
        val viewModelFactory = CommunityHeroViewModelFactory(application, repository, geminiService)
        val viewModel = ViewModelProvider(this, viewModelFactory)[CommunityHeroViewModel::class.java]

        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf(ScreenState.LANDING) }

                val issues by viewModel.issues.collectAsState()
                val profile by viewModel.userProfile.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                            },
                            label = "MainScreenTransitions"
                        ) { screen ->
                            when (screen) {
                                ScreenState.LANDING -> {
                                    val totalCount = issues.size
                                    val resolvedCount = issues.filter { it.status == "Resolved" }.size
                                    val points = profile?.citizenshipScore ?: 40

                                    LandingScreen(
                                        onRoleSelected = { role ->
                                            viewModel.switchRole(role)
                                            currentScreen = when (role) {
                                                UserRole.CITIZEN -> ScreenState.CITIZEN_WORKSPACE
                                                UserRole.AUTHORITY -> ScreenState.AUTHORITY_WORKSPACE
                                                UserRole.ADMIN -> ScreenState.ADMIN_WORKSPACE
                                            }
                                        },
                                        totalReportsCount = totalCount,
                                        resolvedReportsCount = resolvedCount,
                                        citizenshipPoints = points
                                    )
                                }
                                ScreenState.CITIZEN_WORKSPACE -> {
                                    CitizenDashboardScreen(
                                        viewModel = viewModel,
                                        onBackToLanding = {
                                            currentScreen = ScreenState.LANDING
                                        }
                                    )
                                }
                                ScreenState.AUTHORITY_WORKSPACE -> {
                                    AuthorityDashboardScreen(
                                        viewModel = viewModel,
                                        onBack = {
                                            currentScreen = ScreenState.LANDING
                                        }
                                    )
                                }
                                ScreenState.ADMIN_WORKSPACE -> {
                                    AdminDashboardScreen(
                                        viewModel = viewModel,
                                        onBack = {
                                            currentScreen = ScreenState.LANDING
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
