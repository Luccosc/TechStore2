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
    val esAdmin = UserSession.rol == "ADMIN"

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alquiler.estadoReal == "VENCIDO") Color(0xFFFFEBEE) else Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Alquiler #${alquiler.id}", style = MaterialTheme.typography.labelSmall)

                if (esAdmin) {
                    IconButton(onClick = {
                        scope.launch {
                            if (repository.eliminarAlquiler(alquiler.id)) {
                                Toast.makeText(context, "Alquiler eliminado", Toast.LENGTH_SHORT).show()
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

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Días restantes: ${alquiler.diasRestantes}",
                        color = if (alquiler.diasRestantes < 0) Color.Red else Color.Unspecified,
                        fontWeight = FontWeight.Bold)
                    Text("Fin: ${alquiler.fechaFin}", style = MaterialTheme.typography.bodySmall)
                }
                Text("${alquiler.precio}€ / día", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}