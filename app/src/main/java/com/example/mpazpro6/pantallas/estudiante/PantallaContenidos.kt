package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun PantallaContenidos(
    asignatura: String,
    onVolver: () -> Unit,
    onActividad: () -> Unit
) {

    val unidad: String
    val objetivo: String
    val explicacion: String
    val ejemplo: String

    when (asignatura) {

        "Matemática" -> {
            unidad = "Operaciones matemáticas"
            objetivo = "Resolver problemas utilizando operaciones matemáticas."
            explicacion = "La multiplicación permite sumar una misma cantidad varias veces. La división permite repartir una cantidad en partes iguales."
            ejemplo = "Ejemplo: 8 × 7 = 56. Si repartimos 56 objetos entre 7 personas, cada una recibe 8."
        }

        "Lenguaje y Comunicación" -> {
            unidad = "Comprensión lectora"
            objetivo = "Comprender e interpretar información de textos."
            explicacion = "La comprensión lectora consiste en identificar información explícita e inferir información a partir de lo que leemos."
            ejemplo = "Ejemplo: si un personaje sale con paraguas y botas, podemos inferir que espera lluvia."
        }

        "Ciencias Naturales" -> {
            unidad = "El cuerpo humano"
            objetivo = "Comprender el funcionamiento de los sistemas del cuerpo humano."
            explicacion = "El sistema circulatorio transporta la sangre por el cuerpo. El corazón impulsa la sangre a través de los vasos sanguíneos."
            ejemplo = "Ejemplo: cuando realizamos ejercicio, el corazón late más rápido para transportar sangre hacia los músculos."
        }

        else -> {
            unidad = "Organización política de Chile"
            objetivo = "Reconocer la organización política y las instituciones del Estado."
            explicacion = "Chile es una república democrática. El Estado se organiza en poderes Ejecutivo, Legislativo y Judicial, que cumplen funciones diferentes."
            ejemplo = "Ejemplo: el Poder Legislativo participa en la elaboración de las leyes."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {


        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = unidad,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Objetivo de aprendizaje",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(objetivo)

                HorizontalDivider()

                Text(
                    text = "Contenido",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(explicacion)

                HorizontalDivider()

                Text(
                    text = "Ejemplo",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(ejemplo)
            }
        }


        Button(
            onClick = onActividad,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ir a actividades")
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver a asignaturas")
        }
    }
}
