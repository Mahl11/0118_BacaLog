# BacaLog — Aplikasi Pencatat Progres Bacaan dan Belajar Mandiri

- **Nama :** Ilham Saputra
- **NIM :** 20240140118
- **Kelas :** D
- **Mata Kuliah :** Pengembangan Aplikasi Mobile (PAM) 2026
- **Format Repositori :** `0118_BacaLog`
- **Repositori Backend API :** `https://github.com/Mahl11/0118_API_BacaLog.git`

---

## Ringkasan Proyek

**BacaLog** adalah aplikasi Android berbasis Kotlin Jetpack Compose (Material 3) yang dirancang untuk membantu mahasiswa dan pembelajar mandiri mencatat bahan bacaan (buku referensi kuliah, jurnal, dan modul belajar), memantau log progres harian (halaman buku yang dicapai dan ringkasan refleksi materi), serta menetapkan target baca periodik secara terukur.

Aplikasi ini menggunakan arsitektur **MVVM (Model-View-ViewModel)** dengan **Navigation Compose**, terhubung ke database **MySQL** melalui **REST API (JSON)** dengan autentikasi **JWT (Access & Refresh Token)**, mengelola **6 entitas utama berelasi**, menyediakan **5 modul fitur CRUDS penuh**, mendukung navigasi foldering kategori 1 tingkat, serta mendukung pencadangan dan pembacaan laporan belajar ke file lokal (`.txt`) maupun lampiran dan pembaca berkas PDF lokal in-app (`filesDir/dokumen/`, maks. 50 MB).

---

## Status Milestone & Fitur Mingguan

| No  | Modul / Fitur                                     | Status Pengerjaan |  Target Pertemuan  |
| :-: | ------------------------------------------------- | :---------------: | :----------------: |
|  1  | Inisialisasi Project Compose & Arsitektur MVVM    |      Selesai      |    Pertemuan 9     |
|  2  | Setup Tema Material 3 & Zero Hardcode Resources   |      Selesai      |    Pertemuan 9     |
|  3  | Autentikasi JWT (Login, Register, Refresh Token)  |      Selesai      |    Pertemuan 10    |
|  4  | Modul CRUDS 1 — Kategori Topik Belajar            |      Selesai      |    Pertemuan 11    |
|  5  | Modul CRUDS 2 — Bahan Bacaan (Foldering & Filter) |      Selesai      |    Pertemuan 11    |
|  6  | Modul CRUDS 3 — Catatan Progres Belajar           |      Selesai      |    Pertemuan 12    |
|  7  | Modul CRUDS 4 — Target Baca Periodik              |      Selesai      |    Pertemuan 12    |
|  8  | Modul CRUDS 5 — Profil & Catatan Fokus Belajar    |      Selesai      |    Pertemuan 13    |
|  9  | Simpan & Baca File Lokal (.txt & PDF In-App)      |      Selesai      |    Pertemuan 14    |
| 10  | Pengujian Menyeluruh & Finalisasi Responsi        |    Siap Diuji     | Pertemuan 15 (UAS) |

---

## Progress Mingguan (Pertemuan 9 – Pertemuan 16)

| Pertemuan        | Tanggal             | Ringkasan Progres                                                                                                                                                                                                                                                                                                                    | Commit Hash                                                                                                                                              |
| ---------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Pertemuan 9**  | 22–28 November 2026 | Inisialisasi proyek Compose & MVVM, autentikasi JWT (Login, Register, Auto-Refresh + thread-safe lock), navigasi Compose + Beranda (`PullToRefreshBox` & grafik mini 7 hari), 5 modul CRUDS penuh, `DatePickerDialog` Material 3, penyimpanan berkas lokal `.txt`, unit test JUnit 4, serta penyelarasan UI/UX & pemisahan repo API (`0118_API_BacaLog`). | `e713bb2`, `f3d563c`, `a65e88f`, `aa858fa`, `4aaf4ba`, `d666271`, `910a5b8`, `03b7ef3`, `81743e2`, `24b82b4`, `7db096d`, `d2354cd`, `6021ab0`, `ea3b0b8`, `e6eb168`, `57605d0` |
| **Pertemuan 10** | 29 November – 3 Desember 2026 | Poles UI/UX hasil uji emulator, implementasi lampiran & pembaca PDF lokal in-app (`LocalPdfHelper` + `PdfViewerScreen` via `PdfRenderer` maks. 50 MB, auto-isi metadata, zoom, & catat progres cepat), navigasi foldering kategori 1 tingkat, popup tambah kategori baru, penyempurnaan palet Dark Mode & mikro-animasi Compose (`NavHost`, `animateIntAsState`, pegas grafik, `Crossfade`, `animateItem`), serta penyelarasan SRS v1.1. | `7ef7d93`, `6508f03`, `85560a6`, `570b951`, `79893ba`, `b13e881`, `0887728`, `9006056`, `1e4b189`, `c17ecea`, `369e461`, `d02b97f`, `3d84b88` |
| **Pertemuan 11** | 11–12 Desember 2026 | Ekstraksi `buildLaporanText` dan validasi anti-traversal `isValidReportFileName` pada `LocalFileHelper`, penguatan validasi `ValidationUtils` + seluruh ViewModel & dialog Target, pembaruan antarmuka `LoginScreen`, `RegisterScreen`, dan `HomeScreen` sesuai desain UI BacaLog terbaru, penambahan preview screenshot emulator (`screenshots/`), serta unit test JUnit 4 (`16/16` lulus). | `c068d2f`, `688c003`, `3bc412d`, `c9a00cf`, `cc9c6dd`, `4546645`, `6e92ab1`, `4cb8162`, `325e2b2`, `2799b50`, `a34d4af`, `5fda6ea`, `e6c9d24`, `0656697`, `5e96cdf`, `1c874cd` |
| **Pertemuan 12** | 13–14 Desember 2026 | Penambahan komponen sublayar seragam di `BacaLogDesignComponents.kt` (`BacaLogSubScreenBackdrop`, `BacaLogModuleTopBar`, `BacaLogTopBarIconAction`, `BacaLogSearchPillField`, `BacaLogGradientFab`, `BacaLogFilterChip`), penyelarasan antarmuka seluruh 7 layar modul tersisa (`KategoriListScreen`, `BacaanListScreen`, `PdfViewerScreen`, `ProgresListScreen`, `TargetListScreen`, `ProfilScreen`, `LaporanLokalScreen`) ke gaya BacaLog Modern, penambahan screenshot preview emulator modul (`screenshots/`), serta verifikasi build & unit test JUnit 4 (`16/16` lulus). | `311074e`, `d197395`, `e6aadab`, `d9a05bc`, `e2bd236` |
| **Pertemuan 13** | Desember 2026       | _Akan diperbarui sesuai progres mingguan bulan Desember._                                                                                                                                                                                                                                                                            | -                                                                                                                                                        |
| **Pertemuan 14** | Desember 2026       | _Akan diperbarui sesuai progres mingguan bulan Desember._                                                                                                                                                                                                                                                                            | -                                                                                                                                                        |
| **Pertemuan 15** | Desember 2026       | _Akan diperbarui sesuai progres mingguan bulan Desember._                                                                                                                                                                                                                                                                            | -                                                                                                                                                        |
| **Pertemuan 16** | Desember 2026       | _Akan diperbarui sesuai progres mingguan bulan Desember._                                                                                                                                                                                                                                                                            | -                                                                                                                                                        |

---

## Panduan Menjalankan Aplikasi

1. **Jalankan Basis Data & Backend Server (`0118_API_BacaLog`):**

   ```bash
   # Clone atau buka repositori backend API terpisah
   git clone https://github.com/Mahl11/0118_API_BacaLog.git
   cd 0118_API_BacaLog
   npm install
   npm start
   ```

   _(Atau jalankan `JALANKAN_BACKEND.bat` untuk pengecekan otomatis MySQL port `3306` dan server Express port `5000`)_
   _Base URL API Android Emulator:_ `http://10.0.2.2:5000/api/`

2. **Jalankan Proyek Android Studio:**
   - Buka folder proyek di Android Studio.
   - Sinkronisasi Gradle dan jalankan pada Android Emulator atau perangkat fisik.

---

## Preview Tampilan Aplikasi (Emulator)

| Login | Register | Beranda |
| :---: | :---: | :---: |
| ![Login](screenshots/01_login.png) | ![Register](screenshots/02_register.png) | ![Beranda](screenshots/03_beranda.png) |

| Kategori Topik | Bahan Bacaan | Catatan Progres |
| :---: | :---: | :---: |
| ![Kategori](screenshots/04_kategori.png) | ![Bacaan](screenshots/05_bacaan.png) | ![Progres](screenshots/06_progres.png) |

| Target Baca | Profil & Fokus | Laporan Lokal (.txt) |
| :---: | :---: | :---: |
| ![Target](screenshots/07_target.png) | ![Profil](screenshots/08_profil.png) | ![Laporan](screenshots/09_laporan.png) |
