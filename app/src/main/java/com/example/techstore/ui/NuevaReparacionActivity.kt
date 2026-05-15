package com.example.techstore.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techstore.data.*
import com.example.techstore.model.ProductoModel
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NuevaReparacionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                FormularioReparacionPro { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioReparacionPro(onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repoRep = ReparacionRepository()
    val repoProd = ProductoRepository()

    var productoSeleccionado by remember { mutableStateOf<ProductoModel?>(null) }
    var listaComprados by remember { mutableStateOf(emptyList<ProductoModel>()) }
    var fechaSolicitud by remember { mutableStateOf("Seleccionar fecha") }
    var descripcion by remember { mutableStateOf("") }
    var showSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    LaunchedEffect(Unit) {
        listaComprados = repoProd.obtenerProductosComprados(UserSession.dni ?: "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOLICITAR REPARACIÓN", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onSuccess) { Icon(Icons.Default.Close, null) } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("1. Selecciona tu equipo comprado", style = MaterialTheme.typography.titleMedium)
            Card(
                onClick = { showSheet = true },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Inventory, null, tint = TechCyan)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = productoSeleccionado?.nombre ?: "Toca para ver tus productos",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.ArrowDropDown, null)
                }
            }

            Text("2. ¿Cuándo lo traerás?", style = MaterialTheme.typography.titleMedium)
            OutlinedCard(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, null, tint = TechDeepBlue)
                    Spacer(Modifier.width(12.dp))
                    Text(fechaSolicitud, fontWeight = FontWeight.Medium)
                }
            }

            Text("3. Describe el problema", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                placeholder = { Text("Ej: La pantalla no enciende...") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (productoSeleccionado != null && fechaSolicitud != "Seleccionar fecha") {
                        scope.launch {
                            val costeSugerido = productoSeleccionado!!.precioCompra * 0.30
                            val ok = repoRep.insertarReparacion(
                                UserSession.dni!!,
                                productoSeleccionado!!.id,
                                descripcion,
                                costeSugerido
                            )
                            if (ok) {
                                Toast.makeText(context, "Solicitud enviada al taller", Toast.LENGTH_SHORT).show()
                                onSuccess()
                            }
                        }
                    }
                },
                enabled = productoSeleccionado != null && descripcion.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CREAR TICKET DE TALLER", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            fechaSolicitud = formatter.format(Date(it))
                        }
                        showDatePicker = false
                    }) { Text("ACEPTAR") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        if (showSheet) {
            ModalBottomSheet(onDismissRequest = { showSheet = false }) {
                Column(Modifier.padding(bottom = 32.dp)) {
                    Text("Tus productos adquiridos", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                    if (listaComprados.isEmpty()) {
                        Text("No tienes productos comprados para reparar.", modifier = Modifier.padding(16.dp), color = Color.Gray)
                    }
                    LazyColumn(Modifier.fillMaxWidth()) {
                        items(listaComprados) { prod ->
                            ListItem(
                                headlineContent = { Text(prod.nombre) },
                                supportingContent = { Text("Categoría: ${prod.categoria}") },
                                leadingContent = { Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50)) },
                                modifier = Modifier.clickable {
                                    productoSeleccionado = prod
                                    showSheet = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}