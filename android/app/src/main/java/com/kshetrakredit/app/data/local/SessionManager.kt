package com.kshetrakredit.app.data.local

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.google.gson.Gson
import com.kshetrakredit.app.data.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

interface SessionManager {
    val unauthorizedEvents: SharedFlow<Unit>
    fun getToken(): String?
    fun saveSession(token: String, user: User)
    fun saveCachedUser(user: User)
    fun getCachedUser(): User?
    fun clearSession()
    fun notifyUnauthorized()
    fun isHindi(): Boolean
    fun setHindi(enabled: Boolean)
    fun isDarkTheme(): Boolean
    fun setDarkTheme(enabled: Boolean)
}

@Singleton
class AndroidKeystoreSessionManager @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson
) : SessionManager {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("kshetra_secure_session", Context.MODE_PRIVATE)

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    override fun getToken(): String? {
        val encrypted = prefs.getString(KEY_TOKEN_ENC, null) ?: return null
        return decryptString(encrypted)
    }

    override fun saveSession(token: String, user: User) {
        val encrypted = encryptString(token)
        prefs.edit()
            .putString(KEY_TOKEN_ENC, encrypted)
            .putString(KEY_USER_JSON, gson.toJson(user))
            .apply()
    }

    override fun saveCachedUser(user: User) {
        prefs.edit()
            .putString(KEY_USER_JSON, gson.toJson(user))
            .apply()
    }

    override fun getCachedUser(): User? {
        val json = prefs.getString(KEY_USER_JSON, null) ?: return null
        return runCatching { gson.fromJson(json, User::class.java) }.getOrNull()
    }

    override fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN_ENC)
            .remove(KEY_USER_JSON)
            .apply()
    }

    override fun notifyUnauthorized() {
        clearSession()
        _unauthorizedEvents.tryEmit(Unit)
    }

    override fun isHindi(): Boolean = prefs.getBoolean(KEY_IS_HINDI, false)

    override fun setHindi(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_HINDI, enabled).apply()
    }

    override fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_IS_DARK, false)

    override fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DARK, enabled).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encryptString(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(1 + iv.size + cipherBytes.size)
        combined[0] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, 1, iv.size)
        System.arraycopy(cipherBytes, 0, combined, 1 + iv.size, cipherBytes.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decryptString(encoded: String): String? {
        return runCatching {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            val ivLen = combined[0].toInt()
            val iv = combined.copyOfRange(1, 1 + ivLen)
            val cipherBytes = combined.copyOfRange(1 + ivLen, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrNull()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "kshetra_kredit_jwt_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_TOKEN_ENC = "jwt_token_enc"
        private const val KEY_USER_JSON = "cached_user_json"
        private const val KEY_IS_HINDI = "pref_is_hindi"
        private const val KEY_IS_DARK = "pref_is_dark"
    }
}
