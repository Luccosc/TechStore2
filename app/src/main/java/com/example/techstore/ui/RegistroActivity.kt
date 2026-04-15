package com.example.techstore.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.techstore.data.UserRepository
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class RegistroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                RegistroScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = UserRepository()

    var dni by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var nacionalidad by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") } // <--- Nuevo campo

    Scaffold(
        topBar = { TopAppBar(title = { Text("Registro de Usuario y Cliente") }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(value = dni, onValueChange = { dni = it }, label = { Text("DNI") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
            OutlinedTextField(value = edad, onValueChange = { edad = it }, label = { Text("Edad") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nacionalidad, onValueChange = { nacionalidad = it }, label = { Text("Nacionalidad") }, modifier = Modifier.fillMaxWidth())

            // CAMBIO: Campo obligatorio para ser "Cliente" y poder comprar
            OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección de Envío") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    val e = edad.toIntOrNull() ?: 0
                    if (dni.isNotEmpty() && direccion.isNotEmpty()) {
                        scope.launch {
                            // Ahora pasamos también la dirección
                            if (repo.registrarUsuario(dni, nombre, password, e, telefono, email, nacionalidad, direccion)) {
                                Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                                (context as RegistroActivity).finish()
                            } else {
                                Toast.makeText(context, "Error en el registro", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "El DNI y la Dirección son obligatorios", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(55.dp)
            ) {
                Text("CREAR CUENTA")
            }
        }
    }
}