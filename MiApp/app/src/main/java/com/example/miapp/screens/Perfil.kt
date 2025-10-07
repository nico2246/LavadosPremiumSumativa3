package com.example.miapp.screens


import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.miapp.components.SimpleTopBar
import com.example.miapp.di.LocalRepos
import kotlinx.coroutines.launch


@Composable
fun ProfileScreen(
    userId: Long,
    onBack: () -> Unit
) {
    val repos = LocalRepos.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    var loading by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var hasPassword by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        val u = repos.user.getById(userId)
        if (u != null) {
            email = u.email
            name = u.name
            address = u.address ?: ""
            phone = u.phone ?: ""
            hasPassword = u.passwordHash.isNotEmpty()
        }
        loading = false
    }


    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var newPass2 by remember { mutableStateOf("") }

    Scaffold(
        topBar = { SimpleTopBar("Perfil", showBack = true, onBack = onBack) }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Datos de contacto", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = email,
                onValueChange = {},
                label = { Text("Correo") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Text, imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Teléfono") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val okPhone = phone.isBlank() || phone.matches(Regex("""^\+?\d{7,15}$"""))
                    if (!okPhone) {
                        Toast.makeText(context, "Teléfono inválido. Usa solo dígitos (y opcional +).", Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    scope.launch {
                        try {
                            repos.user.updateContact(userId, address, phone)
                            Toast.makeText(context, "Datos guardados.", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "No se pudo guardar: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar datos") }

            Divider(Modifier.padding(vertical = 4.dp))

            Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium)

            if (hasPassword) {
                OutlinedTextField(
                    value = oldPass,
                    onValueChange = { oldPass = it },
                    label = { Text("Contraseña actual") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Password, imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    "Aún no tienes contraseña definida. Puedes crear una ahora.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = newPass,
                onValueChange = { newPass = it },
                label = { Text("Nueva contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newPass2,
                onValueChange = { newPass2 = it },
                label = { Text("Confirmar nueva contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (newPass.length < 8) {
                        Toast.makeText(context, "La contraseña debe tener al menos 8 caracteres.", Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    if (newPass != newPass2) {
                        Toast.makeText(context, "Las contraseñas no coinciden.", Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    scope.launch {
                        try {
                            val ok = repos.user.changePassword(
                                userId = userId,
                                old = if (hasPassword) oldPass else null,
                                new = newPass
                            )
                            if (ok) {
                                Toast.makeText(context, "Contraseña actualizada.", Toast.LENGTH_LONG).show()
                                oldPass = ""; newPass = ""; newPass2 = ""
                                hasPassword = true
                            } else {
                                Toast.makeText(context, "Contraseña actual incorrecta.", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "No se pudo actualizar: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cambiar contraseña") }
        }
    }
}