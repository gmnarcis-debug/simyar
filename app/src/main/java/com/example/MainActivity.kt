package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.designsystem.DesignGalleryScreen
import com.example.ui.designsystem.SimYarBottomBar
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.CircuitDesignerScreen
import com.example.ui.screens.KnowledgeBaseScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlcLadderScreen
import com.example.ui.screens.ProjectsListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.SimYarTheme
import com.example.viewmodel.AppNavScreen
import com.example.viewmodel.SimYarViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SimYarViewModel by viewModels()

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        val handled = viewModel.billingRepository.handleActivityResult(requestCode, resultCode, data) { success, msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
        if (!handled) {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            SimYarTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val context = LocalContext.current
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    var lastBackPressTime by remember { mutableLongStateOf(0L) }

                    // مدیریت کلید بازگشت
                    BackHandler {
                        when (currentScreen) {
                            AppNavScreen.DESIGN_GALLERY -> {
                                viewModel.navigateTo(AppNavScreen.SETTINGS)
                            }
                            AppNavScreen.KNOWLEDGE_BASE, AppNavScreen.ABOUT_US -> {
                                viewModel.navigateTo(AppNavScreen.SETTINGS)
                            }
                            AppNavScreen.PROJECTS_LIST, AppNavScreen.LADDER_PLC, AppNavScreen.ACADEMY, AppNavScreen.SETTINGS -> {
                                viewModel.navigateTo(AppNavScreen.CIRCUIT_DESIGNER)
                            }
                            AppNavScreen.CIRCUIT_DESIGNER -> {
                                val currentTime = System.currentTimeMillis()
                                if (currentTime - lastBackPressTime < 2000L) {
                                    finish()
                                } else {
                                    lastBackPressTime = currentTime
                                    Toast.makeText(context, "برای خروج مجدداً کلید بازگشت را بزنید", Toast.LENGTH_SHORT).show()
                                }
                            }
                            AppNavScreen.SPLASH, AppNavScreen.ONBOARDING -> {
                                finish()
                            }
                        }
                    }

                    when (currentScreen) {
                        AppNavScreen.SPLASH -> {
                            SplashScreen(
                                onSplashFinished = {
                                    viewModel.finishSplash()
                                }
                            )
                        }
                        AppNavScreen.ONBOARDING -> {
                            OnboardingScreen(
                                onFinishOnboarding = {
                                    viewModel.finishOnboarding()
                                }
                            )
                        }
                        AppNavScreen.DESIGN_GALLERY -> {
                            DesignGalleryScreen(
                                onBackClick = { viewModel.navigateTo(AppNavScreen.SETTINGS) }
                            )
                        }
                        else -> {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = MaterialTheme.colorScheme.background,
                                bottomBar = {
                                    SimYarBottomBar(
                                        currentScreen = currentScreen,
                                        onSelectScreen = { viewModel.navigateTo(it) }
                                    )
                                }
                            ) { innerPadding ->
                                when (currentScreen) {
                                    AppNavScreen.CIRCUIT_DESIGNER -> {
                                        CircuitDesignerScreen(
                                            viewModel = viewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.LADDER_PLC -> {
                                        PlcLadderScreen(
                                            viewModel = viewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.ACADEMY -> {
                                        AcademyScreen(
                                            viewModel = viewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.PROJECTS_LIST -> {
                                        ProjectsListScreen(
                                            viewModel = viewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.SETTINGS -> {
                                        SettingsScreen(
                                            viewModel = viewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.KNOWLEDGE_BASE -> {
                                        KnowledgeBaseScreen(
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.ABOUT_US -> {
                                        AboutUsScreen(
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AppNavScreen.SPLASH, AppNavScreen.ONBOARDING, AppNavScreen.DESIGN_GALLERY -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
