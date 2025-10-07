package com.example.miapp.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.miapp.R
import com.example.miapp.components.SimpleTopBar


@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { SimpleTopBar(title = "Acerca de", showBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {


            Image(
                painter = painterResource(id = R.drawable.premium),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                "Nuestra historia",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Lavados Premium nació con una idea simple: devolverle el brillo a tu vehículo " +
                        "sin que pierdas tu tiempo. Empezamos como un pequeño taller familiar y, gracias a la " +
                        "confianza de nuestros clientes, hoy ofrecemos un servicio eficiente, responsable y " +
                        "con estándares profesionales."
            )

            Divider()

            Text(
                "Misión",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Entregar una experiencia de limpieza automotriz de alta calidad, con atención cercana, " +
                        "productos responsables con el medio ambiente y procesos que cuidan cada detalle."
            )

            Text(
                "Visión",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Ser la marca de referencia en servicios de lavado y detailing, " +
                        "innovando en soluciones cómodas, sustentables y confiables."
            )

            Divider()

            Text(
                "Nuestros valores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            ValueItem("Calidad en cada detalle")
            ValueItem("Confianza y transparencia")
            ValueItem("Respeto por tu tiempo")
            ValueItem("Sustentabilidad y uso eficiente del agua")
            ValueItem("Atención cercana y personalizada")

            Spacer(Modifier.height(8.dp))

            Text(
                "Gracias por confiar en nosotros. ¡Tu auto, como nuevo! 🚗✨",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ValueItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}