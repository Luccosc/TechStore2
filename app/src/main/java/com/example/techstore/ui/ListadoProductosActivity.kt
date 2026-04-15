package com.example.techstore.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.techstore.data.PedidoRepository
import com.example.techstore.data.ProductoRepository
import com.example.techstore.model.ProductoModel
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class ListadoProductosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                Surface(color = Color(0xFFF8F9FA)) {
                    ProductosScreen(onBack = { finish() })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(onBack: () -> Unit) {
    val repository = ProductoRepository()
    val scope = rememberCoroutineScope()

    var listaProductos by remember { mutableStateOf(emptyList<ProductoModel>()) }
    var cargando by remember { mutableStateOf(true) }

    fun cargarDatos() {
        scope.launch {
            cargando = true
            listaProductos = repository.obtenerProductos()
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarDatos()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CATÁLOGO", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = TechDeepBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TechCyan)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(listaProductos) { producto ->
                    ItemProducto(
                        producto = producto,
                        onCompraExito = { cargarDatos() }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemProducto(producto: ProductoModel, onCompraExito: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val pedidoRepo = PedidoRepository()
    val productoRepo = com.example.techstore.data.ProductoRepository()

    val dniUsuarioLogueado = com.example.techstore.data.UserSession.dni ?: "Invitado"
    val esAdmin = com.example.techstore.data.UserSession.rol == "ADMIN"

    // Estado para mostrar/ocultar la alerta de confirmación
    var mostrarAlerta by remember { mutableStateOf(false) }

    val imageUrl = when {
        producto.nombre.contains("Laptop") -> "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?q=80&w=500"
        producto.nombre.contains("Smartphone") -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?q=80&w=500"
        producto.nombre.contains("Monitor") -> "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?q=80&w=500"
        producto.nombre.contains("Auriculares") -> "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?q=80&w=500"
        else -> "https://images.unsplash.com/photo-1519389950473-47ba0277781c?q=80&w=500"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = producto.nombre,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.padding(12.dp),
                    color = TechDeepBlue.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = producto.categoria.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${String.format("%.2f", producto.precioCompra)} €",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TechCyan,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val colorStock = if (producto.stock > 0) Color(0xFF4CAF50) else Color.Red
                        Surface(modifier = Modifier.size(8.dp), shape = CircleShape, color = colorStock) {}
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Stock: ${producto.stock}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { mostrarAlerta = true }, // ACTIVAR ALERTA
                        enabled = producto.stock > 0,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TechDeepBlue),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("COMPRAR", fontWeight = FontWeight.Bold)
                    }
                }

                if (esAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val ok = productoRepo.añadirStock(producto.id, 10)
                                if (ok) {
                                    Toast.makeText(context, "Stock actualizado: +10 unidades", Toast.LENGTH_SHORT).show()
                                    onCompraExito()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TechCyan)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = TechCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("AÑADIR 10 UNIDADES (ADMIN)", color = TechCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (mostrarAlerta) {
        AlertDialog(
            onDismissRequest = { mostrarAlerta = false },
            title = { Text("Confirmar pedido") },
            text = { Text("¿Estás seguro de que quieres comprar ${producto.nombre}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarAlerta = false
                        scope.launch {
                            val mensaje = pedidoRepo.realizarCompraRapida(
                                dniUsuarioLogueado,
                                producto.id,
                                producto.precioCompra
                            )
                            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                            if (mensaje.contains("éxito") || mensaje.contains("exitosamente")) {
                                onCompraExito()
                            }
                        }
                    }
                ) {
                    Text("SÍ, COMPRAR", fontWeight = FontWeight.Bold, color = TechCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAlerta = false }) {
                    Text("CANCELAR", color = Color.Gray)
                }
            }
        )
    }
}