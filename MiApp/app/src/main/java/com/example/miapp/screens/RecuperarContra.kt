package com.example.miapp.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.miapp.components.SimpleTopBar
import com.example.miapp.di.LocalRepos
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onGoToLoginWithEmail: (String) -> Unit = {}, // navega al Login y prellena el correo
    onGoRegister: () -> Unit = {}                // navega al Registro
) {
    var email by remember { mutableStateOf("") }
    val context = LocalContext.current
    val repos = LocalRepos.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { SimpleTopBar(title = "Recuperar acceso", showBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val mail = email.trim()
                    if (mail.isEmpty()) {
                        Toast.makeText(context, "Ingresa tu correo.", Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    scope.launch {
                        val exists = repos.user.findByEmail(mail) != null
                        if (exists) {
                            Toast.makeText(
                                context,
                                "Correo verificado. Puedes iniciar sesión con este correo.",
                                Toast.LENGTH_LONG
                            ).show()
                            onGoToLoginWithEmail(mail)
                        } else {
                            Toast.makeText(
                                context,
                                "No existe una cuenta con ese correo. Crea una nueva.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Verificar correo")
            }

            OutlinedButton(
                onClick = onGoRegister,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear cuenta")
            }
        }
    }
}

