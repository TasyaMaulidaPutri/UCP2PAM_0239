package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val pesan: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    // Pesan jika proses hapus gagal
    var pesanError by mutableStateOf<String?>(null)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(satuHewan = repositoryDataHewan.getSatuHewan(idHewan))
            } catch (e: Exception) {
                StatusUIDetail.Error(pesanDariException(e))
            }
        }
    }

    /* Return true jika berhasil dihapus */
    suspend fun hapusSatuHewan(): Boolean {
        return try {
            val response = repositoryDataHewan.hapusSatuHewan(idHewan)
            if (response.isSuccessful) {
                true
            } else {
                pesanError = ambilPesanError(response)
                false
            }
        } catch (e: Exception) {
            pesanError = pesanDariException(e)
            false
        }
    }
}
