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
import com.example.techstore.data.AlquilerRepository
import com.example.techstore.data.ProductoRepository
import com.example.techstore.data.UserSession
import com.example.techstore.model.ProductoModel
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NuevoAlquilerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                FormularioAlquilerPro { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioAlquilerPro(onSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repoAlq = AlquilerRepository()
    val repoProd = ProductoRepository()

    var productoSeleccionado by remember { mutableStateOf<ProductoModel?>(null) }
    var listaProductos by remember { mutableStateOf(emptyList<ProductoModel>()) }
    var showSheet by remember { mutableStateOf(false) }

    var fechaInicio by remember { mutableStateOf("Seleccionar fecha") }
    var fechaFin by remember { mutableStateOf("Seleccionar fecha") }

    var showDatePickerInicio by remember { mutableStateOf(false) }
    var showDatePickerFin by remember { mutableStateOf(false) }

    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    LaunchedEffect(Unit) {
        listaProductos = repoProd.obtenerProductos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOLICITAR ALQUILER", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onSuccess) { Icon(Icons.Default.Close, null) } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("1. Selecciona el equipo", style = MaterialTheme.typography.titleMedium)
            Card(
                onClick = { showSheet = true },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Devices, null, tint = TechCyan)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(productoSeleccionado?.nombre ?: "Toca para elegir producto", fontWeight = FontWeight.Bold)
                        if (productoSeleccionado != null) Text("Precio: ${productoSeleccionado?.precioAlquiler}€ / día", fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ArrowDropDown, null)
                }
            }

            Text("2. Periodo de alquiler", style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedCard(
                    onClick = { showDatePickerInicio = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Fecha Inicio", fontSize = 10.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(fechaInicio, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedCard(
                    onClick = { showDatePickerFin = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Fecha Fin", fontSize = 10.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(fechaFin, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (productoSeleccionado != null && fechaInicio != "Seleccionar fecha" && fechaFin != "Seleccionar fecha") {
                        scope.launch {
                            val msg = repoAlq.registrarAlquiler(UserSession.dni!!, productoSeleccionado!!.id, fechaInicio, fechaFin)
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            if (msg.contains("exitosamente")) onSuccess()
                        }
                    } else {
                        Toast.makeText(context, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ENVIAR SOLICITUD", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (showDatePickerInicio) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePickerInicio = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            fechaInicio = formatter.format(Date(it))
                        }
                        showDatePickerInicio = false
                    }) { Text("ACEPTAR") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        if (showDatePickerFin) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePickerFin = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            fechaFin = formatter.format(Date(it))
                        }
                        showDatePickerFin = false
                    }) { Text("ACEPTAR") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        if (showSheet) {
            ModalBottomSheet(onDismissRequest = { showSheet = false }) {
                LazyColumn(Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
                    items(listaProductos) { prod ->
                        ListItem(
                            headlineContent = { Text(prod.nombre, fontWeight = FontWeight.Bold) },
                            supportingContent = { Text("${prod.precioAlquiler}€ / día") },
                            modifier = Modifier.clickable { productoSeleccionado = prod; showSheet = false }
                        )
                    }
                }
            }
        }
    }
}