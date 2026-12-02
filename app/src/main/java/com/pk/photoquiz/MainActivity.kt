package com.pk.photoquiz

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuizQuestion(
    val id: Int,
    val category: String,
    val drawableName: String,
    val options: List<String>,
    val correctAnswer: String,
    val hint: String
)

private val lowScoreMotivations = listOf(
    "Nice Try",
    "Good Effort",
    "Keep Going",
    "Don't Give Up",
    "Better Next Time",
    "Keep Practicing"
)

class MainActivity : ComponentActivity() {
    private var toneGenerator: ToneGenerator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)

        val masterQuestions = sampleQuestions()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PKPhotoQuizScreen(
                        allQuestions = masterQuestions,
                        onPlayTone = { isCorrect ->
                            val toneType = if (isCorrect) {
                                ToneGenerator.TONE_PROP_ACK
                            } else {
                                ToneGenerator.TONE_PROP_NACK
                            }
                            toneGenerator?.startTone(toneType, 220)
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }
}

@Composable
fun PKPhotoQuizScreen(
    allQuestions: List<QuizQuestion>,
    onPlayTone: (Boolean) -> Unit
) {
    val context = LocalContext.current

    fun createShuffledRound(): List<QuizQuestion> {
        return allQuestions.shuffled().map { q ->
            q.copy(options = q.options.shuffled())
        }
    }

    var roundQuestions by remember { mutableStateOf(createShuffledRound()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var wrongSelectedAnswer by remember { mutableStateOf<String?>(null) }
    var selectedMotivation by remember { mutableStateOf(lowScoreMotivations.random()) }

    var fiftyFiftyAvailable by remember { mutableStateOf(true) }
    var hiddenOptions by remember { mutableStateOf<Set<String>>(emptySet()) }
    var hintsLeft by remember { mutableIntStateOf(3) }
    var activeHintText by remember { mutableStateOf<String?>(null) }

    fun moveToNextQuestion() {
        wrongSelectedAnswer = null
        hiddenOptions = emptySet()
        activeHintText = null
        currentIndex += 1
    }

    fun startNewGame() {
        roundQuestions = createShuffledRound()
        currentIndex = 0
        score = 0
        wrongSelectedAnswer = null
        selectedMotivation = lowScoreMotivations.random()
        fiftyFiftyAvailable = true
        hiddenOptions = emptySet()
        hintsLeft = 3
        activeHintText = null
    }

    val isGameFinished = currentIndex >= roundQuestions.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PK Photo Quiz",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (!isGameFinished) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${currentIndex + 1}/${roundQuestions.size}  •  Score: $score",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isGameFinished) {
            val total = roundQuestions.size.coerceAtLeast(1)
            val percentage = (score * 100) / total
            val tierTitle = when {
                percentage == 100 -> "Excellent"
                percentage >= 50 -> "Very Good"
                percentage >= 25 -> "Good"
                else -> selectedMotivation
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Congratulations!",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tierTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Final Score: $score / ${roundQuestions.size} ($percentage%)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { startNewGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Play Again",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            val currentQuestion = roundQuestions[currentIndex]
            val drawableId = remember(currentQuestion.drawableName) {
                context.resources.getIdentifier(
                    currentQuestion.drawableName,
                    "drawable",
                    context.packageName
                )
            }
            val isWrongAnswered = wrongSelectedAnswer != null

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = currentQuestion.category,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                if (drawableId != 0) {
                    Image(
                        painter = painterResource(id = drawableId),
                        contentDescription = currentQuestion.category,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Add image: res/drawable/${currentQuestion.drawableName}",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val wrongOptions = currentQuestion.options
                            .filter { it != currentQuestion.correctAnswer }
                            .shuffled()
                            .take(2)
                            .toSet()
                        hiddenOptions = wrongOptions
                        fiftyFiftyAvailable = false
                    },
                    enabled = fiftyFiftyAvailable && !isWrongAnswered && hiddenOptions.isEmpty(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (fiftyFiftyAvailable) "50 : 50" else "50:50 Used",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        hintsLeft -= 1
                        activeHintText = currentQuestion.hint
                    },
                    enabled = hintsLeft > 0 && !isWrongAnswered && activeHintText == null,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Hint ($hintsLeft)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (activeHintText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "Hint: $activeHintText",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                currentQuestion.options.forEach { option ->
                    val isHiddenBy5050 = option in hiddenOptions
                    val isThisWrongChoice = wrongSelectedAnswer == option

                    OutlinedButton(
                        onClick = {
                            if (!isWrongAnswered && !isHiddenBy5050) {
                                if (option == currentQuestion.correctAnswer) {
                                    score += 1
                                    onPlayTone(true)
                                    moveToNextQuestion()
                                } else {
                                    onPlayTone(false)
                                    wrongSelectedAnswer = option
                                }
                            }
                        },
                        enabled = !isWrongAnswered && !isHiddenBy5050,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = when {
                                isThisWrongChoice -> MaterialTheme.colorScheme.errorContainer
                                isHiddenBy5050 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Text(
                            text = if (isHiddenBy5050) "—" else option,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            if (isWrongAnswered) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Right Answer: ${currentQuestion.correctAnswer}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { moveToNextQuestion() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Next",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sampleQuestions(): List<QuizQuestion> {
    return listOf(
        QuizQuestion(
            id = 1,
            category = "Flower",
            drawableName = "flower_lotus",
            options = listOf("Lotus", "Rose", "Sunflower", "Marigold"),
            correctAnswer = "Lotus",
            hint = "India ka national flower aur paani mein khilta hai."
        ),
        QuizQuestion(
            id = 2,
            category = "Place",
            drawableName = "place_tajmahal",
            options = listOf("Taj Mahal", "Qutub Minar", "Hawa Mahal", "Gateway of India"),
            correctAnswer = "Taj Mahal",
            hint = "Safed sangmarmar se bani yeh imarat Agra mein hai."
        ),
        QuizQuestion(
            id = 3,
            category = "Vehicle",
            drawableName = "vehicle_train",
            options = listOf("Train", "Aeroplane", "Bus", "Ship"),
            correctAnswer = "Train",
            hint = "Yeh patriyon (tracks) par chalti hai."
        ),
        QuizQuestion(
            id = 4,
            category = "Celebrity",
            drawableName = "celeb_sample",
            options = listOf("Option A", "Option B", "Option C", "Option D"),
            correctAnswer = "Option A",
            hint = "Apne pasandida celebrity ka chhota clue yahan likhein."
        )
    )
}
