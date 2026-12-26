package com.iguerot.hakodech.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import com.iguerot.hakodech.R
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iguerot.hakodech.core.Highlighter
import com.iguerot.hakodech.core.Themes
import com.iguerot.hakodech.data.Letter
import com.iguerot.hakodech.data.LetterRepository
import java.text.NumberFormat
import java.util.Locale

private val fr: NumberFormat = NumberFormat.getIntegerInstance(Locale.FRANCE)
fun fmt(n: Int): String = fr.format(n).replace(' ', ' ').replace(' ', ' ')

private val Hpad = Modifier.padding(horizontal = 20.dp)
private val SagePale = Color(0xFFEFF1E3)

@Composable
fun SearchScreen(vm: AppViewModel) {
    val focus = LocalFocusManager.current
    val q = vm.query
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    // Arrivée depuis « Faire un don au Ohel » : on descend jusqu'à la boîte de tsedaka.
    LaunchedEffect(vm.goToTsedaka) {
        if (vm.goToTsedaka) {
            val index = if (vm.newLetters > 0) 5 else 4
            listState.animateScrollToItem(index)
            vm.goToTsedaka = false
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        state = listState,
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HomeHero(onOhel = { vm.showOhel = true }) }
        if (vm.newLetters > 0) item {
            Card(
                modifier = Hpad,
                colors = CardDefaults.cardColors(containerColor = GoldLight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Gold)
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (vm.newLetters == 1) tr("Une nouvelle lettre publiée !") else tr("${fmt(vm.newLetters)} nouvelles lettres publiées !", "${fmt(vm.newLetters)} new letters published!"),
                            color = Forest, fontWeight = FontWeight.Bold
                        )
                        Text(tr("Touchez « Télécharger » pour les ajouter."), color = Ink, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { vm.dismissNewLetters(); vm.startSync() },
                        colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Gold)
                    ) { Text(tr("Télécharger")) }
                }
            }
        }
        item {
            Column(Hpad) {
                Text(
                    tr("Retrouver une lettre"), fontSize = 32.sp, fontWeight = FontWeight.Bold,
                    color = ForestDark, fontFamily = FontFamily.Serif, lineHeight = 38.sp
                )
                Text(tr("Par thème, mot-clé ou numéro de lettre."), color = Muted, fontSize = 16.sp)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = vm.queryText,
                    onValueChange = vm::onQueryChange,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    placeholder = { Text(tr("Mot-clé ou numéro de lettre…"), fontSize = 17.sp) },
                    leadingIcon = {
                        Row(Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, null, tint = ForestDark, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(12.dp))
                            Box(Modifier.width(1.dp).height(28.dp).background(Gold.copy(alpha = .6f)))
                        }
                    },
                    trailingIcon = {
                        if (vm.queryText.isNotEmpty()) IconButton(onClick = { vm.onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = tr("Effacer"))
                        }
                    },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 17.sp, color = Ink),
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); vm.submitSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = Gold.copy(alpha = .55f),
                        focusedContainerColor = Color(0xFFFFFDF8), unfocusedContainerColor = Color(0xFFFFFDF8),
                        unfocusedPlaceholderColor = Muted, focusedPlaceholderColor = Muted
                    )
                )
            }
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(Themes.all) { t ->
                    val selected = vm.activeTheme == t
                    Box(
                        Modifier.height(46.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Forest else SagePale)
                            .border(BorderStroke(1.2.dp, Forest), RoundedCornerShape(50))
                            .clickable { focus.clearFocus(); vm.onThemeClick(t) }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tr(t.label), color = if (selected) GoldBright else ForestDark,
                            fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        item { Box(Hpad) { CorpusCard(vm) } }
        item { Box(Hpad) { TsedakaBox() } }
        item {
            Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.width(240.dp).height(1.5.dp).background(
                        Brush.horizontalGradient(listOf(Color.Transparent, Gold, Color.Transparent))
                    )
                )
            }
        }

        if (vm.searching) item {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(color = Gold)
            }
        } else if (!q.isNone) {
            item {
                Column(Hpad) {
                    val head = when {
                        q.number != null -> if (vm.results.isEmpty()) "" else tr("Lettre n°${q.number}", "Letter no. ${q.number}")
                        vm.resultTotal == 0 -> tr("Aucune lettre trouvée")
                        vm.resultTotal == 1 -> tr("1 lettre trouvée")
                        else -> tr("${fmt(vm.resultTotal)} lettres trouvées", "${fmt(vm.resultTotal)} letters found")
                    }
                    if (head.isNotEmpty()) Text(head, color = Forest, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    q.theme?.let { th ->
                        Text(
                            tr("Recherche élargie (« ${th.label} ») : ", "Extended search (“${tr(th.label)}”): ") + th.terms.joinToString(", ") { it.removeSuffix("*") },
                            color = Muted, fontSize = 12.sp
                        )
                    }
                    if (vm.resultTotal > vm.results.size && q.number == null) {
                        Text(tr("Affichage des ${vm.results.size} premières, par ordre de numéro.", "Showing the first ${vm.results.size}, in number order."), color = Muted, fontSize = 12.sp)
                    }
                    vm.searchMessage?.let { Text(it, color = Color(0xFF9E3D32)) }
                    if (q.number == null && vm.localLetters < LetterRepository.ANNOUNCED_LETTERS && vm.resultTotal == 0) {
                        Text(
                            tr("La recherche par mot-clé porte sur les lettres enregistrées sur le téléphone. " +
                                "Télécharge la collection ci-dessus pour chercher dans toutes les lettres."),
                            color = Muted, fontSize = 13.sp
                        )
                    }
                }
            }
            items(vm.results, key = { it.id }) { letter ->
                Box(Hpad) { LetterCard(letter, q.highlightTerms) { vm.open(letter, q.highlightTerms) } }
            }
        }
    }
}

/**
 * Bandeau d'accueil : l'image exacte du modèle choisi par Moty (photo, « Une lettre. Une prière. »,
 * bouton doré et vague). Le bouton dessiné dans l'image est rendu cliquable par une zone invisible.
 */
@Composable
internal fun HomeHero(onOhel: (() -> Unit)?) {
    // Image recadrée : 887 x 750 px. Bouton : x 43..608, y 527..625.
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier.fillMaxWidth().aspectRatio(887f / 750f).background(Navy)
    ) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(R.drawable.accueil_bandeau),
            contentDescription = "Le Rabbi lisant une lettre. Une lettre. Une prière.",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        if (onOhel != null) {
            Box(
                Modifier
                    .offset(x = w * (43f / 887f), y = h * (527f / 750f))
                    .size(width = w * (565f / 887f), height = h * (98f / 750f))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClickLabel = tr("Écrire au Ohel du Rabbi"), onClick = onOhel)
            )
        }
    }
}

@Composable
private fun CorpusCard(vm: AppViewModel) {
    val s = vm.sync
    val totalPages = if (s.totalPages > 0) s.totalPages else LetterRepository.TOTAL_PAGES_FALLBACK
    val complete = vm.localPages >= totalPages && !s.running
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Gold.copy(alpha = .45f))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Download, null, tint = GoldDeep, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(16.dp))
                Box(Modifier.width(1.dp).height(44.dp).background(Gold.copy(alpha = .5f)))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        tr("${fmt(vm.localLetters)} lettres disponibles", "${fmt(vm.localLetters)} letters available"),
                        color = ForestDark, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
                    )
                    Text(
                        if (complete) tr("Consultables hors connexion")
                        else tr("${fmt(vm.localPages)} / ${fmt(totalPages)} pages téléchargées", "${fmt(vm.localPages)} / ${fmt(totalPages)} pages downloaded"),
                        color = Muted, fontSize = 15.sp
                    )
                }
            }
            if (s.running) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { if (s.totalPages == 0) 0f else s.donePages.toFloat() / s.totalPages },
                    modifier = Modifier.fillMaxWidth(),
                    color = Gold, trackColor = GoldLight
                )
                Spacer(Modifier.height(6.dp))
                Text(tr("Téléchargement page ${s.donePages} / ${s.totalPages}… (l'application doit rester ouverte)", "Downloading page ${s.donePages} / ${s.totalPages}… (keep the app open)"), color = Muted, fontSize = 12.sp)
                OutlinedButton(onClick = vm::stopSync, modifier = Modifier.fillMaxWidth()) { Text(tr("Mettre en pause"), color = Forest) }
            } else if (!complete) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = vm::startSync,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = GoldBright)
                ) {
                    Text(if (vm.localPages == 0) tr("Télécharger toute la collection") else tr("Reprendre le téléchargement"))
                }
                Text(
                    "Une seule fois (quelques minutes, Wi-Fi conseillé). Ensuite tout fonctionne hors ligne.",
                    color = Muted, fontSize = 12.sp
                )
            }
            s.error?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = Color(0xFF9E3D32), fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun LetterCard(letter: Letter, terms: List<String>, subtitle: String? = null, onClick: () -> Unit) {
    val snip = remember(letter.id, terms) { Highlighter.snippet(letter.body, terms) }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(letter.title, color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                if (subtitle != null) Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Text(
                letter.date.ifBlank { tr("Date non indiquée dans la source") },
                color = GoldDeep, fontSize = 12.sp, fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(6.dp))
            Text(highlighted(snip.text, snip.ranges), color = Ink, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 5)
            Spacer(Modifier.height(6.dp))
            Text(tr("Lire la lettre  →"), color = Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
