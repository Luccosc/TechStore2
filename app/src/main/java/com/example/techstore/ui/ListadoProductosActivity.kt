package com.example.techstore.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.techstore.R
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

    val esStockBajo = producto.stock <= producto.stock_minimo && producto.stock > 0
    val esAgotado = producto.stock <= 0

    val colorAlerta = when {
        esAgotado -> Color.Red
        esStockBajo -> Color(0xFFFF9800)
        else -> Color(0xFF4CAF50)
    }

    val imagenRes = when {
        producto.nombre.contains("Laptop Gaming", ignoreCase = true) -> R.drawable.portatil_gaming
        producto.nombre.contains("Smartphone X", ignoreCase = true) -> R.drawable.iphone
        producto.nombre.contains("Monitor 4K", ignoreCase = true) -> R.drawable.monitor_4k
        producto.nombre.contains("Auriculares BT", ignoreCase = true) -> R.drawable.casos_sony
        producto.nombre.contains("RTX 4080", ignoreCase = true) -> R.drawable.grafica_rtx
        producto.nombre.contains("Ryzen 9", ignoreCase = true) -> R.drawable.procesador_ryzen
        producto.nombre.contains("Teclado", ignoreCase = true) -> R.drawable.teclado_mecanico
        producto.nombre.contains("Ratón", ignoreCase = true) -> R.drawable.raton_gaming
        producto.nombre.contains("Monitor", ignoreCase = true) -> R.drawable.monitor_curvo
        producto.nombre.contains("PlayStation", ignoreCase = true) -> R.drawable.ps5_slim
        producto.nombre.contains("Nintendo", ignoreCase = true) -> R.drawable.switch_oled
        producto.nombre.contains("Astro", ignoreCase = true) -> R.drawable.auriculares_astro
        producto.nombre.contains("Disco", ignoreCase = true) -> R.drawable.disco_duro
        producto.nombre.contains("Silla", ignoreCase = true) -> R.drawable.silla_gaming
        else -> R.drawable.logo_tienda
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(180.dp).background(Color(0xFFF5F5F5))) {
                Image(
                    painter = painterResource(id = imagenRes),
                    contentDescription = producto.nombre,
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Column(Modifier.padding(16.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${String.format("%.2f", producto.precioCompra)} €", color = TechCyan, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorAlerta.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = if (esAgotado) Icons.Default.Error else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = colorAlerta,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Stock: ${producto.stock} unidades",
                        color = colorAlerta,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        com.example.techstore.data.CarritoManager.añadir(producto)
                        Toast.makeText(context, "${producto.nombre} añadido", Toast.LENGTH_SHORT).show()

                        // --- NOTIFICACIÓN DE SISTEMA ---
                        NotificacionHelper.mostrarNotificacionSistema(
                            context,
                            "Carrito actualizado",
                            "Has añadido ${producto.nombre} a tu lista de compra"
                        )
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
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ajustar Stock:", style = MaterialTheme.typography.labelMedium)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedIconButton(
                                onClick = {
                                    scope.launch {
                                        if (productoRepo.añadirStock(producto.id, -1)) onCompraExito()
                                    }
                                },
                                modifier = Modifier.size(35.dp)
                            ) { Icon(Icons.Default.Remove, contentDescription = null, tint = Color.Red) }

                            Text(
                                text = "${producto.stock}",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedIconButton(
                                onClick = {
                                    scope.launch {
                                        if (productoRepo.añadirStock(producto.id, 1)) onCompraExito()
                                    }
                                },
                                modifier = Modifier.size(35.dp)
                            ) { Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF4CAF50)) }
                        }
                    }
                }
            }
        }
    }
}