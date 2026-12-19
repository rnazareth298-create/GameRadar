package com.pmdm.gameradar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pmdm.gameradar.domain.Juego

@Composable
fun JuegoCard(juego: Juego) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = juego.imagenUrl,
                contentDescription = juego.titulo,
                modifier = Modifier.size(width = 120.dp, height = 68.dp)
            )
            Column {
                Text(juego.titulo, style = MaterialTheme.typography.titleMedium)
                Text("${juego.genero} · ${juego.anio ?: "s/f"}")
                Text(juego.resumen, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
