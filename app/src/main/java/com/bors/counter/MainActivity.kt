package com.bors.counter

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CounterApp()
            }
        }
    }
}

@Composable
fun CounterApp() {

    val context = LocalContext.current

    var photoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var recognizedValue by remember {
        mutableStateOf("")
    }

    var integerDigitsCount by remember {
        mutableStateOf("6")
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var errorText by remember {
        mutableStateOf("")
    }

    fun createImageUri(): Uri {

        val imageDir = File(
            context.cacheDir,
            "images"
        )

        if (!imageDir.exists()) {
            imageDir.mkdirs()
        }

        val imageFile = File.createTempFile(
            "meter_",
            ".jpg",
            imageDir
        )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    fun recognizeText(uri: Uri) {

        isProcessing = true
        errorText = ""
        recognizedValue = ""

        val requiredDigits =
            integerDigitsCount.toIntOrNull()

        if (requiredDigits == null || requiredDigits <= 0) {

            errorText =
                "Укажите количество цифр целой части"

            isProcessing = false
            return
        }

        val image = try {

            InputImage.fromFilePath(
                context,
                uri
            )

        } catch (e: Exception) {

            errorText =
                "Не удалось открыть фотографию"

            isProcessing = false
            return
        }

        val recognizer =
            TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
            )

        recognizer
            .process(image)
            .addOnSuccessListener { visionText ->

                val imageCenterX =
                    image.width / 2.0

                val imageCenterY =
                    image.height / 2.0

                data class Candidate(
                    val digits: String,
                    val distance: Double
                )

                val candidates =
                    mutableListOf<Candidate>()

                for (block in visionText.textBlocks) {

                    for (line in block.lines) {

                        val digits =
                            line.text.filter {
                                it.isDigit()
                            }

                        val box =
                            line.boundingBox

                        if (
                            digits.length >= requiredDigits &&
                            box != null
                        ) {

                            val lineCenterX =
                                box.centerX().toDouble()

                            val lineCenterY =
                                box.centerY().toDouble()

                            val dx =
                                lineCenterX - imageCenterX

                            val dy =
                                lineCenterY - imageCenterY

                            val distance =
                                dx * dx + dy * dy

                            candidates.add(
                                Candidate(
                                    digits = digits,
                                    distance = distance
                                )
                            )
                        }
                    }
                }

                val bestCandidate =
                    candidates.minByOrNull {
                        it.distance
                    }

                if (bestCandidate != null) {

                    recognizedValue =
                        bestCandidate
                            .digits
                            .take(requiredDigits)

                } else {

                    errorText =
                        "Не удалось найти показание. " +
                        "Попробуйте держать окно счётчика ближе к центру кадра."
                }

                isProcessing = false
            }
            .addOnFailureListener {

                errorText =
                    "Ошибка распознавания"

                isProcessing = false
            }
    }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicture()
        ) { success ->

            if (
                success &&
                photoUri != null
            ) {

                recognizeText(
                    photoUri!!
                )

            } else {

                errorText =
                    "Фотография не была сделана"
            }
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = "Counter",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text =
                "Передача показаний счётчиков",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(
            modifier =
                Modifier.height(24.dp)
        )

        Card(
            modifier =
                Modifier.fillMaxWidth()
        ) {

            Column(
                modifier =
                    Modifier.padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = "🔥 Газ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )

                OutlinedTextField(
                    value =
                        integerDigitsCount,

                    onValueChange = { value ->

                        integerDigitsCount =
                            value
                                .filter {
                                    it.isDigit()
                                }
                                .take(2)
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {
                        Text(
                            "Количество цифр целой части"
                        )
                    },

                    supportingText = {
                        Text(
                            "Сколько цифр слева нужно передавать"
                        )
                    },

                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType =
                                KeyboardType.Number
                        ),

                    singleLine = true
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text =
                        "При съёмке держите окно показаний ближе к центру кадра",

                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                if (photoUri == null) {

                    Button(
                        onClick = {

                            val newUri =
                                createImageUri()

                            photoUri =
                                newUri

                            errorText = ""
                            recognizedValue = ""

                            cameraLauncher.launch(
                                newUri
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(
                            "📷 СФОТОГРАФИРОВАТЬ СЧЁТЧИК"
                        )
                    }

                } else {

                    val bitmap =
                        remember(photoUri) {

                            try {

                                context
                                    .contentResolver
                                    .openInputStream(
                                        photoUri!!
                                    )
                                    ?.use { inputStream ->

                                        android.graphics.BitmapFactory
                                            .decodeStream(
                                                inputStream
                                            )
                                    }

                            } catch (e: Exception) {

                                null
                            }
                        }

                    if (bitmap != null) {

                        Image(
                            bitmap =
                                bitmap.asImageBitmap(),

                            contentDescription =
                                "Фото счётчика",

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),

                            contentScale =
                                ContentScale.Fit
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    if (isProcessing) {

                        CircularProgressIndicator()

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(
                            "Распознаём показание..."
                        )

                    } else {

                        OutlinedTextField(
                            value =
                                recognizedValue,

                            onValueChange = { value ->

                                val maxDigits =
                                    integerDigitsCount
                                        .toIntOrNull()
                                        ?: 20

                                recognizedValue =
                                    value
                                        .filter {
                                            it.isDigit()
                                        }
                                        .take(
                                            maxDigits
                                        )
                            },

                            modifier =
                                Modifier.fillMaxWidth(),

                            label = {
                                Text(
                                    "Распознанное показание"
                                )
                            },

                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType =
                                        KeyboardType.Number
                                ),

                            singleLine = true
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        if (
                            recognizedValue.isNotBlank()
                        ) {

                            Text(
                                text =
                                    "Это верное показание?",

                                fontSize = 18.sp,
                                fontWeight =
                                    FontWeight.Medium
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        12.dp
                                    )
                            ) {

                                Button(
                                    onClick = {

                                        val newUri =
                                            createImageUri()

                                        photoUri =
                                            newUri

                                        recognizedValue =
                                            ""

                                        errorText =
                                            ""

                                        cameraLauncher
                                            .launch(
                                                newUri
                                            )
                                    },

                                    modifier =
                                        Modifier.weight(
                                            1f
                                        )
                                ) {

                                    Text(
                                        "ПЕРЕСНЯТЬ"
                                    )
                                }

                                Button(
                                    onClick = {

                                        /*
                                         Следующий этап:
                                         сохраняем показание
                                         в локальную базу.
                                        */

                                    },

                                    enabled =
                                        recognizedValue
                                            .isNotBlank(),

                                    modifier =
                                        Modifier.weight(
                                            1f
                                        )
                                ) {

                                    Text(
                                        "ПОДТВЕРДИТЬ"
                                    )
                                }
                            }
                        }
                    }
                }

                if (
                    errorText.isNotBlank()
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Text(
                        text =
                            errorText,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error,

                        textAlign =
                            TextAlign.Center
                    )
                }
            }
        }

        Spacer(
            modifier =
                Modifier.height(20.dp)
        )

        Text(
            text =
                "История показаний пока пуста",

            color =
                Color.Gray
        )
    }
}
