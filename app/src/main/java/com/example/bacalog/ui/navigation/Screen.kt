package com.example.bacalog.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Kategori : Screen("kategori")
    object Bacaan : Screen("bacaan")
    object Progres : Screen("progres")
    object Target : Screen("target")
    object Profil : Screen("profil")
    object Laporan : Screen("laporan")
    object PdfViewer : Screen("pdf_viewer/{bacaanId}/{initialPage}/{judul}") {
        fun createRoute(bacaanId: Int, initialPage: Int, judul: String): String {
            val encodedJudul = Uri.encode(judul.ifBlank { "Dokumen PDF" })
            return "pdf_viewer/$bacaanId/$initialPage/$encodedJudul"
        }
    }
}
