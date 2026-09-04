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

enum class MeterCategory {
    GAS,
    ELECTRICITY
}

@Composable
fun CounterApp() {

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            "counter_settings",
            android.content.Context.MODE_PRIVATE
        )
    }

    var selectedCategory by remember {
        mutableStateOf<MeterCategory?>(null)
    }

    // -------------------------
    // GAS SETTINGS
    // -------------------------

    var gasProviderName by remember {
        mutableStateOf(
            preferences.getString(
                "gas_provider_name",
                ""
            ) ?: ""
        )
    }

    var gasProviderEmail by remember {
        mutableStateOf(
            preferences.getString(
                "gas_provider_email",
                ""
            ) ?: ""
        )
    }

    var gasAccountNumber by remember {
        mutableStateOf(
            preferences.getString(
                "gas_account_number",
                ""
            ) ?: ""
        )
    }

    var gasDigitsCount by remember {
        mutableStateOf(
            preferences.getString(
                "gas_digits_count",
                "6"
            ) ?: "6"
        )
    }

    // -------------------------
    // ELECTRICITY SETTINGS
    // -------------------------

    var electricityProviderName by remember {
        mutableStateOf(
            preferences.getString(
                "electricity_provider_name",
                ""
            ) ?: ""
        )
    }

    var electricityProviderEmail by remember {
        mutableStateOf(
            preferences.getString(
                "electricity_provider_email",
                ""
            ) ?: ""
        )
    }

    var electricityAccountNumber by remember {
        mutableStateOf(
            preferences.getString(
                "electricity_account_number",
                ""
            ) ?: ""
        )
    }

    var electricityDigitsCount by remember {
        mutableStateOf(
            preferences.getString(
                "electricity_digits_count",
                "6"
            ) ?: "6"
        )
    }

    // -------------------------
    // MAIN SCREEN
    // -------------------------

    if (selectedCategory == null) {

        MainScreen(
            gasProviderName = gasProviderName,
            gasProviderEmail = gasProviderEmail,

            electricityProviderName =
                electricityProviderName,

            electricityProviderEmail =
                electricityProviderEmail,

            onGasClick = {
                selectedCategory =
                    MeterCategory.GAS
            },

            onElectricityClick = {
                selectedCategory =
                    MeterCategory.ELECTRICITY
            }
        )

    } else {

        val isGas =
            selectedCategory == MeterCategory.GAS

        MeterScreen(
            category =
                selectedCategory!!,

            providerName =
                if (isGas)
                    gasProviderName
                else
                    electricityProviderName,

            providerEmail =
                if (isGas)
                    gasProviderEmail
                else
                    electricityProviderEmail,

            accountNumber =
                if (isGas)
                    gasAccountNumber
                else
                    electricityAccountNumber,

            digitsCount =
                if (isGas)
                    gasDigitsCount
                else
                    electricityDigitsCount,

            onProviderNameChange = { value ->

                if (isGas) {
                    gasProviderName = value
                } else {
                    electricityProviderName = value
                }
            },

            onProviderEmailChange = { value ->

                if (isGas) {
                    gasProviderEmail = value
                } else {
                    electricityProviderEmail = value
                }
            },

            onAccountNumberChange = { value ->

                if (isGas) {
                    gasAccountNumber = value
                } else {
                    electricityAccountNumber = value
                }
            },

            onDigitsCountChange = { value ->

                if (isGas) {
                    gasDigitsCount = value
                } else {
                    electricityDigitsCount = value
                }
            },

            onSaveSettings = {

                if (isGas) {

                    preferences
                        .edit()
                        .putString(
                            "gas_provider_name",
                            gasProviderName
                        )
                        .putString(
                            "gas_provider_email",
                            gasProviderEmail
                        )
                        .putString(
                            "gas_account_number",
                            gasAccountNumber
                        )
                        .putString(
                            "gas_digits_count",
                            gasDigitsCount
                        )
                        .apply()

                } else {

                    preferences
                        .edit()
                        .putString(
                            "electricity_provider_name",
                            electricityProviderName
                        )
                        .putString(
                            "electricity_provider_email",
                            electricityProviderEmail
                        )
                        .putString(
                            "electricity_account_number",
                            electricityAccountNumber
                        )
                        .putString(
                            "electricity_digits_count",
                            electricityDigitsCount
                        )
                        .apply()
                }
            },

            onBack = {
                selectedCategory = null
            }
        )
    }
}

@Composable
fun MainScreen(
    gasProviderName: String,
    gasProviderEmail: String,
    electricityProviderName: String,
    electricityProviderEmail: String,
    onGasClick: () -> Unit,
    onElectricityClick: () -> Unit
) {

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
            text = "Counter",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text =
                "Передача показаний счётчиков",

            color =
                Color.Gray
        )

        Spacer(
            modifier =
                Modifier.height(28.dp)
        )

        CategoryCard(
            title = "🔥 Газ",
            providerName = gasProviderName,
            providerEmail = gasProviderEmail,
            onClick = onGasClick
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        CategoryCard(
            title = "⚡ Электричество",
            providerName =
                electricityProviderName,

            providerEmail =
                electricityProviderEmail,

            onClick =
                onElectricityClick
        )

        Spacer(
            modifier =
                Modifier.height(30.dp)
        )
    }
}

@Composable
fun CategoryCard(
    title: String,
    providerName: String,
    providerEmail: String,
    onClick: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(
                text = title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    if (providerName.isBlank()) {
                        "Провайдер: не настроен"
                    } else {
                        "Провайдер: $providerName"
                    }
            )

            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )

            Text(
                text =
                    if (providerEmail.isBlank()) {
                        "Email: не указан"
                    } else {
                        "Email: $providerEmail"
                    },

                color =
                    Color.Gray
            )

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            Button(
                onClick = onClick,
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    if (
                        providerName.isBlank()
                    ) {
                        "НАСТРОИТЬ"
                    } else {
                        "ОТКРЫТЬ"
                    }
                )
            }
        }
    }
}

@Composable
fun MeterScreen(
    category: MeterCategory,
    providerName: String,
    providerEmail: String,
    accountNumber: String,
    digitsCount: String,
    onProviderNameChange: (String) -> Unit,
    onProviderEmailChange: (String) -> Unit,
    onAccountNumberChange: (String) -> Unit,
    onDigitsCountChange: (String) -> Unit,
    onSaveSettings: () -> Unit,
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

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var errorText by remember {
        mutableStateOf("")
    }

    /*
     Если провайдер ещё не настроен,
     сразу показываем настройки.

     Если уже настроен —
     сразу показываем рабочий экран.
    */
    var showSettings by remember(category) {
        mutableStateOf(
            providerName.isBlank()
        )
    }

    var justSaved by remember {
        mutableStateOf(false)
    }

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

    // -------------------------
    // OCR
    // -------------------------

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
                    block in
                    visionText.textBlocks
                ) {

                    for (
                        line in
                        block.lines
                    ) {

                        val digits =
                            line.text
                                .filter {
                                    it.isDigit()
                                }

                        val box =
                            line.boundingBox

                        if (
                            digits.length >=
                            requiredDigits &&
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
                    candidates
                        .minByOrNull {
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
                        "Держите окно счётчика ближе к центру кадра."
                }

                isProcessing = false
            }
            .addOnFailureListener {

                errorText =
                    "Ошибка распознавания"

                isProcessing = false
            }
    }

    // -------------------------
    // CAMERA
    // -------------------------

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .TakePicture()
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

    // -------------------------
    // SCREEN
    // -------------------------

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

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Button(
                onClick = onBack
            ) {

                Text(
                    "← Назад"
                )
            }

            Text(
                text =
                    if (
                        category ==
                        MeterCategory.GAS
                    ) {
                        "🔥 Газ"
                    } else {
                        "⚡ Электричество"
                    },

                fontSize = 24.sp,

                fontWeight =
                    FontWeight.Bold
            )
        }

        Spacer(
            modifier =
                Modifier.height(20.dp)
        )

        // -------------------------
        // SETTINGS OPEN
        // -------------------------

        if (showSettings) {

            Card(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier =
                        Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Настройки",

                        fontSize = 22.sp,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )

                    OutlinedTextField(
                        value =
                            providerName,

                        onValueChange =
                            onProviderNameChange,

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {
                            Text(
                                "Название провайдера"
                            )
                        },

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    OutlinedTextField(
                        value =
                            providerEmail,

                        onValueChange =
                            onProviderEmailChange,

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {
                            Text(
                                "Email провайдера"
                            )
                        },

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Email
                            ),

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    OutlinedTextField(
                        value =
                            accountNumber,

                        onValueChange =
                            onAccountNumberChange,

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {
                            Text(
                                "Лицевой счёт"
                            )
                        },

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    OutlinedTextField(
                        value =
                            digitsCount,

                        onValueChange = { value ->

                            onDigitsCountChange(
                                value
                                    .filter {
                                        it.isDigit()
                                    }
                                    .take(2)
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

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

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Button(
                        onClick = {

                            onSaveSettings()

                            justSaved = true

                            showSettings = false
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(
                            "СОХРАНИТЬ НАСТРОЙКИ"
                        )
                    }
                }
            }

        } else {

            // -------------------------
            // SAVED SETTINGS SUMMARY
            // -------------------------

            if (justSaved) {

                Text(
                    text =
                        "✓ Данные сохранены",

                    fontSize = 18.sp,

                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )
            }

            Text(
                text =
                    if (
                        providerName.isBlank()
                    ) {
                        "Провайдер не настроен"
                    } else {
                        providerName
                    },

                fontSize = 19.sp,

                fontWeight =
                    FontWeight.Medium
            )

            if (
                providerEmail.isNotBlank()
            ) {

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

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

                    showSettings = true

                    justSaved = false
                },

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    "⚙ ИЗМЕНИТЬ НАСТРОЙКИ"
                )
            }
        }

        // -------------------------
        // CAMERA BUTTON
        // -------------------------

        Spacer(
            modifier =
                Modifier.height(22.dp)
        )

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
                Modifier.fillMaxWidth()
        ) {

            Text(
                "📷 СФОТОГРАФИРОВАТЬ СЧЁТЧИК"
            )
        }

        // -------------------------
        // PHOTO
        // -------------------------

        if (
            photoUri != null
        ) {

            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )

            val bitmap =
                remember(
                    photoUri
                ) {

                    try {

                        context
                            .contentResolver
                            .openInputStream(
                                photoUri!!
                            )
                            ?.use {
                                inputStream ->

                                android
                                    .graphics
                                    .BitmapFactory
                                    .decodeStream(
                                        inputStream
                                    )
                            }

                    } catch (
                        e: Exception
                    ) {

                        null
                    }
                }

            if (
                bitmap != null
            ) {

                Image(
                    bitmap =
                        bitmap
                            .asImageBitmap(),

                    contentDescription =
                        "Фото счётчика",

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(
                                220.dp
                            ),

                    contentScale =
                        ContentScale.Fit
                )
            }

            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )

            if (
                isProcessing
            ) {

                CircularProgressIndicator()

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    "Распознаём показание..."
                )

            } else {

                OutlinedTextField(
                    value =
                        recognizedValue,

                    onValueChange = {
                        value ->

                        val maxDigits =
                            digitsCount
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

                if (
                    recognizedValue
                        .isNotBlank()
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )

                    Text(
                        text =
                            "Это верное показание?",

                        fontSize =
                            18.sp,

                        fontWeight =
                            FontWeight.Bold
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
                                 в историю.
                                */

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
            }
        }

        // -------------------------
        // ERROR
        // -------------------------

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

        // дополнительное пространство,
        // чтобы нижние кнопки было удобно нажимать
        Spacer(
            modifier =
                Modifier.height(50.dp)
        )
    }
}
