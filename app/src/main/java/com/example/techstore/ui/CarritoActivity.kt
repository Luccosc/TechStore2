package com.example.techstore.ui

import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.techstore.data.CarritoManager
import com.example.techstore.data.PedidoRepository
import com.example.techstore.data.UserSession
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class CarritoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TechStoreTheme { CarritoScreen { finish() } } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pedidoRepo = PedidoRepository()
    var mostrarAlerta by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Resumen de Pedido") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (CarritoManager.productosSeleccionados.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("El carrito está vacío") }
            } else {
                LazyColumn(Modifier.weight(1f).padding(16.dp)) {
                    items(CarritoManager.productosSeleccionados) { prod ->
                        Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(prod.nombre, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                Text("${prod.precioCompra} €")
                                IconButton(onClick = { CarritoManager.eliminar(prod) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                            }
                        }
                    }
                }

                Surface(tonalElevation = 8.dp, shadowElevation = 8.dp) {
                    Column(Modifier.padding(20.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total:", style = MaterialTheme.typography.titleLarge)
                            Text("${String.format("%.2f", CarritoManager.obtenerTotal())} €", fontWeight = FontWeight.ExtraBold, color = TechCyan, style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { mostrarAlerta = true }, modifier = Modifier.fillMaxWidth().height(55.dp)) {
                            Text("FINALIZAR COMPRA")
                        }
                    }
                }
            }
        }
    }

    if (mostrarAlerta) {
        AlertDialog(
            onDismissRequest = { mostrarAlerta = false },
            title = { Text("¿Confirmar Pedido?") },
            text = { Text("Vas a realizar la compra de ${CarritoManager.productosSeleccionados.size} productos.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarAlerta = false
                    scope.launch {
                        CarritoManager.productosSeleccionados.forEach {
                            pedidoRepo.realizarCompraRapida(UserSession.dni!!, it.id, it.precioCompra)
                        }
                        Toast.makeText(context, "¡Compra confirmada!", Toast.LENGTH_LONG).show()
                        CarritoManager.vaciar()
                        onBack()
                    }
                }) { Text("SÍ, COMPRAR", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { mostrarAlerta = false }) { Text("CANCELAR") } }
        )
    }
}