package com.example.miapp.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import com.example.miapp.data.db.AppDatabase
import com.example.miapp.data.repo.AppointmentItemRepository
import com.example.miapp.data.repo.AppointmentRepository
import com.example.miapp.data.repo.ServiceRepository
import com.example.miapp.data.repo.UserRepository


data class Repos(
    val user: UserRepository,
    val service: ServiceRepository,
    val appointment: AppointmentRepository,
    val appointmentItems: AppointmentItemRepository
)

val LocalRepos = staticCompositionLocalOf<Repos> {
    error("Repos no inicializados.")
}

@Composable
fun ProvideRepos(content: @Composable () -> Unit) {
    val context = LocalContext.current

    // Crea una única instancia por proceso
    val db = remember { AppDatabase.getInstance(context) }


    val repos = remember {
        Repos(
            user = UserRepository(db.userDao()),
            service = ServiceRepository(db.serviceDao()),
            appointment = AppointmentRepository(db.appointmentDao(), db.appointmentItemDao()),
            appointmentItems = AppointmentItemRepository(db.appointmentItemDao())
        )
    }

    CompositionLocalProvider(LocalRepos provides repos) {
        content()
    }
}