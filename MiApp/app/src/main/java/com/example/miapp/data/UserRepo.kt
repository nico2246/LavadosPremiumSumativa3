package com.example.miapp.data

import androidx.compose.runtime.mutableStateListOf

object UserRepo {
    val registros = mutableStateListOf(
        Usuario(
            nombre = "Juan Pérez",
            correo = "juan@demo.com",
            password = "123456",
            pais = "Chile"
        ),
        Usuario(
            nombre = "María Gómez",
            correo = "maria@demo.com",
            password = "123456",
            pais = "Chile"
        ),
        Usuario(
            nombre = "Test User",
            correo = "test@demo.com",
            password = "123456",
            pais = "Chile"
        ),
        Usuario(
            nombre = "Nicolas",
            correo = "nicolas@demo.com",
            password = "123456",
            pais = "Chile"
        ),
        Usuario(
            nombre = "Test User 2",
            correo = "test2@demo.com",
            password = "123456",
            pais = "Chile"
        )
    )

    fun guardar(
        nombre: String,
        correo: String,
        password: String,
        pais: String
    ): Boolean {
        if (registros.any { it.correo.equals(correo.trim(), true) }) return false

        registros.add(
            Usuario(
                nombre = nombre.trim(),
                correo = correo.trim(),
                password = password,
                pais = pais
            )
        )
        return true
    }

    fun loginOk(email: String, pass: String): Boolean =
        registros.any { it.correo.equals(email.trim(), true) && it.password == pass }

    fun existeCorreo(email: String): Boolean =
        registros.any { it.correo.equals(email.trim(), true) }
}

