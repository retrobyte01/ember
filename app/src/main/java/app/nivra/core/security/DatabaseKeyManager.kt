package app.nivra.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Manages the 256-bit SQLCipher database passphrase wrapped under an Android Keystore AES-GCM key.
 * Stored inside [Context.getNoBackupFilesDir] so it is excluded from OS cloud backups.
 */
object DatabaseKeyManager {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "nivra_db_master_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_FILE_NAME = "nivra_vault.key"
    private const val KEY_VERSION: Byte = 1
    private const val DB_KEY_BYTES = 32
    private const val GCM_TAG_BITS = 128

    private val lock = Any()

    fun getOrCreateDatabaseKey(context: Context): ByteArray = synchronized(lock) {
        val appContext = context.applicationContext
        val keyFile = File(appContext.noBackupFilesDir, KEY_FILE_NAME)
        if (keyFile.exists() && keyFile.length() > 16L) {
            return@synchronized unwrapKey(keyFile.readBytes())
        }
        val rawKey = ByteArray(DB_KEY_BYTES)
        SecureRandom().nextBytes(rawKey)
        val wrapped = wrapKey(rawKey)
        val temp = File(appContext.noBackupFilesDir, "$KEY_FILE_NAME.tmp")
        temp.writeBytes(wrapped)
        if (!temp.renameTo(keyFile)) {
            keyFile.writeBytes(wrapped)
            temp.delete()
        }
        rawKey
    }

    fun isVaultKeyInitialized(context: Context): Boolean =
        File(context.applicationContext.noBackupFilesDir, KEY_FILE_NAME).exists()

    private fun getOrCreateMasterKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun wrapKey(rawKey: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateMasterKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(rawKey)
        val out = ByteArray(2 + iv.size + ciphertext.size)
        out[0] = KEY_VERSION
        out[1] = iv.size.toByte()
        System.arraycopy(iv, 0, out, 2, iv.size)
        System.arraycopy(ciphertext, 0, out, 2 + iv.size, ciphertext.size)
        return out
    }

    private fun unwrapKey(blob: ByteArray): ByteArray {
        require(blob.size >= 4 && blob[0] == KEY_VERSION) { "Unsupported vault key format" }
        val ivLen = blob[1].toInt() and 0xFF
        require(ivLen in 8..32 && blob.size > 2 + ivLen) { "Corrupted vault key header" }
        val iv = blob.copyOfRange(2, 2 + ivLen)
        val ciphertext = blob.copyOfRange(2 + ivLen, blob.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateMasterKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(ciphertext)
    }
}
