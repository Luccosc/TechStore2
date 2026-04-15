package com.example.techstore.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.techstore.data.EstadisticaRepository
import com.example.techstore.model.EstadisticaModel
import com.example.techstore.ui.theme.TechStoreTheme

class EstadisticasActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                StatsScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(onBack: () -> Unit) {
    val repository = EstadisticaRepository()
    var stats by remember { mutableStateOf(EstadisticaModel()) }

    LaunchedEffect(Unit) {
        stats = repository.obtenerReporte()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumen y Estadísticas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionCard("Inventario", listOf(
                "Productos Activos" to "${stats.productosActivos}",
                "Stock Bajo (Alerta)" to "${stats.stockBajo}"
            ), Color(0xFFE3F2FD))

            SectionCard("Actividad Actual", listOf(
                "Alquileres Activos" to "${stats.alquileresActivos}",
                "Reparaciones en Proceso" to "${stats.reparacionesProceso}"
            ), Color(0xFFF1F8E9))

            SectionCard("Ingresos Totales", listOf(
                "Ventas" to "${String.format("%.2f", stats.ingresosVentas)} €",
                "Alquileres" to "${String.format("%.2f", stats.ingresosAlquiler)} €",
                "Reparaciones" to "${String.format("%.2f", stats.ingresosReparacion)} €"
            ), Color(0xFFFFF3E0))

            val total = stats.ingresosVentas + stats.ingresosAlquiler + stats.ingresosReparacion
            Text(
                "Ingresos Globales: ${String.format("%.2f", total)} €",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun SectionCard(titulo: String, items: List<Pair<String, String>>, bgColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label)
                    Text(value, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    }
}