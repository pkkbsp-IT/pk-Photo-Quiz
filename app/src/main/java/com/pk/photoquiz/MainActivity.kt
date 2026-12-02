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
                question = "फ़ोटो में दिख रहा मुख्य अनाज कौन-सा है?",
                imageResId = R.drawable.quiz_1,
                options = listOf("चावल", "गेहूँ", "मक्का", "बाजरा"),
                correctIndex = 0,
                answerNote = "सही जवाब: चावल। फ़ोटो में बर्तन से बिखरे हुए चावल के दाने दिख रहे हैं।",
                hints = listOf(
                    "Hint 1: यह रसोई में रोज़ पकाया जाने वाला अनाज है।",
                    "Hint 2: इसके दाने लंबे और हल्के रंग के हैं।",
                    "Hint 3: सही जवाब 'चावल' है।"
                )
            ),
            QuizQuestion(
                question = "फ़ोटो में दिख रहा यह दृश्य किस स्थान का लगता है?",
                imageResId = R.drawable.quiz_2,
                options = listOf("बगीचा / पार्क", "रेगिस्तान", "समुद्री तट", "पहाड़ी दर्रा"),
                correctIndex = 0,
                answerNote = "सही जवाब: बगीचा / पार्क। यहाँ हरियाली, फूलों वाले पेड़, बेंच और चलने का रास्ता दिख रहा है।",
                hints = listOf(
                    "Hint 1: यहाँ बैठने के लिए बेंच और चारों तरफ़ पेड़-पौधे हैं।",
                    "Hint 2: यह टहलने और आराम करने की जगह है।",
                    "Hint 3: सही जवाब 'बगीचा / पार्क' है।"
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
                question = "पौधे की पतली टहनी पर बैठा यह जीव क्या है?",
                imageResId = R.drawable.quiz_4,
                options = listOf("छोटी चिड़िया", "छिपकली", "गिलहरी", "मेंढक"),
                correctIndex = 0,
                answerNote = "सही जवाब: छोटी चिड़िया। यह पंखों और पूँछ वाला एक छोटा पक्षी है।",
                hints = listOf(
                    "Hint 1: इसके पंख और चोंच साफ़ दिख रहे हैं।",
                    "Hint 2: यह एक उड़ने वाला पक्षी है।",
                    "Hint 3: सही जवाब 'छोटी चिड़िया' है।"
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
                question = "गहरे अंधेरे में दिख रहे ये लाल-पीले चमकते बिंदु किस चीज़ के क्लोज़-अप जैसे लग रहे हैं?",
                imageResId = R.drawable.quiz_9,
                options = listOf("एलईडी / लाइट पैटर्न", "चावल के दाने", "तारे", "रेत के कण"),
                correctIndex = 0,
                answerNote = "सही जवाब: एलईडी / लाइट पैटर्न। यहाँ नियमित दूरी पर चमकते लाल-पीले बिंदु दिख रहे हैं।",
                hints = listOf(
                    "Hint 1: ये एक निश्चित पैटर्न में चमकते हुए बिंदु हैं।",
                    "Hint 2: इनका रंग गहरा लाल और पीला/नारंगी है।",
                    "Hint 3: सही जवाब 'एलईडी / लाइट पैटर्न' है।"
                )
            ),
            QuizQuestion(
                question = "ऊँचे बर्फ़ीले पहाड़ और नीचे बसे घरों वाला यह दृश्य किसका है?",
                imageResId = R.drawable.quiz_10,
                options = listOf("पर्वतीय घाटी / गाँव", "रेगिस्तानी नखलिस्तान", "बंदरगाह", "जंगल का तालाब"),
                correctIndex = 0,
                answerNote = "सही जवाब: पर्वतीय घाटी / गाँव। पीछे बर्फ़ ढकी ऊँची चोटी और सामने पारंपरिक घर दिख रहे हैं।",
                hints = listOf(
                    "Hint 1: पीछे ऊँचा पहाड़ है जिस पर बर्फ़ दिख रही है।",
                    "Hint 2: निचले हिस्से में घर और हरा-भरा मैदान है।",
                    "Hint 3: सही जवाब 'पर्वतीय घाटी / गाँव' है।"
                )
            ),
            QuizQuestion(
                question = "काले बैकग्राउंड में रंगीन कणों से बना यह गोलाकार रूप किस जैसा दिखता है?",
                imageResId = R.drawable.quiz_11,
                options = listOf("रंगीन रिंग / कण पैटर्न", "क्रिकेट गेंद", "सूरजमुखी", "घड़ी का डायल"),
                correctIndex = 0,
                answerNote = "सही जवाब: रंगीन रिंग / कण पैटर्न। गहरे काले बैकग्राउंड पर रंगीन कणों की गोलाकार आकृति दिख रही है।",
                hints = listOf(
                    "Hint 1: बैकग्राउंड पूरा काला है और बीच में एक गोलाकार आकृति है।",
                    "Hint 2: इसमें नीले, हरे और पीले-लाल रंग के कण दिखते हैं।",
                    "Hint 3: सही जवाब 'रंगीन रिंग / कण पैटर्न' है।"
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
            text = "PK Photo Quiz (${currentIndex + 1}/${questions.size}) | Score: $score",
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
