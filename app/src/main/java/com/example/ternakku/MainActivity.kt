package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.repositori.AplikasiTernak
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.uicontroller.TernakApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Cek apakah token sudah tersimpan
        val sudahLogin = (application as AplikasiTernak).container.repositoryAuth.sudahLogin()

        setContent {
            TernakKUTheme {
                TernakApp(sudahLogin = sudahLogin)
            }
        }
    }
}
