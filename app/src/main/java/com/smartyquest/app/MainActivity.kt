package com.smartyquest.app

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import com.smartyquest.core.theme.Themes
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.smartyquest.core.data.*
import com.smartyquest.core.model.Profile
import com.smartyquest.core.model.Gender
import com.smartyquest.feature.games.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var profileRepository: ProfileRepository
    private lateinit var difficultyConfig: GameDifficultyConfig
    private lateinit var billingManager: BillingManager
    private lateinit var analytics: ComplianceAnalytics
    private lateinit var remoteConfigManager: RemoteConfigManager
    private lateinit var appUpdateHelper: AppUpdateHelper
    private lateinit var reviewPromptManager: ReviewPromptManager
    private val UPDATE_REQUEST_CODE = 9999
    private val gameEngine = GameEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        profileRepository = ProfileRepositoryImpl(applicationContext)
        difficultyConfig = GameDifficultyConfig(applicationContext)
        billingManager = BillingManager(applicationContext, profileRepository, lifecycleScope)
        analytics = ComplianceAnalytics(applicationContext)
        remoteConfigManager = RemoteConfigManager()
        appUpdateHelper = AppUpdateHelper(applicationContext)
        appUpdateHelper.checkForUpdates(this, UPDATE_REQUEST_CODE)
        reviewPromptManager = ReviewPromptManager(applicationContext)

        val isTv = isRunningOnTv(applicationContext)

        setContent {
            val profilesState = profileRepository.getProfiles().collectAsState(initial = emptyList())
            val activeProfileState = profileRepository.getActiveProfile().collectAsState(initial = null)

            var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.ProfileSelection) }

            Surface(modifier = Modifier.fillMaxSize()) {
                val activeProfile = activeProfileState.value
                val profiles = profilesState.value
                val isPremium = billingManager.premiumPurchased.collectAsState(initial = false).value
                val premiumLocksEnabled = remoteConfigManager.premiumLocksEnabled.collectAsState().value

                when (val screen = currentScreen) {
                    is AppScreen.ProfileSelection -> {
                        ProfileSelectionScreen(
                            profiles = profiles,
                            isPremiumUser = isPremium,
                            premiumLocksEnabled = premiumLocksEnabled,
                            onPurchasePremium = {
                                billingManager.purchaseRemoveAds(this@MainActivity)
                            },
                            onSelectProfile = { profile ->
                                lifecycleScope.launch {
                                    profileRepository.selectProfile(profile.id)
                                    currentScreen = AppScreen.Dashboard
                                }
                            },
                            onCreateProfile = { name, grade, theme, gender ->
                                lifecycleScope.launch {
                                    val newProfile = Profile(
                                        id = java.util.UUID.randomUUID().toString(),
                                        name = name,
                                        gradeLevel = grade,
                                        themeName = theme,
                                        gender = gender,
                                        isPremium = isPremium
                                    )
                                    profileRepository.saveProfile(newProfile)
                                }
                            }
                        )
                    }
                    is AppScreen.Dashboard -> {
                        if (activeProfile != null) {
                            var showReviewDialog by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) {
                                if (reviewPromptManager.shouldShowPrompt()) {
                                    showReviewDialog = true
                                }
                            }

                            if (showReviewDialog) {
                                AlertDialog(
                                    onDismissRequest = {
                                        showReviewDialog = false
                                    },
                                    title = { Text("Are you enjoying SmartyQuest? 🥰", fontWeight = FontWeight.Bold) },
                                    text = { Text("We want to make learning fun for every child! Are you enjoying the app so far?") },
                                    confirmButton = {
                                        Button(
                                            onClick = {
                                                showReviewDialog = false
                                                lifecycleScope.launch {
                                                    reviewPromptManager.markPrompted()
                                                    reviewPromptManager.launchReviewFlow(this@MainActivity)
                                                }
                                            }
                                        ) {
                                            Text("Yes, it's great! 👍")
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(
                                            onClick = {
                                                showReviewDialog = false
                                                lifecycleScope.launch {
                                                    reviewPromptManager.markPrompted()
                                                }
                                            }
                                        ) {
                                            Text("Not really")
                                        }
                                    }
                                )
                            }

                            DashboardScreen(
                                profile = activeProfile,
                                onStartGame = { subject ->
                                    currentScreen = AppScreen.Gameplay(subject)
                                },
                                onLogout = {
                                    lifecycleScope.launch {
                                        profileRepository.selectProfile(null)
                                        currentScreen = AppScreen.ProfileSelection
                                    }
                                },
                                onRemoveAds = {
                                    billingManager.purchaseRemoveAds(this@MainActivity)
                                }
                            )
                        } else {
                            currentScreen = AppScreen.ProfileSelection
                        }
                    }
                    is AppScreen.Gameplay -> {
                        if (activeProfile != null) {
                            val params = difficultyConfig.getDifficultyParameters(activeProfile.gradeLevel)
                            GameplayScreen(
                                profile = activeProfile,
                                subject = screen.subject,
                                engine = gameEngine,
                                difficultyParams = params,
                                onBack = {
                                    currentScreen = AppScreen.Dashboard
                                },
                                onProfileUpdated = { updatedProfile ->
                                    lifecycleScope.launch {
                                        val prevProfile = activeProfile
                                        if (prevProfile != null && (
                                            updatedProfile.mathScore > prevProfile.mathScore ||
                                            updatedProfile.readingScore > prevProfile.readingScore ||
                                            updatedProfile.logicScore > prevProfile.logicScore
                                        )) {
                                            reviewPromptManager.incrementCorrectCount()
                                        }
                                        profileRepository.saveProfile(updatedProfile)
                                    }
                                }
                            )
                        } else {
                            currentScreen = AppScreen.ProfileSelection
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appUpdateHelper.resumeInProgressUpdate(this, UPDATE_REQUEST_CODE)
    }

    private fun isRunningOnTv(context: Context): Boolean {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        if (uiModeManager.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) {
            return true
        }
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }
}

sealed class AppScreen {
    object ProfileSelection : AppScreen()
    object Dashboard : AppScreen()
    data class Gameplay(val subject: GameSubject) : AppScreen()
}
