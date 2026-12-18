package com.a7wal.camera.util

import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CodeGenerator {
    private const val ALPHANUMERIC = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()

    fun generateReferenceCode(): String {
        val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        val suffix = randomChars(4)
        return "A7W-$datePart-$suffix"
    }

    fun generateVerificationCode(): String {
        return "VER-${randomChars(4)}-${randomChars(4)}"
    }

    private fun randomChars(length: Int): String {
        val sb = StringBuilder(length)
        repeat(length) {
            sb.append(ALPHANUMERIC[random.nextInt(ALPHANUMERIC.length)])
        }
        return sb.toString()
    }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read = input.read(buffer)
            while (read > 0) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
