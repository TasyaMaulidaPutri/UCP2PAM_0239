package com.example.ternakku.viewmodel

import com.example.ternakku.modeldata.ErrorResponse
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private val jsonError = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

// Mengambil pesan error dari body response backend (status 400, 401, 403, 404, dst)
fun ambilPesanError(response: Response<*>): String {
    val teks = response.errorBody()?.string()
    return try {
        val error = jsonError.decodeFromString(ErrorResponse.serializer(), teks ?: "")
        error.errors?.firstOrNull()?.msg
            ?: error.message
            ?: "Terjadi kesalahan (${response.code()})"
    } catch (e: Exception) {
        "Terjadi kesalahan (${response.code()})"
    }
}

// Mengubah exception menjadi pesan yang mudah dipahami user
fun pesanDariException(e: Exception): String = when (e) {
    is HttpException -> when (e.code()) {
        401, 403 -> "Sesi login habis, silakan logout lalu login ulang"
        404 -> "Data tidak ditemukan"
        else -> "Server error (${e.code()})"
    }
    is IOException -> "Tidak bisa terhubung ke server. Pastikan backend sudah berjalan."
    else -> e.message ?: "Terjadi kesalahan"
}
