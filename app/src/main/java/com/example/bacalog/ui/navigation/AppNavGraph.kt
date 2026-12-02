package com.example.bacalog.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bacalog.ui.screens.auth.LoginScreen
import com.example.bacalog.ui.screens.auth.RegisterScreen
import com.example.bacalog.ui.screens.bacaan.BacaanListScreen
import com.example.bacalog.ui.screens.bacaan.PdfViewerScreen
import com.example.bacalog.ui.screens.home.HomeScreen
import com.example.bacalog.ui.screens.kategori.KategoriListScreen
import com.example.bacalog.ui.screens.laporan.LaporanLokalScreen
import com.example.bacalog.ui.screens.profil.ProfilScreen
import com.example.bacalog.ui.screens.progres.ProgresListScreen
import com.example.bacalog.ui.screens.target.TargetListScreen
import com.example.bacalog.viewmodel.AuthViewModel
import com.example.bacalog.viewmodel.BacaanViewModel
import com.example.bacalog.viewmodel.HomeViewModel
import com.example.bacalog.viewmodel.KategoriViewModel
import com.example.bacalog.viewmodel.LaporanViewModel
import com.example.bacalog.viewmodel.PdfViewerViewModel
import com.example.bacalog.viewmodel.ProfilViewModel
import com.example.bacalog.viewmodel.ProgresViewModel
import com.example.bacalog.viewmodel.TargetViewModel

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    factory: ViewModelProvider.Factory,
    startDestination: String,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    var pendingFolderKategoriId by remember { mutableStateOf<Int?>(null) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) },
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Register.route,
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(260)) +
                    fadeIn(animationSpec = tween(220))
            },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(240)) +
                    fadeOut(animationSpec = tween(180))
            }
        ) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                homeViewModel = homeViewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(
            route = Screen.Kategori.route,
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(260)) +
                    fadeIn(animationSpec = tween(220))
            },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(240)) +
                    fadeOut(animationSpec = tween(180))
            }
        ) {
            val kategoriViewModel: KategoriViewModel = viewModel(factory = factory)
            KategoriListScreen(
                viewModel = kategoriViewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenFolder = { kategori ->
                    pendingFolderKategoriId = kategori.id
                    navController.navigate(Screen.Bacaan.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Screen.Bacaan.route) {
            val bacaanViewModel: BacaanViewModel = viewModel(factory = factory)
            BacaanListScreen(
                viewModel = bacaanViewModel,
                initialKategoriId = pendingFolderKategoriId,
                onInitialKategoriConsumed = { pendingFolderKategoriId = null },
                onNavigate = { route ->
                    if (route != Screen.Bacaan.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onOpenPdf = { bacaan ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            bacaanId = bacaan.id,
                            initialPage = bacaan.halamanTerakhir,
                            judul = bacaan.judul
                        )
                    )
                }
            )
        }

        composable(Screen.Progres.route) {
            val progresViewModel: ProgresViewModel = viewModel(factory = factory)
            ProgresListScreen(
                viewModel = progresViewModel,
                onNavigate = { route ->
                    if (route != Screen.Progres.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.Target.route,
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(260)) +
                    fadeIn(animationSpec = tween(220))
            },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(240)) +
                    fadeOut(animationSpec = tween(180))
            }
        ) {
            val targetViewModel: TargetViewModel = viewModel(factory = factory)
            TargetListScreen(
                viewModel = targetViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route ->
                    if (route != Screen.Target.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        composable(Screen.Profil.route) {
            val profilViewModel: ProfilViewModel = viewModel(factory = factory)
            ProfilScreen(
                viewModel = profilViewModel,
                onNavigate = { route ->
                    if (route != Screen.Profil.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogoutSuccess = {
                    homeViewModel.reset()
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Laporan.route,
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(260)) +
                    fadeIn(animationSpec = tween(220))
            },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(240)) +
                    fadeOut(animationSpec = tween(180))
            }
        ) {
            val laporanViewModel: LaporanViewModel = viewModel(factory = factory)
            LaporanLokalScreen(
                viewModel = laporanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PdfViewer.route,
            arguments = listOf(
                navArgument("bacaanId") { type = NavType.IntType },
                navArgument("initialPage") { type = NavType.IntType },
                navArgument("judul") { type = NavType.StringType }
            ),
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(260)) +
                    fadeIn(animationSpec = tween(220))
            },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(240)) +
                    fadeOut(animationSpec = tween(180))
            }
        ) { backStackEntry ->
            val pdfViewerViewModel: PdfViewerViewModel = viewModel(factory = factory)
            val bacaanId = backStackEntry.arguments?.getInt("bacaanId") ?: 0
            val initialPage = backStackEntry.arguments?.getInt("initialPage") ?: 0
            val rawJudul = backStackEntry.arguments?.getString("judul") ?: ""
            val decodedJudul = Uri.decode(rawJudul).ifBlank { "Dokumen PDF" }
            PdfViewerScreen(
                bacaanId = bacaanId,
                initialPage = initialPage,
                judulBacaan = decodedJudul,
                viewModel = pdfViewerViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
