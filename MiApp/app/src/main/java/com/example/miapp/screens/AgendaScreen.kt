@file:Suppress("DEPRECATION")
package com.example.miapp.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miapp.components.SimpleTopBar
import com.example.miapp.data.db.ServiceEntity
import com.example.miapp.di.LocalRepos
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.max

@Composable
fun AgendaScreen(
    userId: Long,
    onBack: () -> Unit
) {
    val repos = LocalRepos.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current


    var servicios by remember { mutableStateOf<List<ServiceEntity>>(emptyList()) }
    LaunchedEffect(Unit) {
        repos.service.listAll().collectLatest { servicios = it }
    }


    val seleccionados = remember { mutableStateListOf<Long>() }


    val total by remember(servicios, seleccionados) {
        derivedStateOf {
            servicios.filter { it.id in seleccionados }.sumOf { it.basePrice }
        }
    }

    Scaffold(
        topBar = { SimpleTopBar(title = "Agendar", showBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Selecciona servicios", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

            if (servicios.isEmpty()) {
                Text("No hay servicios en catálogo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(servicios, key = { it.id }) { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (s.id in seleccionados) seleccionados.remove(s.id)
                                    else seleccionados.add(s.id)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = s.id in seleccionados,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (s.id !in seleccionados) seleccionados.add(s.id)
                                    } else {
                                        seleccionados.remove(s.id)
                                    }
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.name, fontWeight = FontWeight.Medium)
                                val desc = if (s.description.isNullOrBlank()) "" else " · ${s.description}"
                                Text(
                                    "${formatCLP(s.basePrice)}$desc",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (s.durationMin > 0) {
                                Text("${s.durationMin}′", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total", fontWeight = FontWeight.Bold)
                Text(formatCLP(max(total, 0)), fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { seleccionados.clear() },
                    modifier = Modifier.weight(1f)
                ) { Text("Limpiar") }

                Button(
                    onClick = {
                        if (seleccionados.isEmpty()) {
                            Toast.makeText(context, "Selecciona al menos un servicio.", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        scope.launch {
                            try {

                                val scheduledAt = System.currentTimeMillis() + 60 * 60 * 1000
                                // (serviceId, price)
                                val items = servicios
                                    .filter { it.id in seleccionados }
                                    .map { it.id to it.basePrice }

                                val apptId = repos.appointment.createWithItems(
                                    userId = userId,
                                    scheduledAt = scheduledAt,
                                    items = items,
                                    locationType = "SHOP",
                                    address = null
                                )
                                Toast.makeText(context, "¡Reserva creada! #$apptId", Toast.LENGTH_LONG).show()
                                onBack()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    e.message ?: "La fecha/hora ya está ocupada. Elige otro horario.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    enabled = seleccionados.isNotEmpty() && servicios.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Confirmar") }
            }
        }
    }
}

private fun formatCLP(monto: Int): String =
    "$ " + String.format(Locale("es", "CL"), "%,d", monto)