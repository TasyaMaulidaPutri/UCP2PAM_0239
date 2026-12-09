package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.launch

sealed interface StatusUiRegister {
    object Idle : StatusUiRegister
    object Loading : StatusUiRegister
    object Success : StatusUiRegister
    data class Error(val pesan: String) : StatusUiRegister
}

data class UIStateRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isEntryValid: Boolean = false
)

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusUiRegister: StatusUiRegister by mutableStateOf(StatusUiRegister.Idle)
        private set

    // Aturan sama dengan validasi di backend (auth.validation.js)
    private fun validasiInput(uiState: UIStateRegister = uiStateRegister): Boolean {
        return with(uiState) {
            username.trim().length >= 3 &&
                    !username.trim().contains(" ") &&
                    email.contains("@") &&
                    password.length >= 8
        }
    }

    fun updateUiState(uiState: UIStateRegister) {
        uiStateRegister = uiState.copy(isEntryValid = validasiInput(uiState))
    }

    fun register() {
        if (!validasiInput()) return
        viewModelScope.launch {
            statusUiRegister = StatusUiRegister.Loading
            statusUiRegister = try {
                val response = repositoryAuth.register(
                    RegisterRequest(
                        username = uiStateRegister.username.trim(),
                        email = uiStateRegister.email.trim(),
                        password = uiStateRegister.password
                    )
                )
                if (response.isSuccessful) {
                    StatusUiRegister.Success
                } else {
                    // contoh: "Email sudah digunakan"
                    StatusUiRegister.Error(ambilPesanError(response))
                }
            } catch (e: Exception) {
                StatusUiRegister.Error(pesanDariException(e))
            }
        }
    }
}
