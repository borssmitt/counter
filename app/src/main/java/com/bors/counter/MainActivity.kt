package com.bors.counter

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.foundation.text.KeyboardOptions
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
            CounterApp()
        }
    }
}

@Composable
fun CounterApp() {

    val context = LocalContext.current

    val backgroundColor = Color(0xFFF4F6F8)
    val primaryColor = Color(0xFF1E6B45)

    var photoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var recognizedValue by remember {
        mutableStateOf("")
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

        val image = InputImage.fromFilePath(
            context,
            uri
        )

        val recognizer = TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )

        recognizer.process(image)
            .addOnSuccessListener { visionText ->

                val allText = visionText.text

                val numbers = Regex("""\d+""")
                    .findAll(allText)
                    .map { it.value }
                    .toList()

                recognizedValue =
                    numbers.maxByOrNull { it.length }
                        ?: ""

                if (recognizedValue.isBlank()) {
                    errorText = "Цифры не распознаны"
                }

                isProcessing = false
            }
            .addOnFailureListener {

                errorText = "Ошибка распознавания"
                isProcessing = false
            }
    }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { success ->

            if (success && photoUri != null) {

                recognizeText(
                    photoUri!!
                )
            }
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            Text(
                text = "Counter",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )

            Text(
                text = "Передача показаний счётчиков",
                fontSize = 16.sp,
                color = Color.Gray
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "🔥 Газ",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    if (photoUri == null) {

                        Text(
                            text = "Последнее показание",
                            fontSize = 15.sp,
                            color = Color.Gray
                        )

                        Text(
                            text = "—",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )

                    } else {

                        val inputStream =
                            context.contentResolver
                                .openInputStream(photoUri!!)

                        val bitmap =
                            BitmapFactory.decodeStream(inputStream)

                        inputStream?.close()

                        if (bitmap != null) {

                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Фото счётчика",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        if (isProcessing) {

                            Text(
                                text = "Распознаю показание...",
                                color = Color.Gray
                            )

                        } else {

                            Text(
                                text = "Распознанное показание",
                                color = Color.Gray
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            OutlinedTextField(
                                value = recognizedValue,
                                onValueChange = {
                                    recognizedValue =
                                        it.filter { char ->
                                            char.isDigit()
                                        }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Показание")
                                },
                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Number
                                    ),
                                singleLine = true
                            )

                            if (errorText.isNotBlank()) {

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = errorText,
                                    color = Color.Red
                                )
                            }

                            if (recognizedValue.isNotBlank()) {

                                Spacer(
                                    modifier = Modifier.height(16.dp)
                                )

                                Text(
                                    text = "Это верное показание?",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(
                                    modifier = Modifier.height(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                ) {

                                    Button(
                                        onClick = {

                                            recognizedValue = ""
                                            errorText = ""

                                            val uri =
                                                createImageUri()

                                            photoUri = uri

                                            cameraLauncher.launch(uri)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                    ) {

                                        Text("ПЕРЕСНЯТЬ")
                                    }

                                    Spacer(
                                        modifier =
                                            Modifier.padding(6.dp)
                                    )

                                    Button(
                                        onClick = {

                                            // Следующий этап:
                                            // сохранить показание
                                            // и отправить поставщику

                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp),
                                        colors =
                                            ButtonDefaults.buttonColors(
                                                containerColor =
                                                    primaryColor
                                            )
                                    ) {

                                        Text("ПОДТВЕРДИТЬ")
                                    }
                                }
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    if (photoUri == null) {

                        Button(
                            onClick = {

                                val uri =
                                    createImageUri()

                                photoUri = uri

                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            shape =
                                RoundedCornerShape(14.dp),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        primaryColor
                                )
                        ) {

                            Text(
                                text =
                                    "📷 СФОТОГРАФИРОВАТЬ СЧЁТЧИК",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
