package com.example.bacalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bacalog.data.repository.ProgresRepository
import com.example.bacalog.util.TextValidationResult
import com.example.bacalog.util.ValidationUtils
import com.example.bacalog.util.WeeklyProgressHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PdfViewerViewModel(
    private val progresRepository: ProgresRepository
) : ViewModel() {

    private val _isSavingProgres = MutableStateFlow(false)
    val isSavingProgres: StateFlow<Boolean> = _isSavingProgres.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _saveSuccessEvent = MutableStateFlow(false)
    val saveSuccessEvent: StateFlow<Boolean> = _saveSuccessEvent.asStateFlow()

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

    fun resetSaveSuccessEvent() {
        _saveSuccessEvent.value = false
    }

    fun clearError() {
        _saveError.value = null
    }

    fun saveQuickProgres(
        bacaanId: Int,
        halamanDicapai: Int,
        ringkasanMateri: String
    ) {
        if (bacaanId <= 0 || halamanDicapai <= 0) {
            _saveError.value = "Halaman baca tidak valid"
            return
        }
        val summaryCheck = ValidationUtils.validateRequiredText(
            raw = ringkasanMateri,
            fieldLabel = "Ringkasan materi",
            maxLength = ValidationUtils.MAX_LEN_RINGKASAN
        )
        if (summaryCheck is TextValidationResult.Invalid) {
            _saveError.value = summaryCheck.message
            return
        }
        val trimmedSummary = (summaryCheck as TextValidationResult.Valid).value

        _isSavingProgres.value = true
        _saveError.value = null
        viewModelScope.launch {
            val result = progresRepository.createProgres(
                bacaanId = bacaanId,
                tanggalBaca = WeeklyProgressHelper.getTodayIsoDate(),
                halamanDicapai = halamanDicapai,
                ringkasanMateri = trimmedSummary,
                targetHarian = halamanDicapai
            )
            _isSavingProgres.value = false
            result.onSuccess {
                _saveSuccessEvent.value = true
                _snackbarMessage.value = "Progres halaman $halamanDicapai berhasil dicatat"
            }.onFailure { throwable ->
                _saveError.value = throwable.message ?: "Gagal menyimpan catatan progres"
            }
        }
    }
}
