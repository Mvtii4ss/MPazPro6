
package com.example.mpazpro6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.ui.theme.MPazPro6Theme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mpazpro6.db.BaseDatosHelper
import com.example.mpazpro6.pantallas.PantallaLogin
import android.widget.Toast
import com.example.mpazpro6.pantallas.pantallaRegistro
import com.example.mpazpro6.pantallas.estudiante.PantallaEstudiante
import com.example.mpazpro6.sesion.SesionHelper
import com.example.mpazpro6.pantallas.estudiante.PantallaAsignaturas
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.mpazpro6.pantallas.estudiante.PantallaContenidos
import com.example.mpazpro6.pantallas.estudiante.PantallaActividades
import com.example.mpazpro6.pantallas.estudiante.PantallaPruebaFinal
import com.example.mpazpro6.pantallas.estudiante.PantallaResultados
import com.example.mpazpro6.pantallas.docente.PantallaDocente
import com.example.mpazpro6.pantallas.docente.PantallaAsignarContenidos
import com.example.mpazpro6.pantallas.docente.PantallaConfigurarIntentos
import com.example.mpazpro6.pantallas.docente.PantallaInformes
import com.example.mpazpro6.pantallas.utp.PantallaUTP
import com.example.mpazpro6.pantallas.utp.PantallaRevisarContenidos
import com.example.mpazpro6.pantallas.utp.PantallaAutorizarUnidades
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.ui.text.style.TextAlign


class MainActivity : ComponentActivity() {

    private lateinit var baseDatosHelper : BaseDatosHelper
    private lateinit var sesionHelper: SesionHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        baseDatosHelper = BaseDatosHelper(this)
        baseDatosHelper.writableDatabase
        baseDatosHelper.crearUsuariosDemo()
        sesionHelper = SesionHelper(this)
        enableEdgeToEdge()

        setContent {
            MPazPro6Theme {
                val navController = rememberNavController()


                val usuarioGuardado = sesionHelper.obtenerUsuario()
                val rolGuardado = sesionHelper.obtenerRol()

                val rolReal = if (usuarioGuardado != null) {
                    baseDatosHelper.obtenerRolUsuario(usuarioGuardado)
                } else {
                    null
                }

                val sesionValida =
                    usuarioGuardado != null &&
                            rolGuardado != null &&
                            rolGuardado == rolReal

                if (!sesionValida && usuarioGuardado != null) {
                    sesionHelper.cerrarSesion()
                }

                val destinoInicial = if (sesionValida) {
                    when (rolReal) {
                        "Estudiante" -> "estudiante"
                        "Docente" -> "docente"
                        "UTP" -> "utp"
                        else -> "inicio"
                    }
                } else {
                    "inicio"
                }


                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->


                    NavHost(
                        navController = navController,
                        startDestination = destinoInicial,
                        modifier = Modifier.padding(innerPadding),

                        enterTransition = {
                            fadeIn(animationSpec = tween(350))
                        },

                        exitTransition = {
                            fadeOut(animationSpec = tween(350))
                        },

                        popEnterTransition = {
                            fadeIn(animationSpec = tween(350))
                        },

                        popExitTransition = {
                            fadeOut(animationSpec = tween(350))
                        }
                    ) {


                    composable("inicio"){
                            PantallaInicio(
                                onComenzar = {
                                    navController.navigate("login")
                                }
                            )
                        }


                        composable("login") {
                            PantallaLogin(
                                onVolver = {
                                    navController.popBackStack()
                                },
                                onIrARegistro = {
                                    navController.navigate("registro")
                                },
                                onIniciarSesion = { usuario, contrasena ->
                                    baseDatosHelper.autenticarUsuario(usuario, contrasena)
                                },

                                onAccesoCorrecto = { usuarioIngresado, rol, recordar ->

                                    val destino = when (rol) {
                                        "Estudiante" -> "estudiante"
                                        "Docente" -> "docente"
                                        "UTP" -> "utp"
                                        else -> null
                                    }

                                    if (destino != null) {

                                        if (recordar) {
                                            sesionHelper.guardarSesion(usuarioIngresado, rol)
                                        } else {
                                            sesionHelper.cerrarSesion()
                                        }

                                        navController.navigate(destino) {
                                            popUpTo("login") {
                                                inclusive = true
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                }

                            )
                        }


                        composable("registro") {
                            pantallaRegistro(
                                onVolver = {
                                    navController.popBackStack()
                                },
                                onRegistrar = { usuario, contrasena ->
                                    baseDatosHelper.registrarUsuario(usuario, contrasena)

                                },
                                onRegistroExitoso = {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Cuenta creada correctamente",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    navController.popBackStack()
                                }
                            )
                        }


                        composable("estudiante") {

                            PantallaEstudiante(
                                onAsignaturas = {
                                    navController.navigate("asignaturas")
                                },
                                onActividades = {
                                    navController.navigate("asignaturas?origen=actividades")
                                },
                                onPrueba = {
                                    navController.navigate("asignaturas?origen=prueba")
                                },
                                onResultados = {
                                    navController.navigate("resultados")
                                },
                                onCerrarSesion = {
                                    sesionHelper.cerrarSesion()

                                    navController.navigate("login") {
                                        popUpTo("estudiante") {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(
                            route = "asignaturas?origen={origen}",
                            arguments = listOf(
                                navArgument("origen") {
                                    type = NavType.StringType
                                    defaultValue = "asignaturas"
                                }
                            )
                        ) { entrada ->

                            val origen = entrada.arguments
                                ?.getString("origen") ?: "asignaturas"

                            PantallaAsignaturas(

                                titulo = when (origen) {
                                    "actividades" -> "Mis actividades"
                                    "prueba" -> "Seleccionar prueba final"
                                    else -> "Mis asignaturas"
                                },

                                onSeleccionar = { asignatura ->

                                    val codigo = when (asignatura) {
                                        "Matemática" -> "matematica"
                                        "Lenguaje y Comunicación" -> "lenguaje"
                                        "Ciencias Naturales" -> "ciencias"
                                        else -> "historia"
                                    }

                                    when (origen) {
                                        "actividades" -> {
                                            navController.navigate("actividades/$codigo")
                                        }

                                        "prueba" -> {
                                            navController.navigate("prueba/$codigo")
                                        }

                                        else -> {
                                            navController.navigate("contenidos/$codigo")
                                        }
                                    }
                                },

                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }


                        composable(
                            route = "contenidos/{codigo}",
                            arguments = listOf(
                                navArgument("codigo") {
                                    type = NavType.StringType
                                }
                            )
                        ) { entrada ->

                            val codigo = entrada.arguments
                                ?.getString("codigo") ?: "matematica"

                            val asignatura = when (codigo) {
                                "matematica" -> "Matemática"
                                "lenguaje" -> "Lenguaje y Comunicación"
                                "ciencias" -> "Ciencias Naturales"
                                else -> "Historia, Geografía y Ciencias Sociales"
                            }

                            PantallaContenidos(
                                asignatura = asignatura,
                                onVolver = {
                                    navController.popBackStack()
                                },
                                onActividad = {
                                    navController.navigate("actividades/$codigo")
                                }
                            )
                        }


                        composable("actividades/{codigo}") { entrada ->

                            val codigo = entrada.arguments
                                ?.getString("codigo") ?: "matematica"

                            val asignatura = when (codigo) {
                                "matematica" -> "Matemática"
                                "lenguaje" -> "Lenguaje y Comunicación"
                                "ciencias" -> "Ciencias Naturales"
                                else -> "Historia, Geografía y Ciencias Sociales"
                            }

                            PantallaActividades(
                                asignatura = asignatura,
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }


                        composable("prueba/{codigo}") { entrada ->

                            val codigo = entrada.arguments
                                ?.getString("codigo") ?: "matematica"

                            val asignatura = when (codigo) {
                                "matematica" -> "Matemática"
                                "lenguaje" -> "Lenguaje y Comunicación"
                                "ciencias" -> "Ciencias Naturales"
                                else -> "Historia, Geografía y Ciencias Sociales"
                            }

                            PantallaPruebaFinal(
                                asignatura = asignatura,
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("resultados") {
                            PantallaResultados(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }


                        composable("docente") {
                            PantallaDocente(
                                onAsignarContenidos = {
                                    navController.navigate("asignar_contenidos")
                                },
                                onConfigurarIntentos = {
                                    navController.navigate("configurar_intentos")
                                },
                                onInformes = {
                                    navController.navigate("informes")
                                },
                                onCerrarSesion = {
                                    sesionHelper.cerrarSesion()
                                    navController.navigate("login") {
                                        popUpTo("docente") {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }


                        composable("utp") {

                            PantallaUTP(
                                onRevisarContenidos = {
                                    navController.navigate("revisar_contenidos")
                                },

                                onAutorizarUnidades = {
                                    navController.navigate("autorizar_unidades")
                                },

                                onCerrarSesion = {
                                    sesionHelper.cerrarSesion()

                                    navController.navigate("login") {
                                        popUpTo("utp") {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }


                        composable("asignar_contenidos") {
                            PantallaAsignarContenidos(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("configurar_intentos") {
                            PantallaConfigurarIntentos(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("informes") {
                            PantallaInformes(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }


                        composable("revisar_contenidos") {
                            PantallaRevisarContenidos(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("autorizar_unidades") {
                            PantallaAutorizarUnidades(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }




                    }

                }
            }
        }
    }

    override fun onDestroy() {
        baseDatosHelper.close()
        super.onDestroy()
    }


}

@Composable
fun PantallaInicio(onComenzar: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(72.dp)
                )

                Text(
                    text = "MPAZ PRO 6.º",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "¡Aprender puede ser una aventura!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Explora contenidos educativos de sexto básico, practica con actividades y pon a prueba tus conocimientos.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onComenzar,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Comenzar",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Escuela Escritora Marcela Paz",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

