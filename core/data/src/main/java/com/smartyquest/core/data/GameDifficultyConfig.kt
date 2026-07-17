package com.smartyquest.core.data

import android.content.Context
import com.smartyquest.core.model.GradeLevel
import org.json.JSONObject

data class DifficultyParameters(
    val numChoices: Int,
    val inputMode: String, // "auto_submit" or "manual_confirm"
    val minNumber: Int,
    val maxNumber: Int,
    val timeLimitSeconds: Int,
    val hintFrequencySeconds: Int
)

class GameDifficultyConfig(private val context: Context) {

    private var cachedConfig: Map<GradeLevel, DifficultyParameters>? = null

    fun getDifficultyParameters(gradeLevel: GradeLevel): DifficultyParameters {
        val config = cachedConfig ?: loadConfig()
        return config[gradeLevel] ?: getDefaultParameters(gradeLevel)
    }

    private fun loadConfig(): Map<GradeLevel, DifficultyParameters> {
        val configMap = mutableMapOf<GradeLevel, DifficultyParameters>()
        try {
            val jsonString = context.assets.open("difficulty_config.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonString)

            for (grade in GradeLevel.values()) {
                val jsonKey = when (grade) {
                    GradeLevel.TODDLER -> "toddler"
                    GradeLevel.PRESCHOOL -> "preschool"
                    GradeLevel.KINDERGARTEN -> "kindergarten"
                    GradeLevel.FIRST_GRADE -> "first_grade"
                    GradeLevel.SECOND_GRADE -> "second_grade"
                    GradeLevel.THIRD_GRADE -> "third_grade"
                }
                if (root.has(jsonKey)) {
                    val obj = root.getJSONObject(jsonKey)
                    val numberRange = obj.getJSONArray("numberRange")
                    val params = DifficultyParameters(
                        numChoices = obj.getInt("numChoices"),
                        inputMode = obj.getString("inputMode"),
                        minNumber = numberRange.getInt(0),
                        maxNumber = numberRange.getInt(1),
                        timeLimitSeconds = obj.getInt("timeLimitSeconds"),
                        hintFrequencySeconds = obj.getInt("hintFrequencySeconds")
                    )
                    configMap[grade] = params
                }
            }
            cachedConfig = configMap
        } catch (e: Exception) {
            // Fallback handled
        }
        return configMap
    }

    private fun getDefaultParameters(gradeLevel: GradeLevel): DifficultyParameters {
        return when (gradeLevel) {
            GradeLevel.TODDLER -> DifficultyParameters(
                numChoices = 2,
                inputMode = "auto_submit",
                minNumber = 1,
                maxNumber = 3,
                timeLimitSeconds = 0,
                hintFrequencySeconds = 4
            )
            GradeLevel.PRESCHOOL -> DifficultyParameters(
                numChoices = 2,
                inputMode = "auto_submit",
                minNumber = 1,
                maxNumber = 5,
                timeLimitSeconds = 0,
                hintFrequencySeconds = 5
            )
            GradeLevel.KINDERGARTEN -> DifficultyParameters(
                numChoices = 3,
                inputMode = "auto_submit",
                minNumber = 1,
                maxNumber = 10,
                timeLimitSeconds = 60,
                hintFrequencySeconds = 10
            )
            GradeLevel.FIRST_GRADE -> DifficultyParameters(
                numChoices = 3,
                inputMode = "auto_submit",
                minNumber = 1,
                maxNumber = 20,
                timeLimitSeconds = 45,
                hintFrequencySeconds = 12
            )
            GradeLevel.SECOND_GRADE -> DifficultyParameters(
                numChoices = 4,
                inputMode = "manual_confirm",
                minNumber = 1,
                maxNumber = 50,
                timeLimitSeconds = 30,
                hintFrequencySeconds = 15
            )
            GradeLevel.THIRD_GRADE -> DifficultyParameters(
                numChoices = 4,
                inputMode = "manual_confirm",
                minNumber = 1,
                maxNumber = 100,
                timeLimitSeconds = 20,
                hintFrequencySeconds = 15
            )
        }
    }
}
