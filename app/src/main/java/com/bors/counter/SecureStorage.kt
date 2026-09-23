package com.bors.counter

import android.content.Context
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties


class SecureStorage(
    context: Context
) {

    companion object {
        private const val KEY_ALIAS =
            "counter_secure_key"

        private const val ANDROID_KEYSTORE =
            "AndroidKeyStore"

        private const val TRANSFORMATION =
            "AES/GCM/NoPadding"

        private const val PREFS_NAME =
            "counter_secure_storage"

        private const val GAS_PASSWORD_KEY =
            "gas_password"

        private const val GAS_PASSWORD_IV_KEY =
            "gas_password_iv"
    }


    private val preferences =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )


    private fun getOrCreateKey(): SecretKey {

        val keyStore =
            KeyStore.getInstance(
                ANDROID_KEYSTORE
            ).apply {
                load(null)
            }


        val existingKey =
            keyStore.getKey(
                KEY_ALIAS,
                null
            )


        if (existingKey is SecretKey) {
            return existingKey
        }


        val keyGenerator =
            KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )


        val keySpec =
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(
                    KeyProperties.BLOCK_MODE_GCM
                )
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .build()


        keyGenerator.init(
            keySpec
        )

        return keyGenerator.generateKey()
    }


    fun saveGasPassword(
        password: String
    ) {

        if (password.isBlank()) {

            clearGasPassword()

            return
        }


        val cipher =
            Cipher.getInstance(
                TRANSFORMATION
            )


        cipher.init(
            Cipher.ENCRYPT_MODE,
            getOrCreateKey()
        )


        val encryptedBytes =
            cipher.doFinal(
                password.toByteArray(
                    Charsets.UTF_8
                )
            )


        val encryptedText =
            Base64.encodeToString(
                encryptedBytes,
                Base64.NO_WRAP
            )


        val ivText =
            Base64.encodeToString(
                cipher.iv,
                Base64.NO_WRAP
            )


        preferences
            .edit()
            .putString(
                GAS_PASSWORD_KEY,
                encryptedText
            )
            .putString(
                GAS_PASSWORD_IV_KEY,
                ivText
            )
            .apply()
    }


    fun loadGasPassword(): String {

        val encryptedText =
            preferences.getString(
                GAS_PASSWORD_KEY,
                null
            ) ?: return ""


        val ivText =
            preferences.getString(
                GAS_PASSWORD_IV_KEY,
                null
            ) ?: return ""


        return try {

            val encryptedBytes =
                Base64.decode(
                    encryptedText,
                    Base64.NO_WRAP
                )


            val iv =
                Base64.decode(
                    ivText,
                    Base64.NO_WRAP
                )


            val cipher =
                Cipher.getInstance(
                    TRANSFORMATION
                )


            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(
                    128,
                    iv
                )
            )


            val decryptedBytes =
                cipher.doFinal(
                    encryptedBytes
                )


            String(
                decryptedBytes,
                Charsets.UTF_8
            )

        } catch (e: Exception) {

            ""
        }
    }


    fun clearGasPassword() {

        preferences
            .edit()
            .remove(
                GAS_PASSWORD_KEY
            )
            .remove(
                GAS_PASSWORD_IV_KEY
            )
            .apply()
    }
}
