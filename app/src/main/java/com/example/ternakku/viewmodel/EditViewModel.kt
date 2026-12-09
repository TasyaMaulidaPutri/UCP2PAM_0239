package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        // Ambil data lama untuk ditampilkan di form
        viewModelScope.launch {
            uiStateHewan = try {
                repositoryDataHewan.getSatuHewan(idHewan).toUiStateHewan(true)
            } catch (e: Exception) {
                UIStateHewan(pesanError = pesanDariException(e))
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    /* Return true jika berhasil diupdate */
    suspend fun editSatuHewan(): Boolean {
        if (!validasiInput(uiStateHewan.detailHewan)) return false
        return try {
            val response = repositoryDataHewan.editSatuHewan(
                idHewan,
                uiStateHewan.detailHewan.toHewanRequest()
            )
            if (response.isSuccessful) {
                true
            } else {
                uiStateHewan = uiStateHewan.copy(pesanError = ambilPesanError(response))
                false
            }
        } catch (e: Exception) {
            uiStateHewan = uiStateHewan.copy(pesanError = pesanDariException(e))
            false
        }
    }
}
