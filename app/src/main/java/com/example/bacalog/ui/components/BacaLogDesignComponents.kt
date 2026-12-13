package com.example.bacalog.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.bacalog.R
import com.example.bacalog.ui.theme.AmberCtaStart
import com.example.bacalog.ui.theme.BlueBadgeSoft
import com.example.bacalog.ui.theme.BlueHeroEnd
import com.example.bacalog.ui.theme.BlueHeroStart
import com.example.bacalog.ui.theme.IceIconBadge
import com.example.bacalog.ui.theme.IceInputBorder
import com.example.bacalog.ui.theme.IceInputFill
import com.example.bacalog.ui.theme.NavyBrand
import com.example.bacalog.ui.theme.RoyalBlue
import com.example.bacalog.ui.theme.SkyBlueAccent

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Mengatur warna ikon status bar (putih pada latar gelap, gelap pada latar terang).
 */
@Composable
fun BacaLogStatusBarStyle(darkIcons: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        val systemDark = isSystemInDarkTheme()
        DisposableEffect(darkIcons, systemDark, view) {
            val activity = view.context.findActivity()
            val controller = activity?.window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = darkIcons
            onDispose {
                controller?.isAppearanceLightStatusBars = !systemDark
            }
        }
    }
}

/**
 * Latar belakang ilustrasi penuh yang otomatis menyesuaikan keterbacaan pada mode gelap.
 */
@Composable
fun BacaLogScreenBackdrop(
    @DrawableRes backgroundResId: Int,
    applyDarkScrim: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isDark && applyDarkScrim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1633).copy(alpha = 0.72f))
            )
        }
        content()
    }
}

/**
 * Tiga garis percikan grafis untuk aksen pojok ikon, kartu, atau tombol.
 */
@Composable
fun BacaLogSparkBurst(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 3.dp.toPx()
        drawLine(
            color = color,
            start = Offset(x = this.size.width * 0.08f, y = this.size.height * 0.44f),
            end = Offset(x = this.size.width * 0.34f, y = this.size.height * 0.04f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(x = this.size.width * 0.30f, y = this.size.height * 0.64f),
            end = Offset(x = this.size.width * 0.86f, y = this.size.height * 0.34f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(x = this.size.width * 0.38f, y = this.size.height * 0.92f),
            end = Offset(x = this.size.width * 0.96f, y = this.size.height * 0.86f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Bintang empat sudut sesuai ornamen latar desain BacaLog.
 */
@Composable
fun BacaLogFourPointStar(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val inner = w * 0.17f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy - inner, cx + inner, cy - inner)
            quadraticTo(cx + inner, cy, w, cy)
            quadraticTo(cx + inner, cy, cx + inner, cy + inner)
            quadraticTo(cx, cy + inner, cx, h)
            quadraticTo(cx, cy + inner, cx - inner, cy + inner)
            quadraticTo(cx - inner, cy, 0f, cy)
            quadraticTo(cx - inner, cy, cx - inner, cy - inner)
            quadraticTo(cx, cy - inner, cx, 0f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

/**
 * Garis lengkung aksen halus di bawah subjudul dan tautan teks sesuai mockup.
 */
@Composable
fun BacaLogCurvedUnderline(
    color: Color,
    width: Dp,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 3.dp
) {
    Canvas(
        modifier = modifier
            .width(width)
            .height(8.dp)
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h * 0.78f)
            quadraticTo(w / 2f, h * 0.05f, w, h * 0.78f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Kartu ikon utama BacaLog dengan bayangan halus dan percikan grafis di pojok kanan atas.
 */
@Composable
fun BacaLogBrandLogoCard(
    modifier: Modifier = Modifier,
    size: Dp = dimensionResource(R.dimen.auth_header_icon_size),
    sparkColor: Color = AmberCtaStart
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 10.dp,
            color = Color.White,
            modifier = Modifier.size(size)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_bacalog),
                contentDescription = stringResource(R.string.desc_logo_app),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
            )
        }

        BacaLogSparkBurst(
            color = sparkColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 22.dp, y = (-6).dp)
        )
    }
}

/**
 * Header logo dengan cincin orbital elips dan dua bintang empat sudut untuk Layar Login.
 */
@Composable
fun BacaLogOrbitalLogoHeader(
    modifier: Modifier = Modifier,
    logoSize: Dp = 82.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(108.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .height(94.dp)
        ) {
            rotate(degrees = -7f, pivot = center) {
                drawOval(
                    color = Color.White.copy(alpha = 0.22f),
                    topLeft = Offset(size.width * 0.04f, size.height * 0.22f),
                    size = Size(size.width * 0.92f, size.height * 0.56f),
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }

        BacaLogFourPointStar(
            color = Color.White.copy(alpha = 0.78f),
            size = 16.dp,
            modifier = Modifier.offset(x = (-92).dp, y = (-16).dp)
        )

        BacaLogFourPointStar(
            color = Color.White.copy(alpha = 0.72f),
            size = 16.dp,
            modifier = Modifier.offset(x = 106.dp, y = 26.dp)
        )

        BacaLogBrandLogoCard(
            size = logoSize,
            sparkColor = AmberCtaStart
        )
    }
}

/**
 * Wordmark dua warna ("Baca" + "Log") yang mengambil teks dari strings.xml.
 */
@Composable
fun BacaLogWordmark(
    prefixColor: Color,
    suffixColor: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val prefix = stringResource(R.string.app_name_prefix)
    val suffix = stringResource(R.string.app_name_suffix)
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = prefixColor, fontWeight = FontWeight.ExtraBold)) {
                append(prefix)
            }
            withStyle(SpanStyle(color = suffixColor, fontWeight = FontWeight.ExtraBold)) {
                append(suffix)
            }
        },
        fontSize = fontSize,
        letterSpacing = (-0.5).sp,
        modifier = modifier
    )
}

/**
 * Field input berbentuk kapsul (pill) dengan badge ikon melingkar sesuai desain layar Login & Register.
 */
@Composable
fun BacaLogPillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else IceInputFill
    val unfocusedBorder = if (isDark) MaterialTheme.colorScheme.outlineVariant else IceInputBorder
    val focusedBorder = if (isDark) MaterialTheme.colorScheme.secondary else RoyalBlue
    val badgeBg = if (isDark) MaterialTheme.colorScheme.primaryContainer else IceIconBadge
    val badgeTint = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else NavyBrand
    val textColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
    val placeholderColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF475569)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = placeholderColor
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
            {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = stringResource(R.string.desc_toggle_password),
                        tint = placeholderColor
                    )
                }
            }
        } else {
            null
        },
        visualTransformation = if (isPassword && !isPasswordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedBorderColor = focusedBorder,
            unfocusedBorderColor = unfocusedBorder,
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            cursorColor = focusedBorder
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Tombol utama berbentuk kapsul dengan latar gradasi dan efek kilau diagonal sesuai mockup.
 */
@Composable
fun BacaLogGradientButton(
    text: String,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.button_height))
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = shape,
                ambientColor = gradientColors.last().copy(alpha = 0.35f),
                spotColor = gradientColors.last().copy(alpha = 0.35f)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (enabled) {
                            gradientColors
                        } else {
                            gradientColors.map { it.copy(alpha = 0.55f) }
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Efek kilau gelombang lembut di sisi kiri atas tombol
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sheen = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.42f, 0f)
                    quadraticTo(size.width * 0.16f, size.height * 0.55f, size.width * 0.24f, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = sheen, color = Color.White.copy(alpha = 0.14f))
            }

            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium))
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Header bagian beranda dengan garis aksen biru pendek di bawah judul.
 */
@Composable
fun BacaLogSectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val titleColor = if (isDark) MaterialTheme.colorScheme.onBackground else NavyBrand
    val barColor = if (isDark) MaterialTheme.colorScheme.secondary else RoyalBlue

    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = titleColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(barColor)
        )
    }
}

/**
 * Latar belakang ilustrasi untuk layar modul dengan lapisan lembut atas agar TopBar tetap kontras.
 */
@Composable
fun BacaLogSubScreenBackdrop(
    @DrawableRes backgroundResId: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    BacaLogStatusBarStyle(darkIcons = !isDark)
    BacaLogScreenBackdrop(
        backgroundResId = backgroundResId,
        modifier = modifier
    ) {
        if (!isDark) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF3F8FF).copy(alpha = 0.84f),
                                Color(0xFFEAF3FF).copy(alpha = 0.50f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        content()
    }
}

/**
 * Tombol ikon aksi melingkar seragam untuk bilah judul atas BacaLog Modern.
 */
@Composable
fun BacaLogTopBarIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val iconBg = if (isDark) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    } else {
        Color.White.copy(alpha = 0.94f)
    }
    val iconTint = if (isDark) SkyBlueAccent else RoyalBlue

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = iconBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Bilah judul atas seragam bergaya BacaLog Modern (transparan di atas latar ilustrasi).
 */
@Composable
fun BacaLogModuleTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val titleColor = if (isDark) Color.White else NavyBrand
    val barColor = if (isDark) SkyBlueAccent else RoyalBlue

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onNavigateBack != null) {
            BacaLogTopBarIconAction(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.btn_kembali),
                onClick = onNavigateBack
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

/**
 * Kolom pencarian berbentuk kapsul putih dengan lencana ikon cari melingkar.
 */
@Composable
fun BacaLogSearchPillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val borderColor = if (isDark) MaterialTheme.colorScheme.outlineVariant else IceInputBorder
    val badgeBg = if (isDark) MaterialTheme.colorScheme.primaryContainer else BlueBadgeSoft
    val accentBlue = if (isDark) SkyBlueAccent else RoyalBlue

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = accentBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        trailingIcon = {
            if (value.isNotBlank()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(R.string.desc_clear_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedBorderColor = accentBlue,
            unfocusedBorderColor = borderColor,
            cursorColor = accentBlue
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Tombol tambah mengambang dengan gradasi biru royal selaras dengan hero banner Beranda.
 */
@Composable
fun BacaLogGradientFab(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val shape = CircleShape
    FloatingActionButton(
        onClick = onClick,
        shape = shape,
        containerColor = Color.Transparent,
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        modifier = modifier.size(56.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Brush.linearGradient(colors = listOf(BlueHeroEnd, BlueHeroStart))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

/**
 * Filter chip berbentuk kapsul seragam untuk filter folder dan status pada layar daftar.
 */
@Composable
fun BacaLogFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    useSecondaryTint: Boolean = false
) {
    val isDark = isSystemInDarkTheme()
    val selectedBg = when {
        useSecondaryTint -> MaterialTheme.colorScheme.secondaryContainer
        isDark -> MaterialTheme.colorScheme.primaryContainer
        else -> BlueBadgeSoft
    }
    val selectedFg = when {
        useSecondaryTint -> MaterialTheme.colorScheme.onSecondaryContainer
        isDark -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> RoyalBlue
    }
    val selectedBorder = if (useSecondaryTint) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
    } else {
        RoyalBlue.copy(alpha = 0.55f)
    }

    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(50),
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            selectedContainerColor = selectedBg,
            selectedLabelColor = selectedFg,
            selectedLeadingIconColor = selectedFg,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = selectedBorder
        ),
        modifier = modifier
    )
}
