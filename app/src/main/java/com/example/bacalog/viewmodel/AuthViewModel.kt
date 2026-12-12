package com.example.bacalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bacalog.data.model.UserDto
import com.example.bacalog.data.repository.AuthRepository
import com.example.bacalog.util.TextValidationResult
import com.example.bacalog.util.ValidationUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: UserDto?, val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow<Boolean?>(null)
    val isUserLoggedIn: StateFlow<Boolean?> = _isUserLoggedIn.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            delay(650)
            authRepository.accessToken.collect { token ->
                val hasSession = !token.isNullOrBlank()
                _isUserLoggedIn.value = hasSession
                if (!hasSession && _uiState.value is AuthUiState.Success) {
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
    }

    fun login(email: String, kataSandi: String) {
        if (email.isBlank() || kataSandi.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan kata sandi tidak boleh kosong")
            return
        }

        val emailCheck = ValidationUtils.validateEmailInput(email)
        if (emailCheck is TextValidationResult.Invalid) {
            _uiState.value = AuthUiState.Error(emailCheck.message)
            return
        }

        val cleanEmail = (emailCheck as TextValidationResult.Valid).value
        val cleanPassword = kataSandi.trim()
        if (cleanPassword.length > ValidationUtils.MAX_LEN_PASSWORD) {
            _uiState.value = AuthUiState.Error("Kata sandi maksimal ${ValidationUtils.MAX_LEN_PASSWORD} karakter")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.login(cleanEmail, cleanPassword)
            result.onSuccess { response ->
                _uiState.value = AuthUiState.Success(response.pengguna, response.pesan)
                _isUserLoggedIn.value = true
            }.onFailure { throwable ->
                _uiState.value = AuthUiState.Error(throwable.message ?: "Terjadi kesalahan saat masuk")
            }
        }
    }

    fun register(nama: String, email: String, kataSandi: String, konfirmasiKataSandi: String) {
        if (nama.isBlank() || email.isBlank() || kataSandi.isBlank() || konfirmasiKataSandi.isBlank()) {
            _uiState.value = AuthUiState.Error("Semua formulir pendaftaran wajib diisi")
            return
        }

        val namaCheck = ValidationUtils.validateRequiredText(
            raw = nama,
            fieldLabel = "Nama lengkap",
            maxLength = ValidationUtils.MAX_LEN_NAMA
        )
        if (namaCheck is TextValidationResult.Invalid) {
            _uiState.value = AuthUiState.Error(namaCheck.message)
            return
        }

        val emailCheck = ValidationUtils.validateEmailInput(email)
        if (emailCheck is TextValidationResult.Invalid) {
            _uiState.value = AuthUiState.Error(emailCheck.message)
            return
        }

        val passwordCheck = ValidationUtils.validatePasswordInput(kataSandi, "Kata sandi")
        if (passwordCheck is TextValidationResult.Invalid) {
            _uiState.value = AuthUiState.Error(passwordCheck.message)
            return
        }

        val cleanPassword = (passwordCheck as TextValidationResult.Valid).value
        if (cleanPassword != konfirmasiKataSandi.trim()) {
            _uiState.value = AuthUiState.Error("Konfirmasi kata sandi tidak cocok")
            return
        }

        val cleanNama = (namaCheck as TextValidationResult.Valid).value
        val cleanEmail = (emailCheck as TextValidationResult.Valid).value

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.register(cleanNama, cleanEmail, cleanPassword)
            result.onSuccess { response ->
                _uiState.value = AuthUiState.Success(response.pengguna, response.pesan)
                _isUserLoggedIn.value = true
            }.onFailure { throwable ->
                _uiState.value = AuthUiState.Error(throwable.message ?: "Terjadi kesalahan saat pendaftaran")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _isUserLoggedIn.value = false
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
