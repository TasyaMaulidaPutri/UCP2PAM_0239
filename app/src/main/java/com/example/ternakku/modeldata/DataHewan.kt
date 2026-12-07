package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data hewan sesuai tabel Hewans di backend
@Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)
// Body yang dikirim saat tambah & edit hewan (tanpa id)
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Int,
    val status: String
)

@Serializable
data class ResponseListHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = listOf()
)

@Serializable
data class ResponseSatuHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan
)