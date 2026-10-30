
package com.example.mpazpro6.pantallas.estudiante

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.R

@Composable
fun PantallaContenidos(
    asignatura: String,
    onVolver: () -> Unit,
    onActividad: () -> Unit
) {
    val context = LocalContext.current

    val unidad: String
    val objetivo: String
    val explicacion: String
    val ejemplo: String
    val codigoOA: String

    when (asignatura) {
        "Matemática" -> {
            unidad = "Operaciones matemáticas"
            objetivo = "Realizar cálculos con las cuatro operaciones para resolver problemas matemáticos."
            explicacion = "La multiplicación permite sumar una misma cantidad varias veces. La división permite repartir una cantidad en partes iguales."
            ejemplo = "8 × 7 = 56. Si repartimos 56 objetos entre 7 personas, cada una recibe 8."
            codigoOA = "MA06 OA 02"
        }

        "Lenguaje y Comunicación" -> {
            unidad = "Comprensión lectora"
            objetivo = "Comprender textos no literarios, identificar información explícita y realizar inferencias a partir de la lectura."
            explicacion = "La comprensión lectora consiste en identificar información explícita e inferir información a partir de lo que leemos."
            ejemplo = "Si un personaje sale con paraguas y botas, podemos inferir que espera lluvia."
            codigoOA = "LE06 OA 06"
        }

        "Ciencias Naturales" -> {
            unidad = "La fotosíntesis"
            objetivo = "Comprender cómo las plantas realizan la fotosíntesis y qué elementos necesitan para este proceso."
            explicacion = "La fotosíntesis es el proceso mediante el cual las plantas utilizan la energía de la luz solar, agua y dióxido de carbono para fabricar azúcares y liberar oxígeno."
            ejemplo = "Una planta absorbe agua mediante sus raíces y recibe luz solar en sus hojas. Junto al dióxido de carbono, estos elementos permiten realizar la fotosíntesis."
            codigoOA = "CN06 OA 01"
        }

        else -> {
            unidad = "Organización política de Chile"
            objetivo = "Reconocer la organización política y las instituciones del Estado."
            explicacion = "Chile es una república democrática. El Estado se organiza en poderes Ejecutivo, Legislativo y Judicial, que cumplen funciones diferentes."
            ejemplo = "El Poder Legislativo participa en la elaboración de las leyes."
            codigoOA = "HI06 OA 15"
        }
    }

    val imagenAsignatura = when (asignatura) {
        "Matemática" -> R.drawable.matematicas
        "Lenguaje y Comunicación" -> R.drawable.lenguaje
        "Ciencias Naturales" -> R.drawable.ciencias
        else -> R.drawable.historia
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = asignatura,
            style = MaterialTheme.typography.headlineMedium
        )

        // PRESENTACIÓN DE LA UNIDAD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(34.dp)
                )

                Text(
                    text = unidad,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Unidad de aprendizaje · 6.º Básico",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Objetivo de aprendizaje: $codigoOA",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // RECURSO VISUAL
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Recurso educativo",
                    style = MaterialTheme.typography.titleMedium
                )

                Image(
                    painter = painterResource(id = imagenAsignatura),
                    contentDescription = "Recurso educativo de $asignatura",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // OBJETIVO
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "¿Qué aprenderás?",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = objetivo,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // EXPLICACIÓN
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Contenido de la unidad",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = explicacion,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // EJEMPLO
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Text(
                    text = "Ejemplo práctico",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Text(
                    text = ejemplo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // IR A ACTIVIDADES
        Button(
            onClick = onActividad,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Comenzar actividades")
        }

        // COMPARTIR CONTENIDO
        OutlinedButton(
            onClick = {
                val textoCompartir = """
                    MPAZ PRO 6.º

                    Asignatura: $asignatura
                    Unidad: $unidad
                    Objetivo de aprendizaje: $codigoOA

                    $objetivo

                    CONTENIDO
                    $explicacion

                    EJEMPLO
                    $ejemplo
                """.trimIndent()

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, textoCompartir)
                }

                context.startActivity(
                    Intent.createChooser(
                        intent,
                        "Compartir contenido"
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Compartir contenido")
        }

        // VOLVER
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Volver a asignaturas")
        }
    }
}
