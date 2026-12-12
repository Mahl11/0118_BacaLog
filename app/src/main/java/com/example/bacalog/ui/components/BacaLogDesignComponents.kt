package com.example.bacalog.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.bacalog.ui.theme.IceIconBadge
import com.example.bacalog.ui.theme.IceInputBorder
import com.example.bacalog.ui.theme.IceInputFill
import com.example.bacalog.ui.theme.NavyBrand
import com.example.bacalog.ui.theme.RoyalBlue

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
