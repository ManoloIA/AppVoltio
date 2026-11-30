package com.example.appvoltio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appvoltio.model.Usuario
import com.example.appvoltio.ui.components.CampoClave
import com.example.appvoltio.ui.components.MensajeError
import com.example.appvoltio.viewmodel.UsuariosViewModel

@Composable
fun UsuariosScreen(
    viewModel: UsuariosViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    var usuarioAEliminarId by rememberSaveable { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Administrar usuarios",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item { MensajeError(estado.error) }

        items(estado.usuarios, key = { it.id }) { usuario ->
            TarjetaUsuario(
                usuario = usuario,
                onEditar = { viewModel.iniciarEdicion(usuario) },
                onEliminar = { usuarioAEliminarId = usuario.id },
                modifier = Modifier.animateItem()
            )
        }

        item {
            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }

    estado.edicion?.let { edicion ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelarEdicion() },
            title = { Text("Editar usuario") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = edicion.usuario,
                        onValueChange = { viewModel.onEdicionUsuarioChange(it) },
                        label = { Text("Usuario") },
                        isError = edicion.errorUsuario != null,
                        trailingIcon = {
                            if (edicion.errorUsuario != null) {
                                Icon(Icons.Filled.Warning, contentDescription = "Error")
                            }
                        },
                        supportingText = { edicion.errorUsuario?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CampoClave(
                        valor = edicion.clave,
                        onValorChange = { viewModel.onEdicionClaveChange(it) },
                        etiqueta = "Nueva contraseña (opcional)",
                        error = edicion.errorClave
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.guardarEdicion() }) {
                    Text("Guardar cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelarEdicion() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val usuarioAEliminar = estado.usuarios.firstOrNull { it.id == usuarioAEliminarId }
    if (usuarioAEliminar != null) {
        AlertDialog(
            onDismissRequest = { usuarioAEliminarId = null },
            title = { Text("Eliminar usuario") },
            text = {
                Text("Se eliminará la cuenta de ${usuarioAEliminar.usuario}. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = {
                    usuarioAEliminarId = null
                    viewModel.eliminar(usuarioAEliminar)
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminarId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = usuario.usuario,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (usuario.esAdmin) "Administrador" else "Técnico",
                style = MaterialTheme.typography.bodyMedium
            )
            Row {
                TextButton(onClick = onEditar) {
                    Text("Editar")
                }
                if (!usuario.esAdmin) {
                    TextButton(onClick = onEliminar) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
