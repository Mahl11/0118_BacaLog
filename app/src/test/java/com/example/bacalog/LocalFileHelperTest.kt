package com.example.bacalog

import com.example.bacalog.data.local.LocalFileHelper
import com.example.bacalog.data.model.BacaanDto
import com.example.bacalog.data.model.ProgresDto
import com.example.bacalog.data.model.TargetDto
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class LocalFileHelperTest {

    @Test
    fun `isValidReportFileName menerima berkas laporan valid dan menolak traversal`() {
        assertTrue(LocalFileHelper.isValidReportFileName("laporan_bacalog_20261211_210500.txt"))
        assertFalse(LocalFileHelper.isValidReportFileName("../laporan_bacalog_20261211.txt"))
        assertFalse(LocalFileHelper.isValidReportFileName("laporan_bacalog_20261211.pdf"))
        assertFalse(LocalFileHelper.isValidReportFileName("catatan_lain.txt"))
        assertFalse(LocalFileHelper.isValidReportFileName("sub/laporan_bacalog_1.txt"))
    }

    @Test
    fun `buildLaporanText menyusun seluruh bagian data bacaan target dan progres`() {
        val bacaan = listOf(
            BacaanDto(
                id = 1,
                namaKategori = "Pemrograman Android",
                judul = "Jetpack Compose Internals",
                penulisSumber = "Jorge Castillo",
                totalHalaman = 280,
                statusBaca = "Sedang Dibaca",
                halamanTerakhir = 120
            )
        )
        val target = listOf(
            TargetDto(
                id = 2,
                bacaanId = 1,
                targetHalaman = 200,
                deadline = "2026-12-20",
                statusTarget = "Sedang Berjalan",
                judulBacaan = "Jetpack Compose Internals",
                capaianTertinggi = 120
            )
        )
        val progres = listOf(
            ProgresDto(
                id = 3,
                bacaanId = 1,
                judulBacaan = "Jetpack Compose Internals",
                tanggalBaca = "2026-12-11",
                halamanDicapai = 120,
                ringkasanMateri = "Memahami slot table dan recomposition",
                targetHarian = 30
            )
        )

        val hasil = LocalFileHelper.buildLaporanText(
            namaPengguna = "Ilham Saputra",
            listBacaan = bacaan,
            listProgres = progres,
            listTarget = target,
            exportedAt = Date(1765411200000L)
        )

        assertTrue(hasil.contains("Pengguna      : Ilham Saputra (NIM: 20240140118)"))
        assertTrue(hasil.contains("Total Bahan   : 1 Bahan Bacaan"))
        assertTrue(hasil.contains("Total Progres : 1 Sesi Belajar"))
        assertTrue(hasil.contains("Total Target  : 1 Target Periodik"))
        assertTrue(hasil.contains("Jetpack Compose Internals"))
        assertTrue(hasil.contains("Memahami slot table dan recomposition"))
        assertTrue(hasil.contains("2026-12-20"))
    }

    @Test
    fun `buildLaporanText menampilkan keterangan kosong saat seluruh daftar belum terisi`() {
        val hasil = LocalFileHelper.buildLaporanText(
            namaPengguna = "Mahasiswa Lain",
            listBacaan = emptyList(),
            listProgres = emptyList(),
            listTarget = emptyList(),
            exportedAt = Date(1765411200000L)
        )

        assertTrue(hasil.contains("Pengguna      : Mahasiswa Lain"))
        assertTrue(hasil.contains("(Belum ada bahan bacaan yang tercatat)"))
        assertTrue(hasil.contains("(Belum ada target baca periodik yang tercatat)"))
        assertTrue(hasil.contains("(Belum ada riwayat catatan progres belajar)"))
    }
}
