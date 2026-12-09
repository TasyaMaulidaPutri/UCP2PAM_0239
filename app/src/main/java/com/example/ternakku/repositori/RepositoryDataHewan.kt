package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest
import retrofit2.Response

interface RepositoryDataHewan {
    suspend fun getDataHewan(): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun postDataHewan(dataHewan: HewanRequest): Response<Void>
    suspend fun editSatuHewan(id: Int, dataHewan: HewanRequest): Response<Void>
    suspend fun hapusSatuHewan(id: Int): Response<Void>
}

class JaringanRepositoryDataHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryDataHewan {
    // Backend membungkus data di field "data", jadi kita ambil .data
    override suspend fun getDataHewan(): List<DataHewan> = serviceApiTernak.getHewan().data

    override suspend fun getSatuHewan(id: Int): DataHewan = serviceApiTernak.getSatuHewan(id).data

    override suspend fun postDataHewan(dataHewan: HewanRequest): Response<Void> =
        serviceApiTernak.postHewan(dataHewan)

    override suspend fun editSatuHewan(id: Int, dataHewan: HewanRequest): Response<Void> =
        serviceApiTernak.editSatuHewan(id, dataHewan)

    override suspend fun hapusSatuHewan(id: Int): Response<Void> =
        serviceApiTernak.hapusSatuHewan(id)
}
