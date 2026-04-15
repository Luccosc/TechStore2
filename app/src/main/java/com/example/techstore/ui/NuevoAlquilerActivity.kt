package com.example.techstore.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.techstore.data.AlquilerRepository
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class NuevoAlquilerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                FormularioAlquiler { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioAlquiler(onSuccess: () -> Unit) {
    var dni by remember { mutableStateOf("") }
    var idProducto by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf("2025-05-20") }
    var fechaFin by remember { mutableStateOf("2025-05-25") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val repo = AlquilerRepository()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Registrar Alquiler") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = dni, onValueChange = { dni = it }, label = { Text("DNI del Usuario") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = idProducto, onValueChange = { idProducto = it }, label = { Text("ID del Producto") }, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fechaInicio, onValueChange = { fechaInicio = it }, label = { Text("Inicio (AAAA-MM-DD)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = fechaFin, onValueChange = { fechaFin = it }, label = { Text("Fin (AAAA-MM-DD)") }, modifier = Modifier.weight(1f))
            }

            Button(
                onClick = {
                    val id = idProducto.toIntOrNull()
                    if (id != null && dni.isNotEmpty()) {
                        scope.launch {
                            val mensaje = repo.registrarAlquiler(dni, id, fechaInicio, fechaFin)
                            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                            if (mensaje.contains("exitosamente")) onSuccess()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar Alquiler")
            }
        }
    }
}