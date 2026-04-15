package com.example.techstore.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.techstore.data.ProductoRepository
import com.example.techstore.model.ProductoModel
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class BusquedaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                BusquedaScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusquedaScreen() {
    var textoBusqueda by remember { mutableStateOf("") }
    var resultados by remember { mutableStateOf(emptyList<ProductoModel>()) }
    val scope = rememberCoroutineScope()
    val repo = ProductoRepository()

    // Función para repetir la búsqueda y refrescar los resultados
    fun refrescarBusqueda() {
        if (textoBusqueda.isNotEmpty()) {
            scope.launch {
                resultados = repo.buscarProductos(textoBusqueda)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Buscador TechStore") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = {
                    textoBusqueda = it
                    // Buscamos automáticamente mientras el usuario escribe
                    scope.launch {
                        resultados = repo.buscarProductos(it)
                    }
                },
                label = { Text("Buscar por nombre o categoría...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (resultados.isEmpty() && textoBusqueda.isNotEmpty()) {
                Text("No se han encontrado productos.", style = MaterialTheme.typography.bodyMedium)
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(resultados) { producto ->
                    ItemProducto(
                        producto = producto,
                        onCompraExito = { refrescarBusqueda() }
                    )
                }
            }
        }
    }
}