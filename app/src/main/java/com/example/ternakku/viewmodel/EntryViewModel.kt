package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.RepositoryDataHewan

class EntryViewModel(private val repositoryDataHewan: RepositoryDataHewan) : ViewModel() {
    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    /* Menyimpan data baru. Return true jika berhasil, false jika gagal */
    suspend fun addHewan(): Boolean {
        if (!validasiInput(uiStateHewan.detailHewan)) return false
        return try {
            val response = repositoryDataHewan.postDataHewan(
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

/* Validasi input form hewan (dipakai juga oleh EditViewModel) */
fun validasiInput(uiState: DetailHewan): Boolean {
    return with(uiState) {
        nama.isNotBlank() &&
                jenis.isNotBlank() &&
                tanggalLahir.matches(Regex("""\d{4}-\d{2}-\d{2}""")) &&
                (harga.toIntOrNull() ?: 0) > 0
    }
}

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false,
    val pesanError: String? = null
)

// Data yang tampil di form (harga berupa String karena diketik di TextField)
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

fun DetailHewan.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim(),
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)


