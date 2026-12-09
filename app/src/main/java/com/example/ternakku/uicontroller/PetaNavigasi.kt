package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.EditHewanScreen
import com.example.ternakku.view.EntryHewanScreen
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister
import com.example.ternakku.view.HomeScreen

@Composable
fun TernakApp(
    sudahLogin: Boolean,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    HostNavigasi(
        navController = navController,
        // Jika token sudah tersimpan langsung ke Home, jika belum ke Login
        startDestination = if (sudahLogin) DestinasiHome.route else DestinasiLogin.route,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    // Kembali ke Home dan buang halaman di atasnya, supaya Home memuat ulang data
    fun kembaliKeHome() {
        navController.navigate(DestinasiHome.route) {
            popUpTo(DestinasiHome.route) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                navigateToHome = {
                    navController.navigate(DestinasiHome.route) {
                        // halaman Login dibuang supaya tombol back tidak kembali ke Login
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                onDetailClick = { navController.navigate("${DestinasiDetail.route}/$it") },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        // hapus semua halaman, lalu buka Login
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = { kembaliKeHome() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailHewanScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEdit.route}/$it") },
                navigateBack = { kembaliKeHome() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                navigateBack = { kembaliKeHome() },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
