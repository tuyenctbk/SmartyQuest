package com.smartyquest.core.model

data class Profile(
    val id: String,
    val name: String,
    val gradeLevel: GradeLevel,
    val themeName: String,
    val gender: Gender,
    val stickers: Set<String> = emptySet(),
    val isPremium: Boolean = false,
    val completedLessons: Int = 0,
    val mathScore: Int = 0,
    val readingScore: Int = 0,
    val logicScore: Int = 0
)
