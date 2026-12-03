package com.pk.photoquiz

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
            ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
        }
        val durationMs = if (isCorrect) 160 else 360
        val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        generator.startTone(toneType, durationMs)
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                generator.release()
            } catch (_: Exception) {
            }
        }, (durationMs + 100).toLong())
    } catch (_: Exception) {
    }
}

private fun getResultMessage(score: Int, maxScore: Int): Pair<String, String> {
    val percentage = if (maxScore > 0) (score * 100) / maxScore else 0
    return when {
        percentage >= 80 -> "Congratulations!" to "शानदार प्रदर्शन! आपकी पकड़ बेहद मज़बूत है।"
        percentage >= 50 -> "Congratulations! Very Good!" to "बहुत बढ़िया! आपने अच्छा स्कोर हासिल किया है।"
        else -> "Keep Trying!" to "अच्छा प्रयास रहा! अगली बार और बेहतर स्कोर करें।"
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
private fun shuffleQuestionOptions(questions: List<QuizQuestion>): List<QuizQuestion> {
    return questions.map { q ->
        if (q.options.size <= 1 || q.correctIndex !in q.options.indices) {
            q
        } else {
            val indexed = q.options.mapIndexed { idx, opt -> idx to opt }.shuffled()
            val newOptions = indexed.map { it.second }
            val newCorrectIndex = indexed.indexOfFirst { it.first == q.correctIndex }
            q.copy(
                options = newOptions,
                correctIndex = if (newCorrectIndex >= 0) newCorrectIndex else q.correctIndex
            )
        }
    }
}

@Composable
private fun PhotoQuizScreen() {
var gameRound by remember { mutableStateOf(0) }
    val rawQuestions = remember {
        listOf(
            QuizQuestion(
                question = "कौन सी प्रजाति की चावल है?",
                imageResId = R.drawable.quiz_1,
                options = listOf("नगरी दुबराज", "बासमती", "सोना मसूरी", "महामाया"),
                correctIndex = 0,
                answerNote = "सही जवाब: नगरी दुबराज। यह छत्तीसगढ़ की एक प्रसिद्ध सुगंधित चावल प्रजाति है।",
                hints = listOf(
                    "Hint 1: यह छत्तीसगढ़ की एक प्रसिद्ध सुगंधित चावल की किस्म है।",
                    "Hint 2: इसका नाम 'नगरी' क्षेत्र से जुड़ा हुआ है।",
                    "Hint 3: सही जवाब 'नगरी दुबराज' है।"
                )
            ),
            QuizQuestion(
                question = "इस फोटो में किस जगह का उद्यान है?",
                imageResId = R.drawable.quiz_2,
                options = listOf(
                    "वसुंधरा उद्यान बिलासा ताल बिलासपुर",
                    "मैत्री बाग भिलाई",
                    "विवेकानंद सरोवर रायपुर",
                    "ऊर्जा पार्क रायपुर"
                ),
                correctIndex = 0,
                answerNote = "सही जवाब: वसुंधरा उद्यान बिलासा ताल बिलासपुर। फ़ोटो में उद्यान का हरियाली भरा मार्ग और दृश्य दिख रहा है।",
                hints = listOf(
                    "Hint 1: यह उद्यान छत्तीसगढ़ के बिलासपुर क्षेत्र से जुड़ा है।",
                    "Hint 2: इसका नाम 'वसुंधरा' और 'बिलासा ताल' से जुड़ा है।",
                    "Hint 3: सही जवाब 'वसुंधरा उद्यान बिलासा ताल बिलासपुर' है।"
                )
            ),
            QuizQuestion(
                question = "हवा में तेज़ी से पंख फड़फड़ाते दिख रहे इस पक्षी का नाम क्या है?",
                imageResId = R.drawable.quiz_3,
                options = listOf("हमिंगबर्ड", "उल्लू", "कबूतर", "चील"),
                correctIndex = 0,
                answerNote = "सही जवाब: हमिंगबर्ड। इसकी लंबी चोंच और तेज़ पंख इसे खास बनाते हैं।",
                hints = listOf(
                    "Hint 1: यह बहुत छोटा पक्षी है और हवा में ठहरकर उड़ सकता है।",
                    "Hint 2: इसकी चोंच पतली और लंबी होती है।",
                    "Hint 3: सही जवाब 'हमिंगबर्ड' है।"
                )
            ),
            QuizQuestion(
                question = "फोटो में कौन सी चिड़िया है?",
                imageResId = R.drawable.quiz_4,
                options = listOf("गौरैया", "बुलबुल", "तोता", "मैना"),
                correctIndex = 0,
                answerNote = "सही जवाब: गौरैया। फ़ोटो में पौधे की टहनी पर बैठी एक गौरैया दिख रही है।",
                hints = listOf(
                    "Hint 1: यह हमारे घरों और आसपास आसानी से दिखने वाली छोटी चिड़िया है।",
                    "Hint 2: इसका रंग भूरा और स्लेटी-सफ़ेद मिला हुआ होता है।",
                    "Hint 3: सही जवाब 'गौरैया' है।"
                )
            ),
            QuizQuestion(
                question = "हरी पत्ती पर दिख रहे इस सुंदर कीट का नाम क्या है?",
                imageResId = R.drawable.quiz_5,
                options = listOf("तितली", "मधुमक्खी", "टिड्डा", "भृंग (बीटल)"),
                correctIndex = 0,
                answerNote = "सही जवाब: तितली। इसके नीले और भूरे-काले रंग के बड़े पंख दिख रहे हैं।",
                hints = listOf(
                    "Hint 1: यह रंगीन पंखों वाला सुंदर कीट है।",
                    "Hint 2: यह फूलों और पत्तियों के आसपास दिखता है।",
                    "Hint 3: सही जवाब 'तितली' है।"
                )
            ),
            QuizQuestion(
                question = "फ़ोटो में दिख रहे प्रसिद्ध व्यक्तित्व कौन हैं?",
                imageResId = R.drawable.quiz_6,
                options = listOf("बिल गेट्स", "एलन मस्क", "सुंदर पिचाई", "मार्क ज़करबर्ग"),
                correctIndex = 0,
                answerNote = "सही जवाब: बिल गेट्स। फ़ोटो में बिल गेट्स चश्मे और सूट-टाई में दिख रहे हैं।",
                hints = listOf(
                    "Hint 1: वे Microsoft के सह-संस्थापक हैं।",
                    "Hint 2: उन्होंने चश्मा और सूट-टाई पहनी हुई है।",
                    "Hint 3: सही जवाब 'बिल गेट्स' है।"
                )
            ),
            QuizQuestion(
                question = "यह प्रसिद्ध ऐतिहासिक मूर्ति समूह किस नाम से जाना जाता है?",
                imageResId = R.drawable.quiz_7,
                options = listOf("टेराकोटा आर्मी", "अजंता गुफाएँ", "कोणार्क मंदिर", "खजुराहो मूर्तियाँ"),
                correctIndex = 0,
                answerNote = "सही जवाब: टेराकोटा आर्मी। यह पकी हुई मिट्टी से बनी प्राचीन सैनिक मूर्तियों का समूह है।",
                hints = listOf(
                    "Hint 1: ये कतारों में खड़ी प्राचीन सैनिक मूर्तियाँ हैं।",
                    "Hint 2: इन्हें मिट्टी (टेराकोटा) से बनाया गया है।",
                    "Hint 3: सही जवाब 'टेराकोटा आर्मी' है।"
                )
            ),
            QuizQuestion(
                question = "पानी में प्रतिबिंब के साथ दिख रही यह प्रसिद्ध इमारत कौन-सी है?",
                imageResId = R.drawable.quiz_8,
                options = listOf("ताजमहल", "क़ुतुब मीनार", "हवा महल", "इंडिया गेट"),
                correctIndex = 0,
                answerNote = "सही जवाब: ताजमहल। सफ़ेद संगमरमर का गुंबद और मीनारें ताजमहल की पहचान हैं।",
                hints = listOf(
                    "Hint 1: यह सफ़ेद संगमरमर से बनी विश्वप्रसिद्ध इमारत है।",
                    "Hint 2: इसके बीच में बड़ा गुंबद और किनारे पर मीनारें हैं।",
                    "Hint 3: सही जवाब 'ताजमहल' है।"
                )
            ),
            QuizQuestion(
                question = "ये सुनहरे चमकदार एल ई डी जैसा किसकी फोटो हैं?",
                imageResId = R.drawable.quiz_9,
                options = listOf("परमाणु", "एलईडी लाइट पैनल", "गैलेक्सी / तारे", "रक्त कोशिकाएँ"),
                correctIndex = 0,
                answerNote = "सही जवाब: परमाणु। यह सूक्ष्म/इमेजिंग दृश्य में दिखने वाली परमाणु संरचना का रूप है।",
                hints = listOf(
                    "Hint 1: यह पदार्थ की सबसे छोटी मूल इकाई से जुड़ी छवि है।",
                    "Hint 2: देखने में यह चमकदार एलईडी बिंदुओं जैसी लगती है, पर असल में वह नहीं है।",
                    "Hint 3: सही जवाब 'परमाणु' है।"
                )
            ),
            QuizQuestion(
                question = "फोटो में दिख रही खूबसूरत जगह किस देश में है?",
                imageResId = R.drawable.quiz_10,
                options = listOf("स्विट्जरलैंड", "नॉर्वे", "कनाडा", "ऑस्ट्रिया"),
                correctIndex = 0,
                answerNote = "सही जवाब: स्विट्जरलैंड। फ़ोटो में बर्फ़ीली चोटियों और घाटी में बसे पारंपरिक घर दिख रहे हैं।",
                hints = listOf(
                    "Hint 1: यह यूरोप का एक प्रसिद्ध पर्वतीय देश है जो आल्प्स पहाड़ों के लिए जाना जाता है।",
                    "Hint 2: यहाँ की घाटियाँ, चॉकलेट और घड़ियाँ दुनिया भर में प्रसिद्ध हैं।",
                    "Hint 3: सही जवाब 'स्विट्जरलैंड' है।"
                )
            ),
            QuizQuestion(
                question = "फोटो में दिख रही प्रतिबिम्ब जैसा रंगीन पैटर्न किस प्रकृतिक कण की हैं?",
                imageResId = R.drawable.quiz_11,
                options = listOf("न्यूट्रिनो कण", "फ़ोटॉन (प्रकाश कण)", "इलेक्ट्रॉन", "प्रोटॉन"),
                correctIndex = 0,
                answerNote = "सही जवाब: न्यूट्रिनो कण। फ़ोटो में कण डिटेक्टर/चैंकोव रिंग जैसा रंगीन गोलाकार पैटर्न दिखाया गया है।",
                hints = listOf(
                    "Hint 1: यह एक बेहद हल्का, विद्युत रूप से उदासीन (neutral) मूल कण है जो पदार्थ के आर-पार आसानी से निकल जाता है।",
                    "Hint 2: डिटेक्टर प्रयोगों में कणों की गति और दिशा अक्सर वलय (रिंग) जैसे पैटर्न में दिखती है।",
                    "Hint 3: सही जवाब 'न्यूट्रिनो कण' है।"
                )
            ),
            QuizQuestion(
                question = "इस श्वेत-श्याम तस्वीर में दिख रहे महान नेता कौन हैं?",
                imageResId = R.drawable.quiz_12,
                options = listOf("नेल्सन मंडेला", "महात्मा गांधी", "मार्टिन लूथर किंग", "अब्राहम लिंकन"),
                correctIndex = 0,
                answerNote = "सही जवाब: नेल्सन मंडेला। यह दक्षिण अफ्रीका के पूर्व राष्ट्रपति नेल्सन मंडेला की तस्वीर है।",
                hints = listOf(
                    "Hint 1: वे रंगभेद के ख़िलाफ़ संघर्ष के लिए जाने जाते हैं।",
                    "Hint 2: वे दक्षिण अफ्रीका के राष्ट्रपति रहे थे।",
                    "Hint 3: सही जवाब 'नेल्सन मंडेला' है।"
                )
            ),
            QuizQuestion(
                question = "जंगल में चलता हुआ दिख रहा यह काला वन्यजीव कौन-सा है?",
                imageResId = R.drawable.quiz_13,
                options = listOf("काला तेंदुआ (ब्लैक पैंथर)", "काला भालू", "जंगली सूअर", "भेड़िया"),
                correctIndex = 0,
                answerNote = "सही जवाब: काला तेंदुआ (ब्लैक पैंथर)। यह बिल्ली परिवार का शक्तिशाली शिकारी जीव है।",
                hints = listOf(
                    "Hint 1: यह बिल्ली परिवार (Feline) का एक फुर्तीला शिकारी है।",
                    "Hint 2: इसका पूरा शरीर गहरा काला और आँखें चमकदार हैं।",
                    "Hint 3: सही जवाब 'काला तेंदुआ (ब्लैक पैंथर)' है।"
                )
            ),
            QuizQuestion(
                question = "ऊपर सफ़ेद-भूरे और नीचे काले रंग वाला यह जानवर कौन-सा है?",
                imageResId = R.drawable.quiz_14,
                options = listOf("हनी बैजर", "पांडा", "ऊदबिलाव", "नेवला"),
                correctIndex = 0,
                answerNote = "सही जवाब: हनी बैजर। इसकी पीठ पर हल्का/सफ़ेद-भूरा हिस्सा और नीचे गहरा काला रंग होता है।",
                hints = listOf(
                    "Hint 1: इसे अंग्रेज़ी में Honey Badger कहा जाता है।",
                    "Hint 2: इसके ऊपरी हिस्से का रंग हल्का और निचला हिस्सा काला है।",
                    "Hint 3: सही जवाब 'हनी बैजर' है।"
                )
            ),
            QuizQuestion(
                question = "हरी पत्तियों के बीच दिख रहा यह सुंदर नीले-हरे रंग का पक्षी कौन-सा है?",
                imageResId = R.drawable.quiz_15,
                options = listOf("मोर", "तोता", "किंगफ़िशर", "सारस"),
                correctIndex = 0,
                answerNote = "सही जवाब: मोर। सिर की कलगी और चमकीला नीला-हरा रंग इसे आसानी से पहचानने योग्य बनाता है।",
                hints = listOf(
                    "Hint 1: इसके सिर पर छोटी कलगी दिख रही है।",
                    "Hint 2: इसकी गर्दन चमकीले नीले रंग की है।",
                    "Hint 3: सही जवाब 'मोर' है।"
                )
            )
        )
    }
    val questions = remember(gameRound) { shuffleQuestionOptions(rawQuestions) }

    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0)  }
    var fiftyFiftyUsed by remember { mutableStateOf(false) }
    var hintsUsedCount by remember { mutableIntStateOf(0) }
    var removedIndices by remember { mutableStateOf(setOf<Int>()) }
    var activeHintText by remember { mutableStateOf<String?>(null) }
    var lastAnswerFeedback by remember { mutableStateOf<String?>(null) }
    var answeredCurrent by remember { mutableStateOf(false) }
    var showResultScreen by remember { mutableStateOf(false) }

    val maxScore = questions.size * 10
    val isLastQuestion = currentIndex == questions.lastIndex

    if (showResultScreen) {
        val (heading, subtitle) = getResultMessage(score = score, maxScore = maxScore)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 48.dp)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(top = 48.dp)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = heading,
                style = MaterialTheme.typography.headlineMedium
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "आपका कुल स्कोर: $score / $maxScore",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Button(
                onClick = {
                    gameRound += 1
                currentIndex = 0
                    score = 0
                    fiftyFiftyUsed = false
                    hintsUsedCount = 0
                    removedIndices = emptySet()
                    activeHintText = null
                    lastAnswerFeedback = null
                    answeredCurrent = false
                    showResultScreen = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Dobara Khelen")
    } else {

    val currentQuestion = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
                .padding(top = 48.dp)
 




              .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "PK Photo Quiz (${currentIndex + 1}/${questions.size}) | Score: $score",
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            text = currentQuestion.question,
            style = MaterialTheme.typography.titleMedium
        )

        val resId = currentQuestion.imageResId
            if (resId != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = resId as Int),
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

        val currentFeedback = lastAnswerFeedback
            if (currentFeedback != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentFeedback,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            if (isLastQuestion) {
                                showResultScreen = true
                            } else {
                                removedIndices = emptySet()
                                activeHintText = null
                                lastAnswerFeedback = null
                                answeredCurrent = false
                                currentIndex += 1
                            }
                        }
                    ) {
                        Text(if (isLastQuestion) "Result Dekhen" else "Agla Sawal")
                    }
                }
            }
        }
    }
}
}
}
}
