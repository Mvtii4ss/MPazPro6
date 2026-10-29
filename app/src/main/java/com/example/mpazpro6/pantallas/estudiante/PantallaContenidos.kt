package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
            ejemplo = "Ejemplo: 8 × 7 = 56. Si repartimos 56 objetos entre 7 personas, cada una recibe 8."
            codigoOA = "MA06 OA 02"
        }

        "Lenguaje y Comunicación" -> {
            unidad = "Comprensión lectora"
            objetivo = "Comprender textos no literarios, identificar información explícita y realizar inferencias a partir de la lectura."
            explicacion = "La comprensión lectora consiste en identificar información explícita e inferir información a partir de lo que leemos."
            ejemplo = "Ejemplo: si un personaje sale con paraguas y botas, podemos inferir que espera lluvia."
            codigoOA = "LE06 OA 06"
        }

        "Ciencias Naturales" -> {
            unidad = "La fotosíntesis"
            objetivo = "Comprender cómo las plantas realizan la fotosíntesis y qué elementos necesitan para este proceso."
            explicacion = "La fotosíntesis es el proceso mediante el cual las plantas utilizan la energía de la luz solar, agua y dióxido de carbono para fabricar azúcares y liberar oxígeno."
            ejemplo = "Por ejemplo, una planta absorbe agua mediante sus raíces y recibe luz solar en sus hojas. Junto al dióxido de carbono, estos elementos permiten realizar la fotosíntesis."
            codigoOA = "CN06 OA 01"
        }

        else -> {
            unidad = "Organización política de Chile"
            objetivo = "Reconocer la organización política y las instituciones del Estado."
            explicacion = "Chile es una república democrática. El Estado se organiza en poderes Ejecutivo, Legislativo y Judicial, que cumplen funciones diferentes."
            ejemplo = "Ejemplo: el Poder Legislativo participa en la elaboración de las leyes."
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


        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = unidad,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = imagenAsignatura),
                    contentDescription = "Recurso educativo de $asignatura",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(16.dp))



                Text(
                    text = "Objetivo de aprendizaje",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = codigoOA,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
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


        OutlinedButton(
            onClick = {
                val textoCompartir = """
            MPAZ PRO 6.º

            Asignatura: $asignatura
            Unidad: $unidad
            Objetivo: $objetivo

            $explicacion
        """.trimIndent()

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, textoCompartir)
                }

                context.startActivity(
                    Intent.createChooser(intent, "Compartir contenido")
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Compartir contenido")
        }



        OutlinedButton(onClick = onVolver) {
            Text("Volver a asignaturas")
        }
    }
}
