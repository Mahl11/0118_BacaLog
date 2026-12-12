package com.example.bacalog.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bacalog.data.local.LocalPdfHelper
import com.example.bacalog.data.local.PdfSaveResult
import com.example.bacalog.data.model.BacaanDto
import com.example.bacalog.data.model.KategoriDto
import com.example.bacalog.data.repository.BacaanRepository
import com.example.bacalog.data.repository.KategoriRepository
import com.example.bacalog.util.IntValidationResult
import com.example.bacalog.util.TextValidationResult
import com.example.bacalog.util.ValidationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface BacaanUiState {
    object Loading : BacaanUiState
    data class Success(val listBacaan: List<BacaanDto>) : BacaanUiState
    object Empty : BacaanUiState
    data class Error(val message: String) : BacaanUiState
}

class BacaanViewModel(
    private val bacaanRepository: BacaanRepository,
    private val kategoriRepository: KategoriRepository,
    private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<BacaanUiState>(BacaanUiState.Loading)
    val uiState: StateFlow<BacaanUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("Semua")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    private val _selectedKategoriFilterId = MutableStateFlow<Int?>(null)
    val selectedKategoriFilterId: StateFlow<Int?> = _selectedKategoriFilterId.asStateFlow()

    private val _kategoriList = MutableStateFlow<List<KategoriDto>>(emptyList())
    val kategoriList: StateFlow<List<KategoriDto>> = _kategoriList.asStateFlow()

    // Dialog state
    private val _isAddEditDialogOpen = MutableStateFlow(false)
    val isAddEditDialogOpen: StateFlow<Boolean> = _isAddEditDialogOpen.asStateFlow()

    private val _bacaanBeingEdited = MutableStateFlow<BacaanDto?>(null)
    val bacaanBeingEdited: StateFlow<BacaanDto?> = _bacaanBeingEdited.asStateFlow()

    private val _isDeleteDialogOpen = MutableStateFlow(false)
    val isDeleteDialogOpen: StateFlow<Boolean> = _isDeleteDialogOpen.asStateFlow()

    private val _bacaanToDelete = MutableStateFlow<BacaanDto?>(null)
    val bacaanToDelete: StateFlow<BacaanDto?> = _bacaanToDelete.asStateFlow()

    private val _dialogError = MutableStateFlow<String?>(null)
    val dialogError: StateFlow<String?> = _dialogError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _attachedPdfIds = MutableStateFlow<Set<Int>>(emptySet())
    val attachedPdfIds: StateFlow<Set<Int>> = _attachedPdfIds.asStateFlow()

    private val _isAttachingPdf = MutableStateFlow(false)
    val isAttachingPdf: StateFlow<Boolean> = _isAttachingPdf.asStateFlow()

    private val _isCreatingKategori = MutableStateFlow(false)
    val isCreatingKategori: StateFlow<Boolean> = _isCreatingKategori.asStateFlow()

    private var searchJob: Job? = null

    init {
        refreshAttachedPdfs()
        loadKategori()
        loadBacaan()
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

    fun refreshAttachedPdfs() {
        _attachedPdfIds.value = LocalPdfHelper.getAttachedBacaanIds(appContext)
    }

    fun attachPdf(bacaan: BacaanDto, uri: Uri) {
        if (_isAttachingPdf.value) return
        _isAttachingPdf.value = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                LocalPdfHelper.savePdfFromUri(appContext, bacaan.id, uri)
            }
            _isAttachingPdf.value = false
            when (result) {
                is PdfSaveResult.Success -> {
                    refreshAttachedPdfs()
                    _snackbarMessage.value =
                        "PDF terlampir (${result.info.pageCount} hal, ${result.info.formattedSize})"
                }
                is PdfSaveResult.Error -> {
                    _snackbarMessage.value = result.message
                }
            }
        }
    }

    fun removePdf(bacaan: BacaanDto) {
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) {
                LocalPdfHelper.deletePdf(appContext, bacaan.id)
            }
            refreshAttachedPdfs()
            _snackbarMessage.value = if (deleted) {
                "Lampiran PDF untuk \"${bacaan.judul}\" berhasil dihapus"
            } else {
                "Gagal menghapus lampiran PDF"
            }
        }
    }

    fun loadKategori() {
        viewModelScope.launch {
            val result = kategoriRepository.getKategoriList()
            result.onSuccess { list ->
                _kategoriList.value = list
            }
        }
    }

    fun createQuickKategori(namaTopik: String, onCreated: (Int) -> Unit) {
        val namaCheck = ValidationUtils.validateRequiredText(
            raw = namaTopik,
            fieldLabel = "Nama kategori topik",
            maxLength = ValidationUtils.MAX_LEN_TOPIK
        )
        if (namaCheck is TextValidationResult.Invalid) {
            _dialogError.value = namaCheck.message
            return
        }
        val trimmed = (namaCheck as TextValidationResult.Valid).value
        if (_isCreatingKategori.value) return

        _isCreatingKategori.value = true
        _dialogError.value = null
        viewModelScope.launch {
            try {
                val createResult = kategoriRepository.createKategori(trimmed, null)
                createResult.onSuccess { response ->
                    val listResult = kategoriRepository.getKategoriList()
                    val updatedList = listResult.getOrNull() ?: _kategoriList.value
                    _kategoriList.value = updatedList
                    val newId = response.id
                        ?: updatedList.firstOrNull { it.namaTopik.equals(trimmed, ignoreCase = true) }?.id
                    if (newId != null && newId > 0) {
                        onCreated(newId)
                    }
                    _snackbarMessage.value = "Kategori \"$trimmed\" berhasil ditambahkan"
                }.onFailure { throwable ->
                    _dialogError.value = throwable.message ?: "Gagal menambahkan kategori topik"
                }
            } finally {
                _isCreatingKategori.value = false
            }
        }
    }

    fun loadBacaan(
        search: String? = _searchQuery.value,
        statusBaca: String? = _selectedStatusFilter.value,
        kategoriId: Int? = _selectedKategoriFilterId.value
    ) {
        _uiState.value = BacaanUiState.Loading
        viewModelScope.launch {
            val filterStatus = if (statusBaca == "Semua") null else statusBaca
            val result = bacaanRepository.getBacaanList(
                search = search,
                kategoriId = kategoriId?.toString(),
                statusBaca = filterStatus
            )
            result.onSuccess { data ->
                refreshAttachedPdfs()
                if (data.isEmpty()) {
                    _uiState.value = BacaanUiState.Empty
                } else {
                    _uiState.value = BacaanUiState.Success(data)
                }
            }.onFailure { throwable ->
                _uiState.value = BacaanUiState.Error(throwable.message ?: "Terjadi kesalahan saat memuat bahan bacaan")
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadBacaan(search = newQuery)
        }
    }

    fun onStatusFilterSelected(status: String) {
        _selectedStatusFilter.value = status
        loadBacaan(statusBaca = status)
    }

    fun onKategoriFilterSelected(kategoriId: Int?) {
        _selectedKategoriFilterId.value = kategoriId
        loadBacaan(kategoriId = kategoriId)
    }

    fun openAddDialog() {
        loadKategori()
        _bacaanBeingEdited.value = null
        _dialogError.value = null
        _isAddEditDialogOpen.value = true
    }

    fun openEditDialog(bacaan: BacaanDto) {
        loadKategori()
        _bacaanBeingEdited.value = bacaan
        _dialogError.value = null
        _isAddEditDialogOpen.value = true
    }

    fun closeAddEditDialog() {
        _isAddEditDialogOpen.value = false
        _bacaanBeingEdited.value = null
        _dialogError.value = null
    }

    fun saveBacaan(
        kategoriId: Int?,
        judul: String,
        penulisSumber: String,
        totalHalamanStr: String,
        statusBaca: String,
        pendingPdfUri: Uri? = null
    ) {
        if (kategoriId == null || kategoriId <= 0) {
            _dialogError.value = "Pilih kategori topik terlebih dahulu"
            return
        }
        val judulCheck = ValidationUtils.validateRequiredText(
            raw = judul,
            fieldLabel = "Judul bahan bacaan",
            maxLength = ValidationUtils.MAX_LEN_JUDUL
        )
        if (judulCheck is TextValidationResult.Invalid) {
            _dialogError.value = judulCheck.message
            return
        }
        val penulisCheck = ValidationUtils.validateRequiredText(
            raw = penulisSumber,
            fieldLabel = "Penulis atau sumber belajar",
            maxLength = ValidationUtils.MAX_LEN_PENULIS
        )
        if (penulisCheck is TextValidationResult.Invalid) {
            _dialogError.value = penulisCheck.message
            return
        }
        val halamanCheck = ValidationUtils.validateStrictPositiveInt(totalHalamanStr, "Total halaman")
        if (halamanCheck is IntValidationResult.Invalid) {
            _dialogError.value = halamanCheck.message
            return
        }

        val cleanJudul = (judulCheck as TextValidationResult.Valid).value
        val cleanPenulis = (penulisCheck as TextValidationResult.Valid).value
        val totalHal = (halamanCheck as IntValidationResult.Valid).value

        viewModelScope.launch {
            val target = _bacaanBeingEdited.value
            val result = if (target == null) {
                bacaanRepository.createBacaan(
                    kategoriId = kategoriId,
                    judul = cleanJudul,
                    penulisSumber = cleanPenulis,
                    totalHalaman = totalHal,
                    statusBaca = statusBaca
                )
            } else {
                bacaanRepository.updateBacaan(
                    id = target.id,
                    kategoriId = kategoriId,
                    judul = cleanJudul,
                    penulisSumber = cleanPenulis,
                    totalHalaman = totalHal,
                    statusBaca = statusBaca
                )
            }

            result.onSuccess { response ->
                val action = if (target == null) "ditambahkan" else "diperbarui"
                val savedId = target?.id ?: response.id
                if (pendingPdfUri != null && savedId != null && savedId > 0) {
                    val pdfResult = withContext(Dispatchers.IO) {
                        LocalPdfHelper.savePdfFromUri(appContext, savedId, pendingPdfUri)
                    }
                    refreshAttachedPdfs()
                    closeAddEditDialog()
                    _snackbarMessage.value = when (pdfResult) {
                        is PdfSaveResult.Success ->
                            "Bahan bacaan & PDF disimpan (${pdfResult.info.pageCount} hal)"
                        is PdfSaveResult.Error ->
                            "Bacaan tersimpan, namun lampiran PDF gagal: ${pdfResult.message}"
                    }
                } else {
                    closeAddEditDialog()
                    _snackbarMessage.value = "Bahan bacaan berhasil $action"
                }
                loadBacaan()
            }.onFailure { throwable ->
                _dialogError.value = throwable.message ?: "Gagal menyimpan bahan bacaan"
            }
        }
    }

    fun openDeleteDialog(bacaan: BacaanDto) {
        _bacaanToDelete.value = bacaan
        _isDeleteDialogOpen.value = true
    }

    fun closeDeleteDialog() {
        _isDeleteDialogOpen.value = false
        _bacaanToDelete.value = null
    }

    fun confirmDelete() {
        val target = _bacaanToDelete.value ?: return
        viewModelScope.launch {
            val result = bacaanRepository.deleteBacaan(target.id)
            result.onSuccess {
                LocalPdfHelper.deletePdf(appContext, target.id)
                refreshAttachedPdfs()
                closeDeleteDialog()
                _snackbarMessage.value = "Bahan bacaan berhasil dihapus"
                loadBacaan()
            }.onFailure { throwable ->
                closeDeleteDialog()
                _uiState.value = BacaanUiState.Error(throwable.message ?: "Gagal menghapus bahan bacaan")
            }
        }
    }
}
