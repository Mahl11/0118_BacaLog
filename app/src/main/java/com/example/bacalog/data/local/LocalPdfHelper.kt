package com.example.bacalog.data.local

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale

data class LocalPdfInfo(
    val bacaanId: Int,
    val file: File,
    val fileSizeBytes: Long,
    val formattedSize: String,
    val pageCount: Int
)

data class PdfPreviewInfo(
    val displayName: String,
    val cleanTitle: String,
    val pageCount: Int,
    val fileSizeBytes: Long,
    val formattedSize: String
)

sealed class PdfSaveResult {
    data class Success(val info: LocalPdfInfo) : PdfSaveResult()
    data class Error(val message: String) : PdfSaveResult()
}

sealed class PdfInspectResult {
    data class Valid(val info: PdfPreviewInfo) : PdfInspectResult()
    data class Error(val message: String) : PdfInspectResult()
}

/**
 * Pengelola berkas PDF lokal per bahan bacaan di internal storage (`filesDir/dokumen/`).
 * Memenuhi Poin 9 Pedoman PAM (File Storage) tanpa menggunakan Room Database.
 */
object LocalPdfHelper {

    const val MAX_PDF_SIZE_BYTES: Long = 50L * 1024L * 1024L
    private const val PDF_DIR_NAME = "dokumen"
    private val PDF_FILE_REGEX = Regex("""^bacaan_(\d+)\.pdf$""")

    fun pdfFileNameFor(bacaanId: Int): String = "bacaan_${bacaanId}.pdf"

    fun isPdfMagicHeader(bytes: ByteArray): Boolean {
        return bytes.size >= 4 &&
            bytes[0] == 0x25.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x44.toByte() &&
            bytes[3] == 0x46.toByte()
    }

    fun isWithinMaxSize(sizeBytes: Long): Boolean {
        return sizeBytes in 1..MAX_PDF_SIZE_BYTES
    }

    fun formatFileSize(sizeBytes: Long): String {
        val safeBytes = sizeBytes.coerceAtLeast(0L)
        return when {
            safeBytes < 1024L -> "$safeBytes B"
            safeBytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", safeBytes / 1024f)
            else -> String.format(Locale.US, "%.1f MB", safeBytes / (1024f * 1024f))
        }
    }

    fun cleanTitleFromFileName(fileName: String): String {
        val withoutExt = fileName.trim().replace(Regex("""(?i)\.pdf$"""), "")
        return withoutExt
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    fun inspectPdfUri(context: Context, uri: Uri): PdfInspectResult {
        val resolver = context.contentResolver
        val (displayName, reportedSize) = queryUriMetadata(context, uri)
        if (reportedSize != null && reportedSize > MAX_PDF_SIZE_BYTES) {
            return PdfInspectResult.Error(
                "Ukuran berkas melebihi batas maksimal 50 MB. Kompres atau pilih berkas yang lebih kecil."
            )
        }
        if (reportedSize != null && reportedSize <= 0L) {
            return PdfInspectResult.Error("Berkas PDF kosong atau tidak dapat dibaca.")
        }

        val header = ByteArray(4)
        val headerRead = try {
            resolver.openInputStream(uri)?.use { it.read(header) } ?: 0
        } catch (_: SecurityException) {
            return PdfInspectResult.Error("Akses ke berkas PDF ditolak oleh sistem.")
        } catch (_: Exception) {
            0
        }
        if (headerRead < 4 || !isPdfMagicHeader(header)) {
            return PdfInspectResult.Error("Berkas yang dipilih bukan dokumen PDF yang valid.")
        }

        val pageCount = try {
            val pfd = resolver.openFileDescriptor(uri, "r")
                ?: return PdfInspectResult.Error("Berkas PDF tidak dapat dibuka untuk diperiksa.")
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    renderer.pageCount
                }
            }
        } catch (_: SecurityException) {
            return PdfInspectResult.Error(
                "Berkas PDF dilindungi kata sandi sehingga tidak dapat ditampilkan di aplikasi."
            )
        } catch (_: Exception) {
            return PdfInspectResult.Error("Berkas PDF rusak atau tidak memiliki halaman yang dapat dibaca.")
        }

        if (pageCount <= 0) {
            return PdfInspectResult.Error("Berkas PDF tidak memiliki halaman yang dapat dibaca.")
        }

        val resolvedSize = reportedSize ?: 0L
        val safeName = displayName.ifBlank { "dokumen.pdf" }
        val cleanTitle = cleanTitleFromFileName(safeName).ifBlank { "Dokumen PDF" }
        return PdfInspectResult.Valid(
            PdfPreviewInfo(
                displayName = safeName,
                cleanTitle = cleanTitle,
                pageCount = pageCount,
                fileSizeBytes = resolvedSize,
                formattedSize = if (resolvedSize > 0L) formatFileSize(resolvedSize) else "PDF Valid"
            )
        )
    }

    fun getPdfDir(context: Context): File {
        return File(context.filesDir, PDF_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    fun getPdfFile(context: Context, bacaanId: Int): File {
        return File(getPdfDir(context), pdfFileNameFor(bacaanId))
    }

    fun hasPdf(context: Context, bacaanId: Int): Boolean {
        val file = getPdfFile(context, bacaanId)
        return file.exists() && file.length() > 0L
    }

    fun getAttachedBacaanIds(context: Context): Set<Int> {
        val dir = File(context.filesDir, PDF_DIR_NAME)
        if (!dir.exists() || !dir.isDirectory) return emptySet()
        val files = dir.listFiles() ?: return emptySet()
        return files.mapNotNull { file ->
            val match = PDF_FILE_REGEX.matchEntire(file.name)
            if (match != null && file.length() > 0L) {
                match.groupValues[1].toIntOrNull()
            } else {
                null
            }
        }.toSet()
    }

    fun savePdfFromUri(context: Context, bacaanId: Int, uri: Uri): PdfSaveResult {
        val resolver = context.contentResolver
        val reportedSize = queryUriFileSize(context, uri)
        if (reportedSize != null && reportedSize > MAX_PDF_SIZE_BYTES) {
            return PdfSaveResult.Error(
                "Ukuran berkas melebihi batas maksimal 50 MB. Kompres atau pilih berkas yang lebih kecil."
            )
        }

        val pdfDir = getPdfDir(context)
        val tempFile = File(pdfDir, "tmp_${pdfFileNameFor(bacaanId)}")
        if (tempFile.exists()) tempFile.delete()

        var copiedBytes = 0L
        try {
            val inputStream = resolver.openInputStream(uri)
                ?: return PdfSaveResult.Error("Berkas yang dipilih tidak dapat diakses.")

            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        copiedBytes += read
                        if (copiedBytes > MAX_PDF_SIZE_BYTES) {
                            tempFile.delete()
                            return PdfSaveResult.Error(
                                "Ukuran berkas melebihi batas maksimal 50 MB. Kompres atau pilih berkas yang lebih kecil."
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }
        } catch (e: SecurityException) {
            tempFile.delete()
            return PdfSaveResult.Error("Akses ke berkas PDF ditolak oleh sistem.")
        } catch (e: Exception) {
            tempFile.delete()
            return PdfSaveResult.Error("Gagal menyalin berkas: ${e.message ?: "kesalahan I/O"}")
        }

        if (copiedBytes <= 0L) {
            tempFile.delete()
            return PdfSaveResult.Error("Berkas PDF kosong atau tidak dapat dibaca.")
        }

        val header = ByteArray(4)
        val headerRead = try {
            FileInputStream(tempFile).use { it.read(header) }
        } catch (_: Exception) {
            0
        }
        if (headerRead < 4 || !isPdfMagicHeader(header)) {
            tempFile.delete()
            return PdfSaveResult.Error("Berkas yang dipilih bukan dokumen PDF yang valid.")
        }

        val pageCount = try {
            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        } catch (_: SecurityException) {
            tempFile.delete()
            return PdfSaveResult.Error(
                "Berkas PDF dilindungi kata sandi sehingga tidak dapat ditampilkan di aplikasi."
            )
        } catch (_: Exception) {
            tempFile.delete()
            return PdfSaveResult.Error("Berkas PDF rusak atau tidak memiliki halaman yang dapat dibaca.")
        }

        if (pageCount <= 0) {
            tempFile.delete()
            return PdfSaveResult.Error("Berkas PDF tidak memiliki halaman yang dapat dibaca.")
        }

        val targetFile = getPdfFile(context, bacaanId)
        if (targetFile.exists()) targetFile.delete()
        val moved = tempFile.renameTo(targetFile)
        if (!moved) {
            try {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            } catch (e: Exception) {
                tempFile.delete()
                return PdfSaveResult.Error("Gagal menyimpan berkas PDF ke penyimpanan internal.")
            }
        }

        return PdfSaveResult.Success(
            LocalPdfInfo(
                bacaanId = bacaanId,
                file = targetFile,
                fileSizeBytes = copiedBytes,
                formattedSize = formatFileSize(copiedBytes),
                pageCount = pageCount
            )
        )
    }

    fun deletePdf(context: Context, bacaanId: Int): Boolean {
        return try {
            val file = getPdfFile(context, bacaanId)
            !file.exists() || file.delete()
        } catch (_: Exception) {
            false
        }
    }

    private fun queryUriFileSize(context: Context, uri: Uri): Long? {
        return queryUriMetadata(context, uri).second
    }

    private fun queryUriMetadata(context: Context, uri: Uri): Pair<String, Long?> {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val name = if (nameIdx >= 0 && !cursor.isNull(nameIdx)) cursor.getString(nameIdx) else ""
                    val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else null
                    name to size
                } else {
                    "" to null
                }
            } ?: ("" to null)
        } catch (_: Exception) {
            "" to null
        }
    }
}
