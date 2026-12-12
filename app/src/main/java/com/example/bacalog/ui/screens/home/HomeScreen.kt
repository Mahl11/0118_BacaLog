package com.example.bacalog.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bacalog.R
import com.example.bacalog.ui.components.BacaLogBottomBar
import com.example.bacalog.ui.components.BacaLogScreenBackdrop
import com.example.bacalog.ui.components.BacaLogSectionTitle
import com.example.bacalog.ui.components.BacaLogWordmark
import com.example.bacalog.ui.components.MenuCard
import com.example.bacalog.ui.components.StatistikCard
import com.example.bacalog.ui.components.WeeklyProgressCard
import com.example.bacalog.ui.navigation.Screen
import com.example.bacalog.ui.theme.BlueHeroEnd
import com.example.bacalog.ui.theme.BlueHeroStart
import com.example.bacalog.ui.theme.CyanMetric
import com.example.bacalog.ui.theme.NavyBrand
import com.example.bacalog.ui.theme.RoyalBlue
import com.example.bacalog.ui.theme.SkyBlueAccent
import com.example.bacalog.ui.theme.SuccessGreen
import com.example.bacalog.ui.theme.WarningAmber
import com.example.bacalog.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val stat by homeViewModel.statistik.collectAsState()
    val namaPengguna by homeViewModel.namaPengguna.collectAsState()
    val activeTargetSummary by homeViewModel.activeTargetSummary.collectAsState()
    val weeklyProgress by homeViewModel.weeklyProgress.collectAsState()
    val isLoading by homeViewModel.isLoading.collectAsState()
    val errorMessage by homeViewModel.errorMessage.collectAsState()
    val isDark = isSystemInDarkTheme()

    var isHeroVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isHeroVisible = true
        homeViewModel.loadStatistik()
    }

    BacaLogScreenBackdrop(
        backgroundResId = R.drawable.bg_edukasi_lembut,
        modifier = modifier
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    BacaLogWordmark(
                        prefixColor = if (isDark) Color.White else NavyBrand,
                        suffixColor = if (isDark) SkyBlueAccent else RoyalBlue,
                        fontSize = 26.sp
                    )
                }
            },
            bottomBar = {
                BacaLogBottomBar(
                    currentRoute = Screen.Home.route,
                    onNavigate = onNavigate
                )
            }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = { homeViewModel.loadStatistik() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = dimensionResource(R.dimen.padding_medium),
                            top = 4.dp,
                            end = dimensionResource(R.dimen.padding_medium),
                            bottom = 24.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Banner Hero Gradasi Biru dengan Motif Dekoratif Buku BacaLog
                    AnimatedVisibility(
                        visible = isHeroVisible,
                        enter = fadeIn(animationSpec = tween(320)) +
                            slideInVertically(initialOffsetY = { -it / 8 }, animationSpec = tween(320))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(BlueHeroStart, BlueHeroEnd)
                                        )
                                    )
                            ) {
                                // Dekorasi lingkaran halus dan aksen ikon BacaLog di sisi kanan kartu
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 18.dp, y = (-18).dp)
                                        .size(136.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.09f))
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.logo_bacalog),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 14.dp, end = 14.dp)
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .alpha(0.24f)
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 20.dp)
                                ) {
                                    val greeting = if (!namaPengguna.isNullOrBlank()) {
                                        stringResource(R.string.dashboard_salam_personal, namaPengguna!!)
                                    } else {
                                        stringResource(R.string.dashboard_salam_pembuka)
                                    }
                                    Text(
                                        text = greeting,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.dashboard_salam_sub),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        modifier = Modifier.fillMaxWidth(0.76f)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { onNavigate(Screen.Bacaan.route) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = NavyBrand
                                            ),
                                            shape = RoundedCornerShape(50),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PictureAsPdf,
                                                contentDescription = null,
                                                tint = RoyalBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.home_cta_simpan_pdf),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { onNavigate(Screen.Progres.route) },
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = Color.White
                                            ),
                                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.78f)),
                                            shape = RoundedCornerShape(50),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.home_cta_catat_progres),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_medium)),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { homeViewModel.loadStatistik() },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text(text = stringResource(R.string.btn_coba_lagi))
                                }
                            }
                        }
                    }

                    // 2. Ringkasan Statistik Belajar (Grid 2x2 Ikon Lingkaran)
                    BacaLogSectionTitle(title = stringResource(R.string.section_statistik_belajar))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatistikCard(
                            judul = stringResource(R.string.stat_total_bacaan),
                            nilai = "${stat.totalBacaan}",
                            ikon = Icons.AutoMirrored.Filled.MenuBook,
                            warnaAksen = RoyalBlue,
                            warnaLatar = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        )
                        StatistikCard(
                            judul = stringResource(R.string.stat_sedang_dibaca),
                            nilai = "${stat.sedangDibaca}",
                            ikon = Icons.Default.Schedule,
                            warnaAksen = WarningAmber,
                            warnaLatar = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatistikCard(
                            judul = stringResource(R.string.stat_selesai),
                            nilai = "${stat.selesaiDibaca}",
                            ikon = Icons.Default.CheckCircle,
                            warnaAksen = SuccessGreen,
                            warnaLatar = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        )
                        StatistikCard(
                            judul = stringResource(R.string.stat_halaman),
                            nilai = "${stat.totalHalaman}",
                            ikon = Icons.AutoMirrored.Filled.TrendingUp,
                            warnaAksen = CyanMetric,
                            warnaLatar = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 3. Grafik Aktivitas Baca 7 Hari Terakhir
                    WeeklyProgressCard(points = weeklyProgress)

                    // 4. Banner Target Belajar Aktif
                    val cardShape = RoundedCornerShape(18.dp)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .clickable { onNavigate(Screen.Target.route) },
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrackChanges,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.dashboard_target_banner_judul),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) MaterialTheme.colorScheme.onSurface else NavyBrand
                                )
                                val highlighted = activeTargetSummary.highlightedTarget
                                val targetDesc = if (highlighted != null) {
                                    stringResource(
                                        R.string.dashboard_target_banner_dinamis,
                                        activeTargetSummary.activeCount,
                                        highlighted.judulBacaan ?: stringResource(R.string.menu_bacaan_judul),
                                        highlighted.capaianTertinggi ?: 0,
                                        highlighted.targetHalaman
                                    )
                                } else {
                                    stringResource(R.string.dashboard_target_banner_kosong)
                                }
                                Text(
                                    text = targetDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.menu_target_judul),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // 5. Modul Fitur Utama
                    BacaLogSectionTitle(title = stringResource(R.string.section_menu_utama))

                    MenuCard(
                        judul = stringResource(R.string.menu_kategori_judul),
                        deskripsi = stringResource(R.string.menu_kategori_desc),
                        ikon = Icons.Default.Folder,
                        warnaIkon = RoyalBlue,
                        warnaLatarIkon = RoyalBlue.copy(alpha = 0.12f),
                        onClick = { onNavigate(Screen.Kategori.route) }
                    )

                    MenuCard(
                        judul = stringResource(R.string.menu_target_judul),
                        deskripsi = stringResource(R.string.menu_target_desc),
                        ikon = Icons.Default.DateRange,
                        warnaIkon = SuccessGreen,
                        warnaLatarIkon = SuccessGreen.copy(alpha = 0.14f),
                        onClick = { onNavigate(Screen.Target.route) }
                    )

                    MenuCard(
                        judul = stringResource(R.string.menu_laporan_judul),
                        deskripsi = stringResource(R.string.menu_laporan_desc),
                        ikon = Icons.Default.Description,
                        warnaIkon = RoyalBlue,
                        warnaLatarIkon = RoyalBlue.copy(alpha = 0.12f),
                        onClick = { onNavigate(Screen.Laporan.route) }
                    )
                }
            }
        }
    }
}
