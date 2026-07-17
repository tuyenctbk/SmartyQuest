package com.smartyquest.core.data

import com.smartyquest.core.model.GradeLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class GameDifficultyConfigTest {

    @Test
    fun testDefaultDifficultyParameters() {
        val config = GameDifficultyConfig(MockContext())
        val params = config.getDifficultyParameters(GradeLevel.PRESCHOOL)
        
        assertEquals(2, params.numChoices)
        assertEquals("auto_submit", params.inputMode)
        assertEquals(1, params.minNumber)
        assertEquals(5, params.maxNumber)
        assertEquals(0, params.timeLimitSeconds)
        assertEquals(5, params.hintFrequencySeconds)
    }

    @Test
    fun testDefaultDifficultyParametersForToddler() {
        val config = GameDifficultyConfig(MockContext())
        val params = config.getDifficultyParameters(GradeLevel.TODDLER)
        
        assertEquals(2, params.numChoices)
        assertEquals("auto_submit", params.inputMode)
        assertEquals(1, params.minNumber)
        assertEquals(3, params.maxNumber)
        assertEquals(0, params.timeLimitSeconds)
        assertEquals(4, params.hintFrequencySeconds)
    }

    @Test
    fun testDefaultDifficultyParametersForSecondThird() {
        val config = GameDifficultyConfig(MockContext())
        val params = config.getDifficultyParameters(GradeLevel.SECOND_GRADE)
        
        assertEquals(4, params.numChoices)
        assertEquals("manual_confirm", params.inputMode)
        assertEquals(1, params.minNumber)
        assertEquals(50, params.maxNumber)
        assertEquals(30, params.timeLimitSeconds)
        assertEquals(15, params.hintFrequencySeconds)
    }
}

class MockContext : android.content.ContextWrapper(null) {
    override fun getAssets(): android.content.res.AssetManager {
        throw RuntimeException("Force trigger default fallback")
    }
}
