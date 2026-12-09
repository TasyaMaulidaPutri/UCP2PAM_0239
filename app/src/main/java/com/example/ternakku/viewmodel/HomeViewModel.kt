package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryDataHewan: RepositoryDataHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {
    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // Kata kunci pencarian yang diketik user
    var kataKunci by mutableStateOf("")
        private set

    val username: String = repositoryAuth.ambilUsername()

    // Daftar hewan yang sudah disaring berdasarkan kata kunci (nama / jenis)
    val hewanTampil: List<DataHewan>
        get() {
            val semua = (listHewan as? StatusUiHewan.Success)?.hewan ?: return emptyList()
            val kata = kataKunci.trim()
            if (kata.isBlank()) return semua
            return semua.filter {
                it.nama.contains(kata, ignoreCase = true) ||
                        it.jenis.contains(kata, ignoreCase = true)
            }
        }

    init {
        loadHewan()
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    fun loadHewan() {
        viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            listHewan = try {
                StatusUiHewan.Success(repositoryDataHewan.getDataHewan())
            } catch (e: Exception) {
                StatusUiHewan.Error(pesanDariException(e))
            }
        }
    }

    fun logout() {
        repositoryAuth.logout()
    }
}