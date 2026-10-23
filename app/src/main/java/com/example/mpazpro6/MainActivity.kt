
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

class MainActivity : ComponentActivity() {

    private lateinit var baseDatosHelper : BaseDatosHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        baseDatosHelper = BaseDatosHelper(this)
        baseDatosHelper.writableDatabase
        baseDatosHelper.crearUsuariosDemo()
        enableEdgeToEdge()

        setContent {
            MPazPro6Theme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = "inicio",
                        modifier = Modifier.padding(innerPadding)
                    ){

                        composable("inicio"){
                            PantallaInicio(
                                onComenzar = {
                                    navController.navigate("login")
                                }
                            )
                        }

                        composable("login"){
                            PantallaLogin(
                                onVolver = {
                                    navController.popBackStack()
                                },
                                onIrARegistro = {
                                    navController.navigate("registro")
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
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(text = "MPAZ PRO 6.º")

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "¡Bienvenido a tu espacio de aprendizaje!")

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onComenzar) {
            Text(text = "Comenzar")
        }
    }
}
