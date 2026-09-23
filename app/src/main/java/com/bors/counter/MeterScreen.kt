package com.bors.counter
import androidx.compose.ui.text.input.PasswordVisualTransformation
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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


@Composable
fun MeterScreen(
    category: MeterCategory,
    providerName: String,
    providerEmail: String,
    password: String,
    accountNumber: String,
    digitsCount: String,
    onProviderNameChange: (String) -> Unit,
    onProviderEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onAccountNumberChange: (String) -> Unit,
    onDigitsCountChange: (String) -> Unit,
    onSaveSettings: () -> Unit,
    onConfirmReading: (String) -> Unit,
    onBack: () -> Unit
) {

    val context =
        LocalContext.current

    var photoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var recognizedValue by remember {
        mutableStateOf("")
    }


    // ---------------------------------------------------------
    // CONFIRMED READING
    // ---------------------------------------------------------

    var confirmedValue by remember {
        mutableStateOf("")
    }


    // ---------------------------------------------------------
    // SEND SCREEN
    // ---------------------------------------------------------

    var showSendScreen by remember {
        mutableStateOf(false)
    }


    var isProcessing by remember {
        mutableStateOf(false)
    }

    var errorText by remember {
        mutableStateOf("")
    }


    /*
     Если категория ещё не настроена,
     сразу показываем настройки.
    */
    var showSettings by remember(category) {
        mutableStateOf(
            providerName.isBlank()
        )
    }

    var justSaved by remember {
        mutableStateOf(false)
    }


    // ---------------------------------------------------------
    // CREATE PHOTO FILE
    // ---------------------------------------------------------

    fun createImageUri(): Uri {

        val imageDir =
            File(
                context.cacheDir,
                "images"
            )

        if (!imageDir.exists()) {
            imageDir.mkdirs()
        }

        val imageFile =
            File.createTempFile(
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


    // ---------------------------------------------------------
    // OCR
    // ---------------------------------------------------------

    fun recognizeText(
        uri: Uri
    ) {

        isProcessing = true
        errorText = ""
        recognizedValue = ""

        val requiredDigits =
            digitsCount.toIntOrNull()

        if (
            requiredDigits == null ||
            requiredDigits <= 0
        ) {

            errorText =
                "Укажите, сколько цифр до запятой"

            isProcessing = false

            return
        }


        val image =
            try {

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


                for (
                    block
                    in visionText.textBlocks
                ) {

                    for (
                        line
                        in block.lines
                    ) {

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

                            val dx =
                                box.centerX() -
                                    imageCenterX

                            val dy =
                                box.centerY() -
                                    imageCenterY

                            val distance =
                                dx * dx +
                                    dy * dy


                            candidates.add(
                                Candidate(
                                    digits =
                                        digits,

                                    distance =
                                        distance
                                )
                            )
                        }
                    }
                }


                val bestCandidate =
                    candidates.minByOrNull {
                        it.distance
                    }


                if (
                    bestCandidate != null
                ) {

                    recognizedValue =
                        bestCandidate
                            .digits
                            .take(
                                requiredDigits
                            )

                } else {

                    errorText =
                        "Не удалось найти показание. " +
                            "Держите окно счётчика " +
                            "ближе к центру кадра."
                }


                isProcessing = false
            }

            .addOnFailureListener {

                errorText =
                    "Ошибка распознавания"

                isProcessing = false
            }
    }


    // ---------------------------------------------------------
    // CAMERA
    // ---------------------------------------------------------

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicture()
        ) { success ->

            if (success) {

                photoUri?.let { uri ->

                    recognizeText(
                        uri
                    )
                }

            } else {

                errorText =
                    "Фотография не сделана"
            }
        }


    // =========================================================
    // SEND SCREEN
    // =========================================================

    if (showSendScreen) {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text =
                    "Отправить показание",

                fontSize =
                    28.sp,

                fontWeight =
                    FontWeight.Bold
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
                        Modifier.padding(20.dp)
                ) {

                    Text(
                        text =
                            when (category) {

                                MeterCategory.GAS ->
                                    "🔥 Газ"

                                MeterCategory.ELECTRICITY ->
                                    "⚡ Электричество"
                            },

                        fontSize =
                            22.sp,

                        fontWeight =
                            FontWeight.Bold
                    )


                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )


                    Text(
                        text =
                            "Провайдер"
                    )

                    Text(
                        text =
                            providerName.ifBlank {
                                "Не указан"
                            },

                        fontWeight =
                            FontWeight.SemiBold
                    )


                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )

                    Text(
                        text =
                            if (category == MeterCategory.GAS) {
                                "Email для входа"
                            } else {
                                "Email"
                            }
                        )
                   

                    Text(
                        text =
                            providerEmail.ifBlank {
                                "Не указан"
                            },

                        fontWeight =
                            FontWeight.SemiBold
                    )


                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )


                    Text(
                        text =
                            "Лицевой счёт"
                    )

                    Text(
                        text =
                            accountNumber.ifBlank {
                                "Не указан"
                            },

                        fontWeight =
                            FontWeight.SemiBold
                    )


                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )


                    Text(
                        text =
                            "Показание"
                    )

                    Text(
                        text =
                            confirmedValue,

                        fontSize =
                            32.sp,

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )


            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )
            ) {

                OutlinedButton(
                    onClick = {

                        showSendScreen =
                            false

                    },

                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    Text(
                        "НАЗАД"
                    )
                }


                Button(
                    onClick = {

                        /*
                         Здесь следующим этапом
                         будет реальная отправка
                         показания провайдеру.

                         Пока ничего не сохраняем
                         и не показываем ложный
                         успешный результат.
                        */

                        errorText =
                            "Отправка провайдеру пока не подключена"

                    },

                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    Text(
                        "ОТПРАВИТЬ"
                    )
                }
            }


            if (
                errorText.isNotBlank()
            ) {

                Spacer(
                    modifier =
                        Modifier.height(18.dp)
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


            Spacer(
                modifier =
                    Modifier.height(40.dp)
            )

            return
        }
    }


    // =========================================================
    // NORMAL METER SCREEN
    // =========================================================

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {


        // -----------------------------------------------------
        // TITLE
        // -----------------------------------------------------

        Text(
            text =
                when (category) {

                    MeterCategory.GAS ->
                        "🔥 Газ"

                    MeterCategory.ELECTRICITY ->
                        "⚡ Электричество"
                },

            fontSize =
                30.sp,

            fontWeight =
                FontWeight.Bold
        )


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        OutlinedButton(
            onClick = onBack
        ) {

            Text(
                "← НА ГЛАВНУЮ"
            )
        }


        Spacer(
            modifier =
                Modifier.height(20.dp)
        )


        // -----------------------------------------------------
        // SETTINGS
        // -----------------------------------------------------

        if (showSettings) {

            Card(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier =
                        Modifier.padding(18.dp)
                ) {

                    Text(
                        text =
                            "Настройки",

                        fontSize =
                            22.sp,

                        fontWeight =
                            FontWeight.Bold
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    OutlinedTextField(
                        value =
                            providerName,

                        onValueChange =
                            onProviderNameChange,

                        label = {
                            Text(
                                "Провайдер"
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true
                    )


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    OutlinedTextField(
                        value =
                            providerEmail,

                        onValueChange =
                            onProviderEmailChange,

                    label = {
                        Text(
                            if (category == MeterCategory.GAS) {
                                "Email для входа"
                            } else {
                                "Email провайдера"
                            }
                        )
                    },

                        modifier =
                            Modifier.fillMaxWidth(),

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Email
                            ),

                        singleLine =
                            true
                   )


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

if (category == MeterCategory.GAS) {

    OutlinedTextField(
        value = password,

        onValueChange = onPasswordChange,

        label = {
            Text(
                "Пароль"
            )
        },

        modifier =
            Modifier.fillMaxWidth(),

        visualTransformation =
            PasswordVisualTransformation(),

        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    KeyboardType.Password
            ),

        singleLine =
            true
    )


    Spacer(
        modifier =
            Modifier.height(12.dp)
    )
}

                    OutlinedTextField(
                        value =
                            accountNumber,

                        onValueChange =
                            onAccountNumberChange,

                        label = {
                            Text(
                                "Лицевой счёт"
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true
                    )


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    OutlinedTextField(
                        value =
                            digitsCount,

                        onValueChange = { value ->

                            if (
                                value.all {
                                    it.isDigit()
                                }
                            ) {

                                onDigitsCountChange(
                                    value
                                )
                            }
                        },

                        label = {
                            Text(
                                "Сколько цифр до запятой?"
                            )
                        },

                        supportingText = {
                            Text(
                                "Берём это количество цифр слева"
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),

                        singleLine =
                            true
                    )


                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )


                    Button(
                        onClick = {

                            onSaveSettings()

                            justSaved =
                                true

                            showSettings =
                                false
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(
                            "СОХРАНИТЬ"
                        )
                    }
                }
            }

        } else {

            if (justSaved) {

                Text(
                    text =
                        "✓ Данные сохранены",

                    color =
                        Color.Gray
                )


                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )
            }


            if (
                providerName.isNotBlank()
            ) {

                Text(
                    text =
                        providerName,

                    fontWeight =
                        FontWeight.SemiBold
                )
            }


            if (
                providerEmail.isNotBlank()
            ) {

                Text(
                    text =
                        providerEmail,

                    color =
                        Color.Gray
                )
            }


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            OutlinedButton(
                onClick = {

                    showSettings =
                        true

                    justSaved =
                        false
                }
            ) {

                Text(
                    "⚙ ИЗМЕНИТЬ НАСТРОЙКИ"
                )
            }
        }


        Spacer(
            modifier =
                Modifier.height(24.dp)
        )


        // -----------------------------------------------------
        // TAKE PHOTO
        // -----------------------------------------------------

        Button(
            onClick = {

                errorText =
                    ""

                recognizedValue =
                    ""

                confirmedValue =
                    ""

                val uri =
                    createImageUri()

                photoUri =
                    uri

                cameraLauncher.launch(
                    uri
                )
            },

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(
                "📷 СФОТОГРАФИРОВАТЬ СЧЁТЧИК"
            )
        }


        // -----------------------------------------------------
        // PHOTO PREVIEW
        // -----------------------------------------------------

        photoUri?.let { uri ->

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )


            val bitmap =
                remember(uri) {

                    try {

                        context
                            .contentResolver
                            .openInputStream(
                                uri
                            )
                            ?.use {
                                BitmapFactory.decodeStream(
                                    it
                                )
                            }

                    } catch (e: Exception) {

                        null
                    }
                }


            if (
                bitmap != null
            ) {

                Image(
                    bitmap =
                        bitmap.asImageBitmap(),

                    contentDescription =
                        "Фото счётчика",

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(280.dp),

                    contentScale =
                        ContentScale.Fit
                )
            }
        }


        // -----------------------------------------------------
        // PROCESSING
        // -----------------------------------------------------

        if (isProcessing) {

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            CircularProgressIndicator()

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Text(
                "Распознаём показание..."
            )
        }


        // -----------------------------------------------------
        // RECOGNIZED VALUE
        // -----------------------------------------------------

        if (
            recognizedValue.isNotBlank() &&
            !isProcessing
        ) {

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )


            Text(
                text =
                    "Распознанное показание",

                fontSize =
                    18.sp,

                fontWeight =
                    FontWeight.SemiBold
            )


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            OutlinedTextField(
                value =
                    recognizedValue,

                onValueChange = { value ->

                    if (
                        value.all {
                            it.isDigit()
                        }
                    ) {

                        recognizedValue =
                            value
                    }
                },

                label = {
                    Text(
                        "Показание"
                    )
                },

                modifier =
                    Modifier.fillMaxWidth(),

                keyboardOptions =
                    KeyboardOptions(
                        keyboardType =
                            KeyboardType.Number
                    ),

                singleLine =
                    true
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            Text(
                text =
                    "Это верные показания?",

                fontWeight =
                    FontWeight.SemiBold
            )


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )
            ) {

                OutlinedButton(
                    onClick = {

                        recognizedValue =
                            ""

                        confirmedValue =
                            ""

                        errorText =
                            ""

                        val uri =
                            createImageUri()

                        photoUri =
                            uri

                        cameraLauncher.launch(
                            uri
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

                        if (
                            recognizedValue.isNotBlank()
                        ) {

                            confirmedValue =
                                recognizedValue

                            showSendScreen =
                                true

                            errorText =
                                ""
                        }
                    },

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


        // -----------------------------------------------------
        // ERROR
        // -----------------------------------------------------

        if (
            errorText.isNotBlank()
        ) {

            Spacer(
                modifier =
                    Modifier.height(14.dp)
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


        Spacer(
            modifier =
                Modifier.height(50.dp)
        )
    }
}
