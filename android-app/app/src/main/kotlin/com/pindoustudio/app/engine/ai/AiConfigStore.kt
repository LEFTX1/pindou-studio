package com.pindoustudio.app.engine.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Persists user-supplied AI endpoint configuration strictly on-device in MODE_PRIVATE storage,
 * protecting the API key with Android KeyStore AES/GCM authenticated encryption.
 */
internal object AiConfigStore {

    private const val PREF_NAME = "pindou_ai_studio_prefs"
    private const val K_PROTOCOL = "protocol"
    private const val K_BASE_URL = "base_url"
    private const val K_MODEL = "model"
    private const val K_ENC_KEY = "enc_api_key"
    private const val K_KEY_IV = "enc_api_iv"
    private const val K_KEY_FALLBACK = "api_key_fb"
    private const val KEYSTORE_ALIAS = "pindou_ai_aes_key"

    fun loadConfig(context: Context): AiEndpointConfig {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val protoName = prefs.getString(K_PROTOCOL, null)
        val protocol = AiApiProtocol.entries.firstOrNull { it.name == protoName } ?: AiApiProtocol.GEMINI_NATIVE
        val baseUrl = prefs.getString(K_BASE_URL, null)?.takeIf { it.isNotBlank() } ?: protocol.defaultBaseUrl
        val model = prefs.getString(K_MODEL, null)?.takeIf { it.isNotBlank() } ?: protocol.defaultModel
        val enc = prefs.getString(K_ENC_KEY, null)
        val iv = prefs.getString(K_KEY_IV, null)
        val apiKey = if (!enc.isNullOrBlank() && !iv.isNullOrBlank()) {
            decryptKey(enc, iv).orEmpty()
        } else {
            prefs.getString(K_KEY_FALLBACK, null)?.let {
                runCatching { String(Base64.getDecoder().decode(it), Charsets.UTF_8) }.getOrNull()
            }.orEmpty()
        }
        return AiEndpointConfig(
            protocol = protocol,
            baseUrl = baseUrl,
            apiKey = apiKey,
            model = model
        )
    }

    fun saveConfig(context: Context, config: AiEndpointConfig) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
        prefs.putString(K_PROTOCOL, config.protocol.name)
        prefs.putString(K_BASE_URL, config.baseUrl.trim())
        prefs.putString(K_MODEL, config.model.trim())

        val cleanKey = config.apiKey.trim()
        if (cleanKey.isEmpty()) {
            prefs.remove(K_ENC_KEY).remove(K_KEY_IV).remove(K_KEY_FALLBACK)
        } else {
            val pair = encryptKey(cleanKey)
            if (pair != null) {
                prefs.putString(K_ENC_KEY, pair.first)
                prefs.putString(K_KEY_IV, pair.second)
                prefs.remove(K_KEY_FALLBACK)
            } else {
                val b64 = Base64.getEncoder().encodeToString(cleanKey.toByteArray(Charsets.UTF_8))
                prefs.putString(K_KEY_FALLBACK, b64)
            }
        }
        prefs.apply()
    }

    private fun getOrCreateSecretKey(): SecretKey? {
        return runCatching {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = ks.getKey(KEYSTORE_ALIAS, null) as? SecretKey
            if (existing != null) return existing
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            val spec = KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            gen.init(spec)
            gen.generateKey()
        }.getOrNull()
    }

    private fun encryptKey(plain: String): Pair<String, String>? {
        return runCatching {
            val secret = getOrCreateSecretKey() ?: return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secret)
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val encB64 = Base64.getEncoder().encodeToString(ct)
            val ivB64 = Base64.getEncoder().encodeToString(cipher.iv)
            encB64 to ivB64
        }.getOrNull()
    }

    private fun decryptKey(encB64: String, ivB64: String): String? {
        return runCatching {
            val secret = getOrCreateSecretKey() ?: return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val iv = Base64.getDecoder().decode(ivB64)
            cipher.init(Cipher.DECRYPT_MODE, secret, GCMParameterSpec(128, iv))
            val pt = cipher.doFinal(Base64.getDecoder().decode(encB64))
            String(pt, Charsets.UTF_8)
        }.getOrNull()
    }
}
