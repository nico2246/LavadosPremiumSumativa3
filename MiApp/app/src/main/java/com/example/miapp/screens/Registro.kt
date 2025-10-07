package com.example.miapp.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.miapp.components.SimpleTopBar
import com.example.miapp.di.LocalRepos
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val repos = LocalRepos.current
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }

    val paises = listOf("Chile", "Argentina", "Perú", "México")
    var pais by remember { mutableStateOf(paises.first()) }
    var paisMenu by remember { mutableStateOf(false) }

    Scaffold(topBar = { SimpleTopBar("Registro", showBack = true, onBack = onBack) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Formulario de Registro", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre completo") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            OutlinedTextField(value = correo, onValueChange = { correo = it },
                label = { Text("Correo electrónico") }, singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Contraseña") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmar, onValueChange = { confirmar = it },
                label = { Text("Confirmar contraseña") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )

            // País
            Box {
                OutlinedTextField(
                    value = pais, onValueChange = {}, readOnly = true, label = { Text("País") },
                    modifier = Modifier.fillMaxWidth().clickable { paisMenu = true }
                )
                DropdownMenu(expanded = paisMenu, onDismissRequest = { paisMenu = false }) {
                    paises.forEach { opcion ->
                        DropdownMenuItem(text = { Text(opcion) }, onClick = { pais = opcion; paisMenu = false })
                    }
                }
            }

            Text("Leer términos y condiciones",
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.clickable { uri.openUri("https://www.example.com/terminos") }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val mail = correo.trim()
                        val pass = password
                        val pass2 = confirmar

                        fun isValidEmail(s: String): Boolean =
                            android.util.Patterns.EMAIL_ADDRESS.matcher(s).matches()

                        when {
                            nombre.isBlank() || mail.isBlank() || pass.isBlank() || pass2.isBlank() ->
                                Toast.makeText(context, "Completa todos los campos.", Toast.LENGTH_LONG).show()

                            !isValidEmail(mail) ->
                                Toast.makeText(context, "Correo inválido (ej: nombre@dominio.com).", Toast.LENGTH_LONG).show()

                            pass.length < 8 ->
                                Toast.makeText(context, "La contraseña debe tener al menos 8 caracteres.", Toast.LENGTH_LONG).show()

                            pass != pass2 ->
                                Toast.makeText(context, "Las contraseñas no coinciden.", Toast.LENGTH_LONG).show()

                            else -> {
                                scope.launch {
                                    try {
                                        val exists = repos.user.findByEmail(mail) != null
                                        if (exists) {
                                            Toast.makeText(context, "El correo ya existe.", Toast.LENGTH_LONG).show()
                                            return@launch
                                        }
                                        repos.user.register(nombre.trim(), mail, pass)
                                        Toast.makeText(context, "Registro OK.", Toast.LENGTH_LONG).show()
                                        onBack()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "No se pudo registrar: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Registrarme") }

                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Cancelar") }
            }
        }
    }
}