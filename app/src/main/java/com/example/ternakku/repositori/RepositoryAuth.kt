package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import retrofit2.Response

interface RepositoryAuth {
    suspend fun register(data: RegisterRequest): Response<Void>
    suspend fun login(data: LoginRequest): Response<LoginResponse>
    fun sudahLogin(): Boolean
    fun ambilUsername(): String
    fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val penyimpananToken: PenyimpananToken
) : RepositoryAuth {

    override suspend fun register(data: RegisterRequest): Response<Void> =
        serviceApiTernak.register(data)

    override suspend fun login(data: LoginRequest): Response<LoginResponse> {
        val response = serviceApiTernak.login(data)
        val body = response.body()
        // Jika login berhasil, simpan token supaya bisa dipakai request berikutnya
        if (response.isSuccessful && body != null && body.token.isNotBlank()) {
            penyimpananToken.simpanToken(body.token, body.user?.username ?: "")
        }
        return response
    }

    override fun sudahLogin(): Boolean = penyimpananToken.ambilToken() != null

    override fun ambilUsername(): String = penyimpananToken.ambilUsername()

    override fun logout() = penyimpananToken.hapusToken()
}
