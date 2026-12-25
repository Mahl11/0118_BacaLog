package com.example.bacalog.ui.screens.bacaan

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bacalog.R
import com.example.bacalog.data.local.LocalPdfHelper
import com.example.bacalog.ui.components.BacaLogModuleTopBar
import com.example.bacalog.ui.components.BacaLogStatusBarStyle
import com.example.bacalog.ui.components.BacaLogTopBarIconAction
import com.example.bacalog.ui.theme.BlueBadgeSoft
import com.example.bacalog.ui.theme.RoyalBlue
import com.example.bacalog.viewmodel.PdfViewerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PdfViewerScreen(
    bacaanId: Int,
    initialPage: Int,
    judulBacaan: String,
    viewModel: PdfViewerViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val isSavingProgres by viewModel.isSavingProgres.collectAsState()
    val saveError by viewModel.saveError.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val saveSuccessEvent by viewModel.saveSuccessEvent.collectAsState()

    val renderLock = remember { Any() }
    var isClosed by remember { mutableStateOf(false) }
    var pfd by remember { mutableStateOf<ParcelFileDescriptor?>(null) }
    var pdfRenderer by remember { mutableStateOf<PdfRenderer?>(null) }
    var pageCount by remember { mutableIntStateOf(0) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var viewerError by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    var isProgresDialogOpen by remember { mutableStateOf(false) }
    var ringkasanInput by remember { mutableStateOf("") }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(saveSuccessEvent) {
        if (saveSuccessEvent) {
            isProgresDialogOpen = false
            ringkasanInput = ""
            viewModel.resetSaveSuccessEvent()
        }
    }

    // Buka berkas PDF lokal secara aman saat layar dibuka
    LaunchedEffect(bacaanId) {
        isRendering = true
        viewerError = null
        val file = LocalPdfHelper.getPdfFile(context, bacaanId)
        if (!file.exists() || file.length() <= 0L) {
            viewerError = context.getString(R.string.pdf_viewer_tidak_ditemukan)
            isRendering = false
            return@LaunchedEffect
        }

        withContext(Dispatchers.IO) {
            try {
                val openedPfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val openedRenderer = PdfRenderer(openedPfd)
                val count = openedRenderer.pageCount
                if (count <= 0) {
                    openedRenderer.close()
                    openedPfd.close()
                    viewerError = context.getString(R.string.pdf_viewer_gagal_buka)
                    isRendering = false
                } else {
                    synchronized(renderLock) {
                        if (isClosed) {
                            openedRenderer.close()
                            openedPfd.close()
                        } else {
                            pfd = openedPfd
                            pdfRenderer = openedRenderer
                            pageCount = count
                            currentPageIndex = if (initialPage > 0) {
                                (initialPage - 1).coerceIn(0, count - 1)
                            } else {
                                0
                            }
                        }
                    }
                }
            } catch (_: SecurityException) {
                viewerError = context.getString(R.string.pdf_viewer_gagal_buka)
                isRendering = false
            } catch (_: Exception) {
                viewerError = context.getString(R.string.pdf_viewer_gagal_buka)
                isRendering = false
            }
        }
    }

    // Render 1 halaman aktif ke Bitmap berlatar putih agar jelas di Light & Dark mode
    LaunchedEffect(pdfRenderer, currentPageIndex) {
        val renderer = pdfRenderer ?: return@LaunchedEffect
        isRendering = true
        scale = 1f
        offsetX = 0f
        offsetY = 0f

        val rendered = withContext(Dispatchers.IO) {
            synchronized(renderLock) {
                if (isClosed) return@withContext null
                try {
                    renderer.openPage(currentPageIndex).use { page ->
                        val targetWidth = 1080
                        val ratio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                        val targetHeight = (targetWidth * ratio).toInt().coerceIn(200, 2048)
                        val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        Canvas(bmp).drawColor(AndroidColor.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
        if (rendered != null) {
            pageBitmap = rendered
        } else if (viewerError == null) {
            viewerError = context.getString(R.string.pdf_viewer_gagal_buka)
        }
        isRendering = false
    }

    DisposableEffect(bacaanId) {
        onDispose {
            synchronized(renderLock) {
                isClosed = true
                runCatching { pdfRenderer?.close() }
                runCatching { pfd?.close() }
            }
        }
    }

    val isDark = isSystemInDarkTheme()
    BacaLogStatusBarStyle(darkIcons = !isDark)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp
            ) {
                BacaLogModuleTopBar(
                    title = judulBacaan,
                    onNavigateBack = onNavigateBack,
                    actions = {
                        if (scale > 1.05f) {
                            BacaLogTopBarIconAction(
                                icon = Icons.Default.ZoomOutMap,
                                contentDescription = stringResource(R.string.pdf_viewer_reset_zoom),
                                onClick = {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (pageCount > 0 && viewerError == null) {
                val navBtnColors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (isDark) MaterialTheme.colorScheme.primaryContainer else BlueBadgeSoft,
                    contentColor = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else RoyalBlue
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(
                                horizontal = dimensionResource(R.dimen.padding_medium),
                                vertical = dimensionResource(R.dimen.padding_small)
                            ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = { if (currentPageIndex > 0) currentPageIndex-- },
                                enabled = currentPageIndex > 0 && !isRendering,
                                colors = navBtnColors,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = stringResource(R.string.pdf_viewer_sebelumnya),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = stringResource(
                                    R.string.pdf_viewer_halaman_singkat,
                                    currentPageIndex + 1,
                                    pageCount
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            FilledTonalIconButton(
                                onClick = { if (currentPageIndex < pageCount - 1) currentPageIndex++ },
                                enabled = currentPageIndex < pageCount - 1 && !isRendering,
                                colors = navBtnColors,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = stringResource(R.string.pdf_viewer_berikutnya),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.clearError()
                                isProgresDialogOpen = true
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) MaterialTheme.colorScheme.primary else RoyalBlue,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    R.string.pdf_viewer_catat_singkat,
                                    currentPageIndex + 1
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clipToBounds()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            when {
                viewerError != null -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_large)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.padding_large)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = viewerError!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onNavigateBack,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(text = stringResource(R.string.btn_kembali))
                            }
                        }
                    }
                }
                pageBitmap != null -> {
                    Crossfade(
                        targetState = pageBitmap,
                        animationSpec = tween(durationMillis = 180),
                        label = "pdf_page_fade"
                    ) { activeBitmap ->
                        if (activeBitmap != null) {
                            Image(
                                bitmap = activeBitmap.asImageBitmap(),
                                contentDescription = stringResource(
                                    R.string.pdf_viewer_halaman_format,
                                    currentPageIndex + 1,
                                    pageCount
                                ),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(dimensionResource(R.dimen.padding_small))
                                    .pointerInput(currentPageIndex) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                                            scale = newScale
                                            if (newScale > 1f) {
                                                val maxPanX = (size.width * (newScale - 1f)) / 2f
                                                val maxPanY = (size.height * (newScale - 1f)) / 2f
                                                offsetX = (offsetX + pan.x).coerceIn(-maxPanX, maxPanX)
                                                offsetY = (offsetY + pan.y).coerceIn(-maxPanY, maxPanY)
                                            } else {
                                                offsetX = 0f
                                                offsetY = 0f
                                            }
                                        }
                                    }
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offsetX,
                                        translationY = offsetY
                                    )
                            )
                        }
                    }
                }
            }

            if (isRendering) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    // Dialog Cepat Catat Progres dari Halaman PDF Aktif
    if (isProgresDialogOpen) {
        val activePageNumber = currentPageIndex + 1
        AlertDialog(
            onDismissRequest = {
                if (!isSavingProgres) {
                    viewModel.clearError()
                    isProgresDialogOpen = false
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.pdf_viewer_dialog_judul),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(
                            R.string.pdf_viewer_halaman_format,
                            activePageNumber,
                            pageCount
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = ringkasanInput,
                        onValueChange = {
                            ringkasanInput = it
                            viewModel.clearError()
                        },
                        label = { Text(stringResource(R.string.progres_ringkasan_label)) },
                        placeholder = { Text(stringResource(R.string.pdf_viewer_ringkasan_hint)) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.input_corner_radius))
                    )

                    if (!saveError.isNullOrBlank()) {
                        Text(
                            text = saveError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSavingProgres,
                    shape = RoundedCornerShape(50),
                    onClick = {
                        viewModel.saveQuickProgres(
                            bacaanId = bacaanId,
                            halamanDicapai = activePageNumber,
                            ringkasanMateri = ringkasanInput
                        )
                    }
                ) {
                    Text(
                        text = if (isSavingProgres) {
                            stringResource(R.string.status_memuat)
                        } else {
                            stringResource(R.string.btn_simpan)
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSavingProgres,
                    onClick = {
                        viewModel.clearError()
                        isProgresDialogOpen = false
                    }
                ) {
                    Text(text = stringResource(R.string.btn_batal))
                }
            }
        )
    }
}
