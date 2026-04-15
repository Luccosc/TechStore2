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
import com.example.techstore.data.ProductoRepository
import com.example.techstore.data.ReparacionRepository
import com.example.techstore.data.UserSession
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class NuevaReparacionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                FormularioReparacion { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioReparacion(onSuccess: () -> Unit) {
    var dni by remember { mutableStateOf(UserSession.dni ?: "") }
    var idProducto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var costeSugerido by remember { mutableStateOf(0.0) }

    val esAdmin = UserSession.rol == "ADMIN"
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val repoRep = ReparacionRepository()
    val repoProd = ProductoRepository()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nueva Reparación") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

            OutlinedTextField(
                value = dni,
                onValueChange = { if (esAdmin) dni = it },
                label = { Text("DNI del Cliente") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = !esAdmin
            )

            OutlinedTextField(
                value = idProducto,
                onValueChange = {
                    idProducto = it
                    val id = it.toIntOrNull()
                    if (id != null) {
                        scope.launch {
                            val precio = repoProd.obtenerPrecioProducto(id)
                            costeSugerido = precio * 0.30
                        }
                    }
                },
                label = { Text("ID del Producto") },
                modifier = Modifier.fillMaxWidth()
            )

            if (costeSugerido > 0) {
                Text("Presupuesto estimado: ${String.format("%.2f", costeSugerido)} €", color = MaterialTheme.colorScheme.primary)
            }

            OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción del problema") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Button(
                onClick = {
                    val id = idProducto.toIntOrNull()
                    if (id != null && dni.isNotEmpty()) {
                        scope.launch {
                            val ok = repoRep.insertarReparacion(dni, id, descripcion, costeSugerido)
                            if (ok) {
                                Toast.makeText(context, "Reparación registrada", Toast.LENGTH_SHORT).show()
                                onSuccess()
                            } else {
                                Toast.makeText(context, "Error al registrar", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear Ticket de Reparación")
            }
        }
    }
}