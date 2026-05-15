package com.example.techstore.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.techstore.data.AlquilerRepository
import com.example.techstore.data.UserSession
import com.example.techstore.model.AlquilerModel
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class ListadoAlquileresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                AlquileresScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlquileresScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = AlquilerRepository()
    val scope = rememberCoroutineScope()

    var lista by remember { mutableStateOf(emptyList<AlquilerModel>()) }
    var cargando by remember { mutableStateOf(true) }

    fun cargarAlquileres() {
        scope.launch {
            cargando = true
            lista = repository.obtenerAlquileres()
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarAlquileres()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Alquileres") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    context.startActivity(Intent(context, NuevoAlquilerActivity::class.java))
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Alquiler", tint = Color.White)
            }
        }
    ) { padding ->
        if (cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                items(lista) { alquiler ->
                    ItemAlquiler(
                        alquiler = alquiler,
                        onDelete = { cargarAlquileres() }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemAlquiler(alquiler: AlquilerModel, onDelete: () -> Unit) {
    val scope = rememberCoroutineScope()
    val repository = AlquilerRepository()
    val context = LocalContext.current
    val esAdmin = com.example.techstore.data.UserSession.rol == "ADMIN"

    val colorEstado = when(alquiler.estado) {
        "PENDIENTE" -> Color(0xFFFF9800)
        "ACTIVO" -> Color(0xFF4CAF50)
        "RECHAZADO" -> Color(0xFFD32F2F)
        "FINALIZADO" -> Color(0xFF757575)
        else -> Color.Black
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Alquiler #${alquiler.id}", style = MaterialTheme.typography.labelSmall)

                if (esAdmin) {
                    IconButton(onClick = {
                        scope.launch {
                            if (repository.eliminarAlquiler(alquiler.id)) {
                                Toast.makeText(context, "Registro eliminado", Toast.LENGTH_SHORT).show()
                                onDelete()
                            }
                        }
                    }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                    }
                }
            }

            Text(alquiler.producto, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Cliente: ${alquiler.cliente}")

            Surface(
                color = colorEstado.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    text = "ESTADO: ${alquiler.estado}",
                    color = colorEstado,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black
                )
            }

            if (esAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (alquiler.estado == "PENDIENTE") {
                        Button(
                            onClick = {
                                scope.launch {
                                    if(repository.actualizarEstadoAlquiler(alquiler.id, "ACTIVO")) {
                                        onDelete()
                                        NotificacionHelper.mostrarNotificacionSistema(context, "Alquiler Aprobado", "Has activado el alquiler de ${alquiler.producto}")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("APROBAR", fontSize = 10.sp) }

                        Button(
                            onClick = {
                                scope.launch {
                                    if(repository.actualizarEstadoAlquiler(alquiler.id, "RECHAZADO")) {
                                        onDelete()
                                        NotificacionHelper.mostrarNotificacionSistema(context, "Alquiler Rechazado", "Has denegado el alquiler #${alquiler.id}")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("RECHAZAR", fontSize = 10.sp) }
                    }

                    if (alquiler.estado == "ACTIVO") {
                        Button(
                            onClick = {
                                scope.launch {
                                    if(repository.actualizarEstadoAlquiler(alquiler.id, "FINALIZADO")) {
                                        onDelete()
                                        NotificacionHelper.mostrarNotificacionSistema(context, "Alquiler Finalizado", "Se ha cerrado el ticket del producto ${alquiler.producto}")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TechDeepBlue),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("FINALIZAR ALQUILER") }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Días restantes: ${alquiler.diasRestantes}",
                        color = if (alquiler.diasRestantes < 0) Color.Red else Color.Black,
                        fontWeight = FontWeight.Bold)
                    Text("Hasta: ${alquiler.fechaFin}", style = MaterialTheme.typography.bodySmall)
                }
                Text("${alquiler.precio}€ / día", fontWeight = FontWeight.Bold, color = TechCyan)
            }
        }
    }
}