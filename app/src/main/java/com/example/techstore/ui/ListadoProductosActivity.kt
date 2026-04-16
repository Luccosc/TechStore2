package com.example.techstore.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.techstore.data.CarritoManager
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
    val context = LocalContext.current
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

    LaunchedEffect(Unit) { cargarDatos() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CATÁLOGO", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
                },
                actions = {
                    BadgedBox(
                        modifier = Modifier.padding(end = 8.dp).clickable { context.startActivity(Intent(context, CarritoActivity::class.java)) },
                        badge = {
                            if (CarritoManager.productosSeleccionados.isNotEmpty()) {
                                Badge(containerColor = Color.Red) { Text(CarritoManager.productosSeleccionados.size.toString()) }
                            }
                        }
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = TechDeepBlue, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        if (cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = TechCyan) }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(listaProductos) { producto ->
                    ItemProducto(producto = producto, onCompraExito = { cargarDatos() })
                }
            }
        }
    }
}

@Composable
fun ItemProducto(producto: ProductoModel, onCompraExito: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val productoRepo = com.example.techstore.data.ProductoRepository()
    val esAdmin = com.example.techstore.data.UserSession.rol == "ADMIN"

    val imageUrl = when {
        producto.nombre.contains("Laptop") -> "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?q=80&w=500"
        producto.nombre.contains("Smartphone") -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?q=80&w=500"
        else -> "https://images.unsplash.com/photo-1519389950473-47ba0277781c?q=80&w=500"
    }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                AsyncImage(model = imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${String.format("%.2f", producto.precioCompra)} €", color = TechCyan, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        CarritoManager.añadir(producto)
                        Toast.makeText(context, "Añadido al carrito", Toast.LENGTH_SHORT).show()
                    },
                    enabled = producto.stock > 0,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechDeepBlue)
                ) {
                    Icon(Icons.Default.AddShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text("AÑADIR AL CARRITO")
                }

                if (esAdmin) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { scope.launch { if (productoRepo.añadirStock(producto.id, 10)) onCompraExito() } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TechCyan)
                    ) {
                        Text("+10 STOCK (ADMIN)", color = TechCyan)
                    }
                }
            }
        }
    }
}