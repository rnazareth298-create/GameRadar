package com.pmdm.gameradar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pmdm.gameradar.work.encolarSincronizacion

private val categorias =
    listOf("shooter", "mmorpg", "moba", "battle-royale", "anime")

@Composable
fun JuegosScreen(
    modifier: Modifier = Modifier,
    vm: JuegosViewModel = viewModel(factory = JuegosViewModel.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize().padding(16.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categorias) { cat ->
                AssistChip(onClick = { vm.cargar(cat) }, label = { Text(cat) })
            }
        }
        Box(
            Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when (val e = estado) {
                JuegosState.Loading -> CircularProgressIndicator()
                is JuegosState.Error -> ErrorView(e.mensaje) { vm.cargar() }
                is JuegosState.Success -> LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(e.juegos, key = { it.id }) { JuegoCard(it) }
                }
            }
        }
        val contexto = LocalContext.current
        Button(onClick = { encolarSincronizacion(contexto) }) {
            Text("Sincronizar ahora")
        }
        Text(
            "Datos de FreeToGame.com",
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun ErrorView(mensaje: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(mensaje)
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}
