package com.smartyquest.feature.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartyquest.core.model.UITheme
import com.smartyquest.core.theme.dpadFocusBorder
import kotlin.random.Random

sealed class ParentalPuzzle {
    data class Math(val question: String, val answer: Int, val choices: List<Int>) : ParentalPuzzle()
    data class Logic(val question: String, val answer: String, val choices: List<String>) : ParentalPuzzle()
}

@Composable
fun ParentalGateDialog(
    theme: UITheme,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val puzzle = remember { generatePuzzle() }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = Color(theme.backgroundColor),
        title = {
            Text(
                text = "Parents Only",
                color = Color(theme.primaryColor),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Please solve this puzzle to proceed:",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                val questionText = when (puzzle) {
                    is ParentalPuzzle.Math -> puzzle.question
                    is ParentalPuzzle.Logic -> puzzle.question
                }

                Text(
                    text = questionText,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                if (showError) {
                    Text(
                        text = "Oops! Try again.",
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (puzzle) {
                        is ParentalPuzzle.Math -> {
                            puzzle.choices.chunked(2).forEach { rowChoices ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowChoices.forEach { choice ->
                                        var isFocused by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = {
                                                if (choice == puzzle.answer) {
                                                    onSuccess()
                                                } else {
                                                    showError = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(theme.primaryColor)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .onFocusChanged { isFocused = it.isFocused }
                                                .dpadFocusBorder(isFocused, theme)
                                                .background(Color.Transparent)
                                        ) {
                                            Text(choice.toString(), fontSize = 18.sp, color = Color.Black)
                                        }
                                    }
                                }
                            }
                        }
                        is ParentalPuzzle.Logic -> {
                            puzzle.choices.chunked(2).forEach { rowChoices ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowChoices.forEach { choice ->
                                        var isFocused by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = {
                                                if (choice == puzzle.answer) {
                                                    onSuccess()
                                                } else {
                                                    showError = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(theme.primaryColor)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .onFocusChanged { isFocused = it.isFocused }
                                                .dpadFocusBorder(isFocused, theme)
                                                .background(Color.Transparent)
                                        ) {
                                            Text(choice, fontSize = 18.sp, color = Color.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(theme.secondaryColor))
            }
        }
    )
}

private fun generatePuzzle(): ParentalPuzzle {
    return if (Random.nextBoolean()) {
        val a = Random.nextInt(10, 50)
        val b = Random.nextInt(5, 20)
        val answer = a + b
        val choices = mutableListOf(answer)
        while (choices.size < 4) {
            val wrong = answer + Random.nextInt(-10, 10)
            if (wrong != answer && wrong > 0 && !choices.contains(wrong)) {
                choices.add(wrong)
            }
        }
        choices.shuffle()
        ParentalPuzzle.Math("What is $a + $b?", answer, choices)
    } else {
        val shapes = listOf("Square", "Circle", "Triangle", "Star")
        val correctShape = shapes.random()
        val question = "Select the $correctShape."
        ParentalPuzzle.Logic(question, correctShape, shapes.shuffled())
    }
}
