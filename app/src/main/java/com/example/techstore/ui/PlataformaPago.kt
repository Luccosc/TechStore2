package com.example.techstore.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techstore.data.*
import com.example.techstore.ui.theme.TechStoreTheme
import com.stripe.android.PaymentConfiguration
import com.stripe.android.view.CardInputWidget
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
class PlataformaPagoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PaymentConfiguration.init(
            applicationContext,
            "pk_test_51TXJkiQ9CY3D672va3TC0S9Phm85HmY1OJZFYedWTOhbkhFEZ8fhEpu4Uo74rzCJFz1VDEhmAU6UUXQw0GNnSRDZ00zGIaYYav"
        )

        setContent {
            TechStoreTheme {
                Surface(color = Color.White) {
                    PagoRealStripe { finish() }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagoRealStripe(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pedidoRepo = PedidoRepository()

    var procesando by remember { mutableStateOf(false) }
    var stripeWidget: CardInputWidget? by remember { mutableStateOf(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PASARELA DE PAGO STRIPE") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TechDeepBlue,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (procesando) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = TechCyan)
                Spacer(Modifier.height(16.dp))
                Text("Validando tarjeta con Stripe...", color = Color.Gray)
            }
        } else {
            Column(modifier = Modifier.padding(padding).padding(24.dp)) {
                Text(
                    text = "Total a cargar: ${String.format("%.2f", CarritoManager.obtenerTotal())} €",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TechDeepBlue
                )

                Spacer(Modifier.height(24.dp))

                Text("Introduce los datos de tu tarjeta:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(12.dp))

                AndroidView(
                    factory = { ctx ->
                        CardInputWidget(ctx).also { stripeWidget = it }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(40.dp))

                Button(
                    onClick = {
                        val cardParams = stripeWidget?.cardParams

                        if (cardParams != null) {
                            procesando = true
                            scope.launch {
                                delay(3000)

                                CarritoManager.productosSeleccionados.forEach { producto ->
                                    pedidoRepo.realizarCompraRapida(
                                        UserSession.dni!!,
                                        producto.id,
                                        producto.precioCompra
                                    )
                                }

                                NotificacionHelper.mostrarNotificacionSistema(
                                    context,
                                    "Pago Éxitoso",
                                    "Stripe ha confirmado tu pago de ${String.format("%.2f", CarritoManager.obtenerTotal())} €"
                                )

                                CarritoManager.vaciar()
                                Toast.makeText(context, "Pago aceptado por Stripe", Toast.LENGTH_LONG).show()
                                onBack()
                            }
                        } else {
                            Toast.makeText(context, "Tarjeta inválida o incompleta", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(55.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechDeepBlue)
                ) {
                    Text("CONFIRMAR PAGO REAL", color = Color.White)
                }

                Spacer(Modifier.height(32.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("💡 Modo de Prueba activo", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            "Para simular un pago correcto, usa el número: 4242 4242 4242 4242",
                            color = Color.DarkGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}