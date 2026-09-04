package com.bors.counter

import android.content.SharedPreferences

data class MeterReading(
    val timestamp: Long,
    val value: String
)

fun loadHistory(
    preferences: SharedPreferences,
    category: MeterCategory
): List<MeterReading> {

    val key =
        when (category) {
            MeterCategory.GAS ->
                "gas_history"

            MeterCategory.ELECTRICITY ->
                "electricity_history"
        }

    val raw =
        preferences.getString(
            key,
            ""
        ) ?: ""

    if (raw.isBlank()) {
        return emptyList()
    }

    return raw
        .split(";;")
        .mapNotNull { item ->

            val parts =
                item.split("|")

            if (parts.size != 2) {
                return@mapNotNull null
            }

            val timestamp =
                parts[0].toLongOrNull()
                    ?: return@mapNotNull null

            val value =
                parts[1]

            MeterReading(
                timestamp = timestamp,
                value = value
            )
        }
}


fun saveReading(
    preferences: SharedPreferences,
    category: MeterCategory,
    value: String
): List<MeterReading> {

    val key =
        when (category) {
            MeterCategory.GAS ->
                "gas_history"

            MeterCategory.ELECTRICITY ->
                "electricity_history"
        }

    val currentHistory =
        loadHistory(
            preferences,
            category
        )

    val newReading =
        MeterReading(
            timestamp =
                System.currentTimeMillis(),

            value =
                value
        )

    val updatedHistory =
        (
            listOf(newReading) +
                currentHistory
            )
            .take(100)

    val serialized =
        updatedHistory
            .joinToString(";;") {
                "${it.timestamp}|${it.value}"
            }

    preferences
        .edit()
        .putString(
            key,
            serialized
        )
        .apply()

    return updatedHistory
}

