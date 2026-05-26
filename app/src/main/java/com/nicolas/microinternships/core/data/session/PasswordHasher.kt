package com.nicolas.microinternships.core.data.session

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Hashing simple de contraseñas con SHA-256 + salt aleatorio.
 *
 * Nota académica (ADR-002): para un MVP educativo single-device esto es
 * suficiente. En producción debería usarse BCrypt/Argon2 con cost factor
 * ajustable. Se documenta la decisión.
 */
object PasswordHasher {

    private const val SALT_LEN = 16

    /** Devuelve el formato saltHex:hashHex */
    fun hash(plain: String, salt: ByteArray = randomSalt()): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(plain.toByteArray(Charsets.UTF_8))
        return salt.toHex() + ":" + digest.toHex()
    }

    fun verify(plain: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = parts[0].fromHex() ?: return false
        val expected = parts[1]
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val actual = md.digest(plain.toByteArray(Charsets.UTF_8)).toHex()
        return MessageDigest.isEqual(actual.toByteArray(), expected.toByteArray())
    }

    private fun randomSalt(): ByteArray {
        val out = ByteArray(SALT_LEN)
        SecureRandom().nextBytes(out)
        return out
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }

    private fun String.fromHex(): ByteArray? = try {
        check(length % 2 == 0)
        ByteArray(length / 2) { i ->
            substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    } catch (_: Exception) {
        null
    }
}
