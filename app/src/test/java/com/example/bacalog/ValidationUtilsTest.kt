package com.example.bacalog

import com.example.bacalog.util.IntValidationResult
import com.example.bacalog.util.TextValidationResult
import com.example.bacalog.util.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUtilsTest {

    @Test
    fun `isValidIsoDate menerima tanggal kalender yang valid termasuk tahun kabisat`() {
        assertTrue(ValidationUtils.isValidIsoDate("2026-11-28"))
        assertTrue(ValidationUtils.isValidIsoDate("2024-02-29"))
        assertTrue(ValidationUtils.isValidIsoDate(" 2026-12-29 "))
    }

    @Test
    fun `isValidIsoDate menolak tanggal tidak valid di kalender atau format salah`() {
        assertFalse(ValidationUtils.isValidIsoDate("2026-02-29"))
        assertFalse(ValidationUtils.isValidIsoDate("2026-02-30"))
        assertFalse(ValidationUtils.isValidIsoDate("2026-04-31"))
        assertFalse(ValidationUtils.isValidIsoDate("2026-13-01"))
        assertFalse(ValidationUtils.isValidIsoDate("2026-00-10"))
        assertFalse(ValidationUtils.isValidIsoDate("28-11-2026"))
        assertFalse(ValidationUtils.isValidIsoDate("2026/12/12"))
        assertFalse(ValidationUtils.isValidIsoDate(""))
        assertFalse(ValidationUtils.isValidIsoDate("   "))
        assertFalse(ValidationUtils.isValidIsoDate("tidak-valid"))
    }

    @Test
    fun `konversi millis UTC dan ISO date bersifat simetris tanpa pergeseran hari`() {
        val millis = ValidationUtils.parseIsoDateToUtcMillis("2026-12-29")
        assertNotNull(millis)
        assertEquals("2026-12-29", ValidationUtils.formatUtcMillisToIsoDate(millis!!))
        assertNull(ValidationUtils.parseIsoDateToUtcMillis("2026-02-30"))
    }

    @Test
    fun `validateEmailInput dan validatePasswordInput menangani karakter batas dan spasi`() {
        assertTrue(ValidationUtils.isValidEmail("ilham@umy.ac.id"))
        assertFalse(ValidationUtils.isValidEmail("ilham.umy.ac.id"))
        assertFalse(ValidationUtils.isValidEmail("ilham@@umy.ac.id"))
        assertFalse(ValidationUtils.isValidEmail("ilham saputra@umy.ac.id"))
        assertFalse(ValidationUtils.isValidEmail(""))
        assertTrue(ValidationUtils.validateEmailInput("${"a".repeat(95)}@mail.com") is TextValidationResult.Invalid)
        assertTrue(ValidationUtils.validateEmailInput("   ") is TextValidationResult.Invalid)

        assertTrue(ValidationUtils.isValidPassword("123456"))
        assertTrue(ValidationUtils.isValidPassword("P@ss w0rd!#123"))
        assertFalse(ValidationUtils.isValidPassword("12345"))
        assertFalse(ValidationUtils.isValidPassword("      "))
        assertTrue(ValidationUtils.validatePasswordInput("A".repeat(101)) is TextValidationResult.Invalid)
    }

    @Test
    fun `validateRequiredText menerima karakter spesial dan emoji namun menolak spasi dan melebihi batas VARCHAR`() {
        val validSpecial = ValidationUtils.validateRequiredText(
            raw = "  Clean Code: A Handbook & UI/UX '26; <Test> 📚  ",
            fieldLabel = "Judul",
            maxLength = ValidationUtils.MAX_LEN_JUDUL
        )
        assertEquals(
            TextValidationResult.Valid("Clean Code: A Handbook & UI/UX '26; <Test> 📚"),
            validSpecial
        )

        val blankOnly = ValidationUtils.validateRequiredText(" \t\n ", "Judul", 150)
        assertTrue(blankOnly is TextValidationResult.Invalid)

        val overLimit = ValidationUtils.validateRequiredText("J".repeat(151), "Judul", ValidationUtils.MAX_LEN_JUDUL)
        assertTrue(overLimit is TextValidationResult.Invalid)

        assertNull(ValidationUtils.validateOptionalText("   ", "Bio", ValidationUtils.MAX_LEN_BIO))
        assertNull(ValidationUtils.normalizeOptionalText("   "))
        assertNotNull(ValidationUtils.validateOptionalText("B".repeat(256), "Bio", ValidationUtils.MAX_LEN_BIO))
    }

    @Test
    fun `validateStrictPositiveInt menolak huruf campur simbol desimal nol negatif dan overflow Int`() {
        assertEquals(IntValidationResult.Valid(25), ValidationUtils.validateStrictPositiveInt(" 25 ", "Halaman"))
        assertEquals(IntValidationResult.Valid(Int.MAX_VALUE), ValidationUtils.validateStrictPositiveInt("2147483647", "Halaman"))

        val invalidSamples = listOf("", "   ", "0", "-5", "123abc", "12.5", "1,000", "#10", "+20", "2147483648", "99999999999")
        for (sample in invalidSamples) {
            assertTrue("Seharusnya ditolak: $sample", ValidationUtils.validateStrictPositiveInt(sample, "Halaman") is IntValidationResult.Invalid)
        }

        assertEquals(25, ValidationUtils.parsePositiveInt(" 25 "))
        assertNull(ValidationUtils.parsePositiveInt("0"))
        assertNull(ValidationUtils.parsePositiveInt("-5"))
        assertNull(ValidationUtils.parsePositiveInt("abc"))
        assertNull(ValidationUtils.parsePositiveInt("123abc"))
        assertNull(ValidationUtils.parsePositiveInt("9999999999"))
    }

    @Test
    fun `calculateProgressRatio menangani angka batas dengan aman`() {
        assertEquals(0f, ValidationUtils.calculateProgressRatio(10, 0), 0.0001f)
        assertEquals(0.5f, ValidationUtils.calculateProgressRatio(15, 30), 0.0001f)
        assertEquals(1f, ValidationUtils.calculateProgressRatio(50, 30), 0.0001f)
        assertEquals(0f, ValidationUtils.calculateProgressRatio(-4, 30), 0.0001f)
    }
}
