package com.iguerot.hakodech.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FavoritesScreen(vm: AppViewModel) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(tr("Mes lettres favorites"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest, fontFamily = FontFamily.Serif)
            if (vm.favorites.isNotEmpty()) Text(tr("${vm.favorites.size} lettre(s)", "${vm.favorites.size} letter(s)"), color = Muted)
        }
        if (vm.favorites.isEmpty()) item {
            EmptyState(Icons.Default.FavoriteBorder, "Aucune lettre favorite pour le moment.\nOuvre une lettre et touche le cœur pour la garder ici.")
        }
        items(vm.favorites, key = { it.id }) { l -> LetterCard(l, emptyList()) { vm.open(l) } }
    }
}

@Composable
fun HistoryScreen(vm: AppViewModel) {
    var confirm by remember { mutableStateOf(false) }
    val df = remember { SimpleDateFormat("d MMM yyyy · HH:mm", Locale.FRANCE) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(tr("Lettres consultées"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                if (vm.history.isNotEmpty()) TextButton(onClick = { confirm = true }) { Text(tr("Effacer"), color = GoldDeep) }
            }
        }
        if (vm.history.isEmpty()) item {
            EmptyState(Icons.Default.History, tr("Les lettres que tu ouvres apparaîtront ici."))
        }
        items(vm.history, key = { it.first.id }) { (l, at) ->
            LetterCard(l, emptyList(), subtitle = df.format(Date(at))) { vm.open(l) }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text(tr("Effacer l'historique ?")) },
        text = { Text(tr("Les favoris ne seront pas touchés.")) },
        confirmButton = { TextButton(onClick = { vm.clearHistory(); confirm = false }) { Text(tr("Effacer")) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(tr("Annuler")) } }
    )
}

@Composable
private fun EmptyState(icon: ImageVector, text: String) {
    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(10.dp))
        Text(text, color = Muted, textAlign = TextAlign.Center)
    }
}
