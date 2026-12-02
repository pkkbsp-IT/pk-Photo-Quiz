package com.pk.photoquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val hints: List<String>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PhotoQuizScreen()
                }
            }
        }
    }
}

@Composable
fun PhotoQuizScreen() {
    val questions = remember {
        listOf(
            QuizQuestion(
                question = "Photo Quiz Sample Question 1",
                options = listOf("Option A", "Option B", "Option C", "Option D"),
                correctIndex = 0,
                hints = listOf(
                    "Hint 1: Pehla option check karein.",
                    "Hint 2: Answer Option A ke kareeb hai.",
                    "Hint 3: Sahi jawab Option A hai."
                )
            ),
            QuizQuestion(
                question = "Photo Quiz Sample Question 2",
                options = listOf("Choice 1", "Choice 2", "Choice 3", "Choice 4"),
                correctIndex = 2,
                hints = listOf(
                    "Hint 1: Teesre vikalp par dhyan dein.",
                    "Hint 2: Choice 1 aur 2 galat hain.",
                    "Hint 3: Sahi jawab Choice 3 hai."
                )
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var fiftyFiftyUsed by remember { mutableStateOf(false) }
    var hintsUsedCount by remember { mutableIntStateOf(0) }
    var removedIndices by remember { mutableStateOf(setOf<Int>()) }
    var activeHintText by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf("") }

    val currentQuestion = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "PK Photo Quiz | Score: $score",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = currentQuestion.question,
            style = MaterialTheme.typography.headlineSmall
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (!fiftyFiftyUsed) {
                        val wrongIndices = currentQuestion.options.indices
                            .filter { it != currentQuestion.correctIndex }
                            .take(2)
                            .toSet()
                        removedIndices = wrongIndices
                        fiftyFiftyUsed = true
                    }
                },
                enabled = !fiftyFiftyUsed
            ) {
                Text("50:50")
            }

            Button(
                onClick = {
                    if (hintsUsedCount < 3) {
                        activeHintText = currentQuestion.hints.getOrElse(hintsUsedCount) {
                            "Hint available"
                        }
                        hintsUsedCount += 1
                    }
                },
                enabled = hintsUsedCount < 3
            ) {
                Text("Hint (${3 - hintsUsedCount} left)")
            }
        }

        if (activeHintText != null) {
            Text(text = activeHintText!!, style = MaterialTheme.typography.bodyMedium)
        }

        currentQuestion.options.forEachIndexed { index, optionText ->
            if (index !in removedIndices) {
                OutlinedButton(
                    onClick = {
                        if (index == currentQuestion.correctIndex) {
                            score += 10
                            statusMessage = "Sahi jawab! +10"
                        } else {
                            statusMessage = "Galat jawab!"
                        }
                        removedIndices = emptySet()
                        activeHintText = null
                        currentIndex = (currentIndex + 1) % questions.size
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(optionText)
                }
            }
        }

        if (statusMessage.isNotEmpty()) {
            Text(text = statusMessage, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
