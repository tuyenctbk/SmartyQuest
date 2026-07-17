package com.smartyquest.feature.games

import com.smartyquest.core.data.DifficultyParameters
import com.smartyquest.core.model.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

data class GameQuestion(
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val visualPlaceholder: String? = null
)

enum class GameSubject(val displayName: String) {
    MATH("Math & Numbers"),
    LITERACY("Reading & Literacy"),
    PRE_CODING("Coding & Logic"),
    SCIENCE("Science & Nature"),
    WORLD_DISCOVERY("World Discovery"),
    MUSIC("Music & Patterns")
}

class GameEngine {

    private val _currentQuestion = MutableStateFlow<GameQuestion?>(null)
    val currentQuestion: StateFlow<GameQuestion?> = _currentQuestion

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score

    private val _celebrationTrigger = MutableStateFlow(false)
    val celebrationTrigger: StateFlow<Boolean> = _celebrationTrigger

    private val _unlockedSticker = MutableStateFlow<String?>(null)
    val unlockedSticker: StateFlow<String?> = _unlockedSticker

    private var currentSubject: GameSubject = GameSubject.MATH
    private var difficulty: DifficultyParameters? = null

    fun startNewGame(subject: GameSubject, diffParams: DifficultyParameters) {
        currentSubject = subject
        difficulty = diffParams
        _score.value = 0
        _unlockedSticker.value = null
        generateNextQuestion()
    }

    fun submitAnswer(answer: String, profile: Profile, onProfileUpdated: (Profile) -> Unit) {
        val q = _currentQuestion.value ?: return
        if (answer == q.correctAnswer) {
            _score.value += 1
            _celebrationTrigger.value = true
            
            if (_score.value % 3 == 0) {
                val newSticker = "sticker_${currentSubject.name.lowercase()}_${Random.nextInt(1, 10)}"
                if (!profile.stickers.contains(newSticker)) {
                    _unlockedSticker.value = newSticker
                    val updatedStickers = profile.stickers + newSticker
                    onProfileUpdated(
                        profile.copy(
                            completedLessons = profile.completedLessons + 1,
                            stickers = updatedStickers,
                            mathScore = if (currentSubject == GameSubject.MATH) profile.mathScore + 10 else profile.mathScore,
                            readingScore = if (currentSubject == GameSubject.LITERACY) profile.readingScore + 10 else profile.readingScore,
                            logicScore = if (currentSubject == GameSubject.PRE_CODING) profile.logicScore + 10 else profile.logicScore
                        )
                    )
                }
            } else {
                onProfileUpdated(
                    profile.copy(
                        mathScore = if (currentSubject == GameSubject.MATH) profile.mathScore + 2 else profile.mathScore,
                        readingScore = if (currentSubject == GameSubject.LITERACY) profile.readingScore + 2 else profile.readingScore,
                        logicScore = if (currentSubject == GameSubject.PRE_CODING) profile.logicScore + 2 else profile.logicScore
                    )
                )
            }
            generateNextQuestion()
        } else {
            // Incorrect selection
        }
    }

    fun resetCelebration() {
        _celebrationTrigger.value = false
    }

    fun clearUnlockedSticker() {
        _unlockedSticker.value = null
    }

    fun generateNextQuestion() {
        val params = difficulty ?: DifficultyParameters(3, "auto_submit", 1, 10, 30, 10)
        val numChoices = params.numChoices

        val question = when (currentSubject) {
            GameSubject.MATH -> generateMathQuestion(params.minNumber, params.maxNumber, numChoices)
            GameSubject.LITERACY -> generateLiteracyQuestion(numChoices)
            GameSubject.PRE_CODING -> generatePreCodingQuestion(numChoices)
            GameSubject.SCIENCE -> generateScienceQuestion(numChoices)
            GameSubject.WORLD_DISCOVERY -> generateWorldDiscoveryQuestion(numChoices)
            GameSubject.MUSIC -> generateMusicQuestion(numChoices)
        }
        _currentQuestion.value = question
    }

    private fun generateMathQuestion(min: Int, max: Int, numChoices: Int): GameQuestion {
        val op = if (Random.nextBoolean()) "+" else "-"
        var a = Random.nextInt(min, max)
        var b = Random.nextInt(min, max)
        if (op == "-" && a < b) {
            val temp = a
            a = b
            b = temp
        }
        val ans = if (op == "+") a + b else a - b
        val options = mutableListOf(ans.toString())
        while (options.size < numChoices) {
            val wrong = ans + Random.nextInt(-5, 5)
            if (wrong >= 0 && !options.contains(wrong.toString())) {
                options.add(wrong.toString())
            }
        }
        options.shuffle()
        return GameQuestion(
            questionText = "What is $a $op $b?",
            options = options,
            correctAnswer = ans.toString()
        )
    }

    private fun generateLiteracyQuestion(numChoices: Int): GameQuestion {
        val wordPairs = listOf(
            "CAT" to "C_T",
            "DOG" to "D_G",
            "SUN" to "S_N",
            "FOX" to "F_X",
            "PIG" to "P_G",
            "BUS" to "B_S"
        )
        val pair = wordPairs.random()
        val correctLetter = pair.first[1].toString()
        
        val options = mutableListOf(correctLetter)
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        while (options.size < numChoices) {
            val wrong = alphabet.random().toString()
            if (!options.contains(wrong)) {
                options.add(wrong)
            }
        }
        options.shuffle()
        return GameQuestion(
            questionText = "Complete the word: ${pair.second} (Missing letter?)",
            options = options,
            correctAnswer = correctLetter
        )
    }

    private fun generatePreCodingQuestion(numChoices: Int): GameQuestion {
        val directions = listOf("UP" to "⬆️", "DOWN" to "⬇️", "LEFT" to "⬅️", "RIGHT" to "➡️")
        val correct = directions.random()
        val options = directions.map { it.second }.take(numChoices).toMutableList()
        if (!options.contains(correct.second)) {
            options[0] = correct.second
        }
        options.shuffle()
        return GameQuestion(
            questionText = "Code the Robot to go ${correct.first}:",
            options = options,
            correctAnswer = correct.second
        )
    }

    private fun generateScienceQuestion(numChoices: Int): GameQuestion {
        val items = listOf(
            "LION" to "Mammal",
            "EAGLE" to "Bird",
            "APPLE" to "Healthy Food",
            "CANDY" to "Junk Food",
            "SHARK" to "Fish",
            "FROG" to "Amphibian"
        )
        val item = items.random()
        val options = items.map { it.second }.distinct().take(numChoices).toMutableList()
        if (!options.contains(item.second)) {
            options[0] = item.second
        }
        options.shuffle()
        return GameQuestion(
            questionText = "Which category does '${item.first}' belong to?",
            options = options,
            correctAnswer = item.second
        )
    }

    private fun generateWorldDiscoveryQuestion(numChoices: Int): GameQuestion {
        val matches = listOf(
            "Eiffel Tower" to "Paris",
            "Statue of Liberty" to "New York",
            "Pyramids" to "Egypt",
            "Colosseum" to "Rome",
            "Mount Fuji" to "Japan"
        )
        val match = matches.random()
        val options = matches.map { it.second }.distinct().take(numChoices).toMutableList()
        if (!options.contains(match.second)) {
            options[0] = match.second
        }
        options.shuffle()
        return GameQuestion(
            questionText = "Where is the '${match.first}' located?",
            options = options,
            correctAnswer = match.second
        )
    }

    private fun generateMusicQuestion(numChoices: Int): GameQuestion {
        val sequences = listOf(
            "RED -> BLUE" to "BLUE",
            "GREEN -> YELLOW -> RED" to "RED",
            "BLUE -> BLUE -> GREEN" to "GREEN",
            "YELLOW -> RED -> BLUE" to "BLUE"
        )
        val seq = sequences.random()
        val options = listOf("RED", "BLUE", "GREEN", "YELLOW").take(numChoices).toMutableList()
        val correct = seq.second
        if (!options.contains(correct)) {
            options[0] = correct
        }
        options.shuffle()
        return GameQuestion(
            questionText = "Simon Says repeat: ${seq.first}. What is the last color?",
            options = options,
            correctAnswer = correct
        )
    }
}
