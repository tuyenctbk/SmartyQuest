package com.smartyquest.feature.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.input.key.*
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalContext
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartyquest.core.data.DifficultyParameters
import com.smartyquest.core.model.GradeLevel
import com.smartyquest.core.model.Profile
import com.smartyquest.core.model.Gender
import com.smartyquest.core.model.UITheme
import com.smartyquest.core.theme.SmartyQuestTheme
import com.smartyquest.core.theme.Themes
import com.smartyquest.core.theme.dpadFocusBorder
import com.smartyquest.core.theme.getShape
import java.util.UUID

@Composable
fun ProfileSelectionScreen(
    profiles: List<Profile>,
    isPremiumUser: Boolean,
    premiumLocksEnabled: Boolean,
    onPurchasePremium: () -> Unit,
    onSelectProfile: (Profile) -> Unit,
    onCreateProfile: (String, GradeLevel, String, Gender) -> Unit,
    activeTheme: UITheme = Themes.GalaxyExplorer
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showPremiumPromo by remember { mutableStateOf(false) }
    var showParentalGate by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var newProfileGrade by remember { mutableStateOf(GradeLevel.PRESCHOOL) }
    var newProfileGender by remember { mutableStateOf(Gender.BOY) }
    var newProfileTheme by remember { mutableStateOf("Galaxy Explorer") }

    SmartyQuestTheme(activeTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(activeTheme.backgroundColor))
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "SmartyQuest: Learn & Play",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(activeTheme.primaryColor),
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                Text(
                    text = "Who is playing today?",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(profiles) { profile ->
                        val theme = Themes.getByName(profile.themeName)
                        var isFocused by remember { mutableStateOf(false) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(theme.primaryColor)),
                            shape = theme.getShape(),
                            modifier = Modifier
                                .width(160.dp)
                                .height(160.dp)
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, theme)
                                .clickable { onSelectProfile(profile) }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = profile.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = profile.gradeLevel.displayName,
                                    fontSize = 14.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }

                    item {
                        var isFocused by remember { mutableStateOf(false) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = activeTheme.getShape(),
                            modifier = Modifier
                                .width(160.dp)
                                .height(160.dp)
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, activeTheme)
                                .clickable {
                                    if (premiumLocksEnabled && profiles.isNotEmpty() && !isPremiumUser) {
                                        showPremiumPromo = true
                                    } else {
                                        showParentalGate = true
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "+ Add Profile",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (showParentalGate) {
                ParentalGateDialog(
                    theme = activeTheme,
                    onDismiss = { showParentalGate = false },
                    onSuccess = {
                        showParentalGate = false
                        showCreateDialog = true
                    }
                )
            }

            if (showCreateDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    shape = RoundedCornerShape(16.dp),
                    title = { Text("Create New Profile", color = Color(activeTheme.primaryColor)) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val focusManager = LocalFocusManager.current
                            val keyboardController = LocalSoftwareKeyboardController.current
                            var textFocused by remember { mutableStateOf(false) }
                            OutlinedTextField(
                                value = newProfileName,
                                onValueChange = { newProfileName = it },
                                label = { Text("Name") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = {
                                        keyboardController?.hide()
                                        focusManager.moveFocus(FocusDirection.Down)
                                    }
                                ),
                                modifier = Modifier
                                    .onFocusChanged { textFocused = it.isFocused }
                                    .dpadFocusBorder(textFocused, activeTheme)
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                            when (keyEvent.key) {
                                                Key.DirectionDown -> {
                                                    keyboardController?.hide()
                                                    focusManager.moveFocus(FocusDirection.Down)
                                                    true
                                                }
                                                Key.DirectionRight -> {
                                                    keyboardController?.hide()
                                                    focusManager.moveFocus(FocusDirection.Down)
                                                    true
                                                }
                                                else -> false
                                            }
                                        } else {
                                            false
                                        }
                                    }
                            )

                            Text("I am a:")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Gender.values().forEach { gender ->
                                    var isFocused by remember { mutableStateOf(false) }
                                    FilterChip(
                                        selected = newProfileGender == gender,
                                        onClick = { 
                                            newProfileGender = gender 
                                            newProfileTheme = if (gender == Gender.BOY) Themes.boyThemes.first().name else Themes.girlThemes.first().name
                                        },
                                        label = { Text(if (gender == Gender.BOY) "Boy 👦" else "Girl 👧") },
                                        modifier = Modifier
                                            .onFocusChanged { isFocused = it.isFocused }
                                            .dpadFocusBorder(isFocused, activeTheme)
                                    )
                                }
                            }

                            Text("Select Grade Level:")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GradeLevel.values().forEach { level ->
                                     var isFocused by remember { mutableStateOf(false) }
                                     val isLocked = premiumLocksEnabled && !isPremiumUser && level != GradeLevel.TODDLER && level != GradeLevel.PRESCHOOL && level != GradeLevel.KINDERGARTEN
                                     val labelText = if (isLocked) "${level.displayName} 🔒" else level.displayName
                                    FilterChip(
                                        selected = newProfileGrade == level,
                                        onClick = {
                                            if (isLocked) {
                                                showPremiumPromo = true
                                            } else {
                                                newProfileGrade = level
                                            }
                                        },
                                        label = { Text(labelText) },
                                        modifier = Modifier
                                            .onFocusChanged { isFocused = it.isFocused }
                                            .dpadFocusBorder(isFocused, activeTheme)
                                    )
                                }
                            }

                            Text("Select Theme:")
                            val filteredThemes = if (newProfileGender == Gender.BOY) Themes.boyThemes else Themes.girlThemes
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(filteredThemes) { theme ->
                                    var isFocused by remember { mutableStateOf(false) }
                                    FilterChip(
                                        selected = newProfileTheme == theme.name,
                                        onClick = { newProfileTheme = theme.name },
                                        label = { Text(theme.name) },
                                        modifier = Modifier
                                            .onFocusChanged { isFocused = it.isFocused }
                                            .dpadFocusBorder(isFocused, activeTheme)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        var isFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = {
                                if (newProfileName.isNotBlank()) {
                                    onCreateProfile(newProfileName, newProfileGrade, newProfileTheme, newProfileGender)
                                    showCreateDialog = false
                                    newProfileName = ""
                                }
                            },
                            modifier = Modifier
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, activeTheme)
                        ) {
                            Text("Create")
                        }
                    },
                    dismissButton = {
                        var isFocused by remember { mutableStateOf(false) }
                        TextButton(
                            onClick = { showCreateDialog = false },
                            modifier = Modifier
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, activeTheme)
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }

            if (showPremiumPromo) {
                AlertDialog(
                    onDismissRequest = { showPremiumPromo = false },
                    shape = RoundedCornerShape(16.dp),
                    title = { Text("Unlock Sibling Profiles & Grades 1-3", color = Color(activeTheme.primaryColor)) },
                    text = {
                        Text("Create profiles for your other children, enjoy an ad-free experience, and unlock advanced Grade 1, 2, and 3 lessons!")
                    },
                    confirmButton = {
                        var isFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = {
                                showPremiumPromo = false
                                onPurchasePremium()
                            },
                            modifier = Modifier
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, activeTheme)
                        ) {
                            Text("Upgrade Now")
                        }
                    },
                    dismissButton = {
                        var isFocused by remember { mutableStateOf(false) }
                        TextButton(
                            onClick = { showPremiumPromo = false },
                            modifier = Modifier
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, activeTheme)
                        ) {
                            Text("Maybe Later")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    profile: Profile,
    onStartGame: (GameSubject) -> Unit,
    onLogout: () -> Unit,
    onRemoveAds: () -> Unit
) {
    val theme = Themes.getByName(profile.themeName)
    var showParentalGateForAds by remember { mutableStateOf(false) }

    SmartyQuestTheme(theme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(theme.backgroundColor))
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hello, ${profile.name}!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(theme.primaryColor)
                        )
                        Text(
                            text = "Lessons: ${profile.completedLessons} Completed | Grade: ${profile.gradeLevel.displayName}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!profile.isPremium) {
                            var isFocused by remember { mutableStateOf(false) }
                            Button(
                                onClick = { showParentalGateForAds = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(theme.secondaryColor)
                                ),
                                modifier = Modifier
                                    .onFocusChanged { isFocused = it.isFocused }
                                    .dpadFocusBorder(isFocused, theme)
                            ) {
                                Text("Remove Ads", color = Color.White)
                            }
                        }

                        var logoutFocused by remember { mutableStateOf(false) }
                        TextButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .onFocusChanged { logoutFocused = it.isFocused }
                                .dpadFocusBorder(logoutFocused, theme)
                        ) {
                            Text("Exit Profile", color = Color(theme.primaryColor))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "🏆 Sticker Book Collection",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(theme.primaryColor).copy(alpha = 0.1f),
                            shape = theme.getShape()
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (profile.stickers.isEmpty()) {
                        item {
                            Text(
                                "No stickers earned yet. Play games to earn stickers!",
                                fontSize = 14.sp,
                                modifier = Modifier.padding(8.dp),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        items(profile.stickers.toList()) { _ ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(Color(theme.primaryColor), shape = RoundedCornerShape(30.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "⭐️",
                                    fontSize = 24.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "🎮 Choose a Game:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                DpadRow {
                    GameSubject.values().take(3).forEach { subject ->
                        var isFocused by remember { mutableStateOf(false) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(theme.primaryColor)),
                            shape = theme.getShape(),
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, theme)
                                .clickable { onStartGame(subject) }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = subject.displayName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DpadRow {
                    GameSubject.values().drop(3).take(3).forEach { subject ->
                        var isFocused by remember { mutableStateOf(false) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(theme.primaryColor)),
                            shape = theme.getShape(),
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                                .onFocusChanged { isFocused = it.isFocused }
                                .dpadFocusBorder(isFocused, theme)
                                .clickable { onStartGame(subject) }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = subject.displayName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            if (showParentalGateForAds) {
                ParentalGateDialog(
                    theme = theme,
                    onDismiss = { showParentalGateForAds = false },
                    onSuccess = {
                        showParentalGateForAds = false
                        onRemoveAds()
                    }
                )
            }
        }
    }
}

@Composable
fun GameplayScreen(
    profile: Profile,
    subject: GameSubject,
    engine: GameEngine,
    difficultyParams: DifficultyParameters,
    onBack: () -> Unit,
    onProfileUpdated: (Profile) -> Unit
) {
    val theme = Themes.getByName(profile.themeName)
    val question by engine.currentQuestion.collectAsState()
    val score by engine.score.collectAsState()
    val celebrationTrigger by engine.celebrationTrigger.collectAsState()
    val unlockedSticker by engine.unlockedSticker.collectAsState()

    val haptic = LocalHapticFeedback.current
    var selectedAnswer by remember { mutableStateOf<String?>(null) }

    val celebrationFocusRequester = remember { FocusRequester() }
    val stickerFocusRequester = remember { FocusRequester() }

    LaunchedEffect(celebrationTrigger, unlockedSticker) {
        if (unlockedSticker != null) {
            stickerFocusRequester.requestFocus()
        } else if (celebrationTrigger) {
            celebrationFocusRequester.requestFocus()
        }
    }

    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var ttsInstance: TextToSpeech? = null
        ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts = ttsInstance
            }
        }
        onDispose {
            ttsInstance?.stop()
            ttsInstance?.shutdown()
        }
    }

    LaunchedEffect(question, tts, celebrationTrigger, unlockedSticker) {
        val isOverlayShowing = celebrationTrigger || unlockedSticker != null
        if (!isOverlayShowing && tts != null) {
            question?.let { q ->
                tts?.speak(q.questionText, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
    }

    LaunchedEffect(subject) {
        engine.startNewGame(subject, difficultyParams)
    }

    val isOverlayActive = celebrationTrigger || unlockedSticker != null

    SmartyQuestTheme(theme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(theme.backgroundColor))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .focusProperties { canFocus = !isOverlayActive }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var backFocused by remember { mutableStateOf(false) }
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .onFocusChanged { backFocused = it.isFocused }
                            .dpadFocusBorder(backFocused, theme)
                    ) {
                        Text("← Back to Menu", color = Color(theme.primaryColor))
                    }

                    Text(
                        text = "${subject.displayName} - Grade: ${profile.gradeLevel.displayName}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "Score: $score",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(theme.primaryColor)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    question?.let { q ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = q.questionText,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(bottom = 32.dp)
                            )

                            val inputMode = difficultyParams.inputMode

                            if (profile.gradeLevel == GradeLevel.TODDLER || profile.gradeLevel == GradeLevel.PRESCHOOL) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                ) {
                                    q.options.take(2).forEach { option ->
                                        var isFocused by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                engine.submitAnswer(option, profile, onProfileUpdated)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(theme.primaryColor)
                                            ),
                                            shape = theme.getShape(),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(80.dp)
                                                .onFocusChanged { isFocused = it.isFocused }
                                                .dpadFocusBorder(isFocused, theme)
                                        ) {
                                            Text(option, fontSize = 20.sp, color = Color.Black)
                                        }
                                    }
                                }
                            } else if (profile.gradeLevel == GradeLevel.KINDERGARTEN || profile.gradeLevel == GradeLevel.FIRST_GRADE) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    q.options.take(3).forEach { option ->
                                        var isFocused by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                engine.submitAnswer(option, profile, onProfileUpdated)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(theme.primaryColor)
                                            ),
                                            shape = theme.getShape(),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(80.dp)
                                                .onFocusChanged { isFocused = it.isFocused }
                                                .dpadFocusBorder(isFocused, theme)
                                        ) {
                                            Text(option, fontSize = 20.sp, color = Color.Black)
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    q.options.chunked(2).forEach { rowChoices ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            modifier = Modifier.fillMaxWidth(0.8f)
                                        ) {
                                            rowChoices.forEach { option ->
                                                var isFocused by remember { mutableStateOf(false) }
                                                val isSelected = selectedAnswer == option
                                                Button(
                                                    onClick = {
                                                        if (inputMode == "auto_submit") {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            engine.submitAnswer(option, profile, onProfileUpdated)
                                                        } else {
                                                            selectedAnswer = option
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isSelected) Color(theme.secondaryColor) else Color(theme.primaryColor)
                                                    ),
                                                    shape = theme.getShape(),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(70.dp)
                                                        .onFocusChanged { isFocused = it.isFocused }
                                                        .dpadFocusBorder(isFocused, theme)
                                                ) {
                                                    Text(option, fontSize = 18.sp, color = if (isSelected) Color.White else Color.Black)
                                                }
                                            }
                                        }
                                    }

                                    if (inputMode == "manual_confirm" && selectedAnswer != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        var lockFocused by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = {
                                                selectedAnswer?.let { ans ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    engine.submitAnswer(ans, profile, onProfileUpdated)
                                                    selectedAnswer = null
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(theme.secondaryColor)
                                            ),
                                            shape = theme.getShape(),
                                            modifier = Modifier
                                                .align(Alignment.CenterHorizontally)
                                                .width(180.dp)
                                                .height(55.dp)
                                                .onFocusChanged { lockFocused = it.isFocused }
                                                .dpadFocusBorder(lockFocused, theme)
                                        ) {
                                            Text("Lock it in!", fontSize = 16.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (celebrationTrigger) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(enabled = true, onClick = {}),
                    contentAlignment = Alignment.Center
                ) {
                    val infiniteTransition = rememberInfiniteTransition()
                    val pulse by infiniteTransition.animateFloat(
                        initialValue = 0.8f,
                        targetValue = 1.2f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(500, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        )
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🌟 CORRECT! 🌟",
                            color = Color.Yellow,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.scale(pulse)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        var nextFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = { engine.resetCelebration() },
                            modifier = Modifier
                                .focusRequester(celebrationFocusRequester)
                                .onFocusChanged { nextFocused = it.isFocused }
                                .dpadFocusBorder(nextFocused, theme)
                        ) {
                            Text("Next Question")
                        }
                    }
                }
            }

            unlockedSticker?.let { _ ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable(enabled = true, onClick = {}),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(theme.primaryColor)),
                        shape = theme.getShape(),
                        modifier = Modifier.width(300.dp).padding(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(
                                text = "Sticker Unlocked!",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .background(Color.White, shape = RoundedCornerShape(50.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("⭐️", fontSize = 48.sp)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "You earned a new sticker for your sticker book!",
                                fontSize = 16.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            var awesomeFocused by remember { mutableStateOf(false) }
                            Button(
                                onClick = { engine.clearUnlockedSticker() },
                                modifier = Modifier
                                    .focusRequester(stickerFocusRequester)
                                    .onFocusChanged { awesomeFocused = it.isFocused }
                                    .dpadFocusBorder(awesomeFocused, theme)
                            ) {
                                Text("Awesome!")
                            }
                        }
                    }
                }
            }
        }
    }
}
