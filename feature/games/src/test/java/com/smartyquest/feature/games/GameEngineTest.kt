package com.smartyquest.feature.games

import com.smartyquest.core.data.DifficultyParameters
import com.smartyquest.core.model.GradeLevel
import com.smartyquest.core.model.Profile
import com.smartyquest.core.model.Gender
import org.junit.Assert.*
import org.junit.Test

class GameEngineTest {

    private val testProfile = Profile(
        id = "test_user",
        name = "Smarty Kid",
        gradeLevel = GradeLevel.PRESCHOOL,
        themeName = "dino_boys",
        gender = Gender.BOY,
        mathScore = 0,
        readingScore = 0,
        logicScore = 0,
        completedLessons = 0,
        stickers = emptySet(),
        isPremium = false
    )

    private val diffParams = DifficultyParameters(
        numChoices = 3,
        inputMode = "auto_submit",
        minNumber = 1,
        maxNumber = 10,
        timeLimitSeconds = 30,
        hintFrequencySeconds = 10
    )

    @Test
    fun testGameStart() {
        val engine = GameEngine()
        engine.startNewGame(GameSubject.MATH, diffParams)

        assertEquals(0, engine.score.value)
        assertNull(engine.unlockedSticker.value)
        assertNotNull(engine.currentQuestion.value)

        val question = engine.currentQuestion.value!!
        assertTrue(question.questionText.startsWith("What is"))
        assertEquals(3, question.options.size)
        assertTrue(question.options.contains(question.correctAnswer))
    }

    @Test
    fun testCorrectAnswerSubmission() {
        val engine = GameEngine()
        engine.startNewGame(GameSubject.MATH, diffParams)

        val firstQuestion = engine.currentQuestion.value!!
        var updatedProfile: Profile? = null

        engine.submitAnswer(firstQuestion.correctAnswer, testProfile) {
            updatedProfile = it
        }

        assertEquals(1, engine.score.value)
        assertTrue(engine.celebrationTrigger.value)
        assertNotNull(updatedProfile)
        assertEquals(2, updatedProfile!!.mathScore) // 2 points for regular correct answer
        assertEquals(firstQuestion, engine.currentQuestion.value) // Same question remains until reset

        engine.resetCelebration()
        assertNotEquals(firstQuestion, engine.currentQuestion.value) // Next question generated now
    }

    @Test
    fun testIncorrectAnswerSubmission() {
        val engine = GameEngine()
        engine.startNewGame(GameSubject.MATH, diffParams)

        val firstQuestion = engine.currentQuestion.value!!
        val wrongAnswer = firstQuestion.options.firstOrNull { it != firstQuestion.correctAnswer } ?: "999"
        var updatedProfile: Profile? = null

        engine.submitAnswer(wrongAnswer, testProfile) {
            updatedProfile = it
        }

        assertEquals(0, engine.score.value)
        assertFalse(engine.celebrationTrigger.value)
        assertNull(updatedProfile)
        assertEquals(firstQuestion, engine.currentQuestion.value) // Same question remains
    }

    @Test
    fun testStickerUnlockEveryThirdAnswer() {
        val engine = GameEngine()
        engine.startNewGame(GameSubject.MATH, diffParams)

        var currentProfile = testProfile

        // Submit 1st correct answer
        var q = engine.currentQuestion.value!!
        engine.submitAnswer(q.correctAnswer, currentProfile) { currentProfile = it }
        assertNull(engine.unlockedSticker.value)
        engine.resetCelebration()

        // Submit 2nd correct answer
        q = engine.currentQuestion.value!!
        engine.submitAnswer(q.correctAnswer, currentProfile) { currentProfile = it }
        assertNull(engine.unlockedSticker.value)
        engine.resetCelebration()

        // Submit 3rd correct answer
        q = engine.currentQuestion.value!!
        engine.submitAnswer(q.correctAnswer, currentProfile) { currentProfile = it }

        // Third answer should unlock a sticker!
        assertNotNull(engine.unlockedSticker.value)
        assertEquals(1, currentProfile.completedLessons)
        assertTrue(currentProfile.stickers.contains(engine.unlockedSticker.value!!))
        assertEquals(14, currentProfile.mathScore) // 2 + 2 + 10 = 14 points
    }
}
