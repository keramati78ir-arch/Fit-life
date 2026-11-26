package com.example.firebase

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.localAuthDataStore by preferencesDataStore(name = "fitlife_local_auth")

private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
private const val PBKDF2_ITERATIONS = 120_000
private const val HASH_KEY_LENGTH_BITS = 256
private const val SALT_BYTES = 16
private val USERNAME_REGEX = Regex("^[a-z0-9_.-]{3,30}$")

data class LocalAuthSession(
    val userId: String,
    val username: String,
    val fullName: String
)

enum class UsernameAuthError {
    INVALID_USERNAME,
    PASSWORD_TOO_SHORT,
    PASSWORDS_DO_NOT_MATCH,
    FULL_NAME_REQUIRED,
    USERNAME_TAKEN,
    INVALID_CREDENTIALS,
    STORAGE_ERROR
}

class UsernameAuthException(val error: UsernameAuthError) : Exception(error.name)

private data class StoredAccount(
    val usernameKey: String,
    val displayUsername: String,
    val fullName: String,
    val saltBase64: String,
    val hashBase64: String,
    val createdAtMs: Long
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("usernameKey", usernameKey)
        put("displayUsername", displayUsername)
        put("fullName", fullName)
        put("saltBase64", saltBase64)
        put("hashBase64", hashBase64)
        put("createdAtMs", createdAtMs)
    }

    companion object {
        fun fromJson(obj: JSONObject): StoredAccount? {
            val key = obj.optString("usernameKey").trim()
            val salt = obj.optString("saltBase64").trim()
            val hash = obj.optString("hashBase64").trim()
            if (key.isEmpty() || salt.isEmpty() || hash.isEmpty()) return null
            return StoredAccount(
                usernameKey = key,
                displayUsername = obj.optString("displayUsername", key),
                fullName = obj.optString("fullName", key),
                saltBase64 = salt,
                hashBase64 = hash,
                createdAtMs = obj.optLong("createdAtMs", 0L)
            )
        }
    }
}

class UsernameAuthManager(private val context: Context) {
    private val keyAccountsJson = stringPreferencesKey("accounts_json")
    private val keyActiveUsername = stringPreferencesKey("active_username_key")

    val activeSessionFlow: Flow<LocalAuthSession?> = context.localAuthDataStore.data.map { prefs ->
        val activeKey = prefs[keyActiveUsername]?.trim()?.lowercase().orEmpty()
        if (activeKey.isEmpty()) return@map null
        val accounts = parseAccounts(prefs[keyAccountsJson])
        val account = accounts.firstOrNull { it.usernameKey == activeKey } ?: return@map null
        LocalAuthSession(
            userId = toLocalUserId(account.usernameKey),
            username = account.displayUsername,
            fullName = account.fullName
        )
    }

    suspend fun register(
        rawUsername: String,
        rawFullName: String,
        password: String,
        confirmPassword: String
    ): Result<LocalAuthSession> {
        return try {
            val trimmedUsername = rawUsername.trim()
            val normalizedKey = trimmedUsername.lowercase()
            if (!USERNAME_REGEX.matches(normalizedKey)) {
                return Result.failure(UsernameAuthException(UsernameAuthError.INVALID_USERNAME))
            }
            val fullName = rawFullName.trim()
            if (fullName.isEmpty()) {
                return Result.failure(UsernameAuthException(UsernameAuthError.FULL_NAME_REQUIRED))
            }
            if (password.length < 6 || password.length > 128) {
                return Result.failure(UsernameAuthException(UsernameAuthError.PASSWORD_TOO_SHORT))
            }
            if (password != confirmPassword) {
                return Result.failure(UsernameAuthException(UsernameAuthError.PASSWORDS_DO_NOT_MATCH))
            }

            val prefs = context.localAuthDataStore.data.first()
            val existing = parseAccounts(prefs[keyAccountsJson]).toMutableList()
            if (existing.any { it.usernameKey == normalizedKey }) {
                return Result.failure(UsernameAuthException(UsernameAuthError.USERNAME_TAKEN))
            }

            val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
            val hash = pbkdf2(password.toCharArray(), salt)
            val account = StoredAccount(
                usernameKey = normalizedKey,
                displayUsername = trimmedUsername.take(30),
                fullName = fullName.take(80),
                saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
                hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP),
                createdAtMs = System.currentTimeMillis()
            )
            existing.add(account)

            context.localAuthDataStore.edit { mutablePrefs ->
                mutablePrefs[keyAccountsJson] = serializeAccounts(existing)
                mutablePrefs[keyActiveUsername] = normalizedKey
            }

            Result.success(
                LocalAuthSession(
                    userId = toLocalUserId(normalizedKey),
                    username = account.displayUsername,
                    fullName = account.fullName
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.failure(UsernameAuthException(UsernameAuthError.STORAGE_ERROR))
        }
    }

    suspend fun login(rawUsername: String, password: String): Result<LocalAuthSession> {
        return try {
            val normalizedKey = rawUsername.trim().lowercase()
            if (!USERNAME_REGEX.matches(normalizedKey) || password.isEmpty()) {
                return Result.failure(UsernameAuthException(UsernameAuthError.INVALID_CREDENTIALS))
            }
            val prefs = context.localAuthDataStore.data.first()
            val accounts = parseAccounts(prefs[keyAccountsJson])
            val account = accounts.firstOrNull { it.usernameKey == normalizedKey }
                ?: return Result.failure(UsernameAuthException(UsernameAuthError.INVALID_CREDENTIALS))

            val salt = Base64.decode(account.saltBase64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(account.hashBase64, Base64.NO_WRAP)
            val candidateHash = pbkdf2(password.toCharArray(), salt)

            if (!MessageDigest.isEqual(expectedHash, candidateHash)) {
                return Result.failure(UsernameAuthException(UsernameAuthError.INVALID_CREDENTIALS))
            }

            context.localAuthDataStore.edit { mutablePrefs ->
                mutablePrefs[keyActiveUsername] = normalizedKey
            }

            Result.success(
                LocalAuthSession(
                    userId = toLocalUserId(account.usernameKey),
                    username = account.displayUsername,
                    fullName = account.fullName
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.failure(UsernameAuthException(UsernameAuthError.STORAGE_ERROR))
        }
    }

    suspend fun signOut() {
        context.localAuthDataStore.edit { mutablePrefs ->
            mutablePrefs.remove(keyActiveUsername)
        }
    }

    suspend fun deleteAccount(userId: String) {
        val prefix = "local_"
        val targetKey = if (userId.startsWith(prefix)) userId.removePrefix(prefix) else userId
        context.localAuthDataStore.edit { mutablePrefs ->
            val updated = parseAccounts(mutablePrefs[keyAccountsJson])
                .filterNot { it.usernameKey == targetKey }
            mutablePrefs[keyAccountsJson] = serializeAccounts(updated)
            if (mutablePrefs[keyActiveUsername] == targetKey) {
                mutablePrefs.remove(keyActiveUsername)
            }
        }
    }

    private fun toLocalUserId(usernameKey: String): String = "local_$usernameKey"

    private fun pbkdf2(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, HASH_KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun parseAccounts(raw: String?): List<StoredAccount> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                StoredAccount.fromJson(arr.optJSONObject(idx) ?: return@mapNotNull null)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeAccounts(accounts: List<StoredAccount>): String {
        val arr = JSONArray()
        accounts.forEach { arr.put(it.toJson()) }
        return arr.toString()
    }
}
