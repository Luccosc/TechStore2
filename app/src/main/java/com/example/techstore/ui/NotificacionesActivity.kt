package com.example.techstore.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techstore.data.NotificacionRepository
import com.example.techstore.model.NotificacionModel
import com.example.techstore.ui.theme.TechStoreTheme

class NotificacionesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                NotificacionesScreen { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionesScreen(onBack: () -> Unit) {
    val repo = NotificacionRepository()
    var lista by remember { mutableStateOf(emptyList<NotificacionModel>()) }
    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        lista = repo.obtenerNotificaciones()
        cargando = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buzón de Notificaciones", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = TechCyan)
            } else if (lista.isEmpty()) {
                Text("No tienes notificaciones nuevas", modifier = Modifier.align(Alignment.Center), color = Color.Gray)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(lista) { notif ->
                        ItemNotificacion(notif)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemNotificacion(notif: NotificacionModel) {
    val colorIcono = when(notif.tipo) {
        "ALERTA" -> Color.Red
        "EXITO" -> Color(0xFF4CAF50)
        else -> TechCyan
    }

    val icono = when(notif.tipo) {
        "ALERTA" -> Icons.Default.Warning
        "EXITO" -> Icons.Default.CheckCircle
        else -> Icons.Default.Notifications
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if(notif.tipo == "ALERTA") Color(0xFFFFF3E0) else Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = colorIcono.copy(alpha = 0.1f),
                shape = androidx.compose.foundation.shape.CircleShape
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.padding(8.dp).size(24.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    text = notif.mensaje,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp
                )
                Text(
                    text = notif.fecha,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}