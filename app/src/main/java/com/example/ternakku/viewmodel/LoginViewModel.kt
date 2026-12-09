package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.launch

sealed interface StatusUiLogin {
    object Idle : StatusUiLogin
    object Loading : StatusUiLogin
    object Success : StatusUiLogin
    data class Error(val pesan: String) : StatusUiLogin
}

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val isEntryValid: Boolean = false
)

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusUiLogin: StatusUiLogin by mutableStateOf(StatusUiLogin.Idle)
        private set

    private fun validasiInput(uiState: UIStateLogin = uiStateLogin): Boolean {
        return with(uiState) {
            email.isNotBlank() && password.isNotBlank()
        }
    }

    fun updateUiState(uiState: UIStateLogin) {
        uiStateLogin = uiState.copy(isEntryValid = validasiInput(uiState))
    }

    fun login() {
        if (!validasiInput()) return
        viewModelScope.launch {
            statusUiLogin = StatusUiLogin.Loading
            statusUiLogin = try {
                val response = repositoryAuth.login(
                    LoginRequest(
                        email = uiStateLogin.email.trim(),
                        password = uiStateLogin.password
                    )
                )
                if (response.isSuccessful) {
                    StatusUiLogin.Success
                } else {
                    // contoh: "User tidak ditemukan" / "Password salah"
                    StatusUiLogin.Error(ambilPesanError(response))
                }
            } catch (e: Exception) {
                StatusUiLogin.Error(pesanDariException(e))
            }
        }
    }
}
