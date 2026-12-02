package com.pk.photoquiz

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

data class QuizQuestion(
    val question: String,
    val imageResId: Int? = null,
    val options: List<String>,
    val correctIndex: Int,
    val answerNote: String,
    val hints: List<String>
)

private fun playQuizSound(isCorrect: Boolean) {
    try {
        val toneType = if (isCorrect) {
            ToneGenerator.TONE_PROP_ACK
        } else {
            ToneGenerator.TONE_PROP_NACK
        }
        val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        generator.startTone(toneType, 180)
    } catch (_: Exception) {
    }
}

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
                question = "Photo Quiz Question 1: Sahi option chunein",
                imageResId = null,
                options = listOf("Option A", "Option B", "Option C", "Option D"),
                correctIndex = 0,
                answerNote = "Sahi jawab: Option A. Yeh pehla sample answer hai.",
                hints = listOf(
                    "Hint 1: Pehla option check karein.",
                    "Hint 2: Answer Option A ke kareeb hai.",
                    "Hint 3: Sahi jawab Option A hai."
                )
            ),
            QuizQuestion(
                question = "Photo Quiz Question 2: Sahi vikalp batayein",
                imageResId = null,
                options = listOf("Choice 1", "Choice 2", "Choice 3", "Choice 4"),
                correctIndex = 2,
                answerNote = "Sahi jawab: Choice 3. Teesra vikalp sahi hai.",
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
    var lastAnswerFeedback by remember { mutableStateOf<String?>(null) }
    var answeredCurrent by remember { mutableStateOf(false) }

    val currentQuestion = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

        currentQuestion.imageResId?.let { resId ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "Quiz photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (!fiftyFiftyUsed && currentQuestion.options.size > 2) {
                        val removeCount = (currentQuestion.options.size - 2).coerceAtLeast(0)
                        val wrongIndices = currentQuestion.options.indices
                            .filter { it != currentQuestion.correctIndex }
                            .shuffled()
                            .take(removeCount)
                            .toSet()
                        removedIndices = wrongIndices
                        fiftyFiftyUsed = true
                    }
                },
                enabled = !fiftyFiftyUsed && !answeredCurrent && currentQuestion.options.size > 2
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
                enabled = hintsUsedCount < 3 && !answeredCurrent
            ) {
                Text("Hint (${3 - hintsUsedCount} left)")
            }
        }

        activeHintText?.let { hint ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = hint,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        currentQuestion.options.forEachIndexed { index, optionText ->
            if (index !in removedIndices) {
                OutlinedButton(
                    onClick = {
                        if (!answeredCurrent) {
                            val isCorrect = index == currentQuestion.correctIndex
                            playQuizSound(isCorrect)
                            if (isCorrect) {
                                score += 10
                                lastAnswerFeedback = "Sahi jawab! (+10)\n${currentQuestion.answerNote}"
                            } else {
                                lastAnswerFeedback = "Galat jawab!\n${currentQuestion.answerNote}"
                            }
                            answeredCurrent = true
                        }
                    },
                    enabled = !answeredCurrent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(optionText)
                }
            }
        }

        lastAnswerFeedback?.let { feedback ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = {
                            removedIndices = emptySet()
                            activeHintText = null
                            lastAnswerFeedback = null
                            answeredCurrent = false
                            currentIndex = (currentIndex + 1) % questions.size
                        }
                    ) {
                        Text("Agla Sawal")
                    }
                }
            }
        }
    }
}
