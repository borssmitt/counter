package com.bors.counter

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen(
    gasProviderName: String,
    gasProviderEmail: String,
    gasLastReading: String,
    electricityProviderName: String,
    electricityProviderEmail: String,
    electricityLastReading: String,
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
            lastReading = gasLastReading,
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
            lastReading =
                electricityLastReading,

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
    lastReading: String,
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
        Modifier.height(12.dp)
)

Text(
    text = "Последнее показание: $lastReading",
    fontWeight = FontWeight.SemiBold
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
