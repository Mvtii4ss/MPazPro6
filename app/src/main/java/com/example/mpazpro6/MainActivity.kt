package com.example.mpazpro6

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mpazpro6.componentes.PanelPerfil
import com.example.mpazpro6.componentes.AccionPanel
import com.example.mpazpro6.componentes.MenuAsignatura
import com.example.mpazpro6.componentes.ConfiguracionApp
import com.example.mpazpro6.componentes.EncabezadoPerfil
import com.example.mpazpro6.pantallas.PantallaLogin
import com.example.mpazpro6.pantallas.pantallaRegistro
import com.example.mpazpro6.pantallas.estudiante.PantallaAsignaturas
import com.example.mpazpro6.pantallas.estudiante.PantallaContenidos
import com.example.mpazpro6.pantallas.estudiante.PantallaActividades
import com.example.mpazpro6.pantallas.estudiante.PantallaPruebaFinal
import com.example.mpazpro6.pantallas.estudiante.PantallaResultados
import com.example.mpazpro6.pantallas.docente.PantallaPruebasDocente
import com.example.mpazpro6.pantallas.docente.CrearContenidoNuevo
import com.example.mpazpro6.pantallas.docente.ConfigurarIntentosNuevo
import com.example.mpazpro6.pantallas.docente.InformesDocenteNuevo
import com.example.mpazpro6.pantallas.utp.PantallaGestionContenidos
import com.example.mpazpro6.ui.theme.MPazPro6Theme
import com.example.mpazpro6.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val preferencias = remember {
                getSharedPreferences(
                    "apariencia_mpaz",
                    MODE_PRIVATE
                )
            }

            var tema by remember {
                mutableStateOf(
                    preferencias.getString(
                        "tema",
                        "SISTEMA"
                    ) ?: "SISTEMA"
                )
            }

            val oscuro = when (tema) {
                "OSCURO" -> true
                "CLARO" -> false
                else -> isSystemInDarkTheme()
            }

            MPazPro6Theme(
                darkTheme = oscuro,
                dynamicColor = false
            ) {

                val auth: AuthViewModel = viewModel()
                val rol = auth.rol

                if (auth.restaurando) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(16.dp)
                        ) {

                            Icon(
                                Icons.Filled.School,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                "MPAZ PRO 6.º",
                                style =
                                    MaterialTheme.typography.headlineSmall
                            )

                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp)
                            )

                            Text(
                                "Preparando tu sesión...",
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                } else key(rol) {

                    val navController =
                        rememberNavController()

                    val destinoInicial = when (rol) {
                        "ESTUDIANTE" -> "estudiante"
                        "DOCENTE" -> "docente"
                        "UTP" -> "utp"
                        else -> "inicio"
                    }

                    val entradaActual by navController
                        .currentBackStackEntryAsState()

                    val rutaActual =
                        entradaActual?.destination?.route
                            ?: destinoInicial

                    val enResultados =
                        rutaActual.startsWith("resultados")

                    val interiorEstudiante =
                        rol == "ESTUDIANTE" && (
                                rutaActual.startsWith("materia/") ||
                                        rutaActual.startsWith("contenidos/") ||
                                        rutaActual.startsWith("detalle_contenido/") ||
                                        rutaActual.startsWith("actividades/") ||
                                        rutaActual.startsWith("prueba/") ||
                                        enResultados
                                )

                    val interiorDocente =
                        rol == "DOCENTE" &&
                                rutaActual in listOf(
                            "asignar_contenidos",
                            "configurar_intentos",
                            "informes",
                            "pruebas_docente"
                        )

                    val mostrarPestanas =
                        rol != null && (
                                interiorEstudiante ||
                                        interiorDocente ||
                                        rutaActual == destinoInicial ||
                                        rutaActual == "configuracion"
                                )

                    fun abrirPestana(ruta: String) {

                        if (ruta == rutaActual) return

                        if (ruta == destinoInicial) {

                            navController.popBackStack(
                                destinoInicial,
                                false
                            )

                        } else {

                            navController.navigate(ruta) {

                                popUpTo(destinoInicial) {
                                    inclusive = false
                                }

                                launchSingleTop = true
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),

                        // ENCABEZADO SUPERIOR

                        topBar = {

                            if (
                                rol == "ESTUDIANTE" && (
                                        rutaActual.startsWith("contenidos/") ||
                                                rutaActual.startsWith("detalle_contenido/") ||
                                                rutaActual.startsWith("actividades/") ||
                                                (
                                                        enResultados &&
                                                                rutaActual != "resultados"
                                                        )
                                        )
                            ) {

                                Surface(
                                    color = MaterialTheme.colorScheme.surface
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .statusBarsPadding()
                                            .padding(8.dp),
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        IconButton(
                                            onClick = {
                                                navController.popBackStack()
                                            }
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Volver"
                                            )
                                        }

                                        Text(
                                            text = when {

                                                enResultados ->
                                                    "Mis resultados"

                                                rutaActual.startsWith(
                                                    "actividades/"
                                                ) ->
                                                    "Actividades"

                                                rutaActual.startsWith(
                                                    "detalle_contenido/"
                                                ) ->
                                                    "Detalle del contenido"

                                                else -> "Contenidos"
                                            },
                                            style =
                                                MaterialTheme.typography.titleLarge
                                        )
                                    }
                                }

                            } else if (
                                mostrarPestanas &&
                                (
                                        !interiorEstudiante ||
                                                rutaActual == "resultados"
                                        )
                            ) {

                                EncabezadoPerfil(

                                    titulo = when (rutaActual) {

                                        "configuracion" ->
                                            "Configuración"

                                        "resultados" ->
                                            "Mis resultados"

                                        "informes" ->
                                            "Informes pedagógicos"

                                        "pruebas_docente" ->
                                            "Pruebas finales"

                                        "utp" ->
                                            "Gestión de contenidos"

                                        else ->
                                            "MPAZ PRO 6.º"
                                    },

                                    subtitulo =
                                        if (
                                            rutaActual == destinoInicial
                                        ) {

                                            when (rol) {

                                                "ESTUDIANTE" ->
                                                    "Tu espacio de aprendizaje"

                                                "DOCENTE" ->
                                                    "Panel de Docente"

                                                else ->
                                                    "Panel de UTP"
                                            }

                                        } else {
                                            null
                                        },

                                    usuario = auth.usuario.orEmpty(),

                                    rol = when (rol) {

                                        "ESTUDIANTE" -> "Estudiante"

                                        "DOCENTE" -> "Docente"

                                        else -> "UTP"
                                    },

                                    onCerrarSesion = {
                                        auth.cerrarSesion()
                                    }
                                )
                            }
                        },

                        // BARRA INFERIOR

                        bottomBar = {

                            if (mostrarPestanas) {

                                NavigationBar {

                                    NavigationBarItem(

                                        selected =
                                            rutaActual == destinoInicial ||
                                                    (
                                                            interiorEstudiante &&
                                                                    !enResultados
                                                            ) ||
                                                    (
                                                            interiorDocente &&
                                                                    rutaActual != "informes"
                                                            ),

                                        onClick = {
                                            abrirPestana(destinoInicial)
                                        },

                                        icon = {
                                            Icon(
                                                Icons.Filled.Home,
                                                contentDescription = null
                                            )
                                        },

                                        label = {
                                            Text("Inicio")
                                        }
                                    )

                                    if (rol == "ESTUDIANTE") {

                                        NavigationBarItem(

                                            selected = enResultados,

                                            onClick = {
                                                abrirPestana("resultados")
                                            },

                                            icon = {
                                                Icon(
                                                    Icons.Filled.Assessment,
                                                    contentDescription = null
                                                )
                                            },

                                            label = {
                                                Text("Resultados")
                                            }
                                        )
                                    }

                                    if (rol == "DOCENTE") {

                                        NavigationBarItem(

                                            selected =
                                                rutaActual == "informes",

                                            onClick = {
                                                abrirPestana("informes")
                                            },

                                            icon = {
                                                Icon(
                                                    Icons.Filled.Assessment,
                                                    contentDescription = null
                                                )
                                            },

                                            label = {
                                                Text("Informes")
                                            }
                                        )
                                    }

                                    NavigationBarItem(

                                        selected =
                                            rutaActual == "configuracion",

                                        onClick = {
                                            abrirPestana("configuracion")
                                        },

                                        icon = {
                                            Icon(
                                                Icons.Filled.Settings,
                                                contentDescription = null
                                            )
                                        },

                                        label = {
                                            Text("Configuración")
                                        }
                                    )
                                }
                            }
                        }

                    ) { innerPadding ->

                        NavHost(

                            navController = navController,

                            startDestination = destinoInicial,

                            modifier = Modifier
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding),

                            enterTransition = {
                                fadeIn(tween(250))
                            },

                            exitTransition = {
                                fadeOut(tween(250))
                            },

                            popEnterTransition = {
                                fadeIn(tween(250))
                            },

                            popExitTransition = {
                                fadeOut(tween(250))
                            }

                        ) {

                            // CONFIGURACIÓN COMPARTIDA

                            if (rol != null) {

                                composable("configuracion") {

                                    ConfiguracionApp(
                                        tema,
                                        { nuevo ->

                                            tema = nuevo

                                            preferencias.edit()
                                                .putString("tema", nuevo)
                                                .apply()
                                        }
                                    )
                                }
                            }

                            when (rol) {

                                // AUTENTICACIÓN

                                null -> {

                                    composable("inicio") {

                                        PantallaInicio(
                                            onComenzar = {
                                                navController.navigate(
                                                    "login"
                                                )
                                            }
                                        )
                                    }

                                    composable("login") {

                                        PantallaLogin(

                                            onVolver = {
                                                navController.popBackStack()
                                            },

                                            onIrARegistro = {
                                                navController.navigate(
                                                    "registro"
                                                )
                                            },

                                            onIniciarSesion = {
                                                    usuario, clave, recordar ->

                                                auth.iniciarSesion(
                                                    usuario,
                                                    clave,
                                                    recordar
                                                )
                                            }
                                        )
                                    }

                                    composable("registro") {

                                        pantallaRegistro(

                                            onVolver = {
                                                navController.popBackStack()
                                            },

                                            onRegistrar = {
                                                    usuario, clave ->

                                                auth.registrar(
                                                    usuario,
                                                    clave
                                                )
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
                                }

                                // PERFIL ESTUDIANTE

                                "ESTUDIANTE" -> {

                                    composable("estudiante") {

                                        PanelPerfil(

                                            usuario =
                                                auth.usuario.orEmpty(),

                                            rol = "Estudiante",

                                            acciones = listOf(

                                                AccionPanel(
                                                    "Matemática",
                                                    Icons.Filled.Calculate,
                                                    Color(0xFF183C59),
                                                    Color(0xFF8AC9FF)
                                                ) {
                                                    navController.navigate(
                                                        "materia/matematica"
                                                    )
                                                },

                                                AccionPanel(
                                                    "Lenguaje",
                                                    Icons.AutoMirrored.Filled.MenuBook,
                                                    Color(0xFF392A4D),
                                                    Color(0xFFD4A7FF)
                                                ) {
                                                    navController.navigate(
                                                        "materia/lenguaje"
                                                    )
                                                },

                                                AccionPanel(
                                                    "Ciencias",
                                                    Icons.Filled.Science,
                                                    Color(0xFF1C4338),
                                                    Color(0xFF85E0B3)
                                                ) {
                                                    navController.navigate(
                                                        "materia/ciencias"
                                                    )
                                                },

                                                AccionPanel(
                                                    "Historia",
                                                    Icons.Filled.Public,
                                                    Color(0xFF4A3524),
                                                    Color(0xFFF7C18C)
                                                ) {
                                                    navController.navigate(
                                                        "materia/historia"
                                                    )
                                                }
                                            )
                                        )
                                    }

                                    // MENÚ DE ASIGNATURA

                                    composable(
                                        "materia/{codigo}"
                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        val nombre =
                                            nombreMateria(codigo)

                                        MenuAsignatura(

                                            nombre,

                                            {
                                                navController.navigate(
                                                    "contenidos/$codigo"
                                                )
                                            },

                                            {
                                                navController.navigate(
                                                    "actividades/$codigo"
                                                )
                                            },

                                            {
                                                navController.navigate(
                                                    "prueba/$codigo"
                                                )
                                            },

                                            {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // SELECTOR DE ASIGNATURAS

                                    composable(

                                        route =
                                            "asignaturas?origen={origen}",

                                        arguments = listOf(

                                            navArgument("origen") {

                                                type = NavType.StringType

                                                defaultValue = "asignaturas"
                                            }
                                        )

                                    ) { entrada ->

                                        val origen = entrada.arguments
                                            ?.getString("origen")
                                            ?: "asignaturas"

                                        PantallaAsignaturas(

                                            titulo = when (origen) {

                                                "actividades" ->
                                                    "Mis actividades"

                                                "prueba" ->
                                                    "Seleccionar prueba final"

                                                else ->
                                                    "Mis asignaturas"
                                            },

                                            onSeleccionar = { asignatura ->

                                                val codigo =
                                                    codigoMateria(asignatura)

                                                when (origen) {

                                                    "actividades" -> {

                                                        navController.navigate(
                                                            "actividades/$codigo"
                                                        )
                                                    }

                                                    "prueba" -> {

                                                        navController.navigate(
                                                            "prueba/$codigo"
                                                        )
                                                    }

                                                    else -> {

                                                        navController.navigate(
                                                            "contenidos/$codigo"
                                                        )
                                                    }
                                                }
                                            },

                                            onVolver = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // LISTADO DE CONTENIDOS

                                    composable(

                                        route = "contenidos/{codigo}",

                                        arguments = listOf(

                                            navArgument("codigo") {
                                                type = NavType.StringType
                                            }
                                        )

                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaContenidos(

                                            asignatura =
                                                nombreMateria(codigo),

                                            onSeleccionar = { id ->

                                                navController.navigate(
                                                    "detalle_contenido/$codigo/$id"
                                                )
                                            },

                                            onActividad = {

                                                navController.navigate(
                                                    "actividades/$codigo"
                                                )
                                            }
                                        )
                                    }

                                    // DETALLE DEL CONTENIDO

                                    composable(

                                        route =
                                            "detalle_contenido/{codigo}/{id}",

                                        arguments = listOf(

                                            navArgument("id") {
                                                type = NavType.LongType
                                            }
                                        )

                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaContenidos(

                                            asignatura =
                                                nombreMateria(codigo),

                                            contenidoId =
                                                entrada.arguments?.getLong("id"),

                                            onActividad = {

                                                navController.navigate(
                                                    "actividades/$codigo"
                                                )
                                            }
                                        )
                                    }

                                    // LISTADO DE ACTIVIDADES

                                    composable(
                                        "actividades/{codigo}"
                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaActividades(

                                            asignatura =
                                                nombreMateria(codigo),

                                            onSeleccionar = { id ->

                                                navController.navigate(
                                                    "actividades/$codigo/$id"
                                                )
                                            }
                                        )
                                    }

                                    // DETALLE DE ACTIVIDAD

                                    composable(

                                        route = "actividades/{codigo}/{id}",

                                        arguments = listOf(

                                            navArgument("id") {
                                                type = NavType.LongType
                                            }
                                        )

                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaActividades(

                                            asignatura =
                                                nombreMateria(codigo),

                                            contenidoId =
                                                entrada.arguments?.getLong("id"),

                                            onResultados = { id ->

                                                navController.navigate(
                                                    "resultados"
                                                ) {

                                                    popUpTo(destinoInicial) {
                                                        inclusive = false
                                                    }
                                                }

                                                navController.navigate(
                                                    "resultados/$codigo"
                                                )

                                                navController.navigate(
                                                    "resultados/$codigo/$id"
                                                )
                                            }
                                        )
                                    }

                                    // PRUEBAS FINALES CON BACKEND

                                    composable(
                                        "prueba/{codigo}"
                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaPruebaFinal(

                                            asignatura =
                                                nombreMateria(codigo),

                                            onVolver = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // RESULTADOS: ASIGNATURAS

                                    composable("resultados") {

                                        PantallaResultados(

                                            onAsignatura = { nombre ->

                                                navController.navigate(
                                                    "resultados/${codigoMateria(nombre)}"
                                                )
                                            }
                                        )
                                    }

                                    // RESULTADOS: ACTIVIDADES Y PRUEBAS

                                    composable(
                                        "resultados/{codigo}"
                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaResultados(

                                            asignatura =
                                                nombreMateria(codigo),

                                            onActividad = { id ->

                                                navController.navigate(
                                                    "resultados/$codigo/$id"
                                                )
                                            }
                                        )
                                    }

                                    // HISTORIAL DE INTENTOS

                                    composable(

                                        route = "resultados/{codigo}/{id}",

                                        arguments = listOf(

                                            navArgument("id") {
                                                type = NavType.LongType
                                            }
                                        )

                                    ) { entrada ->

                                        val codigo = entrada.arguments
                                            ?.getString("codigo")
                                            ?: "matematica"

                                        PantallaResultados(

                                            asignatura =
                                                nombreMateria(codigo),

                                            resultadoId =
                                                entrada.arguments?.getLong("id")
                                        )
                                    }
                                }

                                // PERFIL DOCENTE

                                "DOCENTE" -> {

                                    composable("docente") {

                                        PanelPerfil(

                                            usuario =
                                                auth.usuario.orEmpty(),

                                            rol = "Docente",

                                            acciones = listOf(

                                                AccionPanel(
                                                    "Crear contenido",
                                                    Icons.Filled.Add,
                                                    Color(0xFF183C59),
                                                    Color(0xFF8AC9FF)
                                                ) {
                                                    navController.navigate(
                                                        "asignar_contenidos"
                                                    )
                                                },

                                                AccionPanel(
                                                    "Configurar intentos",
                                                    Icons.Filled.Tune,
                                                    Color(0xFF392A4D),
                                                    Color(0xFFD4A7FF)
                                                ) {
                                                    navController.navigate(
                                                        "configurar_intentos"
                                                    )
                                                },

                                                AccionPanel(
                                                    "Pruebas finales",
                                                    Icons.Filled.Assessment,
                                                    Color(0xFF1C4338),
                                                    Color(0xFF85E0B3)
                                                ) {
                                                    navController.navigate(
                                                        "pruebas_docente"
                                                    )
                                                }
                                            )
                                        )
                                    }

                                    // CREACIÓN DE CONTENIDOS

                                    composable("asignar_contenidos") {

                                        CrearContenidoNuevo(

                                            onVolver = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // CONFIGURACIÓN DE INTENTOS

                                    composable("configurar_intentos") {

                                        ConfigurarIntentosNuevo(

                                            onVolver = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // GESTIÓN DE PRUEBAS FINALES

                                    composable("pruebas_docente") {

                                        PantallaPruebasDocente(

                                            onVolver = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // INFORMES INTEGRADOS

                                    composable("informes") {

                                        InformesDocenteNuevo()
                                    }
                                }

                                // PERFIL UTP

                                "UTP" -> {

                                    composable("utp") {

                                        PantallaGestionContenidos()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// NUEVA PANTALLA DE BIENVENIDA

@Composable
fun PantallaInicio(
    onComenzar: () -> Unit
) {

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp)
    ) {

        val altura = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = altura),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {

                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Filled.School,
                        contentDescription = null,
                        modifier = Modifier.size(66.dp),
                        tint =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "MPAZ PRO 6.º",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Tu espacio de aprendizaje",
                style = MaterialTheme.typography.titleMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "¡Aprender puede ser una aventura!",
                        style =
                            MaterialTheme.typography.headlineSmall,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        "Explora, practica y descubre todo lo que puedes aprender.",
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                TarjetaBienvenida(
                    titulo = "Aprende",
                    icono = Icons.AutoMirrored.Filled.MenuBook,
                    fondo = Color(0xFF183C59),
                    acento = Color(0xFF8AC9FF),
                    modifier = Modifier.weight(1f)
                )

                TarjetaBienvenida(
                    titulo = "Practica",
                    icono = Icons.Filled.Edit,
                    fondo = Color(0xFF392A4D),
                    acento = Color(0xFFD4A7FF),
                    modifier = Modifier.weight(1f)
                )

                TarjetaBienvenida(
                    titulo = "Avanza",
                    icono = Icons.Filled.Assessment,
                    fondo = Color(0xFF1C4338),
                    acento = Color(0xFF85E0B3),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = onComenzar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    "Comenzar",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.width(12.dp))

                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Educación digital · 6.º Básico",
                style = MaterialTheme.typography.labelMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TarjetaBienvenida(
    titulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    fondo: Color,
    acento: Color,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = fondo
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = 6.dp,
                vertical = 18.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = acento,
                modifier = Modifier.size(28.dp)
            )

            Text(
                titulo,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

// CONVERSIÓN DE CÓDIGOS DE ASIGNATURAS

private fun nombreMateria(codigo: String) = when (codigo) {

    "matematica" -> "Matemática"

    "lenguaje" -> "Lenguaje y Comunicación"

    "ciencias" -> "Ciencias Naturales"

    else -> "Historia, Geografía y Ciencias Sociales"
}

private fun codigoMateria(nombre: String) = when (nombre) {

    "Matemática" -> "matematica"

    "Lenguaje y Comunicación" -> "lenguaje"

    "Ciencias Naturales" -> "ciencias"

    else -> "historia"
}