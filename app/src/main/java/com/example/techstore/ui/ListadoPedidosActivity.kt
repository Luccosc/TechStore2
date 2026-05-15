package com.example.techstore.ui

import android.content.Intent
import android.net.Uri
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
import androidx.core.content.FileProvider
import com.example.techstore.data.PedidoRepository
import com.example.techstore.data.UserSession
import com.example.techstore.model.PedidoModel
import com.example.techstore.ui.theme.TechStoreTheme
import java.io.File

class ListadoPedidosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                PedidosScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = PedidoRepository()
    val esAdmin = UserSession.rol == "ADMIN"

    var listaTotal by remember { mutableStateOf(emptyList<PedidoModel>()) }
    var textoFiltro by remember { mutableStateOf("") }

    val listaFiltrada = if (textoFiltro.isEmpty()) {
        listaTotal
    } else {
        listaTotal.filter {
            it.cliente.contains(textoFiltro, ignoreCase = true) ||
                    it.id.toString().contains(textoFiltro)
        }
    }

    LaunchedEffect(Unit) {
        listaTotal = repository.obtenerPedidos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HISTORIAL DE PEDIDOS") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    // BOTÓN EXPORTAR (Solo Admin)
                    if (esAdmin && listaFiltrada.isNotEmpty()) {
                        IconButton(onClick = { exportarPedidosACSV(context, listaFiltrada) }) {
                            Icon(Icons.Default.Share, contentDescription = "Exportar", tint = TechCyan)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            if (esAdmin) {
                OutlinedTextField(
                    value = textoFiltro,
                    onValueChange = { textoFiltro = it },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    placeholder = { Text("Filtrar por nombre o ID...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (textoFiltro.isNotEmpty()) {
                            IconButton(onClick = { textoFiltro = "" }) { Icon(Icons.Default.Close, null) }
                        }
                    }
                )
            }

            if (listaFiltrada.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No se han encontrado pedidos")
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    items(listaFiltrada) { pedido ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ReceiptLong, null, tint = TechDeepBlue, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Pedido #${pedido.id}", fontWeight = FontWeight.Bold)
                                        Text(pedido.estado, color = TechCyan, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text("Cliente: ${pedido.cliente}", style = MaterialTheme.typography.bodySmall)
                                    Text("Fecha: ${pedido.fecha}", style = MaterialTheme.typography.bodySmall)
                                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                                    Text("Total: ${pedido.total} €", style = MaterialTheme.typography.titleMedium, color = TechDeepBlue, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
fun exportarPedidosACSV(context: android.content.Context, pedidos: List<PedidoModel>) {
    try {
        val fileName = "Pedidos_TechStore.csv"
        val file = File(context.getExternalFilesDir(null), fileName)

        val csvHeader = "ID_Pedido;Cliente;Fecha;Total;Estado\n"
        val csvData = StringBuilder()
        csvData.append(csvHeader)

        for (p in pedidos) {
            csvData.append("${p.id};${p.cliente};${p.fecha};${p.total};${p.estado}\n")
        }

        file.writeText(csvData.toString())

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Exportación de Pedidos TechStore")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Enviar reporte por..."))

    } catch (e: Exception) {
        Toast.makeText(context, "Error al exportar: ${e.message}", Toast.LENGTH_LONG).show()
    }
}