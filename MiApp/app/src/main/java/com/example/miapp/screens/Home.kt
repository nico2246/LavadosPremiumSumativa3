package com.example.miapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miapp.components.SimpleTopBar
import com.example.miapp.di.LocalRepos
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    userId: Long,
    onLogout: () -> Unit,
    onGoAgendar: () -> Unit,
    onGoReservas: () -> Unit = {},
    onGoProfile: () -> Unit = {},
    onGoAbout: () -> Unit = {}
) {
    val repos = LocalRepos.current
    val opciones = listOf("Perfil", "Acerca de")

    var userName by remember { mutableStateOf<String?>(null) }
    var upcomingCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(userId) {
        userName = repos.user.getById(userId)?.name
        repos.appointment.listByUser(userId).collectLatest { list ->
            val now = System.currentTimeMillis()
            upcomingCount = list.count { it.scheduledAt >= now && it.status != "CANCELED" }
        }
    }

    Scaffold(
        topBar = { SimpleTopBar(title = "Home", showBack = false, onBack = {}) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Bienvenido/a${userName?.let { ", $it" } ?: ""} 👋",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text("Próximas reservas: $upcomingCount")

            LazyVerticalGrid(
                columns = GridCells.Adaptive(140.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f, fill = true)
            ) {
                items(opciones) { item ->
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (item) {
                                    "Perfil" -> onGoProfile()
                                    "Acerca de" -> onGoAbout()

                                }
                            }
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item)
                        }
                    }
                }
            }

            Button(
                onClick = onGoAgendar,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Agendar servicio") }

            Button(
                onClick = onGoReservas,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Mis reservas") }

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cerrar sesión") }
        }
    }
}