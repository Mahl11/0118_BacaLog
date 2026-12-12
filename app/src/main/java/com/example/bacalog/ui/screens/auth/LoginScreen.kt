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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bacalog.R
import com.example.bacalog.ui.components.BacaLogCurvedUnderline
import com.example.bacalog.ui.components.BacaLogGradientButton
import com.example.bacalog.ui.components.BacaLogOrbitalLogoHeader
import com.example.bacalog.ui.components.BacaLogPillTextField
import com.example.bacalog.ui.components.BacaLogScreenBackdrop
import com.example.bacalog.ui.components.BacaLogSparkBurst
import com.example.bacalog.ui.components.BacaLogStatusBarStyle
import com.example.bacalog.ui.components.BacaLogWordmark
import com.example.bacalog.ui.theme.AmberCtaEnd
import com.example.bacalog.ui.theme.AmberCtaStart
import com.example.bacalog.ui.theme.NavyBrand
import com.example.bacalog.ui.theme.SkyBlueAccent
import com.example.bacalog.viewmodel.AuthUiState
import com.example.bacalog.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()

    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onLoginSuccess()
        }
    }

    // Ikon status bar putih di atas latar orbital biru tua
    BacaLogStatusBarStyle(darkIcons = false)

    BacaLogScreenBackdrop(
        backgroundResId = R.drawable.bg_login_orbital,
        applyDarkScrim = false,
        modifier = modifier
    ) {
        // Ilustrasi tumpukan buku biru dan daun hijau di sudut kiri bawah
        Image(
            painter = painterResource(id = R.drawable.illust_login_books),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .width(172.dp)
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

                    // Logo orbital dengan cincin elips dan bintang empat sudut
                    BacaLogOrbitalLogoHeader(logoSize = 82.dp)

                    Spacer(modifier = Modifier.height(6.dp))

                    BacaLogWordmark(
                        prefixColor = Color.White,
                        suffixColor = SkyBlueAccent,
                        fontSize = 36.sp
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Garis lengkung keemasan di bawah tagline
                    BacaLogCurvedUnderline(
                        color = AmberCtaStart,
                        width = 112.dp,
                        strokeWidth = 3.2.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Kartu Form Login Mengambang
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.auth_card_corner_radius)),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp)
                        ) {
                            // Header sambutan dengan ilustrasi 3D buku terbuka dan grafik hijau
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.illust_login_card_book),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(88.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.auth_login_judul),
                                        fontSize = 19.sp,
                                        lineHeight = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) MaterialTheme.colorScheme.onSurface else NavyBrand
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.auth_login_subjudul),
                                        style = MaterialTheme.typography.bodySmall,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Input Alamat Email berbentuk kapsul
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

                            // Input Kata Sandi berbentuk kapsul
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
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        if (uiState !is AuthUiState.Loading) {
                                            viewModel.login(emailInput, passwordInput)
                                        }
                                    }
                                )
                            )

                            // Error Banner jika validasi atau autentikasi gagal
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

                            // Tombol Masuk Gradasi Oranye-Emas dengan percikan aksen di sudut kanan atas
                            Box(modifier = Modifier.fillMaxWidth()) {
                                BacaLogGradientButton(
                                    text = stringResource(R.string.btn_masuk),
                                    gradientColors = listOf(AmberCtaStart, AmberCtaEnd),
                                    isLoading = uiState is AuthUiState.Loading,
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.login(emailInput, passwordInput)
                                    }
                                )
                                BacaLogSparkBurst(
                                    color = AmberCtaStart,
                                    size = 18.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 8.dp, y = (-12).dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Navigasi Bawah ke Layar Registrasi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.auth_belum_punya_akun),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(14.dp)
                                .background(Color.White.copy(alpha = 0.55f))
                        )
                        TextButton(onClick = onNavigateToRegister) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.auth_link_daftar),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyBlueAccent
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                BacaLogCurvedUnderline(
                                    color = SkyBlueAccent,
                                    width = 76.dp,
                                    strokeWidth = 2.4.dp
                                )
                            }
                        }
                    }

                    // Ruang bawah agar tumpukan buku sudut kiri bawah tidak menutupi tautan
                    Spacer(modifier = Modifier.height(92.dp))
                }
            }
        }
    }
}
