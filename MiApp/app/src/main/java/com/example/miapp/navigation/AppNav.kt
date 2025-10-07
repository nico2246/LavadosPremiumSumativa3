package com.example.miapp.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.miapp.screens.*

/**
 * AppNav controla la navegación
 * - currentUserId id del usuario logueado
 * - loginPrefillEmail:precargar email en el login
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav() {
    val navController = rememberNavController()


    var currentUserId by remember { mutableStateOf<Long?>(null) }
    var loginPrefillEmail by remember { mutableStateOf<String?>(null) }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        // -------- LOGIN --------
        composable(Routes.LOGIN) {
            LoginApp(
                initialEmail = loginPrefillEmail,
                onGoRegister = { navController.navigate(Routes.REGISTER) },
                onGoForgot = { navController.navigate(Routes.FORGOT) },
                onLoggedIn = { uid ->
                    currentUserId = uid
                    loginPrefillEmail = null
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // -------- REGISTER --------
        composable(Routes.REGISTER) {
            RegisterScreen(onBack = { navController.popBackStack() })
        }

        // -------- FORGOT --------
        composable(Routes.FORGOT) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }

        // -------- HOME --------
        composable(Routes.HOME) {
            val uid = currentUserId
            LaunchedEffect(uid) {
                if (uid == null) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                        restoreState = false
                    }
                }
            }
            if (uid != null) {
                HomeScreen(
                    userId = uid,
                    onLogout = {
                        currentUserId = null
                        loginPrefillEmail = null
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onGoAgendar = { navController.navigate(Routes.AGENDA) },
                    onGoReservas = { navController.navigate(Routes.RESERVAS) },
                    onGoProfile = { navController.navigate(Routes.PROFILE) },
                    onGoAbout = { navController.navigate(Routes.ABOUT) } // 👈 nuevo
                )
            }
        }

        // -------- AGENDA --------
        // Agenda crea la reserva en Room y vuelve con onBack()
        composable(Routes.AGENDA) {
            val uid = currentUserId
            if (uid == null) {
                navController.popBackStack()
            } else {
                AgendaScreen(
                    userId = uid,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // -------- MIS RESERVAS --------
        composable(Routes.RESERVAS) {
            val uid = currentUserId
            if (uid == null) {
                navController.popBackStack()
            } else {
                MisReservasScreen(
                    userId = uid,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // -------- PERFIL --------
        // Editar dirección/teléfono y cambiar contraseña.
        composable(Routes.PROFILE) {
            val uid = currentUserId
            if (uid == null) {
                navController.popBackStack()
            } else {
                ProfileScreen(
                    userId = uid,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // ABOUT
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}