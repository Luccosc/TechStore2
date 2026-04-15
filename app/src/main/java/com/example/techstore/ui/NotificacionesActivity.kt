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
import androidx.compose.ui.unit.dp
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

    LaunchedEffect(Unit) { lista = repo.obtenerNotificaciones() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Avisos del Sistema") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp)) {
            items(lista) { notif ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = if(notif.tipo == "ALERTA") Color(0xFFFFF3E0) else Color.White)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, null, tint = if(notif.tipo == "ALERTA") Color.Red else Color.Gray)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(notif.mensaje)
                            Text(notif.fecha, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}