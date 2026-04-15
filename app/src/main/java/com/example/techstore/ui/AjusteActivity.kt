package com.example.techstore.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.techstore.data.UserRepository
import com.example.techstore.data.UserSession
import com.example.techstore.ui.theme.TechStoreTheme
import kotlinx.coroutines.launch

class AjusteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechStoreTheme {
                AjustesScreen { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = UserRepository()
    var showPassDialog by remember { mutableStateOf(false) }
    var nuevaPass by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Ajustes") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { showPassDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("CAMBIAR MI CONTRASEÑA")
            }

            OutlinedButton(onClick = {
                scope.launch {
                    if (repo.desactivarCuenta(UserSession.dni!!)) {
                        UserSession.logout()
                        val intent = Intent(context, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
                    }
                }
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) {
                Text("DAR DE BAJA MI CUENTA")
            }
        }

        if (showPassDialog) {
            AlertDialog(onDismissRequest = { showPassDialog = false },
                title = { Text("Nueva Contraseña") },
                text = { OutlinedTextField(value = nuevaPass, onValueChange = { nuevaPass = it }, label = { Text("Mínimo 4 caracteres") }) },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            if (repo.cambiarPassword(UserSession.dni!!, nuevaPass)) {
                                Toast.makeText(context, "Cambiada", Toast.LENGTH_SHORT).show()
                                showPassDialog = false
                            }
                        }
                    }) { Text("ACEPTAR") }
                }
            )
        }
    }
}