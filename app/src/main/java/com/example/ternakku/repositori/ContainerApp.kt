package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val penyimpananToken: PenyimpananToken
    val repositoryAuth: RepositoryAuth
    val repositoryDataHewan: RepositoryDataHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {
    // 10.0.2.2 = alamat "localhost" laptop jika diakses dari emulator
    private val baseurl = "http://localhost:3000/api/v1/"

    override val penyimpananToken: PenyimpananToken = PenyimpananToken(context)

    // Interceptor: otomatis menempelkan "Authorization: Bearer <token>" ke setiap request
    private val authInterceptor = Interceptor { chain ->
        val token = penyimpananToken.ambilToken()
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    // Menampilkan isi request & response di Logcat (untuk debugging)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(
            Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            }.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, penyimpananToken)
    }

    override val repositoryDataHewan: RepositoryDataHewan by lazy {
        JaringanRepositoryDataHewan(retrofitService)
    }
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}
