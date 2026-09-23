package com.bors.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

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

    val preferences = remember {
        context.getSharedPreferences(
            "counter_settings",
            android.content.Context.MODE_PRIVATE
        )
    }

    val secureStorage = remember {
        SecureStorage(context)
    }


    // ---------------------------------------------------------
    // HISTORY
    // ---------------------------------------------------------

    var gasHistory by remember {
        mutableStateOf(
            loadHistory(
                preferences,
                MeterCategory.GAS
            )
        )
    }

    var electricityHistory by remember {
        mutableStateOf(
            loadHistory(
                preferences,
                MeterCategory.ELECTRICITY
            )
        )
    }


    // ---------------------------------------------------------
    // CURRENT SCREEN
    // ---------------------------------------------------------

    var selectedCategory by remember {
        mutableStateOf<MeterCategory?>(null)
    }


    // ---------------------------------------------------------
    // GAS SETTINGS
    // ---------------------------------------------------------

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
    var gasPassword by remember {
        mutableStateOf(
            secureStorage.loadGasPassword()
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


    // ---------------------------------------------------------
    // ELECTRICITY SETTINGS
    // ---------------------------------------------------------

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


    // ---------------------------------------------------------
    // MAIN SCREEN
    // ---------------------------------------------------------

    if (selectedCategory == null) {

        MainScreen(

            gasProviderName =
                gasProviderName,

            gasProviderEmail =
                gasProviderEmail,

            gasLastReading =
                gasHistory
                    .firstOrNull()
                    ?.value
                    ?: "—",

            electricityProviderName =
                electricityProviderName,

            electricityProviderEmail =
                electricityProviderEmail,

            electricityLastReading =
                electricityHistory
                    .firstOrNull()
                    ?.value
                    ?: "—",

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

        // -----------------------------------------------------
        // METER SCREEN
        // -----------------------------------------------------

        val isGas =
            selectedCategory ==
                MeterCategory.GAS


        MeterScreen(

            category =
                selectedCategory!!,

            providerName =
                if (isGas) {
                    gasProviderName
                } else {
                    electricityProviderName
                },

            providerEmail =
                if (isGas) {
                    gasProviderEmail
                } else {
                    electricityProviderEmail
                },

            password =
                if (isGas) {
                gasPassword
                } else {
                    ""
                },

            accountNumber =
                if (isGas) {
                    gasAccountNumber
                } else {
                    electricityAccountNumber
                },

            digitsCount =
                if (isGas) {
                    gasDigitsCount
                } else {
                    electricityDigitsCount
                },


            // -------------------------------------------------
            // CHANGE PROVIDER NAME
            // -------------------------------------------------

            onProviderNameChange = { value ->

                if (isGas) {
                    gasProviderName =
                        value
                } else {
                    electricityProviderName =
                        value
                }
            },


            // -------------------------------------------------
            // CHANGE PROVIDER EMAIL
            // -------------------------------------------------

            onProviderEmailChange = { value ->

                if (isGas) {
                    gasProviderEmail =
                        value
                } else {
                    electricityProviderEmail =
                        value
                }
            },
            onPasswordChange = { value ->

                if (isGas) {
                    gasPassword = value
                }
            },


            // -------------------------------------------------
            // CHANGE ACCOUNT NUMBER
            // -------------------------------------------------

            onAccountNumberChange = { value ->

                if (isGas) {
                    gasAccountNumber =
                        value
                } else {
                    electricityAccountNumber =
                        value
                }
            },


            // -------------------------------------------------
            // CHANGE DIGITS COUNT
            // -------------------------------------------------

            onDigitsCountChange = { value ->

                if (isGas) {
                    gasDigitsCount =
                        value
                } else {
                    electricityDigitsCount =
                        value
                }
            },


            // -------------------------------------------------
            // SAVE SETTINGS
            // -------------------------------------------------

            onSaveSettings = {

                if (isGas) {

                     secureStorage.saveGasPassword(
                         gasPassword
                     )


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


            // -------------------------------------------------
            // CONFIRM AND SAVE READING
            // -------------------------------------------------

            onConfirmReading = { value ->

                if (isGas) {

                    gasHistory =
                        saveReading(
                            preferences =
                                preferences,

                            category =
                                MeterCategory.GAS,

                            value =
                                value
                        )

                } else {

                    electricityHistory =
                        saveReading(
                            preferences =
                                preferences,

                            category =
                                MeterCategory.ELECTRICITY,

                            value =
                                value
                        )
                }
            },


            // -------------------------------------------------
            // BACK
            // -------------------------------------------------

            onBack = {
                selectedCategory =
                    null
            }
        )
    }
}
