package com.example.bacalog.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bacalog.R
import com.example.bacalog.ui.components.BacaLogBrandLogoCard
import com.example.bacalog.ui.components.BacaLogCurvedUnderline
import com.example.bacalog.ui.components.BacaLogFourPointStar
import com.example.bacalog.ui.components.BacaLogGradientButton
import com.example.bacalog.ui.components.BacaLogPillTextField
import com.example.bacalog.ui.components.BacaLogScreenBackdrop
import com.example.bacalog.ui.components.BacaLogSparkBurst
import com.example.bacalog.ui.components.BacaLogStatusBarStyle
import com.example.bacalog.ui.theme.AmberCtaStart
import com.example.bacalog.ui.theme.BlueHeroEnd
import com.example.bacalog.ui.theme.BlueHeroStart
import com.example.bacalog.ui.theme.NavyBrand
import com.example.bacalog.ui.theme.RoyalBlue
import com.example.bacalog.ui.theme.SkyBlueAccent
import com.example.bacalog.viewmodel.AuthUiState
import com.example.bacalog.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()

    var namaInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var konfirmasiPasswordInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isKonfirmasiVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onRegisterSuccess()
        }
    }

    BacaLogStatusBarStyle(darkIcons = !isDark)

    val titlePrefixColor = if (isDark) Color.White else NavyBrand
    val titleSuffixColor = if (isDark) SkyBlueAccent else RoyalBlue
    val linkColor = if (isDark) SkyBlueAccent else RoyalBlue

    BacaLogScreenBackdrop(
        backgroundResId = R.drawable.bg_edukasi_lembut,
        modifier = modifier
    ) {
        // Ilustrasi tumpukan buku biru-jingga, daun hijau, dan dua bintang di sudut kiri bawah
        Image(
            painter = painterResource(id = R.drawable.illust_register_books),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .width(196.dp)
                .navigationBarsPadding()
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .imePadding()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Header Logo dengan bintang empat sudut di kiri
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        BacaLogFourPointStar(
                            color = if (isDark) SkyBlueAccent.copy(alpha = 0.7f) else RoyalBlue.copy(alpha = 0.55f),
                            size = 18.dp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 24.dp, top = 8.dp)
                        )
                        BacaLogBrandLogoCard(
                            size = 74.dp,
                            sparkColor = AmberCtaStart
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = titlePrefixColor, fontWeight = FontWeight.ExtraBold)) {
                                append(stringResource(R.string.auth_register_judul_prefix))
                            }
                            withStyle(SpanStyle(color = titleSuffixColor, fontWeight = FontWeight.ExtraBold)) {
                                append(stringResource(R.string.app_name))
                            }
                        },
                        fontSize = 26.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.auth_register_subjudul),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Garis lengkung biru di bawah subjudul
                    BacaLogCurvedUnderline(
                        color = titleSuffixColor,
                        width = 110.dp,
                        strokeWidth = 2.8.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Kartu Formulir Pendaftaran dengan aksen percikan biru di sudut kanan atas
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.auth_card_corner_radius)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.98f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp)
                            ) {
                                // 1. Nama Lengkap
                                BacaLogPillTextField(
                                    value = namaInput,
                                    onValueChange = {
                                        namaInput = it
                                        if (uiState is AuthUiState.Error) viewModel.resetState()
                                    },
                                    placeholder = stringResource(R.string.field_nama),
                                    leadingIcon = Icons.Default.Person,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    )
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // 2. Alamat Email
                                BacaLogPillTextField(
                                    value = emailInput,
                                    onValueChange = {
                                        emailInput = it
                                        if (uiState is AuthUiState.Error) viewModel.resetState()
                                    },
                                    placeholder = stringResource(R.string.field_email),
                                    leadingIcon = Icons.Default.Email,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    )
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // 3. Kata Sandi + Keterangan Minimal 6 Karakter
                                BacaLogPillTextField(
                                    value = passwordInput,
                                    onValueChange = {
                                        passwordInput = it
                                        if (uiState is AuthUiState.Error) viewModel.resetState()
                                    },
                                    placeholder = stringResource(R.string.field_password),
                                    leadingIcon = Icons.Default.Lock,
                                    isPassword = true,
                                    isPasswordVisible = isPasswordVisible,
                                    onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    )
                                )

                                Text(
                                    text = stringResource(R.string.field_password_placeholder),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 16.dp, top = 6.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // 4. Konfirmasi Kata Sandi
                                BacaLogPillTextField(
                                    value = konfirmasiPasswordInput,
                                    onValueChange = {
                                        konfirmasiPasswordInput = it
                                        if (uiState is AuthUiState.Error) viewModel.resetState()
                                    },
                                    placeholder = stringResource(R.string.field_konfirmasi_password),
                                    leadingIcon = Icons.Default.Lock,
                                    isPassword = true,
                                    isPasswordVisible = isKonfirmasiVisible,
                                    onTogglePasswordVisibility = { isKonfirmasiVisible = !isKonfirmasiVisible },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            if (uiState !is AuthUiState.Loading) {
                                                viewModel.register(
                                                    nama = namaInput,
                                                    email = emailInput,
                                                    kataSandi = passwordInput,
                                                    konfirmasiKataSandi = konfirmasiPasswordInput
                                                )
                                            }
                                        }
                                    )
                                )

                                // Error Banner jika validasi atau pendaftaran gagal
                                if (uiState is AuthUiState.Error) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small)),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                            )
                                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_extra_small)))
                                            Text(
                                                text = (uiState as AuthUiState.Error).message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Tombol Daftar Gradasi Biru
                                BacaLogGradientButton(
                                    text = stringResource(R.string.btn_daftar),
                                    gradientColors = listOf(BlueHeroEnd, BlueHeroStart),
                                    isLoading = uiState is AuthUiState.Loading,
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.register(
                                            nama = namaInput,
                                            email = emailInput,
                                            kataSandi = passwordInput,
                                            konfirmasiKataSandi = konfirmasiPasswordInput
                                        )
                                    }
                                )
                            }
                        }

                        // Tiga garis percikan biru di luar sudut kanan atas kartu form
                        BacaLogSparkBurst(
                            color = titleSuffixColor,
                            size = 24.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 8.dp, y = (-14).dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tautan Bawah ke Layar Login
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.auth_sudah_punya_akun),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDark) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(14.dp)
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                        TextButton(onClick = onNavigateToLogin) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.auth_link_masuk),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = linkColor
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                BacaLogCurvedUnderline(
                                    color = linkColor,
                                    width = 80.dp,
                                    strokeWidth = 2.4.dp
                                )
                            }
                        }
                    }

                    // Ruang bawah agar tumpukan buku sudut kiri bawah tampil utuh di bawah teks
                    Spacer(modifier = Modifier.height(98.dp))
                }
            }
        }
    }
}
