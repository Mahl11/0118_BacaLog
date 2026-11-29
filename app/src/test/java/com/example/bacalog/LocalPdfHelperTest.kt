package com.example.bacalog

import com.example.bacalog.data.local.LocalPdfHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPdfHelperTest {

    @Test
    fun `isPdfMagicHeader mengenali signature PDF dan menolak tipe berkas lain`() {
        assertTrue(LocalPdfHelper.isPdfMagicHeader("%PDF-1.7".toByteArray(Charsets.US_ASCII)))
        assertFalse(LocalPdfHelper.isPdfMagicHeader("PK\u0003\u0004".toByteArray(Charsets.US_ASCII)))
        assertFalse(LocalPdfHelper.isPdfMagicHeader("PNG".toByteArray(Charsets.US_ASCII)))
        assertFalse(LocalPdfHelper.isPdfMagicHeader(ByteArray(0)))
    }

    @Test
    fun `isWithinMaxSize membatasi berkas maksimal 50 MB`() {
        assertTrue(LocalPdfHelper.isWithinMaxSize(1024L))
        assertTrue(LocalPdfHelper.isWithinMaxSize(LocalPdfHelper.MAX_PDF_SIZE_BYTES))
        assertFalse(LocalPdfHelper.isWithinMaxSize(0L))
        assertFalse(LocalPdfHelper.isWithinMaxSize(-10L))
        assertFalse(LocalPdfHelper.isWithinMaxSize(LocalPdfHelper.MAX_PDF_SIZE_BYTES + 1L))
    }

    @Test
    fun `formatFileSize dan pdfFileNameFor memformat ukuran dan nama file dengan konsisten`() {
        assertEquals("bacaan_42.pdf", LocalPdfHelper.pdfFileNameFor(42))
        assertEquals("512 B", LocalPdfHelper.formatFileSize(512L))
        assertEquals("2.0 KB", LocalPdfHelper.formatFileSize(2048L))
        assertEquals("5.0 MB", LocalPdfHelper.formatFileSize(5L * 1024L * 1024L))
    }

    @Test
    fun `cleanTitleFromFileName merapikan nama file PDF menjadi judul bacaan bersih`() {
        assertEquals(
            "Slide Pertemuan 10 Compose Navigation",
            LocalPdfHelper.cleanTitleFromFileName("Slide_Pertemuan-10_Compose  Navigation.PDF")
        )
        assertEquals(
            "Artikel Arsitektur MVVM",
            LocalPdfHelper.cleanTitleFromFileName("Artikel-Arsitektur_MVVM.pdf")
        )
    }
}
