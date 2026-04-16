package com.example.techstore.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techstore.data.CarritoManager
import com.example.techstore.data.UserSession
import com.example.techstore.ui.theme.TechStoreTheme
import com.example.techstore.R

val TechDeepBlue = Color(0xFF0D1B2A)
val TechCyan = Color(0xFF00B4D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("TECHSTORE", fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp) },
                actions = {
                    BadgedBox(
                        modifier = Modifier.padding(end = 16.dp).clickable {
                            context.startActivity(Intent(context, CarritoActivity::class.java))
                        },
                        badge = {
                            if (CarritoManager.productosSeleccionados.isNotEmpty()) {
                                Badge(containerColor = Color.Red, contentColor = Color.White) {
                                    Text(CarritoManager.productosSeleccionados.size.toString())
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito", tint = Color.White)
                    }

                    IconButton(onClick = { context.startActivity(Intent(context, BusquedaActivity::class.java)) }) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = TechDeepBlue, titleContentColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = TechDeepBlue) {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("Inicio") }, icon = { Icon(Icons.Default.Home, null) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = TechCyan, unselectedIconColor = Color.Gray, indicatorColor = TechCyan.copy(alpha = 0.2f)))
                NavigationBarItem(selected = selectedTab == 1, onClick = { context.startActivity(Intent(context, ListadoProductosActivity::class.java)) }, label = { Text("Tienda") }, icon = { Icon(Icons.Default.ShoppingCart, null) })
                NavigationBarItem(selected = selectedTab == 2, onClick = { context.startActivity(Intent(context, ListadoReparacionesActivity::class.java)) }, label = { Text("Taller") }, icon = { Icon(Icons.Default.Build, null) })
                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, label = { Text("Perfil") }, icon = { Icon(Icons.Default.Person, null) })
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeScreenContent()
                3 -> ProfileScreenContent()
                else -> HomeScreenContent()
            }
        }
    }
}

@Composable
fun HomeScreenContent() {
    val context = LocalContext.current
    val esAdmin = UserSession.rol == "ADMIN"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF8F9FA))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(TechDeepBlue)
                .padding(20.dp)
        ) {
            Column {
                Text("Bienvenido,", color = TechCyan, fontSize = 16.sp)
                Text(UserSession.dni ?: "Usuario", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("¿Qué tecnología necesitas hoy?", color = Color.White.copy(alpha = 0.7f))
                Spacer(Modifier.height(15.dp))
                Button(
                    onClick = { context.startActivity(Intent(context, ListadoAlquileresActivity::class.java)) },
                    colors = ButtonDefaults.buttonColors(containerColor = TechCyan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("MIS ALQUILERES", color = TechDeepBlue, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Categorías Populares", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryChip("Laptops", Icons.Default.Laptop)
            CategoryChip("Móviles", Icons.Default.PhoneAndroid)
            CategoryChip("Gaming", Icons.Default.VideogameAsset)
            CategoryChip("Audio", Icons.Default.Headset)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp).clickable {
                context.startActivity(Intent(context, ListadoReparacionesActivity::class.java))
            },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = TechCyan.copy(alpha = 0.1f), shape = CircleShape) {
                    Icon(Icons.Default.Build, null, tint = TechCyan, modifier = Modifier.padding(10.dp).size(30.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(if (esAdmin) "Gestión del Taller" else "Mi Reparación", fontWeight = FontWeight.Bold)
                    Text(if (esAdmin) "Administrar tickets pendientes" else "Revisa el estado de tu equipo", color = Color.Gray, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
            }
        }

        if (esAdmin) {
            Text("Panel de Control (Admin)", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable {
                    context.startActivity(Intent(context, EstadisticasActivity::class.java))
                },
                colors = CardDefaults.cardColors(containerColor = TechDeepBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Analytics, null, tint = TechCyan)
                    Spacer(Modifier.width(12.dp))
                    Text("Ver estadísticas e ingresos", color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun ProfileScreenContent() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_tienda),
                contentDescription = "Logo de TechStore",
                modifier = Modifier.padding(15.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Usuario: ${UserSession.rol}",
            color = Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = UserSession.dni ?: "No identificado",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TechDeepBlue
        )

        Spacer(Modifier.height(32.dp))

        ProfileMenuItem("Mis Pedidos", Icons.Default.List) {
            context.startActivity(Intent(context, ListadoPedidosActivity::class.java))
        }
        ProfileMenuItem("Notificaciones", Icons.Default.Notifications) {
            context.startActivity(Intent(context, NotificacionesActivity::class.java))
        }
        ProfileMenuItem("Ajustes", Icons.Default.Settings) {
            context.startActivity(Intent(context, AjusteActivity::class.java))
        }

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = {
                UserSession.logout()
                val intent = Intent(context, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("CERRAR SESIÓN", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun ProfileMenuItem(title: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = TechDeepBlue, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Text(title, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun CategoryChip(text: String, icon: ImageVector) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, modifier = Modifier.size(18.dp), tint = TechDeepBlue)
            Spacer(Modifier.width(8.dp))
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}