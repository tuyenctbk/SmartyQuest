package com.smartyquest.core.theme

import com.smartyquest.core.model.UITheme

object Themes {
    val GalaxyExplorer = UITheme(
        name = "Galaxy Explorer",
        primaryColor = 0xFF00E5FF, // Neon Cyan
        secondaryColor = 0xFF2979FF, // Neon Blue
        backgroundColor = 0xFF0A0E1A, // Dark Space
        characterPack = listOf("rocket", "astronaut", "alien"),
        fontStyle = "Neon",
        focusShape = "Hexagon"
    )

    val JungleAdventurer = UITheme(
        name = "Jungle Adventurer",
        primaryColor = 0xFF2E7D32, // Forest Green
        secondaryColor = 0xFF8D6E63, // Earthy Brown
        backgroundColor = 0xFFF1F8E9, // Light Green Leaf
        characterPack = listOf("monkey", "tiger", "parrot"),
        fontStyle = "Comic",
        focusShape = "Rounded"
    )

    val SpeedRacer = UITheme(
        name = "Speed Racer",
        primaryColor = 0xFFD50000, // Racing Red
        secondaryColor = 0xFF212121, // Charcoal Black
        backgroundColor = 0xFFECEFF1, // Light Asphalt
        characterPack = listOf("racecar", "racer", "trophy"),
        fontStyle = "Bold",
        focusShape = "CutCorner"
    )

    val DinosaurDig = UITheme(
        name = "Dinosaur Dig",
        primaryColor = 0xFF5D4037, // Fossil Brown
        secondaryColor = 0xFF33691E, // Jungle Green
        backgroundColor = 0xFFEFEBE9, // Sandy Khaki
        characterPack = listOf("t-rex", "triceratops", "fossil"),
        fontStyle = "Comic",
        focusShape = "Rounded"
    )

    val ConstructionZone = UITheme(
        name = "Construction Zone",
        primaryColor = 0xFFFFAB00, // Amber/Yellow
        secondaryColor = 0xFFFF3D00, // Hazard Orange
        backgroundColor = 0xFFFAFAFA, // Concrete Light
        characterPack = listOf("excavator", "builder", "conesign"),
        fontStyle = "Bold",
        focusShape = "CutCorner"
    )

    val MagicGarden = UITheme(
        name = "Magic Garden",
        primaryColor = 0xFFCE93D8, // Lavender
        secondaryColor = 0xFFA5D6A7, // Pastel Green
        backgroundColor = 0xFFFDFBF7, // Off-white Rose
        characterPack = listOf("fairy", "butterfly", "flower"),
        fontStyle = "Cursive",
        focusShape = "Rounded"
    )

    val OceanExplorer = UITheme(
        name = "Ocean Explorer",
        primaryColor = 0xFF008080, // Deep Teal
        secondaryColor = 0xFFFF7F50, // Coral Pink/Orange
        backgroundColor = 0xFFE0F7FA, // Soft Water
        characterPack = listOf("dolphin", "octopus", "submarine"),
        fontStyle = "Comic",
        focusShape = "Rounded"
    )

    val ArtisanAtelier = UITheme(
        name = "Artisan Atelier",
        primaryColor = 0xFFFFEB3B, // Lemon Yellow
        secondaryColor = 0xFFE91E63, // Vibrant Pink
        backgroundColor = 0xFFFFF8E1, // Warm Canvas
        characterPack = listOf("palette", "paintbrush", "claypot"),
        fontStyle = "Comic",
        focusShape = "Rounded"
    )

    val UnicornCastle = UITheme(
        name = "Unicorn Castle",
        primaryColor = 0xFFF48FB1, // Fantasy Pink
        secondaryColor = 0xFFFFD700, // Gold
        backgroundColor = 0xFFFFF3E0, // Warm Vanilla
        characterPack = listOf("unicorn", "castle", "rainbow"),
        fontStyle = "Cursive",
        focusShape = "Rounded"
    )

    val SweetBakery = UITheme(
        name = "Sweet Bakery",
        primaryColor = 0xFF80CBC4, // Mint Teal
        secondaryColor = 0xFFF48FB1, // Bubblegum Pink
        backgroundColor = 0xFFFFF9C4, // Sweet Butter
        characterPack = listOf("cupcake", "baker", "donut"),
        fontStyle = "Comic",
        focusShape = "Rounded"
    )

    val allThemes = listOf(
        GalaxyExplorer, JungleAdventurer, SpeedRacer, DinosaurDig, ConstructionZone,
        MagicGarden, OceanExplorer, ArtisanAtelier, UnicornCastle, SweetBakery
    )

    val boyThemes = listOf(
        GalaxyExplorer, JungleAdventurer, SpeedRacer, DinosaurDig, ConstructionZone
    )

    val girlThemes = listOf(
        UnicornCastle, MagicGarden, SweetBakery, ArtisanAtelier, OceanExplorer
    )

    fun getByName(name: String): UITheme {
        return allThemes.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: GalaxyExplorer
    }
}
