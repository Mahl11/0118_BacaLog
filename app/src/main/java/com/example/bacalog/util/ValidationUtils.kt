package com.example.bacalog.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed class TextValidationResult {
    data class Valid(val value: String) : TextValidationResult()
    data class Invalid(val message: String) : TextValidationResult()
}

sealed class IntValidationResult {
    data class Valid(val value: Int) : IntValidationResult()
    data class Invalid(val message: String) : IntValidationResult()
}

/**
 * Utilitas validasi input murni Kotlin (JVM-safe) untuk menjaga konsistensi aturan validasi UI & ViewModel.
 */
object ValidationUtils {

    const val MAX_LEN_NAMA = 100
    const val MAX_LEN_EMAIL = 100
    const val MAX_LEN_PASSWORD = 100
    const val MAX_LEN_BIO = 255
    const val MAX_LEN_TOPIK = 100
    const val MAX_LEN_DESKRIPSI = 5000
    const val MAX_LEN_JUDUL = 150
    const val MAX_LEN_PENULIS = 100
    const val MAX_LEN_RINGKASAN = 10000
    const val MAX_LEN_FOKUS = 150
    const val MAX_LEN_KETERANGAN = 5000

    private val ISO_DATE_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")
    private val EMAIL_REGEX = Regex("""^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
    private val INTEGER_STRING_REGEX = Regex("""^-?\d+$""")

    private fun createUtcIsoFormatter(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    fun isValidIsoDate(dateStr: String): Boolean {
        val trimmed = dateStr.trim()
        if (!ISO_DATE_REGEX.matches(trimmed)) return false
        return try {
            val sdf = createUtcIsoFormatter()
            val parsed = sdf.parse(trimmed) ?: return false
            sdf.format(parsed) == trimmed
        } catch (_: Exception) {
            false
        }
    }

    fun formatUtcMillisToIsoDate(utcMillis: Long): String {
        return createUtcIsoFormatter().format(Date(utcMillis))
    }

    fun parseIsoDateToUtcMillis(dateStr: String): Long? {
        val trimmed = dateStr.trim()
        if (!isValidIsoDate(trimmed)) return null
        return try {
            createUtcIsoFormatter().parse(trimmed)?.time
        } catch (_: Exception) {
            null
        }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.length <= MAX_LEN_EMAIL && EMAIL_REGEX.matches(trimmed)
    }

    fun isValidPassword(password: String): Boolean {
        val trimmed = password.trim()
        return trimmed.length in 6..MAX_LEN_PASSWORD
    }

    fun validateRequiredText(
        raw: String,
        fieldLabel: String,
        maxLength: Int? = null
    ): TextValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return TextValidationResult.Invalid("$fieldLabel tidak boleh kosong")
        }
        if (maxLength != null && trimmed.length > maxLength) {
            return TextValidationResult.Invalid("$fieldLabel maksimal $maxLength karakter")
        }
        return TextValidationResult.Valid(trimmed)
    }

    fun validateOptionalText(
        raw: String?,
        fieldLabel: String,
        maxLength: Int
    ): String? {
        val trimmed = raw?.trim()?.ifBlank { null } ?: return null
        return if (trimmed.length > maxLength) {
            "$fieldLabel maksimal $maxLength karakter"
        } else {
            null
        }
    }

    fun normalizeOptionalText(raw: String?): String? {
        return raw?.trim()?.ifBlank { null }
    }

    fun validateEmailInput(email: String): TextValidationResult {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) {
            return TextValidationResult.Invalid("Email wajib diisi")
        }
        if (trimmed.length > MAX_LEN_EMAIL) {
            return TextValidationResult.Invalid("Email maksimal $MAX_LEN_EMAIL karakter")
        }
        if (!EMAIL_REGEX.matches(trimmed)) {
            return TextValidationResult.Invalid("Format email tidak valid")
        }
        return TextValidationResult.Valid(trimmed)
    }

    fun validatePasswordInput(
        password: String,
        fieldLabel: String = "Kata sandi"
    ): TextValidationResult {
        val trimmed = password.trim()
        if (trimmed.isEmpty()) {
            return TextValidationResult.Invalid("$fieldLabel tidak boleh kosong")
        }
        if (trimmed.length < 6) {
            return TextValidationResult.Invalid("$fieldLabel minimal 6 karakter")
        }
        if (trimmed.length > MAX_LEN_PASSWORD) {
            return TextValidationResult.Invalid("$fieldLabel maksimal $MAX_LEN_PASSWORD karakter")
        }
        return TextValidationResult.Valid(trimmed)
    }

    fun validateStrictPositiveInt(raw: String, fieldLabel: String): IntValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return IntValidationResult.Invalid("$fieldLabel tidak boleh kosong")
        }
        if (!INTEGER_STRING_REGEX.matches(trimmed)) {
            return IntValidationResult.Invalid("$fieldLabel hanya boleh berisi angka bulat positif")
        }
        val parsed = trimmed.toLongOrNull()
            ?: return IntValidationResult.Invalid("$fieldLabel terlalu besar (maksimal ${Int.MAX_VALUE})")
        if (parsed <= 0L) {
            return IntValidationResult.Invalid("$fieldLabel harus lebih dari 0")
        }
        if (parsed > Int.MAX_VALUE) {
            return IntValidationResult.Invalid("$fieldLabel terlalu besar (maksimal ${Int.MAX_VALUE})")
        }
        return IntValidationResult.Valid(parsed.toInt())
    }

    fun parsePositiveInt(value: String): Int? {
        return when (val result = validateStrictPositiveInt(value, "Angka")) {
            is IntValidationResult.Valid -> result.value
            is IntValidationResult.Invalid -> null
        }
    }

    fun calculateProgressRatio(achieved: Int, target: Int): Float {
        return if (target > 0) {
            (achieved.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }
}
