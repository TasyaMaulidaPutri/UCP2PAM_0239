package com.example.ternakku.repositori

import android.content.Context

// Menyimpan token JWT di HP (SharedPreferences),
// supaya user tidak perlu login ulang setiap membuka aplikasi
class PenyimpananToken(context: Context) {
    private val prefs = context.getSharedPreferences("sesi_ternakku", Context.MODE_PRIVATE)

    fun simpanToken(token: String, username: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .apply()
    }

    fun ambilToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun ambilUsername(): String = prefs.getString(KEY_USERNAME, "") ?: ""
    fun hapusToken() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_USERNAME = "username"
    }
}