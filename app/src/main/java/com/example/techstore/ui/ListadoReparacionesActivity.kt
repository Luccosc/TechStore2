package com.example.techstore.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techstore.data.ReparacionRepository
import com.example.techstore.data.UserSession
import com.example.techstore.model.ReparacionModel
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class ListadoReparacionesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                ReparacionesScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReparacionesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = ReparacionRepository()
    val scope = rememberCoroutineScope()

    var lista by remember { mutableStateOf(emptyList<ReparacionModel>()) }
    var cargando by remember { mutableStateOf(true) }

    fun cargarDatos() {
        scope.launch {
            cargando = true
            lista = repository.obtenerReparaciones()
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarDatos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seguimiento de Reparaciones") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val intent = Intent(context, NuevaReparacionActivity::class.java)
                    context.startActivity(intent)
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Reparación", tint = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (cargando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (lista.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay reparaciones registradas.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lista) { reparacion ->
                        ItemReparacion(
                            reparacion = reparacion,
                            onAction = { cargarDatos() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemReparacion(reparacion: ReparacionModel, onAction: () -> Unit) {
    val scope = rememberCoroutineScope()
    val repository = ReparacionRepository()
    val context = LocalContext.current
    val esAdmin = UserSession.rol == "ADMIN"

    val colorEstado = when(reparacion.estado) {
        "PENDIENTE" -> Color(0xFFFF9800)
        "REPARANDO" -> Color(0xFF2196F3)
        "FINALIZADA" -> Color(0xFF4CAF50)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ticket #${reparacion.id}", style = MaterialTheme.typography.labelSmall)

                if (esAdmin) {
                    IconButton(onClick = {
                        scope.launch {
                            val ok = repository.eliminarReparacion(reparacion.id)
                            if (ok) {
                                Toast.makeText(context, "Reparación eliminada", Toast.LENGTH_SHORT).show()
                                onAction()
                            }
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                    }
                }
            }

            Text(reparacion.producto, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Estado: ${reparacion.estado}", color = colorEstado, fontWeight = FontWeight.Bold)
            Text("Cliente: ${reparacion.cliente}", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))
            Text("Problema: ${reparacion.descripcionProblema}", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(12.dp))

            if (esAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (reparacion.estado == "PENDIENTE") {
                        Button(
                            onClick = {
                                scope.launch {
                                    repository.actualizarEstado(reparacion.id, "REPARANDO")
                                    onAction()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                        ) {
                            Text("Reparar", fontSize = 12.sp)
                        }
                    }

                    if (reparacion.estado != "FINALIZADA") {
                        Button(
                            onClick = {
                                scope.launch {
                                    repository.actualizarEstado(reparacion.id, "FINALIZADA")
                                    onAction()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Finalizar", fontSize = 12.sp)
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Días en taller: ${reparacion.diasEnProceso}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${String.format("%.2f", reparacion.coste)} €",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}