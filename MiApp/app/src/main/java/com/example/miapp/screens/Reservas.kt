package com.example.miapp.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.miapp.components.SimpleTopBar
import com.example.miapp.data.db.AppointmentEntity
import com.example.miapp.data.db.ServiceEntity
import com.example.miapp.di.LocalRepos
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

@Composable
fun MisReservasScreen(
    userId: Long,
    onBack: () -> Unit
) {
    val repos = LocalRepos.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // reservas del usuario
    val appointments by repos.appointment
        .listByUser(userId)
        .collectAsState(initial = emptyList())


    var services by remember { mutableStateOf<Map<Long, ServiceEntity>>(emptyMap()) }
    LaunchedEffect(Unit) {
        repos.service.listAll().collect { list ->
            services = list.associateBy { it.id }
        }
    }


    var toCancel by remember { mutableStateOf<AppointmentEntity?>(null) }

    Scaffold(
        topBar = { SimpleTopBar(title = "Mis reservas", showBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (appointments.isEmpty()) {
                Text(
                    "Aún no tienes reservas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = true)
                ) {
                    items(
                        items = appointments.sortedByDescending { it.scheduledAt },
                        key = { it.id }
                    ) { appt ->
                        val service = services[appt.serviceId]
                        ReservaItem(
                            appt = appt,
                            service = service,
                            onDelete = { toCancel = appt }
                        )
                    }
                }
            }
        }
    }

    if (toCancel != null) {
        AlertDialog(
            onDismissRequest = { toCancel = null },
            title = { Text("Eliminar reserva") },
            text = { Text("¿Seguro que deseas eliminar esta reserva?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = toCancel!!.id
                    toCancel = null
                    scope.launch {
                        try {
                            repos.appointment.cancel(id)
                            Toast.makeText(context, "Reserva eliminada.", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "No se pudo eliminar: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { toCancel = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun ReservaItem(
    appt: AppointmentEntity,
    service: ServiceEntity?,
    onDelete: () -> Unit
) {
    ElevatedCard {
        Column(Modifier.padding(12.dp)) {
            Text(
                service?.name ?: "Servicio #${appt.serviceId}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text("Fecha: ${fmtDateTime(appt.scheduledAt)}")
            Text("Estado: ${appt.status}")
            Text("Modalidad: ${if (appt.locationType == "HOME") "Domicilio" else "Tienda"}")
            Text("Total: ${formatCLP(appt.price)}", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                val cancellable = appt.status != "CANCELED" && appt.status != "COMPLETED"
                OutlinedButton(
                    onClick = onDelete,
                    enabled = cancellable
                ) { Text("Eliminar") }
            }
        }
    }
}

private fun fmtDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("EEE dd MMM yyyy, HH:mm", Locale("es", "CL"))
    return sdf.format(Date(millis))
}
private fun formatCLP(monto: Int): String =
    "$ " + String.format(Locale("es", "CL"), "%,d", monto)