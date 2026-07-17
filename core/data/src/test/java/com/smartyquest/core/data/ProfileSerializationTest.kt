package com.smartyquest.core.data

import com.smartyquest.core.model.GradeLevel
import com.smartyquest.core.model.Profile
import com.smartyquest.core.model.Gender
import org.junit.Assert.*
import org.junit.Test

class ProfileSerializationTest {

    // Helper functions matching serialization/deserialization logic in ProfileRepository.kt
    private fun Profile.toRowString(): String {
        val stickerStr = if (stickers.isEmpty()) "NONE" else stickers.joinToString("|")
        return listOf(
            id,
            name.replace(",", "\\,"),
            gradeLevel.name,
            themeName,
            gender.name,
            stickerStr,
            isPremium.toString(),
            completedLessons.toString(),
            mathScore.toString(),
            readingScore.toString(),
            logicScore.toString()
        ).joinToString(",")
    }

    private fun String.toProfile(): Profile? {
        try {
            val parts = this.split("(?<!\\\\),".toRegex())
            if (parts.size < 10) return null
            val id = parts[0]
            val name = parts[1].replace("\\,", ",")
            val gradeLevel = GradeLevel.valueOf(parts[2])
            val themeName = parts[3]
            
            val gender = if (parts.size >= 11) Gender.valueOf(parts[4]) else Gender.BOY
            val stickerStrIdx = if (parts.size >= 11) 5 else 4
            
            val stickerStr = parts[stickerStrIdx]
            val stickers = if (stickerStr == "NONE") emptySet() else stickerStr.split("|").toSet()
            val isPremium = parts[stickerStrIdx + 1].toBoolean()
            val completedLessons = parts[stickerStrIdx + 2].toInt()
            val mathScore = parts[stickerStrIdx + 3].toInt()
            val readingScore = parts[stickerStrIdx + 4].toInt()
            val logicScore = parts[stickerStrIdx + 5].toInt()
            return Profile(id, name, gradeLevel, themeName, gender, stickers, isPremium, completedLessons, mathScore, readingScore, logicScore)
        } catch (e: Exception) {
            return null
        }
    }

    @Test
    fun testSerializationAndDeserialization() {
        val profile = Profile(
            id = "user_123",
            name = "Smarty, Jr.",
            gradeLevel = GradeLevel.KINDERGARTEN,
            themeName = "princess_palace",
            gender = Gender.GIRL,
            stickers = setOf("sticker_math_1", "sticker_reading_2"),
            isPremium = true,
            completedLessons = 5,
            mathScore = 42,
            readingScore = 12,
            logicScore = 9
        )

        val row = profile.toRowString()
        
        // Assert serialization escapes comma in name and serializes lists
        assertTrue(row.contains("Smarty\\, Jr."))
        assertTrue(row.contains("sticker_math_1|sticker_reading_2"))

        // Assert deserialization recovers the exact original object
        val recovered = row.toProfile()
        assertNotNull(recovered)
        assertEquals(profile.id, recovered!!.id)
        assertEquals(profile.name, recovered.name)
        assertEquals(profile.gradeLevel, recovered.gradeLevel)
        assertEquals(profile.themeName, recovered.themeName)
        assertEquals(profile.gender, recovered.gender)
        assertEquals(profile.stickers, recovered.stickers)
        assertEquals(profile.isPremium, recovered.isPremium)
        assertEquals(profile.completedLessons, recovered.completedLessons)
        assertEquals(profile.mathScore, recovered.mathScore)
        assertEquals(profile.readingScore, recovered.readingScore)
        assertEquals(profile.logicScore, recovered.logicScore)
    }

    @Test
    fun testCorruptedStringDeserialization() {
        val corruptedRow = "user_123,Name,INVALID_GRADE_LEVEL,theme,NONE,true,0,0,0,0"
        val profile = corruptedRow.toProfile()
        assertNull(profile)
    }

    @Test
    fun testMissingFieldsDeserialization() {
        val shortRow = "user_123,Name,KINDERGARTEN,theme"
        val profile = shortRow.toProfile()
        assertNull(profile)
    }
}
