package com.smartyquest.core.model

data class UITheme(
    val name: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val backgroundColor: Long,
    val characterPack: List<String>,
    val fontStyle: String,
    val focusShape: String
)
